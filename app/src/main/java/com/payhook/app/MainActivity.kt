package com.payhook.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.payhook.app.ui.navigation.Screen
import com.payhook.app.ui.screens.*
import com.payhook.app.ui.theme.PayHookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PayHookTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PayHookNavigation()
                }
            }
        }
    }
}

@Composable
fun PayHookNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        // Home
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToWebhooks = { navController.navigate(Screen.WebhookList.route) },
                onNavigateToActivity = { navController.navigate(Screen.ActivityLog.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onActivityClick = { logId ->
                    navController.navigate(Screen.ActivityDetail.createRoute(logId))
                }
            )
        }

        // Webhook List
        composable(Screen.WebhookList.route) {
            WebhookListScreen(
                onNavigateBack = { navController.popBackStack() },
                onAddWebhook = { navController.navigate(Screen.AddWebhook.route) },
                onEditWebhook = { webhookId ->
                    navController.navigate(Screen.EditWebhook.createRoute(webhookId))
                }
            )
        }

        // Add Webhook
        composable(Screen.AddWebhook.route) {
            AddEditWebhookScreen(
                webhookId = null,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Edit Webhook
        composable(
            route = Screen.EditWebhook.route,
            arguments = listOf(navArgument("webhookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val webhookId = backStackEntry.arguments?.getString("webhookId")
            AddEditWebhookScreen(
                webhookId = webhookId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Activity Log
        composable(Screen.ActivityLog.route) {
            ActivityLogScreen(
                onNavigateBack = { navController.popBackStack() },
                onLogClick = { logId ->
                    navController.navigate(Screen.ActivityDetail.createRoute(logId))
                }
            )
        }

        // Activity Detail
        composable(
            route = Screen.ActivityDetail.route,
            arguments = listOf(navArgument("logId") { type = NavType.StringType })
        ) { backStackEntry ->
            val logId = backStackEntry.arguments?.getString("logId") ?: ""
            ActivityDetailScreen(
                logId = logId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Monitored Apps
        composable(Screen.MonitoredApps.route) {
            MonitoredAppsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Settings
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToApps = { navController.navigate(Screen.MonitoredApps.route) },
                onNavigateToHowItWorks = { navController.navigate(Screen.HowItWorks.route) },
                onNavigateToUniqueAmount = { navController.navigate(Screen.UniqueAmount.route) },
                onNavigateToSecurity = { navController.navigate(Screen.Security.route) },
                onNavigateToServerSetup = { navController.navigate(Screen.ServerSetup.route) },
                onNavigateToScenarios = { navController.navigate(Screen.Scenarios.route) }
            )
        }

        // Info Screens
        composable(Screen.HowItWorks.route) {
            InfoScreen(type = "how-it-works", onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.UniqueAmount.route) {
            InfoScreen(type = "unique-amount", onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Security.route) {
            InfoScreen(type = "security", onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.ServerSetup.route) {
            InfoScreen(type = "server-setup", onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Scenarios.route) {
            InfoScreen(type = "scenarios", onNavigateBack = { navController.popBackStack() })
        }

    }
}
