package com.example.nutrisnapapp.data.repository

import kotlin.collections.forEach
import kotlin.text.get

// Updated package to reflect common structure

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutrisnapapp.Screen.ProfileField
import com.example.nutrisnapapp.data.model.Meal
import com.example.nutrisnapapp.data.repository.AuthRepository
import com.example.nutrisnapapp.data.repository.DatabaseRepository
import com.example.nutrisnapapp.data.repository.GeminiRepository

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// A single state class for the entire screen
data class HomeUiState(
    // User data
    val userName: String = "User",
    val userEmail : String? = "Email",
    val userPhotoUrl: String? = null,
    // Meal data
    val todaysMeals: List<Meal> = emptyList(),

    val totalCalories: Int = 0,
    val totalProtein: Int = 0,
    val totalCarbs: Int = 0,
    val totalFat: Int = 0,
    val calorieGoal: Int = 2200, // Provided a default value
    val mealDetails : String = "", // Default to empty
    // Profile fields
    val age: String = "0",
    val weight: String = "0 kg",
    val height: String = "0 cm",
    val targetBodyFat: String = "0%",
    val targetCarbsGoal: String = "0g",
    val targetProteinGoal: String = "0g",
    // Control states
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val showImageSourceDialog: Boolean = false
)

class HomeViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private val geminiRepository = GeminiRepository()
    private val databaseRepository = DatabaseRepository()

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadCurrentUser()
        fetchTodaysMeals()
        fetchUserProfile()
    }



    // --- User-related Logic ---
    private fun loadCurrentUser() {
        val firebaseUser: FirebaseUser? = authRepository.getCurrentUser()
        if (firebaseUser != null) {
            val name = firebaseUser.displayName ?: getDisplayNameFromEmail(firebaseUser.email)
            _uiState.update {
                it.copy(
                    userName = name,
                    userPhotoUrl = firebaseUser.photoUrl?.toString(),
                    userEmail = firebaseUser.email
                )
            }
        }
    }

    fun fetchUserProfile() {
        val user = Firebase.auth.currentUser ?: return
        viewModelScope.launch {
            val result = databaseRepository.getUserProfile(user.uid)
            result.onSuccess { userProfile ->
                _uiState.update {
                    it.copy(
                        calorieGoal = (userProfile["Target Kcal"] as? String)?.toIntOrNull() ?: it.calorieGoal,
                        age = userProfile["Age"] as? String ?: it.age,
                        weight = userProfile["Weight"] as? String ?: it.weight,
                        height = userProfile["Height"] as? String ?: it.height,
                        targetBodyFat = userProfile["Target Body Fat"] as? String ?: it.targetBodyFat,
                        targetCarbsGoal = userProfile["Target Carbs"] as? String ?: it.targetCarbsGoal,
                        targetProteinGoal = userProfile["Target Protein"] as? String ?: it.targetProteinGoal,
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(errorMessage = "Failed to load profile: ${e.message}") }
            }
        }
    }


    private fun getDisplayNameFromEmail(email: String?): String {
        return email?.split('@')?.get(0)?.replaceFirstChar { it.uppercase() } ?: "User"
    }

    fun updateHealthGoal(field: ProfileField) {
        val user = Firebase.auth.currentUser ?: return
        viewModelScope.launch {
            updateUiStateFromField(field)
            val result = databaseRepository.updateUserProfileField(user.uid, field.label, field.value)
            result.onFailure { e ->
                _uiState.update { it.copy(errorMessage = "Failed to save ${field.label}: ${e.message}") }
                fetchUserProfile()
            }
        }
    }

    private fun updateUiStateFromField(field: ProfileField) {
        _uiState.update { currentState ->
            when (field.label) {
                "Target Kcal" -> currentState.copy(calorieGoal = field.value.toIntOrNull() ?: currentState.calorieGoal)
                "Age" -> currentState.copy(age = field.value)
                "Weight" -> currentState.copy(weight = field.value)
                "Height" -> currentState.copy(height = field.value)
                "Target Body Fat" -> currentState.copy(targetBodyFat = field.value)
                "Target Carbs" -> currentState.copy(targetCarbsGoal = field.value)
                "Target Protein" -> currentState.copy(targetProteinGoal = field.value)
                else -> currentState
            }
        }
    }


    // --- Meal-related Logic ---
    fun fetchTodaysMeals() {
        val user = Firebase.auth.currentUser ?: return
        val datePath = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = databaseRepository.getDailyMeals(user.uid, datePath)
            result.onSuccess { meals ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        todaysMeals = meals,
                        totalCalories = meals.sumOf { m -> m.calories },
                        // ✅ UPDATED: Totals are now summed from the nested 'nutrition_facts' object
                        totalProtein = meals.sumOf { m -> (m.nutrition_facts.protein_g ?: 0.0).toInt() },
                        totalCarbs = meals.sumOf { m -> (m.nutrition_facts.total_carbohydrate_g ?: 0.0).toInt() },
                        totalFat = meals.sumOf { m -> (m.nutrition_facts.total_fat_g ?: 0.0).toInt() },
                        mealDetails = meals.joinToString(separator = ", ") { m -> m.food_item }
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun analyzeAndSaveMeal(bitmap: Bitmap) {
        val user = Firebase.auth.currentUser
        if (user == null) {
            _uiState.update { it.copy(errorMessage = "User not logged in.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, showImageSourceDialog = false) }

            val geminiResult = geminiRepository.getNutritionalInfo(bitmap)
            geminiResult.onSuccess { meals ->
                // The result from Gemini is a List<Meal>, usually with one item
                meals.forEach { meal ->
                    val saveResult = databaseRepository.saveMeal(user.uid, meal)
                    saveResult.onFailure { dbError ->
                        _uiState.update { it.copy(isLoading = false, errorMessage = "Failed to save meal: ${dbError.message}") }
                        // If one meal fails to save, we might want to stop or continue.
                        // For now, we'll just show an error and stop the UI loading state.
                        return@launch
                    }
                }
                // After all meals are saved successfully, refresh the day's meal list
                fetchTodaysMeals()
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = "Error analyzing meal: ${e.message}") }
            }
        }
    }

    // --- Dialog Control ---
    fun onAddMealClicked() {
        _uiState.update { it.copy(showImageSourceDialog = true) }
    }

    fun onDialogDismiss() {
        _uiState.update { it.copy(showImageSourceDialog = false) }
    }
}