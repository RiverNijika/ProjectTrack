package com.projecttrack.app.data.local

import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 旧数据继承检查：只读打开应用实际数据库，确认 UI 重构没有改变存储结构，
 * 并验证项目-节点、节点-记录/文件的既有关系仍然完整。
 *
 * 全新安装（尚无 projecttrack.db）时跳过；有真实数据时不允许 skip。
 */
@RunWith(AndroidJUnit4::class)
class ExistingDataInheritanceInstrumentedTest {

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test
    fun existingDatabaseRemainsReadableWithRelationsAndNewVisualFields() {
        val file = context.getDatabasePath("projecttrack.db")
        assumeTrue("设备上还没有应用数据库，跳过既有数据检查", file.exists())

        val database = SQLiteDatabase.openDatabase(
            file.absolutePath,
            null,
            SQLiteDatabase.OPEN_READONLY,
        )
        try {
            val projectColumns = columnNames(database, "projects")
            val nodeColumns = columnNames(database, "nodes")
            assertEquals(true, projectColumns.containsAll(listOf("icon", "color", "createdAt", "updatedAt")))
            assertEquals(
                true,
                nodeColumns.containsAll(
                    listOf("occurredAt", "createdAt", "occurredAtManuallySet", "projectId"),
                ),
            )

            assertEquals(0, count(database, "SELECT COUNT(*) FROM nodes n LEFT JOIN projects p ON p.id = n.projectId WHERE p.id IS NULL"))
            assertEquals(
                0,
                count(
                    database,
                    "SELECT COUNT(*) FROM notes n LEFT JOIN nodes x ON x.id = n.nodeId " +
                        "WHERE n.nodeId IS NOT NULL AND x.id IS NULL",
                ),
            )
            assertEquals(
                0,
                count(
                    database,
                    "SELECT COUNT(*) FROM files f LEFT JOIN nodes x ON x.id = f.nodeId " +
                        "WHERE f.nodeId IS NOT NULL AND x.id IS NULL",
                ),
            )

            // 旧行迁移后视觉标识必须有值，且时间列保持原值类型。
            assertEquals(
                0,
                count(database, "SELECT COUNT(*) FROM projects WHERE icon IS NULL OR color IS NULL"),
            )
            assertEquals(
                0,
                count(
                    database,
                    "SELECT COUNT(*) FROM nodes WHERE createdAt IS NULL OR occurredAt IS NULL " +
                        "OR occurredAtManuallySet IS NULL",
                ),
            )
        } finally {
            database.close()
        }
    }

    private fun columnNames(database: SQLiteDatabase, table: String): Set<String> =
        database.rawQuery("PRAGMA table_info($table)", null).use { cursor ->
            buildSet {
                val nameIndex = cursor.getColumnIndexOrThrow("name")
                while (cursor.moveToNext()) add(cursor.getString(nameIndex))
            }
        }

    private fun count(database: SQLiteDatabase, sql: String): Long =
        database.rawQuery(sql, null).use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0)
        }
}
