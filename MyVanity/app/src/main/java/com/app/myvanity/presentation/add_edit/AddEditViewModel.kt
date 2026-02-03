package com.app.myvanity.presentation.add_edit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.myvanity.data.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AddEditViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // --- VARIABEL UI STATE ---

    // INI YANG HILANG TADI (Penyebab Error)
    // Digunakan untuk mengecek apakah sedang mode Edit atau Tambah Baru
    var productId: String? = savedStateHandle.get<String>("productId")

    var productName by mutableStateOf("")
    var productCategory by mutableStateOf("Skincare") // Default
    var productPhotoUrl by mutableStateOf("")
    var expiryDate by mutableLongStateOf(System.currentTimeMillis())

    // Status Loading & Success
    var isSaving by mutableStateOf(false)
    var isSaveSuccess by mutableStateOf(false)

    private val firestore = FirebaseFirestore.getInstance()

    // Fungsi untuk memuat data jika ini adalah mode Edit
    fun loadProductIfEdit(userId: String) {
        val id = productId ?: return // Kalau tidak ada ID (Mode Tambah), stop.

        viewModelScope.launch {
            try {
                // Ambil data dari Firestore
                val doc = firestore.collection("users")
                    .document(userId)
                    .collection("products")
                    .document(id)
                    .get()
                    .await()

                val product = doc.toObject(Product::class.java)
                if (product != null) {
                    // Isi form dengan data lama
                    productName = product.name
                    productCategory = product.category
                    productPhotoUrl = product.photoUrl ?: ""
                    expiryDate = product.expiryDate
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Fungsi Simpan (Bisa untuk Baru atau Update)
    fun saveProduct(userId: String) {
        if (productName.isBlank()) return

        isSaving = true
        viewModelScope.launch {
            try {
                val collectionRef = firestore.collection("users")
                    .document(userId)
                    .collection("products")

                val id = productId ?: collectionRef.document().id // Pakai ID lama atau buat baru

                // Hitung status otomatis
                val diff = expiryDate - System.currentTimeMillis()
                val days = (diff / (1000 * 60 * 60 * 24)).toInt()
                val status = when {
                    days < 0 -> "Expired"
                    days <= 30 -> "Hampir Expired"
                    else -> "Aman"
                }

                val product = Product(
                    id = id,
                    name = productName,
                    category = productCategory,
                    expiryDate = expiryDate,
                    photoUrl = productPhotoUrl,
                    status = status
                )

                collectionRef.document(id).set(product).await()
                isSaveSuccess = true
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isSaving = false
            }
        }
    }
}