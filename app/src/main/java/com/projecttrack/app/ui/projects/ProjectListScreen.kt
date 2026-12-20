package com.projecttrack.app.ui.projects

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projecttrack.app.data.model.ProjectSummary
import com.projecttrack.app.ui.AppViewModelProvider
import com.projecttrack.app.ui.components.BottomDock
import com.projecttrack.app.ui.components.BrandMark
import com.projecttrack.app.ui.components.BrandWordmark
import com.projecttrack.app.ui.components.DashedEmptyPanel
import com.projecttrack.app.ui.components.ErrorState
import com.projecttrack.app.ui.components.LoadingState
import com.projecttrack.app.ui.components.PrimaryDockButton
import com.projecttrack.app.ui.components.ProjectVisualBadge
import com.projecttrack.app.ui.components.RoundIconButton
import com.projecttrack.app.ui.components.TrackCountBadge
import com.projecttrack.app.ui.theme.trackPalette
import com.projecttrack.app.ui.util.Formatters

@Composable
fun ProjectListScreen(
    onCreateProject: () -> Unit,
    onOpenProject: (Long) -> Unit,
    onOpenAllFiles: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: ProjectListViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = trackPalette()

    Scaffold(
        containerColor = palette.paper,
        bottomBar = {
            BottomDock {
                PrimaryDockButton(
                    text = "新建项目",
                    onClick = onCreateProject,
                    contentDescription = "新建项目",
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(palette.paper)
                .statusBarsPadding(),
        ) {
            when {
                uiState.isLoading -> LoadingState(modifier = Modifier.align(Alignment.Center))
                uiState.error != null -> ErrorState(
                    message = uiState.error.orEmpty(),
                    modifier = Modifier.align(Alignment.Center),
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 22.dp),
                ) {
                    item {
                        HomeBrandRow(
                            onOpenAllFiles = onOpenAllFiles,
                            onOpenSettings = onOpenSettings,
                        )
                    }
                    item {
                        HomeHeading(projectCount = uiState.projects.size)
                    }
                    if (uiState.projects.isEmpty()) {
                        item {
                            Spacer(Modifier.height(18.dp))
                            DashedEmptyPanel(
                                title = "还没有项目",
                                description = "从下方新建项目，然后记录它现在所处的状态。所有数据只保存在本机。",
                                icon = Icons.Default.List,
                            )
                        }
                    } else {
                        item {
                            Spacer(Modifier.height(18.dp))
                        }
                        items(items = uiState.projects, key = { it.project.id }) { summary ->
                            ProjectSummaryCard(
                                summary = summary,
                                onClick = { onOpenProject(summary.project.id) },
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                    item {
                        Spacer(Modifier.height(10.dp))
                        LocalOnlyNote()
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeBrandRow(
    onOpenAllFiles: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandMark()
        Spacer(Modifier.width(9.dp))
        BrandWordmark()
        Spacer(Modifier.weight(1f))
        RoundIconButton(
            contentDescription = "全部文件",
            onClick = onOpenAllFiles,
            icon = Icons.Default.List,
        )
        Spacer(Modifier.width(8.dp))
        RoundIconButton(
            contentDescription = "设置",
            onClick = onOpenSettings,
            icon = Icons.Default.Settings,
        )
    }
}

@Composable
private fun HomeHeading(projectCount: Int) {
    val palette = trackPalette()
    Column(modifier = Modifier.fillMaxWidth().padding(top = 26.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "项目",
                style = MaterialTheme.typography.headlineLarge,
                color = palette.ink,
            )
            Spacer(Modifier.width(9.dp))
            TrackCountBadge(text = "$projectCount 个项目")
        }
    }
}

@Composable
private fun ProjectSummaryCard(
    summary: ProjectSummary,
    onClick: () -> Unit,
) {
    val palette = trackPalette()
    val project = summary.project
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        color = palette.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, palette.line),
        shadowElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(start = 15.dp, end = 15.dp, top = 15.dp, bottom = 13.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                ProjectVisualBadge(project = project, size = 46)
                Spacer(Modifier.width(11.dp))
                Column(modifier = Modifier.weight(1f).padding(top = 1.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = project.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                            fontSize = 17.sp,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = palette.faint,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    if (project.description.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = project.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(Modifier.height(11.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(palette.line))
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(palette.accent, CircleShape),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "当前状态",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.faint,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = summary.latestNodeTitle ?: "还没有记录",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (summary.latestNodeTitle == null) palette.faint else palette.ink,
                    fontWeight = if (summary.latestNodeTitle == null) FontWeight.Normal else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                summary.latestNodeTime?.let { time ->
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = Formatters.relativeDateTime(time),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.faint,
                    )
                }
            }
        }
    }
}

@Composable
private fun LocalOnlyNote() {
    val palette = trackPalette()
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            tint = palette.faint,
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = "数据只保存在本机",
            style = MaterialTheme.typography.labelSmall,
            color = palette.faint,
            fontFamily = FontFamily.SansSerif,
        )
    }
}
