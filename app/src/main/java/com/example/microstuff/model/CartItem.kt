package com.example.microstuff.model

data class CartItem(
    val product: Product,
    var quantity: Int
) {
    val subtotal: Int
        get() = product.price * quantity
}