package com.dailyshare.app.core.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Diversity3
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

private data class BottomNavItem(
    val label: String,
    val route: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

private val leftItems = listOf(
    BottomNavItem("Inicio", Screen.Timeline.route, Icons.Outlined.Home, Icons.Filled.Home),
    BottomNavItem("Calendario", Screen.Calendar.route, Icons.Outlined.CalendarMonth, Icons.Filled.CalendarMonth)
)

private val rightItems = listOf(
    BottomNavItem("Familia", Screen.FamilyHub.route, Icons.Outlined.Diversity3, Icons.Filled.Diversity3),
    BottomNavItem("Grupo", Screen.FamilyGroup.route, Icons.Outlined.Person, Icons.Filled.Person)
)

/** Instagram-like tab bar: icon-only, filled icon when selected, "create" in the middle. */
@Composable
fun AppBottomNavigationBar(navController: NavController) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onBackground,
        unselectedIconColor = MaterialTheme.colorScheme.onBackground,
        indicatorColor = Color.Transparent
    )

    fun navigateToTab(route: String) {
        if (currentRoute == route) return
        // The root tab depends on the role (Timeline for members, Group for admins),
        // so pop up to whichever tab is actually at the bottom of the back stack.
        val tabRoutes = (leftItems + rightItems).map { it.route }
        val presentTabs = tabRoutes.filter { tab ->
            runCatching { navController.getBackStackEntry(tab) }.isSuccess
        }
        val anchor = presentTabs.firstOrNull { it != currentRoute } ?: currentRoute ?: Screen.Timeline.route
        navController.navigate(route) {
            popUpTo(anchor) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.background,
            tonalElevation = 0.dp
        ) {
            leftItems.forEach { item ->
                TabItem(item, selected = currentRoute == item.route, colors = itemColors) { navigateToTab(item.route) }
            }
            NavigationBarItem(
                selected = false,
                onClick = { navController.navigate(Screen.EntryEditor.createRoute(isTask = false)) },
                icon = {
                    Icon(Icons.Outlined.AddBox, contentDescription = "Nueva publicación", modifier = Modifier.size(28.dp))
                },
                colors = itemColors
            )
            rightItems.forEach { item ->
                TabItem(item, selected = currentRoute == item.route, colors = itemColors) { navigateToTab(item.route) }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.TabItem(
    item: BottomNavItem,
    selected: Boolean,
    colors: androidx.compose.material3.NavigationBarItemColors,
    onClick: () -> Unit
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                imageVector = if (selected) item.selectedIcon else item.icon,
                contentDescription = item.label,
                modifier = Modifier.size(27.dp)
            )
        },
        alwaysShowLabel = false,
        colors = colors
    )
}
