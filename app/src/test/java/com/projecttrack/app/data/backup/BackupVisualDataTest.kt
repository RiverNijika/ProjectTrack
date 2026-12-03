package com.projecttrack.app.data.backup

import com.projecttrack.app.data.local.entity.NodeEntity
import com.projecttrack.app.data.local.entity.ProjectEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

/** v2 备份必须保留项目视觉字段、节点手动时间标志和两个时间原值。 */
class BackupVisualDataTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun v2RoundTripPreservesVisualIdentityAndNodeTimeFlags() = runBlocking {
        val source = createFixture(tempFolder.newFolder("source"))
        source.projectDao.insert(
            ProjectEntity(
                id = 10L,
                name = "视觉项目",
                description = "备份往返",
                createdAt = 100L,
                updatedAt = 200L,
                icon = "rocket_launch",
                color = "teal",
            ),
        )
        source.nodeDao.insert(
            NodeEntity(
                id = 20L,
                projectId = 10L,
                title = "节点",
                description = "",
                occurredAt = 300L,
                createdAt = 250L,
                occurredAtManuallySet = false,
            ),
        )

        val output = ByteArrayOutputStream()
        val export = createExporter(source, databaseVersion = 2).export(output)
        assertTrue("导出应成功：$export", export is BackupExportResult.Success)

        val target = createFixture(tempFolder.newFolder("target"))
        val restore = createImporter(
            target,
            tempFolder.newFolder("cache"),
            databaseVersion = 2,
        ).restore(ByteArrayInputStream(output.toByteArray()))
        assertTrue("恢复应成功：$restore", restore is BackupRestoreResult.Success)

        val project = target.projectDao.getAll().single()
        val node = target.nodeDao.getAll().single()
        assertEquals("rocket_launch", project.icon)
        assertEquals("teal", project.color)
        assertEquals(250L, node.createdAt)
        assertEquals(300L, node.occurredAt)
        assertEquals(false, node.occurredAtManuallySet)
        assertTrue(project.id != 10L)
        assertEquals(project.id, node.projectId)
    }
}
