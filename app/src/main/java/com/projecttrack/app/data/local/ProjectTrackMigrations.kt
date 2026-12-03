package com.projecttrack.app.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Room 迁移链。
 *
 * 1→2：
 * - projects 增加 icon/color 视觉字段，旧行使用迁移默认值；
 * - nodes 增加 occurredAtManuallySet，旧行的 occurredAt 视为历史手工时间，避免升级后丢失原值语义。
 *
 * 禁止 fallbackToDestructiveMigration 或以删库重建掩盖升级问题。
 */
object ProjectTrackMigrations {
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("ALTER TABLE projects ADD COLUMN icon TEXT NOT NULL DEFAULT 'folder'")
            database.execSQL("ALTER TABLE projects ADD COLUMN color TEXT NOT NULL DEFAULT 'slate'")
            database.execSQL("ALTER TABLE nodes ADD COLUMN occurredAtManuallySet INTEGER NOT NULL DEFAULT 0")
            database.execSQL("UPDATE nodes SET occurredAtManuallySet = 1")
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2)
}
