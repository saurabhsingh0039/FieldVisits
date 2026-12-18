package com.saurabharunima.fieldvisits.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.saurabharunima.fieldvisits.di.AppContainer
import com.saurabharunima.fieldvisits.ui.form.LogVisitScreen
import com.saurabharunima.fieldvisits.ui.form.LogVisitViewModel
import com.saurabharunima.fieldvisits.ui.list.TodayVisitsScreen
import com.saurabharunima.fieldvisits.ui.list.TodayVisitsViewModel

sealed class Screen(val route: String) {
    object List : Screen("list")
    object Form : Screen("form")
}

@Composable
fun FieldVisitsNavGraph(container: AppContainer) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.List.route) {
        composable(Screen.List.route) {
            val viewModel = TodayVisitsViewModel(container.visitRepository, container.visitApi)
            TodayVisitsScreen(
                viewModel = viewModel,
                onNavigateToForm = { navController.navigate(Screen.Form.route) }
            )
        }
        composable(Screen.Form.route) {
            val viewModel = LogVisitViewModel(container.visitRepository)
            LogVisitScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
