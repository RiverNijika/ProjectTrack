package com.projecttrack.app.ui.nodes

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projecttrack.app.data.file.FileTypeClassifier
import com.projecttrack.app.data.model.FileRow
import com.projecttrack.app.data.model.Note
import com.projecttrack.app.ui.AppViewModelProvider
import com.projecttrack.app.ui.components.ConfirmDialog
import com.projecttrack.app.ui.components.DashedEmptyPanel
import com.projecttrack.app.ui.components.EmptyPanel
import com.projecttrack.app.ui.components.ErrorState
import com.projecttrack.app.ui.components.FileRowCard
import com.projecttrack.app.ui.components.FormSectionHeader
import com.projecttrack.app.ui.components.LoadingState
import com.projecttrack.app.ui.components.ProjectTrackTopRow
import com.projecttrack.app.ui.components.rememberFileExternalOpener
import com.projecttrack.app.ui.theme.trackPalette
import com.projecttrack.app.ui.util.Formatters

@Composable
fun NodeDetailScreen(
    onBack: () -> Unit,
    onEditNode: (projectId: Long) -> Unit,
    onAddNote: (projectId: Long, nodeId: Long?) -> Unit,
    onEditNote: (projectId: Long, nodeId: Long?, noteId: Long) -> Unit,
    onOpenPreview: (Long) -> Unit,
    onDeleted: () -> Unit,
    viewModel: NodeDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = trackPalette()
    val snackbarHostState = remember { SnackbarHostState() }
    val externalOpener = rememberFileExternalOpener(snackbarHostState)
    var menuExpanded by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var noteToDelete by remember { mutableStateOf<Note?>(null) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        if (uris.isNotEmpty()) viewModel.importFiles(uris)
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message -> snackbarHostState.showSnackbar(message) }
    }
    LaunchedEffect(uiState.deleted) {
        if (uiState.deleted) onDeleted()
    }

    Scaffold(
        containerColor = palette.paper,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(palette.paper),
        ) {
            when {
                uiState.isLoading -> LoadingState(modifier = Modifier.align(Alignment.Center))
                uiState.error != null -> ErrorState(
                    message = uiState.error.orEmpty(),
                    modifier = Modifier.align(Alignment.Center),
                )
                uiState.node == null -> EmptyPanel(
                    title = "节点不存在",
                    description = "该节点可能已经被删除。",
                    modifier = Modifier.align(Alignment.Center).padding(20.dp),
                )
                else -> {
                    val node = uiState.node ?: return@Scaffold
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().statusBarsPadding(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
                    ) {
                        item(key = "top") {
                            ProjectTrackTopRow(
                                onBack = onBack,
                                title = "节点详情",
                                moreDescription = "节点操作",
                                onMore = { menuExpanded = true },
                            )
                        }
                        item(key = "head") {
                            Spacer(Modifier.height(16.dp))
                            NodeHead(
                                title = node.title,
                                projectName = uiState.projectName,
                            )
                        }
                        item(key = "meta") {
                            NodeMetaStrip(
                                createdAt = node.createdAt,
                                occurredAt = node.occurredAt,
                                manuallySet = node.occurredAtManuallySet,
                            )
                        }
                        item(key = "description") {
                            Spacer(Modifier.height(16.dp))
                            NodeDescriptionCard(description = node.description)
                        }
                        item(key = "notes-head") {
                            Spacer(Modifier.height(23.dp))
                            SectionTitleRow(
                                title = "文字记录 · ${uiState.notes.size}",
                                actionLabel = "添加记录",
                                onAction = { onAddNote(node.projectId, node.id) },
                            )
                            Spacer(Modifier.height(9.dp))
                        }
                        if (uiState.notes.isEmpty()) {
                            item(key = "notes-empty") {
                                DashedEmptyPanel(
                                    title = "还没有文字记录",
                                    description = "可以在节点里补充更长的过程记录。",
                                    icon = Icons.Default.List,
                                )
                            }
                        } else {
                            items(uiState.notes, key = { nodeNoteItemKey(it.id) }) { note ->
                                NodeNoteCard(
                                    note = note,
                                    onEdit = { onEditNote(node.projectId, node.id, note.id) },
                                    onDelete = { noteToDelete = note },
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                        item(key = "files-head") {
                            Spacer(Modifier.height(23.dp))
                            SectionTitleRow(
                                title = "文件 · ${uiState.files.size}",
                                actionLabel = "导入文件",
                                onAction = { importLauncher.launch(arrayOf("*/*")) },
                            )
                            Spacer(Modifier.height(9.dp))
                        }
                        if (uiState.files.isEmpty()) {
                            item(key = "files-empty") {
                                DashedEmptyPanel(
                                    title = "还没有文件",
                                    description = "导入的文件会自动关联到这个节点。",
                                    icon = Icons.Default.List,
                                )
                            }
                        } else {
                            items(uiState.files, key = { nodeFileItemKey(it.file.id) }) { row ->
                                FileRowCard(
                                    row = row,
                                    showProject = false,
                                    onOpen = {
                                        if (FileTypeClassifier.supportsInAppPreview(row.file.category)) {
                                            onOpenPreview(row.file.id)
                                        } else {
                                            externalOpener(row)
                                        }
                                    },
                                    onExternalOpen = { externalOpener(row) },
                                )
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }

            if (uiState.node != null) {
                Box(modifier = Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 20.dp)) {
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("编辑节点") },
                            onClick = {
                                menuExpanded = false
                                uiState.node?.let { node -> onEditNode(node.projectId) }
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("删除节点") },
                            onClick = {
                                menuExpanded = false
                                showDeleteDialog = true
                            },
                        )
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = "删除节点",
            message = "节点删除后，其文字记录和文件不会被删除，而是保留在项目中，成为“未关联节点”的内容。",
            confirmLabel = "删除节点",
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteNode()
            },
            onDismiss = { showDeleteDialog = false },
        )
    }

    noteToDelete?.let { note ->
        ConfirmDialog(
            title = "删除记录",
            message = "删除后该文字记录无法恢复，确定删除吗？",
            onConfirm = {
                noteToDelete = null
                viewModel.deleteNote(note.id)
            },
            onDismiss = { noteToDelete = null },
        )
    }
}

/**
 * 节点详情同时渲染文字记录和文件；两者来自不同表，id 会重复。
 * Compose 的 LazyColumn key 必须在整个列表中唯一，因此必须加类型前缀。
 */
internal fun nodeNoteItemKey(id: Long): String = "note-$id"

internal fun nodeFileItemKey(id: Long): String = "file-$id"

@Composable
private fun NodeHead(title: String, projectName: String?) {    val palette = trackPalette()
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(4.dp).background(palette.accent, RoundedCornerShape(50)))
            Spacer(Modifier.width(6.dp))
            Text(
                text = "所属项目：${projectName ?: "—"}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.muted,
            )
        }
        Spacer(Modifier.height(9.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = palette.ink,
        )
    }
}

@Composable
private fun NodeMetaStrip(
    createdAt: Long,
    occurredAt: Long,
    manuallySet: Boolean,
) {
    val palette = trackPalette()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        MetaCell(
            label = "创建时间",
            value = Formatters.compactDateTime(createdAt),
            modifier = Modifier.weight(1.12f),
        )
        MetaCell(
            label = "手动指定时间",
            value = if (manuallySet) Formatters.compactDateTime(occurredAt) else "未指定",
            isFaint = !manuallySet,
            modifier = Modifier.weight(0.88f),
        )
    }
    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(palette.line))
}

