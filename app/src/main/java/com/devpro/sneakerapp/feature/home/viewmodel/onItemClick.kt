package com.devpro.sneakerapp.feature.home.viewmodel

import com.devpro.sneakerapp.feature.home.data.model.Sneaker

interface onItemClick {
    fun onClickFavorite(sneaker: Sneaker)
    fun onClickAddCart(sneaker: Sneaker)

}