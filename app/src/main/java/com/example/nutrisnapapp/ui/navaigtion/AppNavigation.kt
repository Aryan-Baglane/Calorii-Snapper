package com.example.nutrisnapapp.ui.navaigtion




import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nutrisnapapp.Screen.AuthScreen
import com.example.nutrisnapapp.Screen.HomeScreen
import com.example.nutrisnapapp.Screen.MealDetailScreen
import com.example.nutrisnapapp.Screen.ProfileScreen
import com.example.nutrisnapapp.Screen.SplashScreen
import com.example.nutrisnapapp.data.repository.HomeViewModel

import com.google.firebase.auth.FirebaseAuth

// A simple sealed class to define routes, making the code cleaner and less error-prone.
sealed class AppScreen(val route: String) {
    object Premium : AppScreen("premium")
    object Settings : AppScreen("settings")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    // 1. Hoist the ViewModel here to share it across multiple screens.
    val homeViewModel: HomeViewModel = viewModel()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(navController = navController)
        }
        composable("auth") {
            AuthScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }
        composable("home") {
            HomeScreen(
                // Pass the shared ViewModel instance
                navController = navController,
                onNavigateToProfile = {
                    navController.navigate("profile")
                }
            )
        }
        composable("profile") {
            ProfileScreen(
                homeViewModel = homeViewModel, // Pass the shared ViewModel instance
                onSignOut = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate("auth") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
        composable(AppScreen.Premium.route) {
            PlaceholderScreen(text = "Premium Screen")
        }
        composable(AppScreen.Settings.route) {
            PlaceholderScreen(text = "Settings Screen")
        }

        // 2. Correctly define the route with a placeholder argument.
        composable(
            route = "mealDetail/{mealTitle}",
            arguments = listOf(navArgument("mealTitle") { type = NavType.StringType })
        ) { backStackEntry ->
            // 3. Retrieve the argument from the backStackEntry.
            val mealTitle = backStackEntry.arguments?.getString("mealTitle")

            // 4. Find the meal in the shared ViewModel using the retrieved title.
            val meal = homeViewModel.uiState.collectAsState().value.todaysMeals.find { it.food_item == mealTitle }

            // 5. Display the screen if the meal is found.
            if (meal != null) {
                MealDetailScreen(meal = meal, navController)
            } else {
                // Optional: A fallback screen in case the meal is not found.
                PlaceholderScreen(text = "Error: Meal not found.")
            }
        }
    }
}

@Composable
fun PlaceholderScreen(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, textAlign = TextAlign.Center)
    }
}