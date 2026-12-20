package com.projecttrack.app.ui.projects

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projecttrack.app.data.file.FileTypeClassifier
import com.projecttrack.app.data.model.FileRow
import com.projecttrack.app.data.model.Note
import com.projecttrack.app.data.model.NodeTimeRules
import com.projecttrack.app.data.model.ProgressNode
import com.projecttrack.app.data.model.Project
import com.projecttrack.app.data.preferences.NodeTimeBasis
import com.projecttrack.app.ui.AppViewModelProvider
import com.projecttrack.app.ui.components.BottomDock
import com.projecttrack.app.ui.components.ConfirmDialog
import com.projecttrack.app.ui.components.DashedEmptyPanel
import com.projecttrack.app.ui.components.EmptyPanel
import com.projecttrack.app.ui.components.ErrorState
import com.projecttrack.app.ui.components.FileRowCard
import com.projecttrack.app.ui.components.FormSectionHeader
import com.projecttrack.app.ui.components.LoadingState
import com.projecttrack.app.ui.components.MonoLabel
import com.projecttrack.app.ui.components.PrimaryDockButton
import com.projecttrack.app.ui.components.ProjectVisualBadge
import com.projecttrack.app.ui.components.RoundIconButton
import com.projecttrack.app.ui.components.TrackCountBadge
import com.projecttrack.app.ui.components.rememberFileExternalOpener
import com.projecttrack.app.ui.theme.trackPalette
import com.projecttrack.app.ui.util.Formatters

private const val TAB_TIMELINE = 0
private const val TAB_NOTES = 1
private const val TAB_FILES = 2