@Composable
private fun MetaCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    isFaint: Boolean = false,
) {
    val palette = trackPalette()
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.faint,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = if (isFaint) palette.faint else palette.inkSecondary,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
        )
    }
}

@Composable
private fun NodeDescriptionCard(description: String) {
    val palette = trackPalette()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.line),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(4.dp).background(palette.accent, RoundedCornerShape(50)))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "说明",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.faint,
                )
            }
            Spacer(Modifier.height(7.dp))
            Text(
                text = description.ifBlank { "没有补充说明。" },
                style = MaterialTheme.typography.bodyMedium,
                color = if (description.isBlank()) palette.faint else palette.ink,
            )
        }
    }
}

@Composable
private fun SectionTitleRow(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    val palette = trackPalette()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FormSectionHeader(title = title, modifier = Modifier.weight(1f))
        TextButton(onClick = onAction) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = palette.accent,
            )
        }
    }
}

@Composable
private fun NodeNoteCard(
    note: Note,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = trackPalette()
    var menuExpanded by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.line),
    ) {
        Column(modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 11.dp, bottom = 11.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.ink,
                    modifier = Modifier.weight(1f),
                )
                Box {
                    IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "记录操作",
                            tint = palette.faint,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("编辑记录") },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("删除记录") },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            },
                        )
                    }
                }
            }
            Spacer(Modifier.height(5.dp))
            Text(
                text = "更新于 ${Formatters.relativeDateTime(note.updatedAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.faint,
            )
        }
    }
}
