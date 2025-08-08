package com.example.nutrisnapapp.data.repository







import android.util.Log
import com.example.nutrisnapapp.data.model.Meal
import com.google.firebase.Firebase
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.database
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DatabaseRepository {

    // ✅ ADDED: A consistent tag for logging
    private val TAG = "DatabaseRepository"

    // Get the root reference of the Realtime Database
    private val db: FirebaseDatabase = Firebase.database

    /**
     * Saves a meal object to the database under the correct user and date.
     */
    suspend fun saveMeal(userId: String, meal: Meal): Result<Unit> {
        return try {
            val datePath = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val mealPath = "users/$userId/logs/$datePath"

            // ✅ ADDED: Log the save operation details
            Log.d(TAG, "saveMeal: Saving meal for userId='$userId' to path='$mealPath'")

            val mealId = db.getReference(mealPath).push().key!!
            db.getReference(mealPath).child(mealId).setValue(meal).await()

            // ✅ ADDED: Log success
            Log.i(TAG, "saveMeal: Meal saved successfully with ID='$mealId'")
            Result.success(Unit)
        } catch (e: Exception) {
            // ✅ UPDATED: More descriptive error log
            Log.e(TAG, "saveMeal: Failed to save meal for userId='$userId'. Error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Fetches all meals for a specific date.
     */
    suspend fun getDailyMeals(userId: String, date: String): Result<List<Meal>> {
        val path = "users/$userId/logs/$date"
        // ✅ ADDED: Log the fetch operation details
        Log.d(TAG, "getDailyMeals: Fetching for userId='$userId' from path='$path'")
        return try {
            val snapshot = db.getReference(path).get().await()

            if (!snapshot.exists()) {
                // ✅ ADDED: Log when no data is found for the given day
                Log.w(TAG, "getDailyMeals: No data found at path '$path'. Returning empty list.")
                return Result.success(emptyList())
            }

            val meals = snapshot.children.mapNotNull { it.getValue(Meal::class.java) }
            // ✅ ADDED: Log the number of meals successfully fetched
            Log.i(TAG, "getDailyMeals: Successfully fetched ${meals.size} meal(s).")
            Result.success(meals)
        } catch (e: Exception) {
            // ✅ UPDATED: More descriptive error log
            Log.e(TAG, "getDailyMeals: Failed to fetch meals for userId='$userId'. Error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Fetches meals within a specific date range for the analytics chart.
     * NOTE: This is the corrected implementation that iterates through each day.
     */
    suspend fun getMealsForDateRange(userId: String, startTimestamp: Long, endTimestamp: Long): Result<List<Meal>> {
        // ✅ ADDED: Log the date range query
        Log.d(TAG, "getMealsForDateRange: Fetching for userId='$userId' between $startTimestamp and $endTimestamp")
        return try {
            val path = "users/$userId/logs"
            val allMeals = mutableListOf<Meal>()

            val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = startTimestamp

            while (calendar.timeInMillis <= endTimestamp) {
                val datePath = dateFormatter.format(calendar.time)
                // ✅ ADDED: Log which specific day is being queried in the loop
                Log.d(TAG, "getMealsForDateRange: Querying date node '$datePath'")

                val dailySnapshot = db.getReference(path).child(datePath).get().await()

                dailySnapshot.children.forEach { mealSnapshot ->
                    mealSnapshot.getValue(Meal::class.java)?.let { meal ->
                        if (meal.timestamp in startTimestamp..endTimestamp) {
                            allMeals.add(meal)
                        }
                    }
                }
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }

            allMeals.sortBy { it.timestamp }
            // ✅ ADDED: Log the total number of meals found
            Log.i(TAG, "getMealsForDateRange: Found a total of ${allMeals.size} meal(s) in the given range.")
            Result.success(allMeals)
        } catch (e: Exception) {
            // ✅ UPDATED: More descriptive error log
            Log.e(TAG, "getMealsForDateRange: Failed to fetch meals for userId='$userId'. Error: ${e.message}", e)
            Result.failure(e)
        }
    }


    /**
     * Fetches the user's profile data (age, weight, goals, etc.).
     * Your existing logging here was already very good.
     */
    suspend fun getUserProfile(userId: String): Result<Map<String, Any>> {
        return try {
            val path = "users/$userId/profile"
            Log.d(TAG, "getUserProfile: Fetching from path: $path")
            val snapshot = db.getReference(path).get().await()

            if (!snapshot.exists()) {
                Log.w(TAG, "getUserProfile: No profile exists for user '$userId'. Returning empty map.")
                return Result.success(emptyMap())
            }

            @Suppress("UNCHECKED_CAST")
            val profileData = snapshot.value as? Map<String, Any> ?: emptyMap()

            Log.i(TAG, "getUserProfile: Successfully fetched profile for user '$userId'.")
            Result.success(profileData)
        } catch (e: Exception) {
            Log.e(TAG, "getUserProfile: Failed to fetch profile for user '$userId'. Error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Updates a single field in the user's profile.
     * Your existing logging here was also excellent.
     */
    suspend fun updateUserProfileField(userId: String, field: String, value: Any): Result<Unit> {
        return try {
            val path = "users/$userId/profile"
            Log.d(TAG, "updateUserProfileField: Path: $path, Field: '$field', Value: '$value'")

            db.getReference(path).child(field).setValue(value).await()

            Log.i(TAG, "updateUserProfileField: Successfully updated field '$field' for user '$userId'.")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "updateUserProfileField: Failed to update profile for user '$userId'. Error: ${e.message}", e)
            Result.failure(e)
        }
    }
}