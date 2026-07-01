package com.devpro.sneakerapp.feature.home.data.repository

import com.devpro.sneakerapp.core.network.NetworkResult
import com.devpro.sneakerapp.core.network.RetrofitClient
import com.devpro.sneakerapp.core.network.SneakerApi
import com.devpro.sneakerapp.feature.home.data.model.Sneaker

class SneakerRepository {
    private val api = RetrofitClient.instance.create(SneakerApi::class.java)

    suspend fun getSneaker(): NetworkResult<List<Sneaker>>{
        return try {
            val response = api.getSneakers()
            if (response.isSuccessful && response.body() != null){
                NetworkResult.Success(response.body()!!)
            } else{
                NetworkResult.Error(response.message())
            }
        } catch (e: Exception){
            NetworkResult.Error("Lỗi mạng: ${e.message}")
        }
    }
}