package com.projecttrack.app.ui.projects

import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projecttrack.app.data.model.ProjectColor
import com.projecttrack.app.data.model.ProjectIcon
import com.projecttrack.app.ui.AppViewModelProvider
import com.projecttrack.app.ui.components.BottomDock
import com.projecttrack.app.ui.components.ErrorState
import com.projecttrack.app.ui.components.FormSectionHeader
import com.projecttrack.app.ui.components.InfoNote
import com.projecttrack.app.ui.components.LoadingState
import com.projecttrack.app.ui.components.PrimaryDockButton
import com.projecttrack.app.ui.components.ProjectTrackTopRow
import com.projecttrack.app.ui.components.ProjectVisualBadge
import com.projecttrack.app.ui.components.projectColorLabel
import com.projecttrack.app.ui.components.projectColorValue
import com.projecttrack.app.ui.components.projectIconLabel
import com.projecttrack.app.ui.components.projectIconRes
import com.projecttrack.app.ui.theme.trackPalette

@Composable
fun ProjectEditScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: ProjectEditViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = trackPalette()
    var showDiscardDialog by remember { mutableStateOf(false) }
    val requestBack = {
        if (uiState.hasUnsavedChanges && !uiState.isSaving && !uiState.saved) {
            showDiscardDialog = true
        } else {
            onBack()
        }
    }

    BackHandler(enabled = uiState.hasUnsavedChanges && !uiState.isSaving && !uiState.saved) {
        showDiscardDialog = true
    }

    LaunchedEffect(uiState.saved) {
        if (uiState.saved) onSaved()
    }

    Scaffold(
        containerColor = palette.paper,
        bottomBar = {
            if (!uiState.isLoading && uiState.loadError == null) {
                BottomDock {
                    Column {
                        if (uiState.saveError != null) {
                            Text(
                                text = uiState.saveError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(bottom = 7.dp),
                            )
                        }
                        PrimaryDockButton(
                            text = if (uiState.isSaving) "保存中…" else "保存项目",
                            onClick = viewModel::save,
                            enabled = !uiState.isSaving && uiState.name.isNotBlank(),
                            loading = uiState.isSaving,
                            contentDescription = "保存项目",
                        )
                    }
                }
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
                uiState.loadError != null -> ErrorState(
                    message = uiState.loadError.orEmpty(),
                    modifier = Modifier.align(Alignment.Center),
                    onRetry = onBack,
                )
                uiState.isLoading -> LoadingState(modifier = Modifier.align(Alignment.Center))
                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                ) {
                    ProjectTrackTopRow(
                        onBack = requestBack,
                        title = if (uiState.isNew) "新建项目" else "编辑项目",
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = if (uiState.isNew) {
                            "给项目一个名字，和一个容易辨认的标识。"
                        } else {
                            "更新项目信息与视觉标识，已有记录不会改变。"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted,
                    )

                    Spacer(Modifier.height(22.dp))
                    FormSectionHeader(title = "基本信息")
                    Spacer(Modifier.height(11.dp))
                    FieldLabel("项目名称", required = true)
                    Spacer(Modifier.height(7.dp))
                    OutlinedTextField(
                        value = uiState.name,
                        onValueChange = viewModel::onNameChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("例如：轨道教务") },
                        singleLine = true,
                        isError = uiState.nameError != null,
                        supportingText = uiState.nameError?.let { { Text(it) } },
                        shape = RoundedCornerShape(14.dp),
                        colors = projectFieldColors(),
                    )
                    Spacer(Modifier.height(12.dp))
                    FieldLabel("项目简介")
                    Spacer(Modifier.height(7.dp))
                    OutlinedTextField(
                        value = uiState.description,
                        onValueChange = viewModel::onDescriptionChange,
                        modifier = Modifier.fillMaxWidth().height(92.dp),
                        placeholder = { Text("一句话说明这个项目是做什么的") },
                        shape = RoundedCornerShape(14.dp),
                        colors = projectFieldColors(),
                    )

                    Spacer(Modifier.height(24.dp))
                    FormSectionHeader(title = "项目标识")
                    Spacer(Modifier.height(9.dp))
                    InfoNote("只用于快速辨认项目，不代表阻塞、完成等状态。")

                    Spacer(Modifier.height(13.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.line),
                    ) {
                        Column {
                            ProjectIdentityPreview(
                                name = uiState.name.ifBlank { "未命名项目" },
                                icon = uiState.icon,
                                color = uiState.color,
                            )
                            Column(modifier = Modifier.padding(13.dp)) {
                                Text(
                                    text = "图标",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.inkSecondary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(Modifier.height(8.dp))
                                ProjectIconGrid(
                                    selected = uiState.icon,
                                    onSelect = viewModel::onIconChange,
                                )
                                Spacer(Modifier.height(13.dp))
                                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(palette.line))
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "识别色",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.inkSecondary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(Modifier.height(8.dp))
                                ProjectColorGrid(
                                    selected = uiState.color,
                                    onSelect = viewModel::onColorChange,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("放弃未保存的修改？") },
            text = { Text("当前项目表单还有未保存内容，离开后这些修改会丢失。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    },
                ) { Text("放弃修改") }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) { Text("继续编辑") }
            },
        )
    }
}

@Composable
private fun ProjectIdentityPreview(
    name: String,
    icon: ProjectIcon,
    color: ProjectColor,
) {
    val palette = trackPalette()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.surfaceAlt)
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProjectVisualBadge(icon = icon, color = color, size = 42)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "项目预览",
                style = MaterialTheme.typography.labelSmall,
                color = palette.faint,
            )
            Text(
                text = name,
                style = MaterialTheme.typography.titleSmall,
                color = palette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(projectColorValue(color)),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = projectColorLabel(color),
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted,
            )
        }
    }
}

