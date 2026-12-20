package com.projecttrack.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.projecttrack.app.R
import com.projecttrack.app.data.model.Project
import com.projecttrack.app.data.model.ProjectColor
import com.projecttrack.app.data.model.ProjectIcon
import com.projecttrack.app.ui.theme.trackPalette

/**
 * 项目视觉标识：图标 + 颜色。
 *
 * 采用原型的浅色识别块而不是大面积实色：颜色只用于识别，
 * 不表示阻塞/完成等状态；项目名称、当前状态和图标本身仍提供非颜色信息。
 */
@Composable
fun ProjectVisualBadge(
    icon: ProjectIcon,
    color: ProjectColor,
    modifier: Modifier = Modifier,
    size: Int = 40,
) {
    val palette = trackPalette()
    val base = projectColorValue(color)
    val tint = if (palette.isDark) lerp(base, Color.White, 0.42f) else base
    val shape = RoundedCornerShape((size * 0.32f).dp)
    Box(
        modifier = modifier
            .size(size.dp)
            .background(base.copy(alpha = if (palette.isDark) 0.24f else 0.11f), shape)
            .border(BorderStroke(1.dp, base.copy(alpha = if (palette.isDark) 0.45f else 0.24f)), shape)
            .semantics {
                contentDescription = "项目图标：${projectIconLabel(icon)}，识别色：${projectColorLabel(color)}"
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = projectIconRes(icon)),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size((size * 0.52f).dp),
        )
    }
}

@Composable
fun ProjectVisualBadge(
    project: Project,
    modifier: Modifier = Modifier,
    size: Int = 40,
) = ProjectVisualBadge(project.icon, project.color, modifier, size)

@DrawableRes
fun projectIconRes(icon: ProjectIcon): Int = when (icon) {
    ProjectIcon.FOLDER -> R.drawable.ic_project_folder
    ProjectIcon.FLAG -> R.drawable.ic_project_flag
    ProjectIcon.ROCKET -> R.drawable.ic_project_rocket
    ProjectIcon.CODE -> R.drawable.ic_project_code
    ProjectIcon.BUILD -> R.drawable.ic_project_build
    ProjectIcon.DESCRIPTION -> R.drawable.ic_project_description
    ProjectIcon.CHECK_CIRCLE -> R.drawable.ic_project_check_circle
    ProjectIcon.WARNING -> R.drawable.ic_project_warning
}

fun projectIconLabel(icon: ProjectIcon): String = when (icon) {
    ProjectIcon.FOLDER -> "文件夹"
    ProjectIcon.FLAG -> "旗帜"
    ProjectIcon.ROCKET -> "火箭"
    ProjectIcon.CODE -> "代码"
    ProjectIcon.BUILD -> "构建"
    ProjectIcon.DESCRIPTION -> "文档"
    ProjectIcon.CHECK_CIRCLE -> "完成标记"
    ProjectIcon.WARNING -> "警示"
}

fun projectColorValue(color: ProjectColor): Color = when (color) {
    ProjectColor.SLATE -> Color(0xFF455A64)
    ProjectColor.BLUE -> Color(0xFF1565C0)
    ProjectColor.TEAL -> Color(0xFF00695C)
    ProjectColor.GREEN -> Color(0xFF2E7D32)
    ProjectColor.AMBER -> Color(0xFF8A5A00)
    ProjectColor.ORANGE -> Color(0xFFA33D00)
    ProjectColor.ROSE -> Color(0xFF9D174D)
    ProjectColor.PURPLE -> Color(0xFF5E35B1)
}

fun projectColorLabel(color: ProjectColor): String = when (color) {
    ProjectColor.SLATE -> "石板灰"
    ProjectColor.BLUE -> "蓝色"
    ProjectColor.TEAL -> "青色"
    ProjectColor.GREEN -> "绿色"
    ProjectColor.AMBER -> "琥珀色"
    ProjectColor.ORANGE -> "橙色"
    ProjectColor.ROSE -> "玫红色"
    ProjectColor.PURPLE -> "紫色"
}
