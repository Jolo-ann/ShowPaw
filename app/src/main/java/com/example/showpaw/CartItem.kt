package com.example.showpaw.model

data class CartItem(
    val imageResId: Int,
    val name: String,
    val price: Double,
    var quantity: Int,
    var isSelected: Boolean = false
)
