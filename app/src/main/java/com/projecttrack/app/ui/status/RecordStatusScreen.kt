package com.projecttrack.app.ui.status

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projecttrack.app.ui.AppViewModelProvider
import com.projecttrack.app.ui.components.OccurredAtField

/**
 * 主操作“记录当前情况”：自定义标题 + 说明 + 可选手动时间 + 可选多个文件，
 * 节点保存后再导入文件；部分失败时保留节点并允许重试。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordStatusScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: RecordStatusViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("记录当前情况") },
                navigationIcon = {
                    IconButton(onClick = requestBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = uiState.title,
                onValueChange = viewModel::onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("节点标题（必填）") },
                placeholder = { Text("例如：等待设计确认、接口联调完成、暂时搁置……") },
                singleLine = false,
                isError = uiState.titleError != null,
                supportingText = uiState.titleError?.let { { Text(it) } },
                enabled = !uiState.isSaving && uiState.nodeId == null,
            )
            OutlinedTextField(
                value = uiState.description,
                onValueChange = viewModel::onDescriptionChange,
                modifier = Modifier.fillMaxWidth().height(140.dp),
                label = { Text("当前情况说明") },
                placeholder = { Text("记录进展、暂停、阻塞或任何需要说明的情况。") },
                enabled = !uiState.isSaving && uiState.nodeId == null,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("手动指定节点时间", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "默认关闭，按创建时间显示；开启后明确使用下列手动时间。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = uiState.occurredAtManuallySet,
                    onCheckedChange = viewModel::onOccurredAtManuallySetChange,
                    modifier = Modifier.semantics {
                        contentDescription = "手动指定节点时间"
                    },
                    enabled = !uiState.isSaving && uiState.nodeId == null,
                )
            }
            if (uiState.occurredAtManuallySet) {
                OccurredAtField(
                    epochMillis = uiState.occurredAt,
                    onTimeChange = viewModel::onOccurredAtChange,
                )
            }
            Text(
                "文件可选；保存时先创建节点，再把所选文件关联到该节点。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = { filePicker.launch(arrayOf("*/*")) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isSaving && uiState.nodeId == null,
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.padding(start = 8.dp))
                Text("添加相关文件（可选）")
            }
            if (uiState.selectedUris.isNotEmpty()) {
                Text(
                    "已选择 ${uiState.selectedUris.size} 个文件",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            uiState.progressText?.let {
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
            if (uiState.saveError != null) {
                Text(
                    uiState.saveError.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            uiState.failureMessages.forEach { message ->
                Text(
                    message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (uiState.nodeId != null && uiState.failedUris.isNotEmpty()) {
                Button(
                    onClick = viewModel::retryFailedFiles,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isSaving,
                ) {
                    Text(if (uiState.isSaving) "重试中…" else "重试失败文件")
                }
            } else {
                Button(
                    onClick = { viewModel.save() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isSaving && uiState.nodeId == null,
                ) {
                    Text(if (uiState.isSaving) "保存中…" else "保存节点")
                }
            }
            Spacer(Modifier.height(24.dp))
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
