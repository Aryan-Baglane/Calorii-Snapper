package com.example.nutrisnapapp.ui.navaigtion



sealed class Screen(val route: String){
    object SplashScreen : Screen("splash_screen")
    object AuthScreen : Screen("auth_screen")
    object HomeScreen : Screen("home_screen")
    object ProfileScreen : Screen("profile")
    object MealDetailScreen : Screen("meal")

}
sealed class navigationScreen(val route: String){
    object  Home : navigationScreen("home")
    object Profile : navigationScreen("profile")
    object Premium : navigationScreen("premium")
    object Settings : navigationScreen("settings")

}