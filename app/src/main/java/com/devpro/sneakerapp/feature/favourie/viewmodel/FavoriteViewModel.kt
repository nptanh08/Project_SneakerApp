package com.devpro.sneakerapp.feature.favourie.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.devpro.sneakerapp.core.database.AppDatabase
import com.devpro.sneakerapp.feature.favourie.data.model.FavoriteItem
import com.devpro.sneakerapp.feature.favourie.data.repository.FavoriteRepository
import kotlinx.coroutines.launch

class FavoriteViewModel(application: Application): AndroidViewModel(application) {
    private val repository: FavoriteRepository
    val allFavorites: LiveData<List<FavoriteItem>>
    init {
        val favoriteDao = AppDatabase.getDatabase(application).favoriteDao()
        repository = FavoriteRepository(favoriteDao)
        allFavorites = repository.allFavorites.asLiveData()
    }
    fun addFavorite(item: FavoriteItem) {
        viewModelScope.launch {
            repository.addFavourite(item)
        }
    }
    fun removeFavorite(id: String) {
        viewModelScope.launch {
            repository.removeFavourite(id)
        }
    }
}