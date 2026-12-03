package com.projecttrack.app.domain

import com.projecttrack.app.data.model.NodeTimeRules
import com.projecttrack.app.data.model.ProgressNode
import com.projecttrack.app.data.preferences.NodeTimeBasis

/**
 * 选出项目的“最新节点”。项目当前状态由最新节点表达，不使用固定状态枚举或完成百分比。
 *
 * 默认按节点创建时间（createdAt）排序；当时间依据设置为手动时间时，仅对明确手动指定过
 * occurredAt 的节点使用 occurredAt，其余仍回退到 createdAt。次级排序稳定使用 createdAt、id。
 */
object LatestNodeSelector {
    fun select(
        nodes: List<ProgressNode>,
        basis: NodeTimeBasis = NodeTimeBasis.CREATED,
    ): ProgressNode? = nodes.maxWithOrNull(NodeTimeRules.comparator(basis))
}
