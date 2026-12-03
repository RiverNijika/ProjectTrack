package com.projecttrack.app.data.model

import com.projecttrack.app.data.preferences.NodeTimeBasis

/** 项目的持久化视觉标识（图标 + 颜色）。 */
data class Project(
    val id: Long,
    val name: String,
    val description: String,
    val createdAt: Long,
    val updatedAt: Long,
    val icon: ProjectIcon = ProjectIcon.DEFAULT,
    val color: ProjectColor = ProjectColor.DEFAULT,
)

/**
 * 项目列表展示所需的摘要信息。
 *
 * [latestNodeTime] 是当前时间依据下用于展示的最新时间；默认依据为 createdAt。
 */
data class ProjectSummary(
    val project: Project,
    val latestNodeTitle: String?,
    val latestNodeTime: Long?,
)

/** 时间依据下的节点展示时间；只读取，不改变数据库。 */
object NodeTimeRules {
    fun displayTime(node: ProgressNode, basis: NodeTimeBasis): Long =
        if (basis == NodeTimeBasis.MANUAL && node.occurredAtManuallySet) {
            node.occurredAt
        } else {
            node.createdAt
        }

    fun comparator(basis: NodeTimeBasis): Comparator<ProgressNode> =
        compareBy<ProgressNode> { displayTime(it, basis) }
            .thenBy { it.createdAt }
            .thenBy { it.id }
}
