package com.devpro.sneakerapp.feature.home.data.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Sneaker(
    val id: String = "",
    val name: String = "",
    val brand: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val category: String = "",
    val rating: Double = 0.0,
    val stock: Int = 0,
    val sizes: String = "",
    val colors: String = "",
    @SerializedName("isPopular")
    val popular: Boolean = false
) : Serializable
