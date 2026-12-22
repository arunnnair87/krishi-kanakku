package com.krishikanakku.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.krishikanakku.app.data.preferences.UserSettings
import com.krishikanakku.app.ui.navigation.KrishiNavGraph
import com.krishikanakku.app.ui.theme.KrishiKanakkuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as KrishiKanakkuApp

        setContent {
            val settings by app.settingsDataStore.settingsFlow.collectAsState(initial = UserSettings())
            val useDarkTheme = settings.darkMode || isSystemInDarkTheme()
            KrishiKanakkuTheme(darkTheme = useDarkTheme) {
                KrishiNavGraph(app = app)
            }
        }
    }
}
