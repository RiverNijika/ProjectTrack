package com.projecttrack.app.ui.projects

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projecttrack.app.data.model.ProjectColor
import com.projecttrack.app.data.model.ProjectIcon
import com.projecttrack.app.ui.AppViewModelProvider
import com.projecttrack.app.ui.components.ErrorState
import com.projecttrack.app.ui.components.LoadingState
import com.projecttrack.app.ui.components.projectColorLabel
import com.projecttrack.app.ui.components.projectColorValue
import com.projecttrack.app.ui.components.projectIconLabel
import com.projecttrack.app.ui.components.projectIconRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectEditScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: ProjectEditViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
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
                title = { Text(if (uiState.isNew) "新建项目" else "编辑项目") },
                navigationIcon = {
                    IconButton(onClick = requestBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        },
    ) { innerPadding ->
        when {
            uiState.loadError != null -> ErrorState(
                message = uiState.loadError.orEmpty(),
                modifier = Modifier.padding(innerPadding),
                onRetry = onBack,
            )
            uiState.isLoading -> LoadingState(modifier = Modifier.padding(innerPadding))
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = uiState.name,
                    onValueChange = viewModel::onNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("项目名称（必填）") },
                    singleLine = true,
                    isError = uiState.nameError != null,
                    supportingText = uiState.nameError?.let { { Text(it) } },
                )
                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = viewModel::onDescriptionChange,
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    label = { Text("项目简介") },
                    placeholder = { Text("这个项目是什么？记录一些背景说明……") },
                )
                Text(
                    text = "项目标识（仅用于视觉区分，不代表固定状态）",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = "图标",
                    style = MaterialTheme.typography.labelLarge,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ProjectIcon.entries) { icon ->
                        FilterChip(
                            selected = uiState.icon == icon,
                            onClick = { viewModel.onIconChange(icon) },
                            label = {
                                Icon(
                                    painter = painterResource(projectIconRes(icon)),
                                    contentDescription = "选择图标：${projectIconLabel(icon)}",
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                        )
                    }
                }
                Text(
                    text = "识别色",
                    style = MaterialTheme.typography.labelLarge,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ProjectColor.entries) { color ->
                        FilterChip(
                            selected = uiState.color == color,
                            onClick = { viewModel.onColorChange(color) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .background(projectColorValue(color), CircleShape),
                                    )
                                    Spacer(Modifier.size(6.dp))
                                    Text(projectColorLabel(color))
                                }
                            },
                        )
                    }
                }
                Text(
                    text = "图标和颜色用于快速识别项目；红色、绿色等不代表阻塞或完成。项目名称和当前状态仍是主要信息。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (uiState.saveError != null) {
                    Text(
                        text = uiState.saveError.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Button(
                    onClick = viewModel::save,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isSaving,
                ) {
                    Text(if (uiState.isSaving) "保存中…" else "保存")
                }
                Spacer(Modifier.height(24.dp))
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
