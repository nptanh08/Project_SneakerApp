package com.devpro.sneakerapp.feature.home.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sneakerapp.core.network.NetworkResult
import com.devpro.sneakerapp.feature.home.data.model.Sneaker
import com.devpro.sneakerapp.feature.home.data.repository.SneakerRepository
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val repository = SneakerRepository()
    private val _response = MutableLiveData<NetworkResult<List<Sneaker>>>()
    val response: LiveData<NetworkResult<List<Sneaker>>> = _response

    init {
        getSneaker()
    }

    private fun getSneaker() {
        viewModelScope.launch {
            _response.postValue(NetworkResult.Loading())
            val result = repository.getSneaker()
            _response.postValue(result)
        }
    }
}
