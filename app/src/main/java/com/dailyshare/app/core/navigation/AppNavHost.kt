package com.dailyshare.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.dailyshare.app.features.auth.presentation.screens.CreateAccountScreen
import com.dailyshare.app.features.auth.presentation.screens.SignInScreen
import com.dailyshare.app.features.auth.presentation.screens.WelcomeScreen
import com.dailyshare.app.features.calendar.presentation.screens.CalendarScreen
import com.dailyshare.app.features.contact.presentation.screens.ContactScreen
import com.dailyshare.app.features.entry_editor.presentation.screens.EntryEditorScreen
import com.dailyshare.app.features.family_group.presentation.screens.FamilyGroupScreen
import com.dailyshare.app.features.family_hub.presentation.screens.FamilyHubScreen
import com.dailyshare.app.features.onboarding.domain.entities.AccountRole
import com.dailyshare.app.features.onboarding.presentation.screens.AccountTypeScreen
import com.dailyshare.app.features.onboarding.presentation.screens.CreateFamilyScreen
import com.dailyshare.app.features.onboarding.presentation.screens.JoinFamilyScreen
import com.dailyshare.app.features.timeline.presentation.screens.EntryDetailScreen
import com.dailyshare.app.features.timeline.presentation.screens.TimelineScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String = Screen.Welcome.route,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onCreateAccount = { navController.navigate(Screen.AccountType.route) },
                onSignIn = { navController.navigate(Screen.SignIn.route) }
            )
        }
        composable(Screen.SignIn.route) {
            SignInScreen(
                onBack = { navController.popBackStack() },
                onSignedIn = { role ->
                    navController.navigate(AppSessionViewModel.destinationForRole(role)) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onJoinWithCode = {
                    navController.navigate(Screen.CreateAccount.createRoute(AccountRole.REGULAR_USER.name))
                },
                onCreateAccount = { navController.navigate(Screen.AccountType.route) }
            )
        }
        composable(Screen.AccountType.route) {
            AccountTypeScreen(
                onBack = { navController.popBackStack() },
                onContinue = { role ->
                    navController.navigate(Screen.CreateAccount.createRoute(role.name))
                }
            )
        }
        composable(
            route = Screen.CreateAccount.route,
            arguments = listOf(
                navArgument("role") {
                    type = NavType.StringType
                    defaultValue = AccountRole.FAMILY_ADMIN.name
                }
            )
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: AccountRole.FAMILY_ADMIN.name
            CreateAccountScreen(
                role = role,
                onBack = { navController.popBackStack() },
                onAccountCreated = {
                    val nextRoute = if (role == AccountRole.REGULAR_USER.name) {
                        Screen.JoinFamily.route
                    } else {
                        Screen.CreateFamily.route
                    }
                    navController.navigate(nextRoute)
                },
                onSignIn = { navController.navigate(Screen.SignIn.route) }
            )
        }
        composable(Screen.CreateFamily.route) {
            CreateFamilyScreen(
                onBack = { navController.popBackStack() },
                onFamilyCreated = {
                    navController.navigate(Screen.FamilyGroup.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.JoinFamily.route) {
            JoinFamilyScreen(
                onBack = { navController.popBackStack() },
                onJoinedOrSkipped = {
                    navController.navigate(Screen.Timeline.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Timeline.route) {
            TimelineScreen(
                onAddEntry = { navController.navigate(Screen.EntryEditor.createRoute(isTask = false)) },
                onEntryClick = { entryId -> navController.navigate(Screen.EntryDetail.createRoute(entryId)) },
                onLoggedOut = {
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = Screen.EntryDetail.route,
            arguments = listOf(navArgument("entryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getString("entryId").orEmpty()
            EntryDetailScreen(
                entryId = entryId,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Calendar.route) {
            CalendarScreen(
                onEntryClick = { entryId -> navController.navigate(Screen.EntryDetail.createRoute(entryId)) }
            )
        }
        composable(Screen.FamilyHub.route) {
            FamilyHubScreen(
                onAddEntry = { navController.navigate(Screen.EntryEditor.createRoute(isTask = false, shared = true)) },
                onAddTask = { navController.navigate(Screen.EntryEditor.createRoute(isTask = true, shared = true)) },
                onOpenFamilyGroup = {
                    navController.navigate(Screen.FamilyGroup.route) { launchSingleTop = true }
                },
                onEntryClick = { entryId -> navController.navigate(Screen.EntryDetail.createRoute(entryId)) }
            )
        }
        composable(Screen.FamilyGroup.route) {
            // Group is a bottom tab (and the root screen for admins): no back arrow,
            // popping it could leave an empty back stack.
            FamilyGroupScreen(
                onOpenContact = { navController.navigate(Screen.Contact.route) },
                onLoggedOut = {
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Contact.route) {
            ContactScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.EntryEditor.route,
            arguments = listOf(
                navArgument("isTask") { type = NavType.BoolType; defaultValue = false },
                navArgument("shared") { type = NavType.BoolType; defaultValue = false }
            )
        ) { backStackEntry ->
            val isTask = backStackEntry.arguments?.getBoolean("isTask") ?: false
            val shared = backStackEntry.arguments?.getBoolean("shared") ?: false
            EntryEditorScreen(
                isTaskMode = isTask,
                shareWithFamily = shared,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}