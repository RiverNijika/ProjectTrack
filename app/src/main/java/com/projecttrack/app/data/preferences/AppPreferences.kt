package com.projecttrack.app.data.preferences

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** 应用级整体主题。名称和持久化 ID 保持稳定，不得随显示语言变化。 */
enum class AppTheme(val storageId: String) {
    MONOCHROME("monochrome"),
    BLUE_WHITE("blue_white"),
    GREEN_WHITE("green_white"),
    ;

    companion object {
        val DEFAULT = GREEN_WHITE

        fun fromStorage(value: String?): AppTheme =
            entries.firstOrNull { it.storageId == value } ?: DEFAULT
    }
}

/** 时间线/当前状态采用的时间依据；切换只影响视图，不写回数据库。 */
enum class NodeTimeBasis(val storageId: String) {
    CREATED("created"),
    MANUAL("manual"),
    ;

    companion object {
        val DEFAULT = CREATED

        fun fromStorage(value: String?): NodeTimeBasis =
            entries.firstOrNull { it.storageId == value } ?: DEFAULT
    }
}

data class AppPreferencesState(
    val theme: AppTheme = AppTheme.DEFAULT,
    val timeBasis: NodeTimeBasis = NodeTimeBasis.DEFAULT,
)

/** SharedPreferences 持久化的应用级偏好；进程重建后恢复。 */
class AppPreferences(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(
        AppPreferencesState(
            theme = AppTheme.fromStorage(preferences.getString(KEY_THEME, null)),
            timeBasis = NodeTimeBasis.fromStorage(preferences.getString(KEY_TIME_BASIS, null)),
        ),
    )
    val state: StateFlow<AppPreferencesState> = _state.asStateFlow()

    fun setTheme(theme: AppTheme) {
        if (_state.value.theme == theme) return
        preferences.edit { putString(KEY_THEME, theme.storageId) }
        _state.update { it.copy(theme = theme) }
    }

    fun setTimeBasis(basis: NodeTimeBasis) {
        if (_state.value.timeBasis == basis) return
        preferences.edit { putString(KEY_TIME_BASIS, basis.storageId) }
        _state.update { it.copy(timeBasis = basis) }
    }

    companion object {
        const val PREFERENCES_NAME = "projecttrack_preferences"
        private const val KEY_THEME = "app_theme"
        private const val KEY_TIME_BASIS = "node_time_basis"
    }
}
