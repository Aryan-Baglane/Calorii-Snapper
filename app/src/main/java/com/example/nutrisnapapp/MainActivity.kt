package com.example.nutrisnapapp

import com.example.nutrisnapapp.ui.theme.NutriSnapAppTheme


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels // 1. Use this import
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
// import androidx.hilt.navigation.compose.hiltViewModel // 2. Remove this import
import androidx.navigation.compose.rememberNavController
import com.example.nutrisnapapp.Screen.HomeScreen
import com.example.nutrisnapapp.Screen.ProfileScreen

import com.example.nutrisnapapp.Screen.SplashScreen
import com.example.nutrisnapapp.data.repository.SplashViewModel
import com.example.nutrisnapapp.ui.navaigtion.AppNavigation

import com.example.nutrisnapapp.ui.theme.NutriSnapAppTheme
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // 3. Change to the standard `viewModels()` delegate.
    //    Hilt automatically makes this work for injection.
    private val splashViewModel: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen().setKeepOnScreenCondition {
            // This is now correctly initialized and accessible here
            !splashViewModel.isLoading.value
        }
        setContent {
            NutriSnapAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    AppNavigation()



                }
            }
        }
    }
}