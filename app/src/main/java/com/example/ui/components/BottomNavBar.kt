package com.example.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.navigation.AdhkarRoute
import com.example.navigation.DashboardRoute
import com.example.navigation.SettingsRoute
import com.example.navigation.StatsRoute
import com.example.navigation.TasbihRoute

data class BottomNavItem(
    val route: Any,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

val bottomNavItems = listOf(
    BottomNavItem(
        route = DashboardRoute,
        label = "الرئيسية",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_dashboard"
    ),
    BottomNavItem(
        route = TasbihRoute,
        label = "المسبحة",
        selectedIcon = Icons.Filled.RadioButtonChecked,
        unselectedIcon = Icons.Outlined.RadioButtonChecked,
        testTag = "nav_tasbih"
    ),
    BottomNavItem(
        route = AdhkarRoute,
        label = "الأذكار",
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_adhkar"
    ),
    BottomNavItem(
        route = StatsRoute,
        label = "الإحصائيات",
        selectedIcon = Icons.Filled.BarChart,
        unselectedIcon = Icons.Outlined.BarChart,
        testTag = "nav_stats"
    ),
    BottomNavItem(
        route = SettingsRoute,
        label = "الإعدادات",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
)

@Composable
fun TasbihBottomNavBar(
    currentRouteName: String?,
    onNavigate: (Any) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        bottomNavItems.forEach { item ->
            val routeSimple = item.route::class.qualifiedName
            val isSelected = currentRouteName == routeSimple ||
                (item.route == AdhkarRoute && (
                    currentRouteName?.contains("AdhkarCategoryRoute") == true ||
                    currentRouteName?.contains("SmartListsRoute") == true
                )) ||
                (item.route == SettingsRoute && (
                    currentRouteName?.contains("RemindersRoute") == true ||
                    currentRouteName?.contains("AboutRoute") == true
                ))

            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(item.route) },
                modifier = Modifier.testTag(item.testTag),
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
