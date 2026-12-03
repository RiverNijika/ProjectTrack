package com.projecttrack.app.data.model

/**
 * 用户随时定义的进度节点。
 *
 * [createdAt] 在创建时写入一次，之后不可变。
 * [occurredAt] 仅在 [occurredAtManuallySet] 为 true 时参与时间显示/排序；
 * 编辑标题、说明或关联文件不会自动修改它。
 */
data class ProgressNode(
    val id: Long,
    val projectId: Long,
    val title: String,
    val description: String,
    val occurredAt: Long,
    val createdAt: Long,
    val occurredAtManuallySet: Boolean = true,
)
