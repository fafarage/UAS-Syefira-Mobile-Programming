package com.app.myvanity.data.model

data class Product(
    val id: String = "",
    val userId: String = "",
    val name: String = "Tanpa Nama", // Default value
    val category: String = "Umum",
    val expiryDate: Long = System.currentTimeMillis(),
    val photoUrl: String? = null,
    val status: String = "Aman"
)