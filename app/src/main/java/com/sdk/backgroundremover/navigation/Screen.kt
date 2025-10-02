package com.sdk.backgroundremover.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Editor : Screen("editor/{imageUri}") {
        fun createRoute(imageUri: String) = "editor/$imageUri"
    }
    object History : Screen("history")
    object Settings : Screen("settings")
}