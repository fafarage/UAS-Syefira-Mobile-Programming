package com.app.myvanity.presentation.home

import com.app.myvanity.data.model.Product

data class HomeState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)