@Composable
fun ProjectDetailScreen(
    onBack: () -> Unit,
    onEditProject: () -> Unit,
    onRecordStatus: () -> Unit,
    onOpenNode: (Long) -> Unit,
    onEditNode: (Long) -> Unit,
    onAddNote: (projectId: Long, nodeId: Long?) -> Unit,
    onEditNote: (projectId: Long, nodeId: Long?, noteId: Long) -> Unit,
    onOpenProjectFiles: () -> Unit,
    onOpenPreview: (Long) -> Unit,
    onProjectDeleted: () -> Unit,
    viewModel: ProjectDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = trackPalette()
    val snackbarHostState = remember { SnackbarHostState() }
    val externalOpener = rememberFileExternalOpener(snackbarHostState)
    var selectedTab by rememberSaveable { mutableIntStateOf(TAB_TIMELINE) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showDeleteProjectDialog by remember { mutableStateOf(false) }
    var nodeToDelete by remember { mutableStateOf<ProgressNode?>(null) }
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
        if (uiState.deleted) onProjectDeleted()
    }

    Scaffold(
        containerColor = palette.paper,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (uiState.project != null) {
                BottomDock {
                    PrimaryDockButton(
                        text = "记录当前情况",
                        onClick = onRecordStatus,
                        leadingIcon = Icons.Default.Add,
                        contentDescription = "记录当前情况",
                    )
                }
            }
        },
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
                uiState.project == null -> EmptyPanel(
                    title = "项目不存在",
                    description = "该项目可能已经被删除。",
                    modifier = Modifier.align(Alignment.Center).padding(20.dp),
                )
                else -> {
                    val project = uiState.project ?: return@Scaffold
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().statusBarsPadding(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                    ) {
                        item(key = "header") {
                            ProjectDetailHeader(
                                project = project,
                                nodes = uiState.nodes,
                                notes = uiState.notes,
                                files = uiState.files,
                                latestNode = uiState.latestNode,
                                timeBasis = uiState.timeBasis,
                                selectedTab = selectedTab,
                                onSelectTab = { selectedTab = it },
                                onBack = onBack,
                                onMore = { menuExpanded = true },
                                onOpenLatestNode = {
                                    val latest = uiState.latestNode
                                    if (latest == null) onRecordStatus() else onOpenNode(latest.id)
                                },
                            )
                        }
                        when (selectedTab) {
                            TAB_TIMELINE -> timelineContent(
                                nodes = uiState.nodes,
                                timeBasis = uiState.timeBasis,
                                onOpenNode = onOpenNode,
                                onEditNode = onEditNode,
                                onDeleteNode = { nodeToDelete = it },
                            )
                            TAB_NOTES -> notesContent(
                                notes = uiState.notes,
                                onAddNote = { onAddNote(project.id, null) },
                                onEditNote = { note -> onEditNote(project.id, note.nodeId, note.id) },
                                onDeleteNote = { noteToDelete = it },
                            )
                            else -> filesContent(
                                files = uiState.files,
                                onOpenFiles = onOpenProjectFiles,
                                onImport = { importLauncher.launch(arrayOf("*/*")) },
                                onOpenPreview = onOpenPreview,
                                onExternalOpen = externalOpener,
                            )
                        }
                    }
                }
            }

            // 顶部菜单锚点跟随整个页面，避免路由切换时状态丢失。
            Box(modifier = Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 20.dp)) {
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("编辑项目") },
                        onClick = {
                            menuExpanded = false
                            onEditProject()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("项目文件") },
                        onClick = {
                            menuExpanded = false
                            onOpenProjectFiles()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("删除项目") },
                        onClick = {
                            menuExpanded = false
                            showDeleteProjectDialog = true
                        },
                    )
                }
            }
        }
    }

    if (showDeleteProjectDialog) {
        ConfirmDialog(
            title = "删除项目",
            message = "删除项目后，该项目下的所有进度节点、文字记录和已导入的文件都会被永久删除，无法恢复。确定删除吗？",
            confirmLabel = "删除项目",
            onConfirm = {
                showDeleteProjectDialog = false
                viewModel.deleteProject()
            },
            onDismiss = { showDeleteProjectDialog = false },
        )
    }

    nodeToDelete?.let { node ->
        ConfirmDialog(
            title = "删除节点",
            message = "节点“${node.title}”删除后，其文字记录和文件不会被删除，而是保留在项目中，成为“未关联节点”的内容。",
            confirmLabel = "删除节点",
            onConfirm = {
                nodeToDelete = null
                viewModel.deleteNode(node.id)
            },
            onDismiss = { nodeToDelete = null },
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

@Composable
private fun ProjectDetailHeader(
    project: Project,
    nodes: List<ProgressNode>,
    notes: List<Note>,
    files: List<FileRow>,
    latestNode: ProgressNode?,
    timeBasis: NodeTimeBasis,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onBack: () -> Unit,
    onMore: () -> Unit,
    onOpenLatestNode: () -> Unit,
) {
    val palette = trackPalette()
    Column {
        PageTopRow(
            title = "项目详情",
            onBack = onBack,
            moreDescription = "项目操作",
            onMore = onMore,
        )
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProjectVisualBadge(project = project, size = 58)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = project.description.ifBlank { "还没有填写项目简介" },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (project.description.isBlank()) palette.faint else palette.muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        SpotlightCard(
            latestNode = latestNode,
            timeBasis = timeBasis,
            onClick = onOpenLatestNode,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "创建于 ${Formatters.date(project.createdAt)} · 更新于 ${Formatters.date(project.updatedAt)}",
            style = MaterialTheme.typography.labelSmall,
            color = palette.faint,
            modifier = Modifier.padding(horizontal = 3.dp),
        )
        Spacer(Modifier.height(18.dp))
        TrackTabs(
            selectedTab = selectedTab,
            counts = listOf(nodes.size, notes.size, files.size),
            onSelectTab = onSelectTab,
        )
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun SpotlightCard(
    latestNode: ProgressNode?,
    timeBasis: NodeTimeBasis,
    onClick: () -> Unit,
) {
    val palette = trackPalette()
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(21.dp),
        color = palette.accent,
        contentColor = palette.onAccent,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(5.dp).background(palette.onAccent, CircleShape))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "当前状态",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.onAccent.copy(alpha = 0.78f),
                )
                Spacer(Modifier.weight(1f))
                if (latestNode != null) {
                    val basis = displayTimeLabel(latestNode, timeBasis)
                    Text(
                        text = "$basis · ${Formatters.relativeDateTime(NodeTimeRules.displayTime(latestNode, timeBasis))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onAccent.copy(alpha = 0.7f),
                        maxLines = 1,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            if (latestNode == null) {
                Text(
                    text = "还没有记录",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.onAccent,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "记录一次当前情况，让项目现在的位置清楚可见。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.onAccent.copy(alpha = 0.74f),
                )
            } else {
                Text(
                    text = latestNode.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.onAccent,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (latestNode.description.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = latestNode.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.onAccent.copy(alpha = 0.72f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(13.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (latestNode == null) "记录第一次情况" else "查看节点",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.onAccent.copy(alpha = 0.88f),
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = palette.onAccent.copy(alpha = 0.88f),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun TrackTabs(
    selectedTab: Int,
    counts: List<Int>,
    onSelectTab: (Int) -> Unit,
) {
    val palette = trackPalette()
    val titles = listOf("时间线", "记录", "文件")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.surfaceAlt, RoundedCornerShape(13.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        titles.forEachIndexed { index, title ->
            val selected = selectedTab == index
            Surface(
                onClick = { onSelectTab(index) },
                modifier = Modifier.weight(1f).height(38.dp),
                shape = RoundedCornerShape(10.dp),
                color = if (selected) palette.surface else palette.surfaceAlt,
                shadowElevation = if (selected) 1.dp else 0.dp,
                border = if (selected) BorderStroke(1.dp, palette.line) else null,
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) palette.ink else palette.muted,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    )
                    if (counts[index] > 0) {
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = counts[index].toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) palette.accent else palette.faint,
                        )
                    }
                }
            }
        }
    }
}

private fun LazyListScope.timelineContent(
    nodes: List<ProgressNode>,
    timeBasis: NodeTimeBasis,
    onOpenNode: (Long) -> Unit,
    onEditNode: (Long) -> Unit,
    onDeleteNode: (ProgressNode) -> Unit,
) {
    if (nodes.isEmpty()) {
        item(key = "timeline-empty") {
            Spacer(Modifier.height(18.dp))
            DashedEmptyPanel(
                title = "还没有进度节点",
                description = "点击下方“记录当前情况”开始。每次记录都会成为项目时间线上的一个节点。",
                icon = Icons.Default.Add,
            )
        }
        return
    }

    var lastDate: String? = null
    nodes.forEach { node ->
        val displayTime = NodeTimeRules.displayTime(node, timeBasis)
        val dateKey = Formatters.date(displayTime)
        if (dateKey != lastDate) {
            lastDate = dateKey
            item(key = "date-$dateKey") {
                TimelineDateHeader(displayTime)
            }
        }
        item(key = "node-${node.id}") {
            TimelineNodeRow(
                node = node,
                timeBasis = timeBasis,
                onClick = { onOpenNode(node.id) },
                onEdit = { onEditNode(node.id) },
                onDelete = { onDeleteNode(node) },
            )
        }
    }
}

@Composable
private fun TimelineDateHeader(displayTime: Long) {
    val palette = trackPalette()
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = Formatters.dayGroupLabel(displayTime),
            style = MaterialTheme.typography.labelMedium,
            color = palette.accent,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.width(8.dp))
        val detail = Formatters.dayGroupDetail(displayTime)
        if (detail != Formatters.dayGroupLabel(displayTime)) {
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall,
                color = palette.faint,
            )
            Spacer(Modifier.width(9.dp))
        }
        Box(modifier = Modifier.weight(1f).height(1.dp).background(palette.line))
    }
}

@Composable
private fun TimelineNodeRow(
    node: ProgressNode,
    timeBasis: NodeTimeBasis,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = trackPalette()
    val displayTime = NodeTimeRules.displayTime(node, timeBasis)
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
    ) {
        Column(
            modifier = Modifier.width(46.dp).padding(top = 2.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = Formatters.clock(displayTime),
                style = MaterialTheme.typography.labelMedium,
                color = palette.inkSecondary,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = displayTimeLabel(node, timeBasis),
                style = MaterialTheme.typography.labelSmall,
                color = palette.faint,
            )
        }
        Box(
            modifier = Modifier
                .width(18.dp)
                .fillMaxHeight(),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val x = 5.dp.toPx()
                drawLine(
                    color = palette.line,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = palette.accent,
                    radius = 3.5.dp.toPx(),
                    center = Offset(x, 8.dp.toPx()),
                )
            }
        }
        Box(modifier = Modifier.weight(1f).padding(start = 4.dp, bottom = 10.dp)) {
            NodeTimelineCard(
                node = node,
                timeBasis = timeBasis,
                onClick = onClick,
                onEdit = onEdit,
                onDelete = onDelete,
            )
        }
    }
}

