package com.projecttrack.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val createdAt: Long,
    val updatedAt: Long,
    @ColumnInfo(defaultValue = "folder") val icon: String = "folder",
    @ColumnInfo(defaultValue = "slate") val color: String = "slate",
)
