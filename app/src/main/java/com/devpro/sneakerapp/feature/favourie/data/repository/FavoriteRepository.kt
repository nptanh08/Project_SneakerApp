package com.devpro.sneakerapp.feature.favourie.data.repository

import com.devpro.sneakerapp.feature.favourie.data.local.FavoriteDao
import com.devpro.sneakerapp.feature.favourie.data.model.FavoriteItem

class FavoriteRepository(private var favouriteDao: FavoriteDao) {
    val allFavorites = favouriteDao.getAllFavorites()

    suspend fun addFavourite(item: FavoriteItem) {
        favouriteDao.insertFavorite(item)
    }
    suspend fun removeFavourite(id: String) {
        favouriteDao.deleteFavorite(id)
    }
}