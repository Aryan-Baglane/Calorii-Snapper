package com.example.nutrisnapapp.data.repository




import android.graphics.Bitmap
import android.util.Log
import androidx.compose.ui.res.stringResource
import com.example.nutrisnapapp.R
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content

import com.example.nutrisnapapp.data.model.Meal


import kotlinx.serialization.json.Json






class GeminiRepository {

    // Configure the Gemini Pro Vision model
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash-latest", // Or "gemini-pro-vision"
        apiKey = "AIzaSyDtokeMd6FqMnukjfDFtbMO3CVbny1d0VM", // Securely access your API key
    )

    // A robust JSON parser that ignores unknown keys from the API response
    private val jsonParser = Json { isLenient = true; ignoreUnknownKeys = true }

    /**
     * Analyzes a meal image and returns structured nutritional information.
     */

    // ... (generativeModel and jsonParser are unchanged)

    suspend fun getNutritionalInfo(imageBitmap: Bitmap): Result<List<Meal>> {
        return try {
            // ✅ This prompt asks the AI for a SINGLE JSON OBJECT.
            val prompt = """
                Analyze the food in the image. Provide a detailed nutritional breakdown for the entire meal shown as a single item.

                Your response MUST be only a single, valid, minified JSON object. Do not use markdown or any text outside the JSON object.

                The JSON object must follow this exact structure. Note the structure for "ingredients":
                {
                  "food_item": "...",
                  "quantity": "...",
                  "calories": ...,
                  "summary": "...",
                  "ingredients": [{"name": "...", "info": "..."}, {"name": "...", "info": "..."}],
                  "macronutrient_info": "...",
                  "nutrition_facts": {
                    "serving_size": "...",
                    "calories": ...,
                    "total_fat_g": ...,
                    "saturated_fat_g": ...,
                    "trans_fat_g": ...,
                    "cholesterol_mg": ...,
                    "sodium_mg": ...,
                    "total_carbohydrate_g": ...,
                    "dietary_fiber_g": ...,
                    "total_sugars_g": ...,
                    "protein_g": ...
                  }
                }

                Example response for an image showing Chicken Curry and Rice:
                {"food_item":"Chicken Curry and Rice","quantity":"1 bowl","calories":550,"summary":"A popular South Asian dish, this meal combines tender chicken in a spiced tomato-based gravy with fluffy basmati rice. It's a balanced source of protein and carbohydrates.","ingredients":[{"name":"Chicken Breast","info":"Rich in lean protein for muscle repair"},{"name":"Basmati Rice","info":"Complex carbohydrate for sustained energy"},{"name":"Tomatoes","info":"Excellent source of Vitamin C and antioxidants"},{"name":"Onion","info":"Contains antioxidants and anti-inflammatory compounds"}],"macronutrient_info":"This meal is high in protein from chicken, which aids muscle repair. The carbohydrates from rice provide sustained energy. Fats are moderate, primarily from the cooking oils and spices.","nutrition_facts":{"serving_size":"1 bowl (approx 400g)","calories":550,"total_fat_g":20,"saturated_fat_g":5,"trans_fat_g":0,"cholesterol_mg":90,"sodium_mg":800,"total_carbohydrate_g":55,"dietary_fiber_g":6,"total_sugars_g":8,"protein_g":35}}

                If the image does not contain identifiable food, provide a default response with null or empty values for all fields.
            """.trimIndent()

            val inputContent = content {
                image(imageBitmap)
                text(prompt)
            }

            val response = generativeModel.generateContent(inputContent)
            val rawText = response.text ?: return Result.failure(Exception("API returned an empty response."))

            // ✅ This logic now correctly looks for a SINGLE JSON OBJECT, not an array.
            val startIndex = rawText.indexOfFirst { it == '{' }
            val endIndex = rawText.indexOfLast { it == '}' }

            if (startIndex == -1 || endIndex == -1) {
                // This error will be thrown if the AI doesn't return a valid object.
                return Result.failure(Exception("Could not find a valid JSON object in the API response."))
            }

            // Extract and parse the single object
            val jsonString = rawText.substring(startIndex, endIndex + 1)
            val singleMeal = jsonParser.decodeFromString<Meal>(jsonString)

            // Return it as a list with one item
            Result.success(listOf(singleMeal))

        } catch (e: Exception) {
            Result.failure(e)
        }

    }
}