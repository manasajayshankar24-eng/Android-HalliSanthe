package com.example.hallisanthe.model

data class Product(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val category: String = "",
    val sellerName: String = "",
    val sellerPhone: String = "",
    val imageUrl: String = "",
    val timestamp: Long = System.currentTimeMillis()
)