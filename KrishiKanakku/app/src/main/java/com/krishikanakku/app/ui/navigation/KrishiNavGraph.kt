package com.krishikanakku.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.krishikanakku.app.KrishiKanakkuApp
import com.krishikanakku.app.data.model.CropType
import com.krishikanakku.app.ui.screens.AdminScreen
import com.krishikanakku.app.ui.screens.CoffeeScreen
import com.krishikanakku.app.ui.screens.HistoryScreen
import com.krishikanakku.app.ui.screens.HomeScreen
import com.krishikanakku.app.ui.screens.MonthlyScreen
import com.krishikanakku.app.ui.screens.PepperScreen
import com.krishikanakku.app.ui.screens.ReportsScreen
import com.krishikanakku.app.ui.screens.RubberScreen
import com.krishikanakku.app.ui.screens.SettingsScreen
import com.krishikanakku.app.viewmodel.AdminViewModel
import com.krishikanakku.app.viewmodel.CoffeeViewModel
import com.krishikanakku.app.viewmodel.HistoryViewModel
import com.krishikanakku.app.viewmodel.HomeViewModel
import com.krishikanakku.app.viewmodel.KrishiViewModelFactory
import com.krishikanakku.app.viewmodel.MonthlyViewModel
import com.krishikanakku.app.viewmodel.PepperViewModel
import com.krishikanakku.app.viewmodel.ReportsViewModel
import com.krishikanakku.app.viewmodel.RubberViewModel
import com.krishikanakku.app.viewmodel.SettingsViewModel

@Composable
fun KrishiNavGraph(app: KrishiKanakkuApp) {
    val navController = rememberNavController()
    val factory = KrishiViewModelFactory(app.repository, app.settingsDataStore)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = Screen.bottomNavItems.any { it.route == currentRoute }

    // Safe back: always returns cleanly to Home if back stack is empty
    val safeBack: () -> Unit = {
        val popped = navController.popBackStack()
        if (!popped) {
            navController.navigate(Screen.Home.route) {
                popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                launchSingleTop = true
            }
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    Screen.bottomNavItems.forEach { screen ->
                        val selected = currentRoute == screen.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(screen.route) },
                            icon = {
                                screen.icon?.let {
                                    Icon(imageVector = it, contentDescription = screen.titleMl)
                                }
                            },
                            label = { Text(screen.titleMl) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                val vm: HomeViewModel = viewModel(factory = factory)
                HomeScreen(
                    viewModel = vm,
                    onOpenCrop = { crop ->
                        val route = when (crop) {
                            CropType.RUBBER -> Screen.Rubber.route
                            CropType.PEPPER -> Screen.Pepper.route
                            CropType.COFFEE -> Screen.Coffee.route
                        }
                        navController.navigate(route) { launchSingleTop = true }
                    },
                    onOpenMonthly = { navController.navigate(Screen.Monthly.route) { launchSingleTop = true } }
                )
            }
            composable(Screen.Rubber.route) {
                val vm: RubberViewModel = viewModel(factory = factory)
                RubberScreen(viewModel = vm, onBack = safeBack)
            }
            composable(Screen.Pepper.route) {
                val vm: PepperViewModel = viewModel(factory = factory)
                PepperScreen(viewModel = vm, onBack = safeBack)
            }
            composable(Screen.Coffee.route) {
                val vm: CoffeeViewModel = viewModel(factory = factory)
                CoffeeScreen(viewModel = vm, onBack = safeBack)
            }
            composable(Screen.Monthly.route) {
                val vm: MonthlyViewModel = viewModel(factory = factory)
                MonthlyScreen(viewModel = vm, onBack = safeBack)
            }
            composable(Screen.History.route) {
                val vm: HistoryViewModel = viewModel(factory = factory)
                HistoryScreen(viewModel = vm)
            }
            composable(Screen.Reports.route) {
                val vm: ReportsViewModel = viewModel(factory = factory)
                ReportsScreen(viewModel = vm)
            }
            composable(Screen.Settings.route) {
                val vm: SettingsViewModel = viewModel(factory = factory)
                SettingsScreen(
                    viewModel = vm,
                    onOpenAdmin = { navController.navigate(Screen.Admin.route) { launchSingleTop = true } }
                )
            }
            composable(Screen.Admin.route) {
                val vm: AdminViewModel = viewModel(factory = factory)
                AdminScreen(viewModel = vm, onBack = safeBack)
            }
        }
    }
}
