package com.projecttrack.app.ui.settings

import androidx.lifecycle.ViewModel
import com.projecttrack.app.data.preferences.AppPreferences
import com.projecttrack.app.data.preferences.AppPreferencesState
import com.projecttrack.app.data.preferences.AppTheme
import com.projecttrack.app.data.preferences.NodeTimeBasis
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(
    private val preferences: AppPreferences,
) : ViewModel() {
    val state: StateFlow<AppPreferencesState> = preferences.state

    fun selectTheme(theme: AppTheme) = preferences.setTheme(theme)

    fun selectTimeBasis(basis: NodeTimeBasis) = preferences.setTimeBasis(basis)
}
