package com.example.nutrisnapapp.data.repository



import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutrisnapapp.ui.navaigtion.Screen
import dagger.hilt.android.lifecycle.HiltViewModel // 1. Add this import
import kotlinx.coroutines.flow.first // 2. Import 'first()' for a cleaner approach
import kotlinx.coroutines.launch
import javax.inject.Inject

// 3. Add this required annotation for Hilt
@HiltViewModel
class SplashViewModel @Inject constructor(
    private val repository: DataStoreRepository
) : ViewModel() {

    // 4. Expose the public state as non-mutable State<T> for better UDF
    private val _isLoading = mutableStateOf(true)
    val isLoading: State<Boolean> = _isLoading

    private val _startDestination = mutableStateOf(Screen.AuthScreen.route)
    val startDestination: State<String> = _startDestination

    init {
        viewModelScope.launch {
            // 5. Use .first() to get the one-time value instead of collecting indefinitely.
            //    This ensures the coroutine completes and code after it can run.
            val onBoardingCompleted = repository.readOnBoardingState().first()
            if (onBoardingCompleted) {
                // 6. Use the route from your Screen object to avoid "magic strings"
                _startDestination.value = Screen.HomeScreen.route
            } else {
                _startDestination.value = Screen.AuthScreen.route
            }
            // Now this line is reachable and will hide the splash screen.
            _isLoading.value = false
        }
    }
}