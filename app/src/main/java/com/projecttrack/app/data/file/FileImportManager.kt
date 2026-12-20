package com.projecttrack.app.data.file

import android.net.Uri
import com.projecttrack.app.data.repository.FileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex

/**
 * 统一记录流程依赖的最小导入接口；生产实现为 [FileImportManager]，测试可注入 fake。
 */
interface FileImportGateway {
    suspend fun importFilesAndWait(
        projectId: Long,
        nodeId: Long?,
        uris: List<Uri>,
        onProgress: (FileImportManager.Status.Running) -> Unit = {},
    ): FileImportManager.ImportOutcome
}

/**
 * 全局文件导入协调器。
 *
 * 导入运行在应用级协程作用域中，因此旋转屏幕或离开当前页面不会取消复制、也不会重复导入。
 * 界面通过 [status] 展示处理中、成功和失败状态。统一“记录当前情况”流程可使用
 * [importFilesAndWait] 获得逐文件结果，以便保留已创建节点并只重试失败文件。
 */
class FileImportManager(
    private val metadataResolver: FileMetadataResolver,
    private val fileRepository: FileRepository,
    private val scope: CoroutineScope,
) : FileImportGateway {

    sealed interface Status {
        data object Idle : Status
        data class Running(val completed: Int, val total: Int, val currentName: String?) : Status
        data class Finished(val successCount: Int, val failures: List<String>) : Status
    }

    data class ImportFailure(
        val uri: Uri?,
        val displayName: String?,
        val message: String,
    )

    data class ImportOutcome(
        val successCount: Int,
        val failures: List<ImportFailure>,
    ) {
        val failedUris: List<Uri> = failures.mapNotNull { it.uri }
    }

    private val _status = MutableStateFlow<Status>(Status.Idle)
    val status: StateFlow<Status> = _status.asStateFlow()

    /** 普通导入和统一记录流程共享同一把锁，禁止并发复制/写入附件。 */
    private val importMutex = Mutex()

    fun importFiles(projectId: Long, nodeId: Long?, uris: List<Uri>) {
        if (uris.isEmpty()) return
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            if (!importMutex.tryLock()) {
                _status.value = Status.Finished(
                    successCount = 0,
                    failures = listOf("已有导入任务正在进行，请稍后再试"),
                )
                return@launch
            }
            try {
                _status.value = Status.Running(completed = 0, total = uris.size, currentName = null)
                val outcome = runImport(projectId, nodeId, uris) { running ->
                    _status.value = running
                }
                _status.value = Status.Finished(
                    successCount = outcome.successCount,
                    failures = outcome.failures.map { failure ->
                        failure.displayName?.let { "$it：${failure.message}" }
                            ?: failure.message
                    },
                )
            } finally {
                importMutex.unlock()
            }
        }
    }

    /**
     * 在调用方协程中逐个导入并返回结果；仅供统一“记录当前情况”流程使用。
     * 若已有全局导入任务，立即返回失败，不并发写入文件。
     */
    override suspend fun importFilesAndWait(
        projectId: Long,
        nodeId: Long?,
        uris: List<Uri>,
        onProgress: (Status.Running) -> Unit,
    ): ImportOutcome {
        if (uris.isEmpty()) return ImportOutcome(successCount = 0, failures = emptyList())
        if (!importMutex.tryLock()) {
            return ImportOutcome(
                successCount = 0,
                failures = listOf(
                    ImportFailure(
                        uri = null,
                        displayName = null,
                        message = "已有导入任务正在进行，请稍后再试",
                    ),
                ),
            )
        }
        return try {
            runImport(projectId, nodeId, uris, onProgress)
        } finally {
            importMutex.unlock()
        }
    }

    private suspend fun runImport(
        projectId: Long,
        nodeId: Long?,
        uris: List<Uri>,
        onProgress: (Status.Running) -> Unit,
    ): ImportOutcome {
        var successCount = 0
        val failures = mutableListOf<ImportFailure>()
        uris.forEachIndexed { index, uri ->
            onProgress(Status.Running(index, uris.size, null))
            val meta = try {
                metadataResolver.resolve(uri)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                failures += ImportFailure(uri, null, "无法读取所选文件：${error.message ?: "未知错误"}")
                onProgress(Status.Running(index + 1, uris.size, null))
                return@forEachIndexed
            }
            onProgress(Status.Running(index, uris.size, meta.displayName))
            when (val result = try {
                fileRepository.importFile(projectId, nodeId, meta) { metadataResolver.openStream(uri) }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                null
            }) {
                is FileImporter.Result.Success -> successCount++
                is FileImporter.Result.Failure -> failures += ImportFailure(
                    uri = uri,
                    displayName = result.displayName,
                    message = result.message,
                )
                null -> failures += ImportFailure(uri, meta.displayName, "导入失败")
            }
            onProgress(Status.Running(index + 1, uris.size, meta.displayName))
        }
        return ImportOutcome(successCount = successCount, failures = failures)
    }

    fun clearStatus() {
        if (_status.value is Status.Finished) {
            _status.value = Status.Idle
        }
    }
}
