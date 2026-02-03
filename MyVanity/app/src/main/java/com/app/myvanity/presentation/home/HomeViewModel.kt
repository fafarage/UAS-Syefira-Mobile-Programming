package com.app.myvanity.presentation.home

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.myvanity.data.model.Product
import com.app.myvanity.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val repository = ProductRepository()

    private val _state = MutableStateFlow(HomeState())
    val state = _state.asStateFlow()

    // DATA CADANGAN (Master Data)
    private var fullList = listOf<Product>()

    // State untuk Pencarian & Filter
    var searchQuery = mutableStateOf("")
    var selectedCategory = mutableStateOf("Semua") // Default: Semua

    fun getProducts(userId: String) {
        _state.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            repository.getProducts(userId).collect { productList ->
                // 1. Simpan data asli ke cadangan
                fullList = productList

                // 2. Terapkan filter (jika user sedang mengetik search saat data update)
                applyFilter()
            }
        }
    }

    // FUNGSI PINTAR: Menggabungkan Search + Kategori
    fun onSearchChange(query: String) {
        searchQuery.value = query
        applyFilter()
    }

    fun onCategoryChange(category: String) {
        selectedCategory.value = category
        applyFilter()
    }

    private fun applyFilter() {
        val query = searchQuery.value.lowercase()
        val category = selectedCategory.value

        val filteredList = fullList.filter { product ->
            // Logika 1: Cek Nama (Search)
            val matchesSearch = product.name.lowercase().contains(query)

            // Logika 2: Cek Kategori
            val matchesCategory = if (category == "Semua") true else product.category == category

            // Gabungkan keduanya
            matchesSearch && matchesCategory
        }

        // Update UI dengan hasil filter
        _state.update {
            it.copy(
                products = filteredList,
                isLoading = false
            )
        }
    }

    fun deleteProduct(userId: String, productId: String) {
        viewModelScope.launch {
            try {
                repository.deleteProduct(userId, productId)
            } catch (e: Exception) {
                _state.update { it.copy(errorMessage = "Gagal hapus: ${e.message}") }
            }
        }
    }
}