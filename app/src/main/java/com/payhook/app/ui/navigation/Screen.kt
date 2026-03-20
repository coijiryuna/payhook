package com.payhook.app.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object WebhookList : Screen("webhooks")
    data object AddWebhook : Screen("webhooks/add")
    data object EditWebhook : Screen("webhooks/edit/{webhookId}") {
        fun createRoute(webhookId: String) = "webhooks/edit/$webhookId"
    }
    data object ActivityLog : Screen("activity")
    data object ActivityDetail : Screen("activity/{logId}") {
        fun createRoute(logId: String) = "activity/$logId"
    }
    data object MonitoredApps : Screen("apps")
    data object Settings : Screen("settings")
    data object HowItWorks : Screen("how-it-works")
    data object UniqueAmount : Screen("unique-amount")
    data object Security : Screen("security")
    data object ServerSetup : Screen("server-setup")
    data object Scenarios : Screen("scenarios")
}
