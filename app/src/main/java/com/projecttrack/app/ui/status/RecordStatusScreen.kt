package com.projecttrack.app.ui.status

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projecttrack.app.ui.AppViewModelProvider
import com.projecttrack.app.ui.components.BottomDock
import com.projecttrack.app.ui.components.Dropzone
import com.projecttrack.app.ui.components.FormSectionHeader
import com.projecttrack.app.ui.components.InfoNote
import com.projecttrack.app.ui.components.OccurredAtField
import com.projecttrack.app.ui.components.PrimaryDockButton
import com.projecttrack.app.ui.components.ProjectTrackTopRow
import com.projecttrack.app.ui.components.ProjectVisualBadge
import com.projecttrack.app.ui.theme.trackPalette

/**
 * 主操作“记录当前情况”：项目上下文 + 自定义标题 + 说明 + 可选手动时间 + 可选多个文件。
 * 保存按钮固定在底部 Dock，键盘和系统导航栏出现时仍可操作。
 */
@Composable
fun RecordStatusScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: RecordStatusViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = trackPalette()
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris -> viewModel.onFilesSelected(uris) }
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

    val retrying = uiState.nodeId != null && uiState.failedUris.isNotEmpty()
    val canSubmit = !uiState.isSaving && uiState.nodeId == null && uiState.title.isNotBlank()

    Scaffold(
        containerColor = palette.paper,
        bottomBar = {
            BottomDock {
                Column {
                    if (uiState.progressText != null) {
                        Text(
                            text = uiState.progressText.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 7.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    PrimaryDockButton(
                        text = when {
                            uiState.isSaving -> if (retrying) "重试中…" else "保存中…"
                            retrying -> "重试失败文件"
                            else -> "保存节点"
                        },
                        onClick = { if (retrying) viewModel.retryFailedFiles() else viewModel.save() },
                        enabled = if (retrying) !uiState.isSaving else canSubmit,
                        loading = uiState.isSaving,
                        leadingIcon = if (retrying) Icons.Default.Warning else Icons.Default.Add,
                        contentDescription = if (retrying) "重试失败文件" else "保存节点",
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(palette.paper)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
        ) {
            ProjectTrackTopRow(
                onBack = requestBack,
                title = "记录当前情况",
            )
            Spacer(Modifier.height(16.dp))

            ProjectContextCard(uiState = uiState)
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
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                isError = uiState.titleError != null,
                supportingText = uiState.titleError?.let { { Text(it) } },
                enabled = !uiState.isSaving && uiState.nodeId == null,
                colors = fieldColors(),
            )
            Spacer(Modifier.height(4.dp))
            InfoNote("一句话概括此刻的进度，它会成为项目列表和详情里的当前状态。")
            Spacer(Modifier.height(14.dp))
            FieldLabel("当前情况说明")
            Spacer(Modifier.height(7.dp))
            OutlinedTextField(
                value = uiState.description,
                onValueChange = viewModel::onDescriptionChange,
                modifier = Modifier.fillMaxWidth().height(118.dp),
                placeholder = { Text("发生了什么、完成了什么、下一步准备做什么…") },
                shape = RoundedCornerShape(14.dp),
                enabled = !uiState.isSaving && uiState.nodeId == null,
                colors = fieldColors(),
            )

            Spacer(Modifier.height(24.dp))
            FormSectionHeader(title = "节点时间")
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, palette.line),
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
                                text = "默认使用创建时间；开启后可使用更准确的时间。",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.faint,
                            )
                        }
                        Switch(
                            checked = uiState.occurredAtManuallySet,
                            onCheckedChange = viewModel::onOccurredAtManuallySetChange,
                            modifier = Modifier.semantics { contentDescription = "手动指定节点时间" },
                            enabled = !uiState.isSaving && uiState.nodeId == null,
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

            Spacer(Modifier.height(24.dp))
            FormSectionHeader(title = "相关文件")
            Spacer(Modifier.height(10.dp))
            if (uiState.selectedUris.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    uiState.selectedUris.forEachIndexed { index, uri ->
                        SelectedFileRow(
                            uri = uri,
                            index = index,
                            enabled = !uiState.isSaving && uiState.nodeId == null,
                            onRemove = { viewModel.removeFile(uri) },
                        )
                    }
                }
                Spacer(Modifier.height(9.dp))
            }
            Dropzone(
                onClick = { filePicker.launch(arrayOf("*/*")) },
                enabled = !uiState.isSaving && uiState.nodeId == null,
            )
            InfoNote(
                text = "文件可选。保存时先创建节点，再把所选文件关联到节点；不会上传到网络。",
                modifier = Modifier.padding(top = 9.dp),
            )

            if (uiState.saveError != null || uiState.failureMessages.isNotEmpty()) {
                Spacer(Modifier.height(18.dp))
                SaveFeedback(
                    title = uiState.saveError,
                    failures = uiState.failureMessages,
                    savedNodeId = uiState.nodeId,
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("放弃未保存的内容？") },
            text = { Text("当前记录表单还有未保存内容，离开后这些内容会丢失。") },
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
private fun ProjectContextCard(uiState: RecordStatusUiState) {
    val palette = trackPalette()
    val project = uiState.project
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceAlt,
        border = androidx.compose.foundation.BorderStroke(1.dp, palette.line),
    ) {
        Row(
            modifier = Modifier.padding(11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (project != null) {
                ProjectVisualBadge(icon = project.icon, color = project.color, size = 36)
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, palette.line),
                ) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = null,
                        tint = palette.faint,
                        modifier = Modifier.padding(9.dp).size(16.dp),
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project?.name ?: "所属项目",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!project?.description.isNullOrBlank()) {
                    Text(
                        text = project?.description.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = palette.accentSoft,
                border = androidx.compose.foundation.BorderStroke(1.dp, palette.accentLine),
            ) {
                Text(
                    text = "记录中",
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accent,
                )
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
            Text(
                text = "*",
                style = MaterialTheme.typography.labelLarge,
                color = palette.accent,
            )
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = trackPalette().accentLine,
    unfocusedBorderColor = trackPalette().line,
    focusedContainerColor = trackPalette().surface,
    unfocusedContainerColor = trackPalette().surface,
    disabledContainerColor = trackPalette().surfaceAlt,
    cursorColor = trackPalette().accent,
    focusedTextColor = trackPalette().ink,
    unfocusedTextColor = trackPalette().ink,
    focusedPlaceholderColor = trackPalette().faint,
    unfocusedPlaceholderColor = trackPalette().faint,
)

@Composable
private fun SelectedFileRow(
    uri: Uri,
    index: Int,
    enabled: Boolean,
    onRemove: () -> Unit,
) {
    val palette = trackPalette()
    val fileName = uri.lastPathSegment
        ?.substringAfterLast('/')
        ?.substringAfterLast(':')
        ?.ifBlank { null }
        ?: "文件 ${index + 1}"
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = palette.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, palette.line),
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 3.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = palette.accentSoft,
            ) {
                Text(
                    text = "文件",
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accent,
                )
            }
            Spacer(Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = fileName,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "保存后关联到当前节点",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.faint,
                )
            }
            IconButton(
                onClick = onRemove,
                enabled = enabled,
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "移除文件 $fileName",
                    tint = palette.faint,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

@Composable
private fun SaveFeedback(
    title: String?,
    failures: List<String>,
    savedNodeId: Long?,
) {
    val palette = trackPalette()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = palette.danger.copy(alpha = 0.07f),
        border = androidx.compose.foundation.BorderStroke(1.dp, palette.danger.copy(alpha = 0.35f)),
    ) {
        Column(modifier = Modifier.padding(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = palette.danger,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = title ?: "保存遇到问题",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.danger,
                )
            }
            if (savedNodeId != null && failures.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "节点已保存，不会重复创建；以下文件可以单独重试。",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary,
                )
            }
            failures.forEach { message ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "· $message",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary,
                )
            }
        }
    }
}
