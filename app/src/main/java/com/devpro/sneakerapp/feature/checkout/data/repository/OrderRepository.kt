package com.devpro.sneakerapp.feature.checkout.data.repository

import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.feature.checkout.data.model.Order
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class OrderRepository {
    private val fireStore = FirebaseFirestore.getInstance()
    suspend fun placeOrder(order: Order): String {
        val documentRef = fireStore.collection(Constants.COLLECTION_ORDERS).document()
        val orderID = order.copy(orderId = documentRef.id)
        documentRef.set(orderID).await()
        return documentRef.id
    }
}