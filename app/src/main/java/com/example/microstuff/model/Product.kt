package com.example.microstuff.model

import androidx.annotation.DrawableRes

data class Product(
    val id: String,
    val barcode: String,
    val name: String,
    val cartName: String,
    val price: Int,
    var stock: Int,
    @DrawableRes val imageRes: Int
)