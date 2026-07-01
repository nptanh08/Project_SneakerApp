package com.devpro.sneakerapp.feature.cart.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey
    val id: String,
    val name: String,
    val brand: String,
    val imageUrl: String,
    val size: String,
    val price: Double,
    var quantity: Int
)