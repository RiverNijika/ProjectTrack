package com.projecttrack.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "nodes",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("projectId"),
        Index("projectId", "occurredAt"),
    ],
)
data class NodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val title: String,
    val description: String,
    val occurredAt: Long,
    val createdAt: Long,
    /**
     * 是否由用户明确手动指定 occurredAt。
     * 为 false 时 occurredAt 不参与排序/当前状态计算；旧数据迁移后为 true。
     */
    @ColumnInfo(defaultValue = "0") val occurredAtManuallySet: Boolean = false,
)
