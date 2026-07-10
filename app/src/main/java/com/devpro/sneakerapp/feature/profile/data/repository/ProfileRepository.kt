package com.devpro.sneakerapp.feature.profile.data.repository

import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.feature.profile.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await


class ProfileRepository {
    private var auth = FirebaseAuth.getInstance()
    private var firestore = FirebaseFirestore.getInstance()

    suspend fun getProfile(): UserProfile? {
        val uid = auth.currentUser?.uid ?: return null
        val snapshot = firestore.collection(Constants.COLLECTION_USERS)
            .document(uid)
            .get()
            .await()
        return snapshot.toObject(UserProfile::class.java)
    }

    suspend fun updateProfile(fullName: String, phone: String, address: String) {
        val uid = auth.currentUser?.uid ?: throw Exception("Chưa đăng nhập!")
        val update = mapOf(
            "fullName" to fullName,
            "phone" to phone,
            "address" to address,
            "updatedAt" to System.currentTimeMillis()
        )
        firestore.collection(Constants.COLLECTION_USERS)
            .document(uid)
            .update(update)
            .await()

    }
}