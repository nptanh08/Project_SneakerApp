package com.devpro.sneakerapp.feature.cart.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.devpro.sneakerapp.feature.auth.data.repository.AuthRepository
import com.devpro.sneakerapp.feature.cart.data.repository.CartRepository

@Suppress("UNCHECKED_CAST")
class CartViewModelFactory(private val repository: CartRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CartViewModel::class.java)) {
            return CartViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}