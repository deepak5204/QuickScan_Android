package com.example.quickscan.presentation.navigation

sealed class ScreenRoute(val route: String) {
    object Home : ScreenRoute("home")
    object Scanner : ScreenRoute("scanner")
    object History : ScreenRoute("history")
}