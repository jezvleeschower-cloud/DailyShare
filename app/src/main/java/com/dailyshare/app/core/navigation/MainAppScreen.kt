package com.dailyshare.app.core.navigation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dailyshare.app.core.hardware.permissions.PermissionSettingsDialog
import com.dailyshare.app.core.hardware.permissions.hasPermission
import com.dailyshare.app.core.hardware.permissions.isPermanentlyDenied
import com.dailyshare.app.core.hardware.permissions.openAppSettings
import androidx.compose.foundation.layout.consumeWindowInsets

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
    val deepLinkRoute by sessionViewModel.pendingDeepLinkRoute.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var askedNotifications by rememberSaveable { mutableStateOf(false) }
    var showNotificationsSettingsDialog by rememberSaveable { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.isPermanentlyDenied(Manifest.permission.POST_NOTIFICATIONS)
        ) {
            showNotificationsSettingsDialog = true
        }
    }

    LaunchedEffect(Unit) {
        sessionViewModel.unauthorizedEvents.collect {
            navController.navigate(Screen.Welcome.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    // Request POST_NOTIFICATIONS in context once the user enters the authenticated tabs.
    LaunchedEffect(currentRoute) {
        if (currentRoute in mainTabRoutes && !askedNotifications &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !context.hasPermission(Manifest.permission.POST_NOTIFICATIONS)
        ) {
            askedNotifications = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(deepLinkRoute, currentRoute) {
        val route = deepLinkRoute ?: return@LaunchedEffect
        if (currentRoute != null && currentRoute != Screen.Welcome.route &&
            currentRoute != Screen.SignIn.route && currentRoute != Screen.CreateAccount.route
        ) {
            navController.navigate(route) {
                launchSingleTop = true
            }
            sessionViewModel.consumeDeepLinkRoute()
        }
    }

    if (showNotificationsSettingsDialog) {
        PermissionSettingsDialog(
            title = "Notificaciones desactivadas",
            message = "Activa el permiso de notificaciones en Ajustes para recibir avisos familiares y recordatorios.",
            onDismiss = { showNotificationsSettingsDialog = false },
            onOpenSettings = {
                showNotificationsSettingsDialog = false
                context.openAppSettings()
            }
        )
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
            // consumeWindowInsets stops nested Scaffolds (editor, group) from adding
            // the status/navigation bar padding a second time.
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        )
    }
}
