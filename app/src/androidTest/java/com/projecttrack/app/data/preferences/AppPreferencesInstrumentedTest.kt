package com.projecttrack.app.data.preferences

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppPreferencesInstrumentedTest {

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Before
    @After
    fun clearPreferences() {
        context.getSharedPreferences(AppPreferences.PREFERENCES_NAME, android.content.Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun themeAndTimeBasisPersistAcrossNewInstances() {
        val first = AppPreferences(context)
        assertEquals(AppTheme.GREEN_WHITE, first.state.value.theme)
        assertEquals(NodeTimeBasis.CREATED, first.state.value.timeBasis)

        first.setTheme(AppTheme.MONOCHROME)
        first.setTimeBasis(NodeTimeBasis.MANUAL)

        // A new instance represents a new process reading the same persisted preferences.
        val second = AppPreferences(context)
        assertEquals(AppTheme.MONOCHROME, second.state.value.theme)
        assertEquals(NodeTimeBasis.MANUAL, second.state.value.timeBasis)
    }

    @Test
    fun selectingEachThemeUpdatesStateImmediately() {
        val preferences = AppPreferences(context)
        AppTheme.entries.forEach { theme ->
            preferences.setTheme(theme)
            assertEquals(theme, preferences.state.value.theme)
        }
        NodeTimeBasis.entries.forEach { basis ->
            preferences.setTimeBasis(basis)
            assertEquals(basis, preferences.state.value.timeBasis)
        }
    }
}
