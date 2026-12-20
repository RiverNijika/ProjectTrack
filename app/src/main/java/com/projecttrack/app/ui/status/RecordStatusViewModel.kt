package com.projecttrack.app.ui.status

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.projecttrack.app.data.file.FileImportGateway
import com.projecttrack.app.data.file.FileImportManager
import com.projecttrack.app.data.model.Project
import com.projecttrack.app.data.repository.ProjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class RecordStatusUiState(
    val project: Project? = null,
    val title: String = "",
    val description: String = "",
    val occurredAt: Long = System.currentTimeMillis(),
    val occurredAtManuallySet: Boolean = false,
    val selectedUris: List<Uri> = emptyList(),
    val titleError: String? = null,
    val isSaving: Boolean = false,
    val hasUnsavedChanges: Boolean = false,
    val nodeId: Long? = null,
    val saved: Boolean = false,
    val progressText: String? = null,
    val failureMessages: List<String> = emptyList(),
    val failedUris: List<Uri> = emptyList(),
    val saveError: String? = null,
)

/**
 * 统一“记录当前情况”流程：一次创建节点并可附带多个文件。
 * 节点创建成功后不会再次创建；文件部分失败时保留节点并只重试失败文件。
 */
class RecordStatusViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ProjectRepository,
    private val importManager: FileImportGateway,
) : ViewModel() {

    private val projectId: Long = savedStateHandle.get<Long>("projectId") ?: 0L

    private val _uiState = MutableStateFlow(RecordStatusUiState())
    val uiState: StateFlow<RecordStatusUiState> = _uiState.asStateFlow()

    init {
        // 只读取项目摘要用于表单上下文，不改变任何数据。
        viewModelScope.launch {
            repository.observeProject(projectId)
                .catch { /* 上下文读取失败不阻塞表单保存 */ }
                .collect { project ->
                    _uiState.update { it.copy(project = project) }
                }
        }
    }

    fun onTitleChange(value: String) {
        _uiState.update {
            it.copy(title = value, titleError = null, saveError = null, hasUnsavedChanges = true)
        }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value, saveError = null, hasUnsavedChanges = true) }
    }

    fun onOccurredAtChange(value: Long) {
        _uiState.update { it.copy(occurredAt = value, saveError = null, hasUnsavedChanges = true) }
    }

    fun onOccurredAtManuallySetChange(value: Boolean) {
        _uiState.update {
            it.copy(occurredAtManuallySet = value, saveError = null, hasUnsavedChanges = true)
        }
    }

    fun onFilesSelected(uris: List<Uri>) {
        if (uris.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                selectedUris = (state.selectedUris + uris).distinct(),
                saveError = null,
                hasUnsavedChanges = true,
            )
        }
    }

    fun removeFile(uri: Uri) {
        _uiState.update {
            it.copy(selectedUris = it.selectedUris - uri, hasUnsavedChanges = true)
        }
    }

    fun save() {
        val snapshot = _uiState.value
        if (snapshot.isSaving || snapshot.saved) return
        if (snapshot.nodeId != null) {
            // 节点已经创建；再次点击只重试失败文件，绝不重复创建节点。
            retryFailedFiles()
            return
        }
        if (snapshot.title.trim().isEmpty()) {
            _uiState.update { it.copy(titleError = "请输入节点标题") }
            return
        }
        _uiState.update { it.copy(isSaving = true, saveError = null, failureMessages = emptyList()) }
        viewModelScope.launch {
            val nodeId = try {
                require(projectId > 0L) { "缺少所属项目" }
                repository.createNode(
                    projectId = projectId,
                    title = snapshot.title,
                    description = snapshot.description,
                    occurredAt = snapshot.occurredAt,
                    occurredAtManuallySet = snapshot.occurredAtManuallySet,
                )
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(isSaving = false, saveError = error.message ?: "保存节点失败，请重试")
                }
                return@launch
            }
            _uiState.update { it.copy(nodeId = nodeId) }
            if (snapshot.selectedUris.isEmpty()) {
                _uiState.update { it.copy(isSaving = false, saved = true) }
                return@launch
            }
            importUris(nodeId, snapshot.selectedUris)
        }
    }

    fun retryFailedFiles() {
        val snapshot = _uiState.value
        val nodeId = snapshot.nodeId ?: return
        val toRetry = snapshot.failedUris
        if (snapshot.isSaving || toRetry.isEmpty()) return
        _uiState.update {
            it.copy(
                isSaving = true,
                saveError = null,
                failureMessages = emptyList(),
                progressText = null,
            )
        }
        viewModelScope.launch {
            importUris(nodeId, toRetry)
        }
    }

    private suspend fun importUris(nodeId: Long, uris: List<Uri>) {
        val outcome = try {
            importManager.importFilesAndWait(
                projectId = projectId,
                nodeId = nodeId,
                uris = uris,
                onProgress = { running ->
                    _uiState.update {
                        it.copy(
                            progressText = "正在导入文件 ${running.completed}/${running.total}" +
                                (running.currentName?.let { name -> "：$name" } ?: ""),
                        )
                    }
                },
            )
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            FileImportManager.ImportOutcome(
                successCount = 0,
                failures = uris.map {
                    FileImportManager.ImportFailure(it, null, error.message ?: "导入失败")
                },
            )
        }
        val failures = outcome.failures
        _uiState.update { state ->
            state.copy(
                isSaving = false,
                progressText = null,
                failureMessages = failures.map {
                    it.displayName?.let { name -> "$name：${it.message}" } ?: it.message
                },
                failedUris = outcome.failedUris,
                saved = failures.isEmpty(),
                saveError = if (failures.isEmpty()) null else "节点已保存，但有 ${failures.size} 个文件导入失败",
            )
        }
    }
}
