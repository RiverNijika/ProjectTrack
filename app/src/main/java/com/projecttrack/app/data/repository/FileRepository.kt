package com.projecttrack.app.data.repository

import com.projecttrack.app.data.DataMutationGuard
import com.projecttrack.app.data.file.FileImporter
import com.projecttrack.app.data.file.FileStorage
import com.projecttrack.app.data.file.TextPreviewResult
import com.projecttrack.app.data.local.dao.FileDao
import com.projecttrack.app.data.local.dao.FileWithNameRow
import com.projecttrack.app.data.local.dao.NodeDao
import com.projecttrack.app.data.local.dao.ProjectDao
import com.projecttrack.app.data.local.toModel
import com.projecttrack.app.data.model.FileCategory
import com.projecttrack.app.data.model.FileRow
import com.projecttrack.app.data.model.ImportFileMeta
import com.projecttrack.app.data.model.StoredFile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.io.InputStream

sealed interface FileDeleteResult {
    data object Deleted : FileDeleteResult
    data object NotFound : FileDeleteResult
    data object FileDeleteFailed : FileDeleteResult
}

/** 文件仓库：元数据读写、流式导入、删除、文本预览读取与孤立文件清理。 */
class FileRepository(
    private val fileDao: FileDao,
    private val projectDao: ProjectDao,
    nodeDao: NodeDao,
    private val storage: FileStorage,
    private val transactions: TransactionRunner,
    private val clock: () -> Long = System::currentTimeMillis,
    private val mutationGuard: DataMutationGuard = DataMutationGuard(),
) {
    private val importer = FileImporter(storage, fileDao, projectDao, nodeDao, transactions, clock)

    fun observeAllFiles(): Flow<List<FileRow>> =
        fileDao.observeAll().map { rows -> rows.toFileRows() }.flowOn(Dispatchers.IO)

    fun observeProjectFiles(projectId: Long): Flow<List<FileRow>> =
        fileDao.observeByProject(projectId).map { rows -> rows.toFileRows() }.flowOn(Dispatchers.IO)

    fun observeNodeFiles(nodeId: Long): Flow<List<FileRow>> =
        fileDao.observeByNode(nodeId).map { rows -> rows.toFileRows() }.flowOn(Dispatchers.IO)

    fun observeFile(fileId: Long): Flow<FileRow?> =
        fileDao.observeById(fileId).map { row -> row?.toFileRow() }.flowOn(Dispatchers.IO)

    suspend fun getFile(fileId: Long): StoredFile? = fileDao.getById(fileId)?.toModel()

    suspend fun importFile(
        projectId: Long,
        nodeId: Long?,
        meta: ImportFileMeta,
        openStream: () -> InputStream?,
    ): FileImporter.Result = mutationGuard.withMutation {
        importer.import(projectId, nodeId, meta, openStream)
    }

    /**
     * 删除文件：先提交数据库删除，再清理磁盘副本。
     *
     * 这样数据库事务失败时不会留下“记录存在但副本已丢失”；如果物理删除失败，
     * 记录已移除，孤立副本会由启动维护任务在满足年龄阈值后清理，重试删除不会再影响数据一致性。
     */
    suspend fun deleteFile(fileId: Long): FileDeleteResult = mutationGuard.withMutation {
        val entity = fileDao.getById(fileId) ?: return@withMutation FileDeleteResult.NotFound
        try {
            transactions.run {
                fileDao.deleteById(fileId)
                projectDao.touch(entity.projectId, clock())
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            return@withMutation FileDeleteResult.FileDeleteFailed
        }

        try {
            if (storage.exists(entity.relativePath) && !storage.delete(entity.relativePath)) {
                return@withMutation FileDeleteResult.FileDeleteFailed
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            return@withMutation FileDeleteResult.FileDeleteFailed
        }
        FileDeleteResult.Deleted
    }

    suspend fun readTextPreview(fileId: Long, maxBytes: Long? = null): TextPreviewResult? {
        val entity = fileDao.getById(fileId) ?: return null
        return if (maxBytes == null) {
            storage.readTextPreview(entity.relativePath)
        } else {
            storage.readTextPreview(entity.relativePath, maxBytes)
        }
    }

    fun absoluteFile(file: StoredFile) = storage.storedFile(file.relativePath)

    fun supportsPreview(category: FileCategory) = category == FileCategory.AUDIO ||
        category == FileCategory.VIDEO ||
        category == FileCategory.TEXT

    /** 清理超过 24 小时仍未被数据库引用的孤立文件，返回清理数量。 */
    suspend fun cleanupOrphanFiles(now: Long = clock()): Int = mutationGuard.withMutation {
        storage.deleteOrphanFiles(referencedPaths = fileDao.allPaths().toSet(), now = now)
    }

    private fun List<FileWithNameRow>.toFileRows(): List<FileRow> = map { it.toFileRow() }

    private fun FileWithNameRow.toFileRow(): FileRow = FileRow(
        file = file.toModel(),
        projectName = projectName,
        nodeTitle = nodeTitle,
        exists = storage.exists(file.relativePath),
    )
}
