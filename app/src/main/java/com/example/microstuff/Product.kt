package com.example.microstuff

import androidx.annotation.DrawableRes

enum class StockStatus{TERSEDIA, MENIPIS, KRITIS, HABIS}

data class Product(val id: Int,
                   val name: String,
                   val sku: String,
                   val category: String,
                   val price: Int,
                   val stock: Int,
                   @DrawableRes val imageRes: Int? = null){
    val status: StockStatus get() = when {
            stock <= 0 -> StockStatus.HABIS
            stock <= 3 -> StockStatus.KRITIS
            stock <= 10 -> StockStatus.MENIPIS
            else -> StockStatus.TERSEDIA
    }
}