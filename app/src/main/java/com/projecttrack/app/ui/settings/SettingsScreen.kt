package com.projecttrack.app.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projecttrack.app.data.preferences.AppTheme
import com.projecttrack.app.data.preferences.NodeTimeBasis
import com.projecttrack.app.ui.AppViewModelProvider
import com.projecttrack.app.ui.components.InfoNote
import com.projecttrack.app.ui.components.ProjectTrackTopRow
import com.projecttrack.app.ui.components.FormSectionHeader
import com.projecttrack.app.ui.theme.TrackPalette
import com.projecttrack.app.ui.theme.appThemePalette
import com.projecttrack.app.ui.theme.trackPalette

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenTime: () -> Unit,
    onOpenBackup: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = trackPalette()

    Scaffold(containerColor = palette.paper) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(palette.paper)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        ) {
            ProjectTrackTopRow(onBack = onBack, title = null)
            Spacer(Modifier.height(9.dp))
            Text(
                text = "设置",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.ink,
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = "外观、时间与本地数据。",
                style = MaterialTheme.typography.bodySmall,
                color = palette.muted,
            )
            Spacer(Modifier.height(24.dp))

            SettingsMenuCard {
                SettingsMenuRow(
                    icon = Icons.Default.Settings,
                    title = "外观主题",
                    summary = themeDisplayName(state.theme),
                    onClick = onOpenAppearance,
                )
                SettingsMenuDivider()
                SettingsMenuRow(
                    icon = Icons.Default.DateRange,
                    title = "时间显示",
                    summary = timeBasisDisplayName(state.timeBasis),
                    onClick = onOpenTime,
                )
                SettingsMenuDivider()
                SettingsMenuRow(
                    icon = Icons.Default.Lock,
                    title = "备份与恢复",
                    summary = "导出或恢复本地备份",
                    onClick = onOpenBackup,
                )
            }

            Spacer(Modifier.height(28.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = palette.muted,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "数据只保存在本机",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                )
            }
            Spacer(Modifier.height(5.dp))
            Text(
                text = "ProjectTrack 0.3.0",
                style = MaterialTheme.typography.labelSmall,
                color = palette.faint,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
fun AppearanceSettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = trackPalette()
    Scaffold(containerColor = palette.paper) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(palette.paper)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        ) {
            ProjectTrackTopRow(onBack = onBack, title = "外观主题")
            Spacer(Modifier.height(13.dp))
            Text(
                text = "选择一套更适合此刻的阅读氛围，切换会即时生效。",
                style = MaterialTheme.typography.bodySmall,
                color = palette.muted,
            )
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppTheme.entries.forEach { theme ->
                    ThemePreviewCard(
                        theme = theme,
                        selected = state.theme == theme,
                        onClick = { viewModel.selectTheme(theme) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(9.dp))
            InfoNote("主题只改变界面配色，不改变项目、节点或数据；选择会保留到下次启动。")
            Spacer(Modifier.height(24.dp))
            FormSectionHeader(title = "当前主题")
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.line),
            ) {
                Column(modifier = Modifier.padding(13.dp)) {
                    Text(
                        text = themeDisplayName(state.theme),
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.ink,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = themeDescription(state.theme),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted,
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(
    theme: AppTheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val current = trackPalette()
    val preview = appThemePalette(theme, darkTheme = false)
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 150.dp)
            .semantics { contentDescription = "主题：${themeDisplayName(theme)}" },
        shape = RoundedCornerShape(15.dp),
        color = current.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) current.accent else current.line,
        ),
        shadowElevation = if (selected) 1.dp else 0.dp,
    ) {
        Column(modifier = Modifier.padding(7.dp)) {
            ThemeMiniPreview(palette = preview, modifier = Modifier.fillMaxWidth().height(64.dp))
            Spacer(Modifier.height(7.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = themeDisplayName(theme),
                    style = MaterialTheme.typography.labelMedium,
                    color = current.inkSecondary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "当前选择",
                        tint = current.accent,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = themeEnglishName(theme),
                style = MaterialTheme.typography.labelSmall,
                color = current.faint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ThemeMiniPreview(palette: TrackPalette, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(palette.paper)
            .padding(6.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(4.dp).background(palette.accent, CircleShape))
                Spacer(Modifier.width(3.dp))
                Box(modifier = Modifier.width(22.dp).height(2.dp).background(palette.line, RoundedCornerShape(1.dp)))
            }
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(5.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.line),
            ) {
                Column(modifier = Modifier.padding(5.dp)) {
                    Box(modifier = Modifier.fillMaxWidth(0.56f).height(2.dp).background(palette.lineStrong, RoundedCornerShape(1.dp)))
                    Spacer(Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth(0.78f).height(2.dp).background(palette.line, RoundedCornerShape(1.dp)))
                    Spacer(Modifier.height(5.dp))
                    Box(modifier = Modifier.width(24.dp).height(6.dp).background(palette.accent, RoundedCornerShape(2.dp)))
                }
            }
        }
    }
}

@Composable
fun TimeBasisSettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val palette = trackPalette()
    Scaffold(containerColor = palette.paper) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(palette.paper)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        ) {
            ProjectTrackTopRow(onBack = onBack, title = "时间显示")
            Spacer(Modifier.height(13.dp))
            Text(
                text = "决定时间线的排序，以及哪个节点会成为当前状态。",
                style = MaterialTheme.typography.bodySmall,
                color = palette.muted,
            )
            Spacer(Modifier.height(18.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.line),
            ) {
                Column {
                    TimeBasisChoice(
                        title = "创建时间",
                        description = "默认按节点创建时间排序，最新创建的节点成为当前状态。",
                        selected = state.timeBasis == NodeTimeBasis.CREATED,
                        onClick = { viewModel.selectTimeBasis(NodeTimeBasis.CREATED) },
                    )
                    Box(modifier = Modifier.padding(horizontal = 12.dp).fillMaxWidth().height(1.dp).background(palette.line))
                    TimeBasisChoice(
                        title = "手动指定时间",
                        description = "仅对设置过手动时间的节点生效，未设置的节点回退到创建时间。",
                        selected = state.timeBasis == NodeTimeBasis.MANUAL,
                        onClick = { viewModel.selectTimeBasis(NodeTimeBasis.MANUAL) },
                    )
                }
            }
            Spacer(Modifier.height(9.dp))
            InfoNote("只改变排序与当前状态的判断，不会改写任何节点的时间。")
            Spacer(Modifier.height(25.dp))
            FormSectionHeader(title = "节点时间规则")
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.line),
            ) {
                Column(modifier = Modifier.padding(horizontal = 13.dp)) {
                    TimeRuleRow("创建时间在节点建立时写入一次，之后不再改变。")
                    TimeRuleDivider()
                    TimeRuleRow("手动时间只在你明确编辑时间时改变。")
                    TimeRuleDivider()
                    TimeRuleRow("修改标题、说明或关联文件，不会改变任何时间。")
                }
            }
        }
    }
}

