package com.example.nutrisnapapp.data





import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutrisnapapp.data.repository.AuthRepository
import com.example.nutrisnapapp.data.repository.DatabaseRepository
import com.example.nutrisnapapp.data.repository.GeminiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Represents the different states of the meal analysis and saving process
sealed class MealAnalysisState {
    data object Idle : MealAnalysisState()
    data object Loading : MealAnalysisState()
    data class Success(val message: String) : MealAnalysisState()
    data class Error(val message: String) : MealAnalysisState()
}

class MealEntryViewModel : ViewModel() {

    // Instantiate your repositories. In a larger app, you'd use Dependency Injection (Hilt).
    private val geminiRepository = GeminiRepository()
    private val databaseRepository = DatabaseRepository()
    private val authRepository = AuthRepository()


    // StateFlow to communicate the current state to the UI (e.g., Jetpack Compose screen)
    private val _analysisState = MutableStateFlow<MealAnalysisState>(MealAnalysisState.Idle)
    val analysisState = _analysisState.asStateFlow()

    /**
     * The main function that orchestrates the entire process.
     * It takes an image, sends it to Gemini, and saves the result to the database.
     */
    fun analyzeAndSaveMeal(imageBitmap: Bitmap) {
        viewModelScope.launch {
            // 1. Set state to Loading to show a progress indicator in the UI
            _analysisState.value = MealAnalysisState.Loading

            // 2. Get the current user's ID
            val userId = authRepository.getCurrentUser()
            if (userId == null) {
                _analysisState.value = MealAnalysisState.Error("User is not logged in.")
                return@launch
            }

            // 3. Call the Gemini API to get nutritional info
            val geminiResult = geminiRepository.getNutritionalInfo(imageBitmap)

            geminiResult.onSuccess { mealList ->
                // 4. If Gemini call is successful, save each meal to the database
                var allSaved = true
                mealList.forEach { meal ->
                    val saveResult = databaseRepository.saveMeal(userId.uid, meal)
                    if (saveResult.isFailure) {
                        allSaved = false
                    }
                }

                if (allSaved) {
                    _analysisState.value = MealAnalysisState.Success("Meal logged successfully!")
                } else {
                    _analysisState.value = MealAnalysisState.Error("Could not save all meal items.")
                }

            }.onFailure { exception ->
                // 5. If Gemini call fails, update the state with an error message
                _analysisState.value = MealAnalysisState.Error("AI Analysis Failed: ${exception.message}")
            }
        }
    }
}