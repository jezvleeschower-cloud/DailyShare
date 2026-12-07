package com.dailyshare.app.core.navigation

sealed class Screen(val route: String) {
    // Auth & Onboarding flow
    data object Welcome : Screen("welcome")
    data object SignIn : Screen("sign_in")
    data object AccountType : Screen("account_type")
    data object CreateAccount : Screen("create_account?role={role}") {
        fun createRoute(role: String = "FAMILY_ADMIN") = "create_account?role=$role"
    }
    data object CreateFamily : Screen("create_family")
    data object JoinFamily : Screen("join_family")
    data object Contact : Screen("contact")

    // Main App Tabs
    data object Timeline : Screen("timeline")
    data object Calendar : Screen("calendar")
    data object FamilyHub : Screen("family_hub")
    data object FamilyGroup : Screen("family_group")

    // Editors & Detail
    data object EntryEditor : Screen("entry_editor?isTask={isTask}&shared={shared}") {
        fun createRoute(isTask: Boolean = false, shared: Boolean = false) =
            "entry_editor?isTask=$isTask&shared=$shared"
    }
    data object EntryDetail : Screen("entry_detail/{entryId}") {
        fun createRoute(entryId: String) = "entry_detail/$entryId"
    }
}
