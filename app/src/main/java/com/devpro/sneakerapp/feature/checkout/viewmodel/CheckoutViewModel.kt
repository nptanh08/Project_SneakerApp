package com.devpro.sneakerapp.feature.checkout.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sneakerapp.core.network.NetworkResult
import com.devpro.sneakerapp.feature.checkout.data.model.Order
import com.devpro.sneakerapp.feature.checkout.data.repository.OrderRepository
import kotlinx.coroutines.launch

class CheckoutViewModel : ViewModel() {
    val repository = OrderRepository()
    val _result = MutableLiveData<NetworkResult<String>>()
    val result: LiveData<NetworkResult<String>> = _result
    fun orderPlace(order: Order){
        _result.value = NetworkResult.Loading()
        viewModelScope.launch {
            try {
                val orderId = repository.placeOrder(order)
                _result.value = NetworkResult.Success(orderId)
            } catch (e: Exception){
                _result.value = NetworkResult.Error(e.message ?: "An error occurred")
            }
        }
    }
}