package com.sachin.permissionlens.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.sachin.permissionlens.ui.screens.AppDetailScreen
import com.sachin.permissionlens.ui.screens.AppListScreen

import com.sachin.permissionlens.ui.screens.HomeScreen
import com.sachin.permissionlens.ui.screens.ScanningScreen
import com.sachin.permissionlens.ui.navigation.Home
import com.sachin.permissionlens.ui.navigation.Scanning
import com.sachin.permissionlens.ui.screens.PrivacySummaryScreen

@Composable
fun PermissionLensNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Home
    ) {
        composable<Home> {
            HomeScreen(
                onScanClick = {
                    navController.navigate(Scanning)
                }
            )
        }
        composable<Scanning> {
            ScanningScreen(
                onScanComplete = {
                    navController.navigate(AppList) {
                        popUpTo(Home) { inclusive = false }
                    }
                }
            )
        }
        composable<AppList> {
            AppListScreen(
                onAppClick = { packageName ->
                    navController.navigate(AppDetail(packageName))
                },
                onSummaryClick = {
                    navController.navigate(PrivacySummary)
                }
            )
        }
        composable<AppDetail> { backStackEntry ->
            val route: AppDetail = backStackEntry.toRoute()
            AppDetailScreen(
                packageName = route.packageName,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable<PrivacySummary> {
            PrivacySummaryScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
