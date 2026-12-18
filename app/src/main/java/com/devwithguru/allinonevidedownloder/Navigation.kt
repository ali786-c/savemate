package com.devwithguru.allinonevidedownloder

// ─────────────────────────────────────────────────────────────
//  Central Navigation Definition
//  Add new screens here — everything else picks them up automatically.
// ─────────────────────────────────────────────────────────────

/**
 * Sealed class representing every top-level destination in the app.
 * Each screen has:
 *  - [tabIndex]  : index used by the bottom NavigationBar (null = not in bottom nav)
 *  - [route]     : unique string identifier used for logging / future NavHost migration
 */
sealed class Screen(val tabIndex: Int?, val route: String) {
    object Home      : Screen(tabIndex = 0, route = "home")
    object Downloads : Screen(tabIndex = 1, route = "downloads")
    object Settings  : Screen(tabIndex = 2, route = "settings")
}

val bottomNavScreens: List<Screen> = listOf(
    Screen.Home,
    Screen.Downloads,
    Screen.Settings
)
