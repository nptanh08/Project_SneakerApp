package com.devpro.sneakerapp.feature.auth.data.repository

import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.feature.profile.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
// dki tk
    suspend fun registerUser(email: String, pass: String, name: String, phone: String) {
        val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
        val userID = authResult.user?.uid ?: throw Exception("Không lấy được userID")
        val role = "USER"
        val userProfile = UserProfile(
            uid = userID,
            fullName = name,
            email = email,
            phone = phone,
            avatarUrl = "",
            role = role
        )
        firestore.collection(Constants.COLLECTION_USERS)
            .document(userID)
            .set(userProfile)
            .await()
    }
// đn
    suspend fun loginUser(email: String, pass: String): String {
        val authResult = auth.signInWithEmailAndPassword(email, pass).await()
        val userId = authResult.user?.uid ?: throw Exception("Đăng nhập thất bại")

        val documentSnapshot = firestore.collection(Constants.COLLECTION_USERS).document(userId).get().await()
        return documentSnapshot.getString("role") ?: "USER"
    }
}