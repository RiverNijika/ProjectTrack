package com.projecttrack.app.ui.nodes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projecttrack.app.ui.AppViewModelProvider
import com.projecttrack.app.ui.components.BottomDock
import com.projecttrack.app.ui.components.ErrorState
import com.projecttrack.app.ui.components.FormSectionHeader
import com.projecttrack.app.ui.components.InfoNote
import com.projecttrack.app.ui.components.LoadingState
import com.projecttrack.app.ui.components.OccurredAtField
import com.projecttrack.app.ui.components.PrimaryDockButton
import com.projecttrack.app.ui.components.ProjectTrackTopRow
import com.projecttrack.app.ui.theme.trackPalette
import com.projecttrack.app.ui.util.Formatters

@Composable
fun NodeEditScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: NodeEditViewModel = viewModel(factory = AppViewModelProvider.Factory),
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
            if (uiState.loadError == null && !uiState.isLoading) {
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
                            text = if (uiState.isSaving) "保存中…" else "保存节点",
                            onClick = viewModel::save,
                            enabled = !uiState.isSaving,
                            loading = uiState.isSaving,
                            contentDescription = "保存节点",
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
                        title = if (uiState.isNew) "添加进度节点" else "编辑进度节点",
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "节点时间与已有记录不会被这次编辑改写。",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted,
                    )

                    Spacer(Modifier.height(22.dp))
                    FormSectionHeader(title = "节点内容")
                    Spacer(Modifier.height(10.dp))
                    FieldLabel("节点标题", required = true)
                    Spacer(Modifier.height(7.dp))
                    OutlinedTextField(
                        value = uiState.title,
                        onValueChange = viewModel::onTitleChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("例如：等待设计确认、接口联调完成") },
                        isError = uiState.titleError != null,
                        supportingText = uiState.titleError?.let { { Text(it) } },
                        shape = RoundedCornerShape(14.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    FieldLabel("情况说明")
                    Spacer(Modifier.height(7.dp))
                    OutlinedTextField(
                        value = uiState.description,
                        onValueChange = viewModel::onDescriptionChange,
                        modifier = Modifier.fillMaxWidth().height(118.dp),
                        placeholder = { Text("这个节点发生了什么？可以记录进展、暂停、阻塞或异常情况。") },
                        shape = RoundedCornerShape(14.dp),
                    )

                    Spacer(Modifier.height(24.dp))
                    FormSectionHeader(title = "节点时间")
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.line),
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "手动指定节点时间",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.ink,
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = "关闭时只保存创建时间；开启后明确改用指定时间。",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.faint,
                                    )
                                }
                                Switch(
                                    checked = uiState.occurredAtManuallySet,
                                    onCheckedChange = viewModel::onOccurredAtManuallySetChange,
                                    modifier = Modifier.semantics {
                                        contentDescription = "手动指定节点时间"
                                    },
                                )
                            }
                            if (uiState.occurredAtManuallySet) {
                                OccurredAtField(
                                    epochMillis = uiState.occurredAt,
                                    onTimeChange = viewModel::onOccurredAtChange,
                                    modifier = Modifier.padding(start = 13.dp, end = 13.dp, bottom = 13.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                    InfoNote("创建时间在节点创建时写入一次，之后不可修改；修改标题、说明或关联文件不会改变任何时间。")
                    uiState.createdAt?.let { created ->
                        Spacer(Modifier.height(7.dp))
                        Text(
                            text = "创建时间：${Formatters.compactDateTime(created)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.faint,
                        )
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
            text = { Text("当前表单还有未保存内容，离开后这些修改会丢失。") },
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
