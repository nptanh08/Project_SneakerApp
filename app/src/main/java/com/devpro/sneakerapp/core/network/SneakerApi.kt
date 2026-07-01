package com.devpro.sneakerapp.core.network

import com.devpro.sneakerapp.feature.home.data.model.Sneaker
import retrofit2.Response
import retrofit2.http.GET

interface SneakerApi {
    @GET("sneakers")
    suspend fun getSneakers(): Response<List<Sneaker>>
}