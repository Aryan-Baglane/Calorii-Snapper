package com.example.nutrisnapapp.data.model





import com.google.firebase.database.IgnoreExtraProperties
import kotlinx.serialization.Serializable

@Serializable
@IgnoreExtraProperties
data class Meal(
    val food_item: String = "Unknown Food",
    val quantity: String = "1 serving",
    val calories: Int = 0,
    val summary: String = "No summary available.",
    val ingredients: List<IngredientInfo> = emptyList(),
    val nutrition_facts: NutritionFacts = NutritionFacts(),
    val timestamp: Long = System.currentTimeMillis()
) {
    // ✅ ADD THIS EMPTY CONSTRUCTOR FOR FIREBASE
    constructor() : this("Unknown Food", "1 serving", 0, "No summary", emptyList(), NutritionFacts(), 0L)
}