@Composable
private fun TimeBasisChoice(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = trackPalette()
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "时间依据：$title" },
        color = if (selected) palette.accentSoft else palette.surface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            RadioButton(
                selected = selected,
                onClick = null,
            )
            Spacer(Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.ink,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted,
                )
            }
        }
    }
}

@Composable
private fun TimeRuleRow(text: String) {
    val palette = trackPalette()
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = palette.muted,
        modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp),
    )
}

@Composable
private fun TimeRuleDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(trackPalette().line),
    )
}

@Composable
private fun SettingsMenuCard(content: @Composable () -> Unit) {
    val palette = trackPalette()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.line),
    ) {
        Column(content = { content() })
    }
}

@Composable
private fun SettingsMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    summary: String,
    onClick: () -> Unit,
) {
    val palette = trackPalette()
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        color = palette.surface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.accentSoft,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.padding(8.dp).size(17.dp),
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.ink,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.faint,
                modifier = Modifier.size(17.dp),
            )
        }
    }
}

@Composable
private fun SettingsMenuDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(trackPalette().line),
    )
}

private fun themeDisplayName(theme: AppTheme): String = when (theme) {
    AppTheme.GREEN_WHITE -> "绿白"
    AppTheme.BLUE_WHITE -> "蓝白"
    AppTheme.MONOCHROME -> "黑白"
}

private fun themeEnglishName(theme: AppTheme): String = when (theme) {
    AppTheme.GREEN_WHITE -> "Green & White"
    AppTheme.BLUE_WHITE -> "Blue & White"
    AppTheme.MONOCHROME -> "Monochrome"
}

private fun themeDescription(theme: AppTheme): String = when (theme) {
    AppTheme.GREEN_WHITE -> "默认主题，暖白纸面配深绿强调色。"
    AppTheme.BLUE_WHITE -> "冷白纸面配蓝色强调色。"
    AppTheme.MONOCHROME -> "中性黑白灰，清晰对比，不等同于强制深色模式。"
}

private fun timeBasisDisplayName(basis: NodeTimeBasis): String = when (basis) {
    NodeTimeBasis.CREATED -> "按创建时间"
    NodeTimeBasis.MANUAL -> "按手动时间"
}