@Composable
private fun NodeTimelineCard(
    node: ProgressNode,
    timeBasis: NodeTimeBasis,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = trackPalette()
    var menuExpanded by remember { mutableStateOf(false) }
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.line),
        shadowElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 11.dp, bottom = 11.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = node.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.ink,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "节点操作",
                            tint = palette.faint,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("编辑节点") },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("删除节点") },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            },
                        )
                    }
                }
            }
            if (node.description.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = node.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 10.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, end = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.fillMaxWidth(0.92f).height(1.dp).background(palette.line))
                Spacer(Modifier.weight(1f))
                Text(
                    text = "打开节点",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accent,
                )
            }
        }
    }
}

private fun LazyListScope.notesContent(
    notes: List<Note>,
    onAddNote: () -> Unit,
    onEditNote: (Note) -> Unit,
    onDeleteNote: (Note) -> Unit,
) {
    item(key = "notes-head") {
        Spacer(Modifier.height(19.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "文字记录",
                style = MaterialTheme.typography.labelLarge,
                color = trackPalette().inkSecondary,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onAddNote) { Text("添加记录") }
        }
    }
    if (notes.isEmpty()) {
        item(key = "notes-empty") {
            DashedEmptyPanel(
                title = "还没有文字记录",
                description = "可以在项目下补充想法、过程说明，或打开节点记录更长内容。",
                icon = Icons.Default.List,
            )
        }
    } else {
        items(notes.size, key = { "note-${notes[it].id}" }) { index ->
            ProjectNoteCard(
                note = notes[index],
                onEdit = { onEditNote(notes[index]) },
                onDelete = { onDeleteNote(notes[index]) },
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ProjectNoteCard(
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
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(32.dp),
                    ) {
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

private fun LazyListScope.filesContent(
    files: List<FileRow>,
    onOpenFiles: () -> Unit,
    onImport: () -> Unit,
    onOpenPreview: (Long) -> Unit,
    onExternalOpen: (FileRow) -> Unit,
) {
    item(key = "files-head") {
        Spacer(Modifier.height(19.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "文件 · ${files.size}",
                style = MaterialTheme.typography.labelLarge,
                color = trackPalette().inkSecondary,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onImport) { Text("导入文件") }
            TextButton(onClick = onOpenFiles) { Text("管理全部") }
        }
    }
    if (files.isEmpty()) {
        item(key = "files-empty") {
            DashedEmptyPanel(
                title = "还没有文件",
                description = "导入任意类型的文件，副本会保存在应用私有目录中，并自动关联到所属节点。",
                icon = Icons.Default.List,
            )
        }
    } else {
        items(files.take(20).size, key = { "file-${files[it].file.id}" }) { index ->
            val row = files[index]
            FileRowCard(
                row = row,
                showProject = false,
                onOpen = {
                    if (FileTypeClassifier.supportsInAppPreview(row.file.category)) {
                        onOpenPreview(row.file.id)
                    } else {
                        onExternalOpen(row)
                    }
                },
                onExternalOpen = { onExternalOpen(row) },
            )
        }
    }
}

@Composable
private fun PageTopRow(
    title: String,
    onBack: () -> Unit,
    moreDescription: String? = null,
    onMore: (() -> Unit)? = null,
) {
    val palette = trackPalette()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundIconButton(contentDescription = "返回", onClick = onBack)
        Spacer(Modifier.weight(1f))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = palette.faint,
        )
        Spacer(Modifier.weight(1f))
        if (onMore != null && moreDescription != null) {
            RoundIconButton(
                contentDescription = moreDescription,
                onClick = onMore,
                icon = Icons.Default.MoreVert,
            )
        } else {
            Spacer(Modifier.size(38.dp))
        }
    }
}

private fun displayTimeLabel(node: ProgressNode, basis: NodeTimeBasis): String =
    if (basis == NodeTimeBasis.MANUAL && node.occurredAtManuallySet) "手动" else "创建"
