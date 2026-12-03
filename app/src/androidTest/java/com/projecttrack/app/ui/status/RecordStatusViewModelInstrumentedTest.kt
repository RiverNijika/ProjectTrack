package com.projecttrack.app.ui.status

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.projecttrack.app.data.DataMutationGuard
import com.projecttrack.app.data.file.FileImportGateway
import com.projecttrack.app.data.file.FileImportManager
import com.projecttrack.app.data.file.FileStorage
import com.projecttrack.app.data.local.ProjectTrackDatabase
import com.projecttrack.app.data.repository.ProjectRepository
import com.projecttrack.app.data.repository.RoomTransactionRunner
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class RecordStatusViewModelInstrumentedTest {

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val database = Room.inMemoryDatabaseBuilder(context, ProjectTrackDatabase::class.java).build()
    private val filesRoot = File(context.cacheDir, "record-status-${UUID.randomUUID()}").apply { mkdirs() }
    private val storage = FileStorage(filesRoot).also { it.ensureDirectories() }
    private val repository = ProjectRepository(
        projectDao = database.projectDao(),
        nodeDao = database.nodeDao(),
        noteDao = database.noteDao(),
        fileDao = database.fileDao(),
        storage = storage,
        transactions = RoomTransactionRunner(database),
        mutationGuard = DataMutationGuard(),
    )

    @After
    fun tearDown() {
        database.close()
        filesRoot.deleteRecursively()
    }

    @Test
    fun noAttachmentSaveCreatesOneNode() = runBlocking {
        val projectId = repository.createProject("保存测试", "")
        val viewModel = newViewModel(projectId, FakeImportGateway(success = true))
        viewModel.onTitleChange("无附件节点")
        viewModel.save()

        val state = withTimeout(10_000) {
            viewModel.uiState.first { it.saved || it.saveError != null }
        }
        assertTrue(state.saved)
        assertEquals(1, database.nodeDao().getAll().size)
    }

    @Test
    fun partialFileFailureKeepsNodeAndRetryDoesNotDuplicateIt() = runBlocking {
        val projectId = repository.createProject("重试测试", "")
        val failedUri = Uri.parse("content://test/partial-failure")
        val gateway = FakeImportGateway(success = false, failedUri = failedUri)
        val viewModel = newViewModel(projectId, gateway)
        viewModel.onTitleChange("部分失败节点")
        viewModel.onFilesSelected(listOf(failedUri))
        viewModel.save()

        val failed = withTimeout(10_000) {
            viewModel.uiState.first { it.failureMessages.isNotEmpty() }
        }
        assertNotNull(failed.nodeId)
        assertEquals(1, database.nodeDao().getAll().size)
        assertEquals(1, failed.failedUris.size)

        gateway.success = true
        viewModel.retryFailedFiles()
        val retried = withTimeout(10_000) {
            viewModel.uiState.first { it.saved || it.failureMessages.isNotEmpty() }
        }
        assertTrue(retried.saved)
        assertEquals("重试不得重复创建节点", 1, database.nodeDao().getAll().size)
    }

    @Test
    fun attachmentSaveAssociatesFilesWithTheSingleCreatedNode() = runBlocking {
        val projectId = repository.createProject("附件测试", "")
        val uri = Uri.parse("content://test/success")
        val gateway = FakeImportGateway(success = true)
        val viewModel = newViewModel(projectId, gateway)
        viewModel.onTitleChange("附件节点")
        viewModel.onFilesSelected(listOf(uri))
        viewModel.save()

        val state = withTimeout(10_000) {
            viewModel.uiState.first { it.saved || it.saveError != null }
        }
        assertTrue(state.saved)
        assertEquals(1, database.nodeDao().getAll().size)
        assertNotNull(gateway.lastNodeId)
        assertEquals(listOf(uri), gateway.lastUris)
        assertEquals(database.nodeDao().getAll().single().id, gateway.lastNodeId)
    }

    private fun newViewModel(
        projectId: Long,
        gateway: FileImportGateway,
    ) = RecordStatusViewModel(
        savedStateHandle = SavedStateHandle(mapOf("projectId" to projectId)),
        repository = repository,
        importManager = gateway,
    )

    private class FakeImportGateway(
        var success: Boolean,
        private val failedUri: Uri? = null,
    ) : FileImportGateway {
        var lastNodeId: Long? = null
            private set
        var lastUris: List<Uri> = emptyList()
            private set

        override suspend fun importFilesAndWait(
            projectId: Long,
            nodeId: Long?,
            uris: List<Uri>,
            onProgress: (FileImportManager.Status.Running) -> Unit,
        ): FileImportManager.ImportOutcome {
            lastNodeId = nodeId
            lastUris = uris
            return if (success) {
                FileImportManager.ImportOutcome(successCount = uris.size, failures = emptyList())
            } else {
                FileImportManager.ImportOutcome(
                    successCount = 0,
                    failures = listOf(
                        FileImportManager.ImportFailure(
                            uri = failedUri ?: uris.firstOrNull(),
                            displayName = "fake.txt",
                            message = "模拟失败",
                        ),
                    ),
                )
            }
        }
    }
}
