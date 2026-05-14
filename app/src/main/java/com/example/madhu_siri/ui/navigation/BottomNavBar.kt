package com.example.madhu_siri.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

data class BottomNavItem(
    val route: String,
    val label: String,
    val iconEmoji: String
)

@Composable
fun BottomNavBar(navController: NavController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val items = listOf(
        BottomNavItem(Routes.Dashboard, "Dashboard", "🏡"),
        BottomNavItem(Routes.SprayAlert, "Spray Alert", "🧴"),
        BottomNavItem(Routes.HiveMap, "Hive Map", "🗺️"),
        BottomNavItem(Routes.BeeHealth, "Bee Health", "🐝"),
        BottomNavItem(Routes.Tips, "Tips", "🌿")
    )

    NavigationBar(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route

            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (!selected) {
                        navController.navigate(item.route) {
                            launchSingleTop = true
                        }
                    }
                },
                icon = {
                    Text(
                        text = item.iconEmoji,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                label = { Text(text = item.label, maxLines = 1, fontWeight = FontWeight.Medium) },
                alwaysShowLabel = true
            )
        }
    }
}

