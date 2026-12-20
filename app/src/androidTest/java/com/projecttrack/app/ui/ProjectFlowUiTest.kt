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
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.projecttrack.app.testutil.DeviceTestSupport
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

/**
 * Compose 主流程验收：
 * 设置入口/备份子页、创建项目、统一记录、节点记录、日期分组时间线、删除清理。
 *
 * 测试使用带随机后缀的独立测试数据，不删除设备上其他项目。
 * 需要设备/模拟器；没有设备时仅参与编译。
 */
@RunWith(AndroidJUnit4::class)
class ProjectFlowUiTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    @Before
    fun launchApp() {
        DeviceTestSupport.launchMainActivity()
        waitForText("ProjectTrack")
    }

    private fun waitForText(text: String, timeoutMillis: Long = 15_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun clickBackButton() {
        composeRule.onNodeWithContentDescription("返回").performClick()
    }

    private fun waitForContentDescription(description: String, timeoutMillis: Long = 15_000) {
        composeRule.waitUntil(timeoutMillis) {
            composeRule.onAllNodesWithContentDescription(description).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun createProjectRecordAndNoteThenVerifySettingsBackupAndDelete() {
        val suffix = UUID.randomUUID().toString().take(8)
        val projectName = "仪器测试项目-$suffix"
        val nodeTitle = "阻塞节点-$suffix"
        val noteContent = "节点记录-$suffix"

        // 备份入口已收进设置首页，不再占用项目列表。
        composeRule.onNodeWithContentDescription("设置").performClick()
        waitForText("外观主题")
        waitForText("时间显示")
        composeRule.onNodeWithText("备份与恢复").performClick()
        waitForText("导出完整备份")
        composeRule.onNodeWithText("导出完整备份").assertIsDisplayed()
        composeRule.onNodeWithText("从备份恢复").assertIsDisplayed()
        composeRule.onNodeWithText("选择导出位置").assertIsDisplayed()
        clickBackButton()
        waitForText("外观主题")
        clickBackButton()
        waitForText("ProjectTrack")

        // 创建带默认视觉标识的项目。
        waitForContentDescription("新建项目")
        composeRule.onNodeWithContentDescription("新建项目").performClick()
        waitForText("给项目一个名字，和一个容易辨认的标识。")
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().size >= 2
        }
        composeRule.onAllNodes(hasSetTextAction()).onFirst().performTextInput(projectName)
        composeRule.onNodeWithContentDescription("保存项目").performClick()
        waitForText(projectName)

        // 空项目的 Spotlight 提供“记录第一次情况”路径。
        composeRule.onNodeWithText(projectName).performClick()
        waitForText("记录第一次情况")
        composeRule.onNodeWithText("记录第一次情况").performClick()
        waitForText("当前情况说明")
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().size >= 2
        }
        composeRule.onAllNodes(hasSetTextAction()).onFirst().performTextInput(nodeTitle)
        composeRule.onAllNodes(hasSetTextAction()).onLast().performTextInput("阻塞情况说明")
        composeRule.onNodeWithContentDescription("保存节点").performClick()
        waitForText(nodeTitle)
        waitForText("今天")

        // 当前状态 Spotlight 提供明确的“查看节点”路径。
        waitForText("查看节点")
        composeRule.onNodeWithText("查看节点").performClick()
        waitForText("添加记录")
        waitForText("未指定")
        composeRule.onAllNodesWithText("添加记录").onFirst().performClick()
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodes(hasSetTextAction()).onFirst().performTextInput(noteContent)
        composeRule.onNodeWithText("保存记录").performClick()
        waitForText(noteContent)
        composeRule.onNodeWithText(noteContent).performScrollTo().assertIsDisplayed()

        // 节点详情 -> 项目详情。
        clickBackButton()
        waitForText(projectName)
        waitForText("当前状态")

        // 记录与文件分区保持可达。
        composeRule.onNodeWithText("记录").performClick()
        waitForText("文字记录")
        composeRule.onNodeWithText("时间线").performClick()
        composeRule.onNodeWithText("文件").performClick()
        waitForText("还没有文件")
        composeRule.onNodeWithText("时间线").performClick()

        // 清理本测试创建的项目；只删除随机命名的测试项目。
        composeRule.onNodeWithContentDescription("项目操作").performClick()
        composeRule.onNodeWithText("删除项目").performClick()
        composeRule.onAllNodesWithText("删除项目").onLast().performClick()
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText(projectName).fetchSemanticsNodes().isEmpty()
        }
        assertTrue(composeRule.onAllNodesWithText(projectName).fetchSemanticsNodes().isEmpty())
    }
}
