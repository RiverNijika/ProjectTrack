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
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.projecttrack.app.ProjectTrackApplication
import com.projecttrack.app.data.model.ProjectColor
import com.projecttrack.app.data.model.ProjectIcon
import com.projecttrack.app.data.preferences.AppTheme
import com.projecttrack.app.data.preferences.NodeTimeBasis
import com.projecttrack.app.testutil.DeviceTestSupport
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

/**
 * 0.3.0 原型改版验收：设置三子页、三主题、项目视觉标识、统一记录流程、
 * 未保存返回确认和底部保存按钮。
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
        waitForText("ProjectTrack")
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

    private fun waitForDescription(description: String, timeoutMillis: Long = 15_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithContentDescription(description).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun settingsThemesProjectVisualsAndUnifiedRecordFlow() {
        val suffix = UUID.randomUUID().toString().take(8)
        val projectName = "视觉测试-$suffix"
        val statusTitle = "统一记录-$suffix"

        // 设置首页 -> 外观主题子页，逐一验证三主题。
        composeRule.onNodeWithContentDescription("设置").performClick()
        waitForText("外观主题")
        waitForText("时间显示")
        waitForText("备份与恢复")
        composeRule.onNodeWithText("外观主题").performClick()
        waitForText("当前主题")

        composeRule.onNodeWithText("黑白").performClick()
        assertEquals(AppTheme.MONOCHROME, app.container.preferences.state.value.theme)
        composeRule.onNodeWithText("蓝白").performClick()
        assertEquals(AppTheme.BLUE_WHITE, app.container.preferences.state.value.theme)
        composeRule.onNodeWithText("绿白").performClick()
        assertEquals(AppTheme.GREEN_WHITE, app.container.preferences.state.value.theme)
        composeRule.onNodeWithContentDescription("返回").performClick()

        // 设置首页 -> 时间显示子页；切换只更新偏好。
        composeRule.onNodeWithText("时间显示").performClick()
        waitForText("节点时间规则")
        composeRule.onNodeWithText("手动指定时间").performClick()
        assertEquals(NodeTimeBasis.MANUAL, app.container.preferences.state.value.timeBasis)
        composeRule.onNodeWithText("创建时间").performClick()
        assertEquals(NodeTimeBasis.CREATED, app.container.preferences.state.value.timeBasis)
        composeRule.onNodeWithContentDescription("返回").performClick()
        waitForText("外观主题")
        composeRule.onNodeWithContentDescription("返回").performClick()
        waitForText("ProjectTrack")

        // 创建项目并显式选择图标/颜色。
        composeRule.onNodeWithContentDescription("新建项目").performClick()
        waitForText("给项目一个名字，和一个容易辨认的标识。")
        composeRule.onAllNodes(hasSetTextAction()).onFirst().performTextInput(projectName)
        composeRule.onNodeWithContentDescription("返回").performClick()
        waitForText("放弃未保存的修改？")
        composeRule.onNodeWithText("继续编辑").performClick()
        composeRule.onAllNodesWithText(projectName).onFirst().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("选择图标：火箭").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("选择识别色：青色").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("保存项目").performClick()
        waitForText(projectName)

        // 直接读取持久化值，避免旧项目恰好同色时用 contentDescription 假通过。
        val createdProject = runBlocking {
            app.container.projectRepository.observeProjectSummaries().first()
                .first { it.project.name == projectName }
                .project
        }
        assertEquals(ProjectIcon.ROCKET, createdProject.icon)
        assertEquals(ProjectColor.TEAL, createdProject.color)

        val expectedBadge = "项目图标：火箭，识别色：青色"
        assertTrue(
            composeRule.onAllNodesWithContentDescription(expectedBadge).fetchSemanticsNodes().isNotEmpty(),
        )

        // 项目详情显示同一视觉标识，并指向统一的记录主操作。
        composeRule.onNodeWithText(projectName).performClick()
        waitForText("记录第一次情况")
        assertTrue(
            composeRule.onAllNodesWithContentDescription(expectedBadge).fetchSemanticsNodes().isNotEmpty(),
        )
        composeRule.onNodeWithText("记录第一次情况").performClick()
        waitForText("当前情况说明")
        composeRule.onAllNodes(hasSetTextAction()).onFirst().performTextInput(statusTitle)

        // 未保存返回确认：继续编辑后内容仍在，随后再保存。
        composeRule.onNodeWithContentDescription("返回").performClick()
        waitForText("放弃未保存的内容？")
        composeRule.onNodeWithText("继续编辑").performClick()
        composeRule.onAllNodesWithText(statusTitle).onFirst().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("保存节点").assertIsDisplayed().performClick()
        waitForText(statusTitle)
        composeRule.onAllNodesWithText(statusTitle).onFirst().assertIsDisplayed()
        waitForText("当前状态")

        // 清理随机测试项目。
        composeRule.onNodeWithContentDescription("项目操作").performClick()
        composeRule.onNodeWithText("删除项目").performClick()
        composeRule.onAllNodesWithText("删除项目").onLast().performClick()
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText(projectName).fetchSemanticsNodes().isEmpty()
        }
    }
}
