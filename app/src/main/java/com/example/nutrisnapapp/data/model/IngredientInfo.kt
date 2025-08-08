package com.example.nutrisnapapp.data.model





import kotlinx.serialization.Serializable

@Serializable
data class IngredientInfo(
    val name: String = "",
    val info: String = ""
) {
    // ✅ ADD THIS EMPTY CONSTRUCTOR FOR FIREBASE
    constructor() : this("", "")
}