package com.devpro.sneakerapp.feature.checkout.data.model

data class OrderItem(
    val productId: String = "",
    val name: String = "",
    val brand: String = "",
    val size: String = "",
    val imageUrl: String = "",
    val price: Double = 0.0,
    val quantity: Int = 0
)