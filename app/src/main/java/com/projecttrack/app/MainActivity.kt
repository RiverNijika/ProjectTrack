package com.projecttrack.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.projecttrack.app.ui.ProjectTrackApp
import com.projecttrack.app.ui.theme.ProjectTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val app = application as ProjectTrackApplication
        setContent {
            val preferences by app.container.preferences.state.collectAsStateWithLifecycle()
            ProjectTrackTheme(theme = preferences.theme) {
                ProjectTrackApp()
            }
        }
    }
}
