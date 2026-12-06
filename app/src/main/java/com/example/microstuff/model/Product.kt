package com.example.microstuff.model

import androidx.annotation.DrawableRes
import com.example.microstuff.StockStatus

data class Product(
    val id: String,
    val barcode: String,
    val name: String,
    val cartName: String = name,
    val price: Int,
    var stock: Int,
    @DrawableRes val imageRes: Int = 0,
    val category: String = "Lainnya",
    val unit: String = "Pcs / Bungkus",
    val costPrice: Int = 5,
    val lowStockThreshold: Int = 5,
    val isActive: Boolean = true
) {
    val status: StockStatus get() = when {
        stock <= 0 -> StockStatus.HABIS
        stock <= lowStockThreshold / 2 -> StockStatus.KRITIS
        stock <= lowStockThreshold -> StockStatus.MENIPIS
        else -> StockStatus.TERSEDIA
    }
}
