package com.dzianis.tzmarketbelcoopsoyuz.domain.repository

import com.google.firebase.auth.FirebaseAuth
import com.dzianis.tzmarketbelcoopsoyuz.domain.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    val currentUser get() = auth.currentUser

    suspend fun register(email: String, pass: String, name: String, surname: String, patronymic: String?): Result<Unit> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, pass).await()
            val uid = result.user?.uid ?: throw Exception("User ID is null")
            
            val profile = hashMapOf(
                "uid" to uid,
                "name" to name,
                "surname" to surname,
                "patronymic" to (patronymic ?: "")
            )
            firestore.collection("users").document(uid).set(profile).await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, pass: String): Result<Unit> {
        return try {
            auth.signInWithEmailAndPassword(email, pass).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        auth.signOut()
    }
}