@Composable
private fun ProjectIconGrid(
    selected: ProjectIcon,
    onSelect: (ProjectIcon) -> Unit,
) {
    val palette = trackPalette()
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        ProjectIcon.entries.chunked(4).forEach { rowIcons ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                rowIcons.forEach { icon ->
                    val isSelected = icon == selected
                    Surface(
                        onClick = { onSelect(icon) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 46.dp)
                            .semantics {
                                contentDescription = "选择图标：${projectIconLabel(icon)}"
                            },
                        shape = RoundedCornerShape(11.dp),
                        color = if (isSelected) palette.accentSoft else palette.surfaceAlt,
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) palette.accent else palette.line,
                        ),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(projectIconRes(icon)),
                                contentDescription = null,
                                tint = if (isSelected) palette.accent else palette.inkSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
                repeat(4 - rowIcons.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun ProjectColorGrid(
    selected: ProjectColor,
    onSelect: (ProjectColor) -> Unit,
) {
    val palette = trackPalette()
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        ProjectColor.entries.chunked(4).forEach { rowColors ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                rowColors.forEach { color ->
                    val isSelected = color == selected
                    Surface(
                        onClick = { onSelect(color) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .semantics {
                                contentDescription = "选择识别色：${projectColorLabel(color)}"
                            },
                        shape = RoundedCornerShape(11.dp),
                        color = if (isSelected) palette.surface else palette.surfaceAlt,
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) palette.accent else palette.line,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(13.dp)
                                    .clip(CircleShape)
                                    .background(projectColorValue(color)),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = projectColorLabel(color),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkSecondary,
                                maxLines = 1,
                            )
                        }
                    }
                }
                repeat(4 - rowColors.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String, required: Boolean = false) {
    val palette = trackPalette()
    Row(modifier = Modifier.padding(horizontal = 2.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = palette.inkSecondary,
            fontWeight = FontWeight.SemiBold,
        )
        if (required) {
            Spacer(Modifier.width(3.dp))
            Text(text = "*", style = MaterialTheme.typography.labelLarge, color = palette.accent)
        }
    }
}

@Composable
private fun projectFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = trackPalette().accentLine,
    unfocusedBorderColor = trackPalette().line,
    focusedContainerColor = trackPalette().surface,
    unfocusedContainerColor = trackPalette().surface,
    cursorColor = trackPalette().accent,
    focusedTextColor = trackPalette().ink,
    unfocusedTextColor = trackPalette().ink,
    focusedPlaceholderColor = trackPalette().faint,
    unfocusedPlaceholderColor = trackPalette().faint,
)
