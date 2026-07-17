package com.devpro.sneakerapp.feature.home.data.repository

import com.devpro.sneakerapp.core.network.NetworkResult
import com.devpro.sneakerapp.feature.home.data.model.Sneaker
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class SneakerRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val productsCollection = firestore.collection("products")

    suspend fun getSneaker(): NetworkResult<List<Sneaker>> {
        return try {
            val snapshot = productsCollection.whereGreaterThan("stock", 0).get().await()
            val sneakers = snapshot.toObjects(Sneaker::class.java)
            if (sneakers.isNotEmpty()) {
                NetworkResult.Success(sneakers)
            } else {
                NetworkResult.Error("Danh sách sản phẩm trống!")
            }
        } catch (e: Exception) {
            NetworkResult.Error("Lỗi tải dữ liệu: ${e.message}")
        }
    }
}