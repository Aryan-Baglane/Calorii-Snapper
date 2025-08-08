package com.example.nutrisnapapp.data.model





import kotlinx.serialization.Serializable

@Serializable
data class NutritionFacts(
    val serving_size: String = "N/A",
    val calories: Int = 0,
    val total_fat_g: Double = 0.0,
    val saturated_fat_g: Double = 0.0,
    val trans_fat_g: Double = 0.0,
    val cholesterol_mg: Int = 0,
    val sodium_mg: Int = 0,
    val total_carbohydrate_g: Double = 0.0,
    val dietary_fiber_g: Double = 0.0,
    val total_sugars_g: Double = 0.0,
    val protein_g: Double = 0.0
) {
    // ✅ ADD THIS EMPTY CONSTRUCTOR FOR FIREBASE
    constructor() : this("N/A", 0, 0.0, 0.0, 0.0, 0, 0, 0.0, 0.0, 0.0, 0.0)
}