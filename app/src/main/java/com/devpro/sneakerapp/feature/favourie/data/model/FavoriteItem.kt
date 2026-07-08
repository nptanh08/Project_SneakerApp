package com.devpro.sneakerapp.feature.favourie.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.devpro.sneakerapp.feature.home.data.model.Sneaker

@Entity(tableName = "favorite_items")
data class FavoriteItem(
    @PrimaryKey val favoriteId: String,
    @Embedded val sneaker: Sneaker
)