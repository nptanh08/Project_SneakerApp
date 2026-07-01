package com.devpro.sneakerapp.feature.cart.data.repository

import com.devpro.sneakerapp.feature.cart.data.local.CartDao
import com.devpro.sneakerapp.feature.cart.data.model.CartItem
import kotlinx.coroutines.flow.Flow

class CartRepository(private val cartDao: CartDao) {
    fun getItemCart(): Flow<List<CartItem>> {
        return cartDao.getAllCartItems()
    }

    suspend fun addToCart(item: CartItem) {
        cartDao.insertOrUpdate(item)
    }

    suspend fun removeFromCart(item: CartItem) {
        cartDao.delete(item)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }
}
