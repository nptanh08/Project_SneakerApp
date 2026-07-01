package com.devpro.sneakerapp.feature.cart.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sneakerapp.feature.cart.data.model.CartItem
import com.devpro.sneakerapp.feature.cart.data.repository.CartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CartViewModel(private val repository: CartRepository) : ViewModel() {
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())


    val cartItem: StateFlow<List<CartItem>> = _cartItems
    private val _total = MutableStateFlow(0.0)
    val total: StateFlow<Double> = _total
    init {
        viewModelScope.launch {
            repository.getItemCart().collect {
                _cartItems.value = it
                caculatorTotal(it)
            }
        }
    }

    private fun caculatorTotal(item: List<CartItem>) {
        var total = 0.0
        item.forEach {
            total+= (it.price * it.quantity)
        }
        _total.value = total
    }
    fun increaseQuantity(item: CartItem) {
        viewModelScope.launch {
            val updatedItem = item.copy(quantity = item.quantity + 1)
            repository.addToCart(updatedItem)
        }

    }
    fun removeFromCart(item: CartItem) {
        viewModelScope.launch {
            repository.removeFromCart(item)
        }
    }
    fun decreaseQuantity(item: CartItem) {
        viewModelScope.launch {
            if (item.quantity > 1){
                val updatedItem = item.copy(quantity = item.quantity - 1)
                repository.addToCart(updatedItem)
            } else{
                removeFromCart(item)
            }
        }
    }
}