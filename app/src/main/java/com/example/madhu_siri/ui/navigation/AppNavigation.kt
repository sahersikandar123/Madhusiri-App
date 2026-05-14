package com.example.madhu_siri.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.madhu_siri.ui.screens.AuthScreen
import com.example.madhu_siri.ui.screens.BeeHealthScreen
import com.example.madhu_siri.ui.screens.DashboardScreen
import com.example.madhu_siri.ui.screens.HiveMapScreen
import com.example.madhu_siri.ui.screens.SplashScreen
import com.example.madhu_siri.ui.screens.SprayAlertScreen
import com.example.madhu_siri.ui.screens.TipsScreen
import com.example.madhu_siri.ui.navigation.Routes

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute in setOf(
        Routes.Dashboard,
        Routes.SprayAlert,
        Routes.HiveMap,
        Routes.BeeHealth,
        Routes.Tips
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Splash,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Routes.Splash) { SplashScreen(navController) }
            composable(Routes.Auth) { AuthScreen(navController) }
            composable(Routes.Dashboard) { DashboardScreen(navController) }
            composable(Routes.SprayAlert) { SprayAlertScreen(navController) }
            composable(Routes.HiveMap) { HiveMapScreen(navController) }
            composable(Routes.BeeHealth) { BeeHealthScreen(navController) }
            composable(Routes.Tips) { TipsScreen(navController) }
        }
    }
}

