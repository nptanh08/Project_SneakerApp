package com.devpro.sneakerapp.feature.cart.data.local

import androidx.room.*
import com.devpro.sneakerapp.feature.cart.data.model.CartItem
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items")
    fun getAllCartItems(): Flow<List<CartItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(item: CartItem)

    @Delete
    suspend fun delete(item: CartItem)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    @Query("SELECT * FROM cart_items")
    suspend fun getAllCartItemsNow(): List<CartItem>

    @Query("SELECT * FROM cart_items WHERE id = :id LIMIT 1")
    suspend fun getCartItemById(id: String): CartItem?

    @Query("DELETE FROM cart_items")
    suspend fun deleteAllCartItems()

}