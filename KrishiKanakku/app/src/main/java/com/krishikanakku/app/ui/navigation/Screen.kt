package com.krishikanakku.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val titleMl: String, val icon: ImageVector? = null) {
    data object Home : Screen("home", "ഹോം", Icons.Rounded.Home)
    data object History : Screen("history", "രേഖകൾ", Icons.Rounded.History)
    data object Reports : Screen("reports", "റിപ്പോർട്ട്", Icons.Rounded.Assessment)
    data object Settings : Screen("settings", "ക്രമീകരണം", Icons.Rounded.Settings)

    // Crop specific screens
    data object Rubber : Screen("rubber", "റബ്ബർ")
    data object Pepper : Screen("pepper", "കുരുമുളക്")
    data object Coffee : Screen("coffee", "കാപ്പി")
    data object Monthly : Screen("monthly", "മാസക്കണക്ക്")
    data object Admin : Screen("admin", "അഡ്മിൻ")

    companion object {
        val bottomNavItems = listOf(Home, History, Reports, Settings)
    }
}
