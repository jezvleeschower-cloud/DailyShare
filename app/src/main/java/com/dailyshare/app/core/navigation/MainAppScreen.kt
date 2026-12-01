package com.dailyshare.app.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

private val mainTabRoutes = setOf(
    Screen.Timeline.route,
    Screen.Calendar.route,
    Screen.FamilyHub.route,
    Screen.FamilyGroup.route
)

@Composable
fun MainAppScreen(
    sessionViewModel: AppSessionViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    LaunchedEffect(Unit) {
        sessionViewModel.unauthorizedEvents.collect {
            navController.navigate(Screen.Welcome.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (currentRoute in mainTabRoutes) {
                AppBottomNavigationBar(navController = navController)
            }
        }
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            startDestination = sessionViewModel.startDestination,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
