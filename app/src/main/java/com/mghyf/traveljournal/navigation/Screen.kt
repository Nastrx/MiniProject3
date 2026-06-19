package com.mghyf.traveljournal.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Home : Screen("home")
    data object Form : Screen("form?journalId={journalId}") {
        fun createRoute(journalId: Long? = null): String = "form?journalId=${journalId ?: -1}"
    }
    data object Profile : Screen("profile")
}
