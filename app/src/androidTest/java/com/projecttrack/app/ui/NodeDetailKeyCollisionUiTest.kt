package com.projecttrack.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.projecttrack.app.testutil.DeviceTestSupport
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 回归用户反馈：节点记录保存后，打开节点闪退。
 *
 * notes 和 files 是独立自增表，id 可能相同。此测试在同一节点中放入 id 都为 1
 * 的记录和文件，并渲染真实 NodeDetailScreen；修复前会因 LazyColumn 重复 key 崩溃。
 */
@RunWith(AndroidJUnit4::class)
class NodeDetailKeyCollisionUiTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    @Before
    fun launchHost() {
        DeviceTestSupport.launchNodeKeyCollisionHost()
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText("同 ID 记录与文件").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun nodeDetailRendersNoteAndFileWithSameDatabaseId() {
        composeRule.onNodeWithText("同 ID 记录与文件").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("文字记录 · 1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("collision.txt").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("文件 · 1").performScrollTo().assertIsDisplayed()
    }
}
