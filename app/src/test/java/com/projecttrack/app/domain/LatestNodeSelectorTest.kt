package com.projecttrack.app.domain

import com.projecttrack.app.data.model.ProgressNode
import com.projecttrack.app.data.preferences.NodeTimeBasis
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LatestNodeSelectorTest {

    private fun node(
        id: Long,
        occurredAt: Long,
        createdAt: Long = 0L,
        occurredAtManuallySet: Boolean = true,
        title: String = "节点$id",
    ) = ProgressNode(
        id = id,
        projectId = 1L,
        title = title,
        description = "",
        occurredAt = occurredAt,
        createdAt = createdAt,
        occurredAtManuallySet = occurredAtManuallySet,
    )

    @Test
    fun noNodesMeansNoCurrentState() {
        assertNull(LatestNodeSelector.select(emptyList()))
    }

    @Test
    fun defaultBasisUsesCreatedAtNotOccurredAt() {
        val nodes = listOf(
            node(id = 1, occurredAt = 900, createdAt = 100),
            node(id = 2, occurredAt = 100, createdAt = 300),
            node(id = 3, occurredAt = 500, createdAt = 200),
        )
        assertEquals(2L, LatestNodeSelector.select(nodes)?.id)
    }

    @Test
    fun manualBasisUsesOccurredAtOnlyWhenExplicitlyMarked() {
        val nodes = listOf(
            node(id = 1, occurredAt = 900, createdAt = 100, occurredAtManuallySet = true),
            node(id = 2, occurredAt = 100, createdAt = 300, occurredAtManuallySet = true),
            node(id = 3, occurredAt = 999, createdAt = 250, occurredAtManuallySet = false),
        )
        assertEquals(1L, LatestNodeSelector.select(nodes, NodeTimeBasis.MANUAL)?.id)
    }

    @Test
    fun manualNodeWithoutExplicitFlagFallsBackToCreatedAt() {
        val nodes = listOf(
            node(id = 1, occurredAt = 100, createdAt = 100, occurredAtManuallySet = false),
            node(id = 2, occurredAt = 999, createdAt = 200, occurredAtManuallySet = false),
        )
        assertEquals(2L, LatestNodeSelector.select(nodes, NodeTimeBasis.MANUAL)?.id)
    }

    @Test
    fun tiesAreResolvedByCreatedAtThenId() {
        val sameTime = listOf(
            node(id = 1, occurredAt = 100, createdAt = 10),
            node(id = 2, occurredAt = 100, createdAt = 20),
            node(id = 3, occurredAt = 100, createdAt = 20),
        )
        assertEquals(3L, LatestNodeSelector.select(sameTime, NodeTimeBasis.MANUAL)?.id)
    }

    @Test
    fun inputOrderDoesNotMatter() {
        val nodes = listOf(
            node(id = 9, occurredAt = 10, createdAt = 10),
            node(id = 4, occurredAt = 99, createdAt = 99),
            node(id = 7, occurredAt = 50, createdAt = 50),
        )
        val shuffled = listOf(nodes[2], nodes[0], nodes[1])
        assertEquals(
            LatestNodeSelector.select(nodes, NodeTimeBasis.MANUAL)?.id,
            LatestNodeSelector.select(shuffled, NodeTimeBasis.MANUAL)?.id,
        )
    }
}
