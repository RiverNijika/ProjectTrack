package com.projecttrack.app.data.repository

import com.projecttrack.app.data.DataMutationGuard
import com.projecttrack.app.data.file.FileStorage
import com.projecttrack.app.data.local.entity.FileEntity
import com.projecttrack.app.data.local.entity.ProjectEntity
import com.projecttrack.app.data.model.FileCategory
import com.projecttrack.app.testutil.FakeFileDao
import com.projecttrack.app.testutil.FakeNodeDao
import com.projecttrack.app.testutil.FakeProjectDao
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun databaseDeleteFailureKeepsMetadataAndPhysicalFile() = runBlocking {
        val storage = FileStorage(tempFolder.newFolder("files")).also { it.ensureDirectories() }
        val fileDao = FakeFileDao()
        val projectDao = FakeProjectDao()
        val nodeDao = FakeNodeDao()
        val transactions = object : TransactionRunner {
            override suspend fun <T> run(block: suspend () -> T): T = block()
        }
        projectDao.insert(
            ProjectEntity(
                id = 1L,
                name = "项目",
                description = "",
                createdAt = 1L,
                updatedAt = 1L,
            ),
        )
        val relativePath = "attachments/keep.txt"
        storage.storedFile(relativePath).apply {
            parentFile?.mkdirs()
            writeText("保留文件")
        }
        fileDao.files.value = listOf(
            FileEntity(
                id = 1L,
                projectId = 1L,
                nodeId = null,
                displayName = "keep.txt",
                mimeType = "text/plain",
                extension = "txt",
                sizeBytes = 12L,
                category = FileCategory.TEXT,
                relativePath = relativePath,
                importedAt = 1L,
            ),
        )
        fileDao.failOnDelete = true

        val repository = FileRepository(
            fileDao = fileDao,
            projectDao = projectDao,
            nodeDao = nodeDao,
            storage = storage,
            transactions = transactions,
            mutationGuard = DataMutationGuard(),
        )

        assertEquals(FileDeleteResult.FileDeleteFailed, repository.deleteFile(1L))
        assertEquals(1, fileDao.files.value.size)
        assertTrue(storage.exists(relativePath))
    }
}
