package com.example.nutrisnapapp.data.model



import android.net.Uri
import com.example.nutrisnapapp.data.repository.AuthRepository
import com.google.firebase.firestore.auth.User


private val authRepository = AuthRepository()
fun user() {
    val currentUser = authRepository.getCurrentUser()
}

data class UserData(
    val userName : String,
    val photoUrl : Uri
)

fun getUserData(authRepository: AuthRepository) : UserData {
    return UserData(
        userName = authRepository.getCurrentUser()?.displayName ?: "Unknown",
        photoUrl = authRepository.getCurrentUser()?.photoUrl ?: Uri.EMPTY

    )

}