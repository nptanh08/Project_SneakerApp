package com.devpro.sneakerapp.feature.checkout.data.model

data class Order (
    val orderId: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val address: String = "",
    val totalAmount: Double = 0.0,
    val shippingFee: Double = 0.0,
    val paymentMethod: String = "",
    val items: List<OrderItem> = emptyList(),
    val status: String = "PENDING",
    val createdAt: Long = System.currentTimeMillis()
)