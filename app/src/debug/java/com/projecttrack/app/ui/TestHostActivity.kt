package com.projecttrack.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import com.projecttrack.app.data.DataMutationGuard
import com.projecttrack.app.data.file.FileImportManager
import com.projecttrack.app.data.file.FileMetadataResolver
import com.projecttrack.app.data.file.FileStorage
import com.projecttrack.app.data.local.ProjectTrackDatabase
import com.projecttrack.app.data.local.entity.FileEntity
import com.projecttrack.app.data.local.entity.NoteEntity
import com.projecttrack.app.data.local.entity.NodeEntity
import com.projecttrack.app.data.local.entity.ProjectEntity
import com.projecttrack.app.data.model.FileCategory
import com.projecttrack.app.data.repository.FileRepository
import com.projecttrack.app.data.repository.ProjectRepository
import com.projecttrack.app.data.repository.RoomTransactionRunner
import com.projecttrack.app.ui.components.EmptyState
import com.projecttrack.app.ui.components.ErrorState
import com.projecttrack.app.ui.nodes.NodeDetailScreen
import com.projecttrack.app.ui.nodes.NodeDetailViewModel
import com.projecttrack.app.ui.theme.ProjectTrackTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import java.io.File

/**
 * 仅 debug 构建存在的测试宿主 Activity。
 *
 * HyperOS 会阻止 instrumentation 进程自身启动 Activity，因此 androidTest 通过
 * UiAutomation 以 shell 身份启动该 Activity，再用 EmptyComposeRule 验证页面。
 * release 变体不包含本文件。
 */
class TestHostActivity : ComponentActivity() {

    private var collisionDatabase: ProjectTrackDatabase? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent.getBooleanExtra(EXTRA_NODE_KEY_COLLISION, false)) {
            setContent { NodeKeyCollisionHost() }
            return
        }
        setContent {
            ProjectTrackTheme {
                var emptyActionClicked by remember { mutableStateOf(false) }
                var retryClicked by remember { mutableStateOf(false) }
                Column {
                    if (emptyActionClicked) {
                        Text("空操作已触发")
                    } else {
                        EmptyState(
                            title = "还没有项目",
                            description = "创建一个项目开始记录",
                            actionLabel = "新建项目",
                            onAction = { emptyActionClicked = true },
                        )
                    }
                    if (retryClicked) {
                        Text("重试已触发")
                    } else {
                        ErrorState(
                            message = "读取项目失败",
                            onRetry = { retryClicked = true },
                        )
                    }
                }
            }
        }
    }

    /**
     * 真实 NodeDetailScreen 回归场景：notes 与 files 的自增 id 都为 1。
     * 修复前 LazyColumn 会因重复 key 立即崩溃。
     */
    @androidx.compose.runtime.Composable
    private fun NodeKeyCollisionHost() {
        val database = collisionDatabase ?: runBlocking { createCollisionDatabase() }.also {
            collisionDatabase = it
        }
        val viewModel = androidx.compose.runtime.remember(database) {
            val storage = FileStorage(File(cacheDir, "node-key-collision-files")).also {
                it.ensureDirectories()
            }
            val transactions = RoomTransactionRunner(database)
            val projectRepository = ProjectRepository(
                projectDao = database.projectDao(),
                nodeDao = database.nodeDao(),
                noteDao = database.noteDao(),
                fileDao = database.fileDao(),
                storage = storage,
                transactions = transactions,
                mutationGuard = DataMutationGuard(),
            )
            val fileRepository = FileRepository(
                fileDao = database.fileDao(),
                projectDao = database.projectDao(),
                nodeDao = database.nodeDao(),
                storage = storage,
                transactions = transactions,
                mutationGuard = DataMutationGuard(),
            )
            val importManager = FileImportManager(
                metadataResolver = FileMetadataResolver(this),
                fileRepository = fileRepository,
                scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
            )
            NodeDetailViewModel(
                savedStateHandle = SavedStateHandle(mapOf("nodeId" to 1L)),
                repository = projectRepository,
                fileRepository = fileRepository,
                importManager = importManager,
            )
        }
        ProjectTrackTheme {
            NodeDetailScreen(
                onBack = {},
                onEditNode = {},
                onAddNote = { _, _ -> },
                onEditNote = { _, _, _ -> },
                onOpenPreview = {},
                onDeleted = {},
                viewModel = viewModel,
            )
        }
    }

    private fun createCollisionDatabase(): ProjectTrackDatabase {
        val database = Room.inMemoryDatabaseBuilder(
            this,
            ProjectTrackDatabase::class.java,
        ).build()
        runBlocking {
            database.projectDao().insert(
                ProjectEntity(
                    id = 1L,
                    name = "回归测试项目",
                    description = "",
                    createdAt = 1_700_000_000_000L,
                    updatedAt = 1_700_000_000_000L,
                ),
            )
            database.nodeDao().insert(
                NodeEntity(
                    id = 1L,
                    projectId = 1L,
                    title = "回归测试节点",
                    description = "节点详情必须能同时显示记录和文件",
                    occurredAt = 1_700_000_000_000L,
                    createdAt = 1_700_000_000_000L,
                ),
            )
            database.noteDao().insert(
                NoteEntity(
                    id = 1L,
                    projectId = 1L,
                    nodeId = 1L,
                    content = "同 ID 记录与文件",
                    createdAt = 1_700_000_000_000L,
                    updatedAt = 1_700_000_000_000L,
                ),
            )
            database.fileDao().insert(
                FileEntity(
                    id = 1L,
                    projectId = 1L,
                    nodeId = 1L,
                    displayName = "collision.txt",
                    mimeType = "text/plain",
                    extension = "txt",
                    sizeBytes = 3L,
                    category = FileCategory.TEXT,
                    relativePath = "node-key-collision/collision.txt",
                    importedAt = 1_700_000_000_000L,
                ),
            )
        }
        return database
    }

    override fun onDestroy() {
        collisionDatabase?.close()
        collisionDatabase = null
        super.onDestroy()
    }

    companion object {
        const val EXTRA_NODE_KEY_COLLISION = "node_detail_key_collision"
    }
}
