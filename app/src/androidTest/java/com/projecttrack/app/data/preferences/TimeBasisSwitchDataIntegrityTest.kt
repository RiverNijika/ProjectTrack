package com.projecttrack.app.data.preferences

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.projecttrack.app.data.DataMutationGuard
import com.projecttrack.app.data.file.FileStorage
import com.projecttrack.app.data.local.ProjectTrackDatabase
import com.projecttrack.app.data.repository.ProjectRepository
import com.projecttrack.app.data.repository.RoomTransactionRunner
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

/** 时间显示设置只影响读取规则，不得改写节点创建时间或手动时间。 */
@RunWith(AndroidJUnit4::class)
class TimeBasisSwitchDataIntegrityTest {

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val database = Room.inMemoryDatabaseBuilder(context, ProjectTrackDatabase::class.java).build()
    private val filesRoot = File(context.cacheDir, "time-basis-${UUID.randomUUID()}").apply { mkdirs() }
    private val repository = ProjectRepository(
        projectDao = database.projectDao(),
        nodeDao = database.nodeDao(),
        noteDao = database.noteDao(),
        fileDao = database.fileDao(),
        storage = FileStorage(filesRoot).also { it.ensureDirectories() },
        transactions = RoomTransactionRunner(database),
        mutationGuard = DataMutationGuard(),
    )

    @After
    fun tearDown() {
        database.close()
        filesRoot.deleteRecursively()
        context.getSharedPreferences(AppPreferences.PREFERENCES_NAME, android.content.Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun switchingDisplayBasisDoesNotMutateStoredNodeTimes() = runBlocking {
        val projectId = repository.createProject("时间显示测试", "")
        val nodeId = repository.createNode(
            projectId = projectId,
            title = "节点",
            description = "只改显示依据",
            occurredAt = 123_456L,
            occurredAtManuallySet = true,
        )
        val before = database.nodeDao().getById(nodeId)!!

        val preferences = AppPreferences(context)
        preferences.setTimeBasis(NodeTimeBasis.MANUAL)
        assertEquals(NodeTimeBasis.MANUAL, preferences.state.value.timeBasis)
        preferences.setTimeBasis(NodeTimeBasis.CREATED)
        assertEquals(NodeTimeBasis.CREATED, preferences.state.value.timeBasis)

        val after = database.nodeDao().getById(nodeId)!!
        assertEquals(before.createdAt, after.createdAt)
        assertEquals(before.occurredAt, after.occurredAt)
        assertEquals(before.occurredAtManuallySet, after.occurredAtManuallySet)
        assertEquals(before.title, after.title)
        assertEquals(before.description, after.description)
    }
}
