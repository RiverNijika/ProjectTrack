package com.projecttrack.app.ui.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projecttrack.app.ui.AppViewModelProvider
import com.projecttrack.app.ui.components.BottomDock
import com.projecttrack.app.ui.components.ErrorState
import com.projecttrack.app.ui.components.FormSectionHeader
import com.projecttrack.app.ui.components.InfoNote
import com.projecttrack.app.ui.components.LoadingState
import com.projecttrack.app.ui.components.PrimaryDockButton
import com.projecttrack.app.ui.components.ProjectTrackTopRow
import com.projecttrack.app.ui.theme.trackPalette

@Composable
fun NoteEditScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: NoteEditViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = trackPalette()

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
                            text = if (uiState.isSaving) "保存中…" else "保存记录",
                            onClick = viewModel::save,
                            enabled = !uiState.isSaving,
                            loading = uiState.isSaving,
                            contentDescription = "保存记录",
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
                        onBack = onBack,
                        title = when {
                            !uiState.isNew -> "编辑记录"
                            uiState.isNodeNote -> "添加节点记录"
                            else -> "添加项目记录"
                        },
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = if (uiState.isNodeNote) {
                            "记录会挂在当前节点下；节点删除后，内容会保留为未关联记录。"
                        } else {
                            "记录直接属于项目，不关联任何节点。"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.muted,
                    )
                    Spacer(Modifier.height(20.dp))
                    FormSectionHeader(title = "记录内容")
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = uiState.content,
                        onValueChange = viewModel::onContentChange,
                        modifier = Modifier.fillMaxWidth().height(260.dp),
                        placeholder = { Text("写下需要保存的文字……") },
                        shape = RoundedCornerShape(14.dp),
                    )
                    Spacer(Modifier.height(9.dp))
                    InfoNote("文字记录只保存在本机，可以随时回来补充。")
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}
