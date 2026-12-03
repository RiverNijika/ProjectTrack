package com.projecttrack.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.projecttrack.app.ProjectTrackApplication
import com.projecttrack.app.data.preferences.AppTheme
import com.projecttrack.app.data.preferences.NodeTimeBasis
import com.projecttrack.app.testutil.DeviceTestSupport
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

/**
 * 0.3.0 设置、项目视觉标识和统一“记录当前情况”流程的 Compose 验收。
 */
@RunWith(AndroidJUnit4::class)
class SettingsAndRecordFlowUiTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val app: ProjectTrackApplication
        get() = ApplicationProvider.getApplicationContext()

    @Before
    fun launchApp() {
        app.container.preferences.setTheme(AppTheme.GREEN_WHITE)
        app.container.preferences.setTimeBasis(NodeTimeBasis.CREATED)
        DeviceTestSupport.launchMainActivity()
        waitForText("本地项目进度跟踪")
    }

    @After
    fun resetPreferences() {
        app.container.preferences.setTheme(AppTheme.GREEN_WHITE)
        app.container.preferences.setTimeBasis(NodeTimeBasis.CREATED)
    }

    private fun waitForText(text: String, timeoutMillis: Long = 15_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun settingsAndProjectVisualsAndRecordCurrentStatusFlow() {
        val suffix = UUID.randomUUID().toString().take(8)
        val projectName = "视觉测试-$suffix"
        val statusTitle = "统一记录-$suffix"

        // Settings entry and immediate theme preference update.
        composeRule.onNodeWithContentDescription("设置").performClick()
        waitForText("整体主题")
        composeRule.onNodeWithText("蓝白 Blue & White").performClick()
        assertEquals(AppTheme.BLUE_WHITE, app.container.preferences.state.value.theme)
        composeRule.onNodeWithText("手动指定时间").performClick()
        assertEquals(NodeTimeBasis.MANUAL, app.container.preferences.state.value.timeBasis)
        composeRule.onNodeWithText("创建时间（默认）").performClick()
        assertEquals(NodeTimeBasis.CREATED, app.container.preferences.state.value.timeBasis)
        composeRule.onNodeWithContentDescription("返回").performClick()
        waitForText("本地项目进度跟踪")

        // Create a project with explicit Material icon and color.
        composeRule.onNodeWithContentDescription("新建项目").performClick()
        waitForText("新建项目")
        composeRule.onAllNodes(hasSetTextAction()).onFirst().performTextInput(projectName)
        composeRule.onNodeWithContentDescription("选择图标：火箭").performClick()
        composeRule.onNodeWithText("青色").performClick()
        composeRule.onNodeWithText("保存").performClick()
        waitForText(projectName)

        val expectedBadge = "项目图标：火箭，识别色：青色"
        assertTrue(
            composeRule.onAllNodesWithContentDescription(expectedBadge).fetchSemanticsNodes().isNotEmpty(),
        )

        // Project detail header keeps the same visual identity.
        composeRule.onNodeWithText(projectName).performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithContentDescription("记录当前情况").fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(
            composeRule.onAllNodesWithContentDescription(expectedBadge).fetchSemanticsNodes().isNotEmpty(),
        )

        // Unified record flow without attachments.
        composeRule.onNodeWithContentDescription("记录当前情况").performClick()
        waitForText("当前情况说明")
        composeRule.onAllNodes(hasSetTextAction()).onFirst().performTextInput(statusTitle)
        composeRule.onNodeWithText("保存节点").performClick()
        waitForText(statusTitle)
        composeRule.onAllNodesWithText(statusTitle).onFirst().assertIsDisplayed()
        composeRule.onAllNodesWithText("当前状态：").fetchSemanticsNodes()

        // Clean up the random test project only.
        composeRule.onNodeWithContentDescription("项目操作").performClick()
        composeRule.onNodeWithText("删除项目").performClick()
        composeRule.onAllNodesWithText("删除项目").onLast().performClick()
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText(projectName).fetchSemanticsNodes().isEmpty()
        }
    }
}
