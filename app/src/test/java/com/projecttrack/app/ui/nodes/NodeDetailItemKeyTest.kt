package com.projecttrack.app.ui.nodes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * 回归测试：节点详情同时使用 notes 和 files 两个自增表，id 可能相同。
 * LazyColumn 要求整个列表 key 唯一；两类内容必须加类型前缀。
 */
class NodeDetailItemKeyTest {

    @Test
    fun noteAndFileWithSameDatabaseIdUseDifferentLazyKeys() {
        assertEquals("note-1", nodeNoteItemKey(1L))
        assertEquals("file-1", nodeFileItemKey(1L))
        assertNotEquals(nodeNoteItemKey(1L), nodeFileItemKey(1L))
    }

    @Test
    fun mixedNodeDetailKeysAreUniqueWhenBothTablesStartAtOne() {
        val noteIds = listOf(1L, 2L, 3L)
        val fileIds = listOf(1L, 2L)
        val keys = noteIds.map(::nodeNoteItemKey) + fileIds.map(::nodeFileItemKey)
        assertEquals(keys.size, keys.distinct().size)
    }
}
