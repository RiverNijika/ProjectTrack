package com.projecttrack.app.data.local

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Room 迁移链基础设施。
 *
 * 当前 schema 为 v2：本测试从真实导出的 v1 schema 创建旧项目/节点/记录/文件，
 * 执行 1→2 迁移，并验证数据关系、时间值和新视觉字段默认值。
 */
@RunWith(AndroidJUnit4::class)
class ProjectTrackMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        ProjectTrackDatabase::class.java,
    )

    private val databaseName = "projecttrack-migration-test.db"

    @Before
    fun setUp() {
        ApplicationProvider.getApplicationContext<android.content.Context>()
            .deleteDatabase(databaseName)
    }

    @After
    fun tearDown() {
        ApplicationProvider.getApplicationContext<android.content.Context>()
            .deleteDatabase(databaseName)
    }

    @Test
    fun v1ToV2MigrationPreservesRelationsAndTimesAndAddsVisualDefaults() = runBlocking {
        helper.createDatabase(databaseName, 1).use { database ->
            database.execSQL(
                """
                INSERT INTO projects (id, name, description, createdAt, updatedAt)
                VALUES (1, 'v1 migration sample', 'synthetic', 100, 110)
                """.trimIndent(),
            )
            database.execSQL(
                """
                INSERT INTO nodes (id, projectId, title, description, occurredAt, createdAt)
                VALUES (2, 1, 'v1 node', 'created before upgrade', 200, 150)
                """.trimIndent(),
            )
            database.execSQL(
                """
                INSERT INTO notes (id, projectId, nodeId, content, createdAt, updatedAt)
                VALUES (3, 1, 2, 'v1 note', 160, 160)
                """.trimIndent(),
            )
            database.execSQL(
                """
                INSERT INTO files (id, projectId, nodeId, displayName, mimeType, extension,
                    sizeBytes, category, relativePath, importedAt)
                VALUES (4, 1, 2, 'v1.txt', 'text/plain', 'txt', 4, 'TEXT',
                    'attachments/v1.txt', 170)
                """.trimIndent(),
            )
        }

        helper.runMigrationsAndValidate(
            databaseName,
            PROJECT_TRACK_DATABASE_VERSION,
            true,
            *ProjectTrackMigrations.ALL,
        ).close()

        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val database = Room.databaseBuilder(
            context,
            ProjectTrackDatabase::class.java,
            databaseName,
        )
            .addMigrations(*ProjectTrackMigrations.ALL)
            .build()
        try {
            val project = database.projectDao().getAll().single()
            assertEquals("v1 migration sample", project.name)
            assertEquals("folder", project.icon)
            assertEquals("slate", project.color)

            val node = database.nodeDao().getAll().single()
            assertEquals(200L, node.occurredAt)
            assertEquals(150L, node.createdAt)
            assertEquals("v1 node", node.title)
            assertEquals(true, node.occurredAtManuallySet)

            assertEquals(1, database.noteDao().getAll().size)
            assertEquals(1, database.fileDao().getAll().size)
            assertEquals(2L, database.noteDao().getAll().single().nodeId)
            assertEquals(2L, database.fileDao().getAll().single().nodeId)
        } finally {
            database.close()
        }
    }
}
