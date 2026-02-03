package com.app.myvanity.data.repository

import com.app.myvanity.data.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ProductRepository {
    private val firestore = FirebaseFirestore.getInstance()

    // 1. READ (Ambil data secara Real-time)
    fun getProducts(userId: String): Flow<List<Product>> = callbackFlow {
        val collectionRef = firestore.collection("users").document(userId).collection("products")
            .orderBy("expiryDate", Query.Direction.ASCENDING)

        val listener = collectionRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            if (snapshot != null) {
                val products = snapshot.documents.map { doc ->
                    try {
                        // Coba convert normal
                        doc.toObject(Product::class.java)?.copy(id = doc.id)!!
                    } catch (e: Exception) {
                        // JIKA ERROR, JANGAN DI SKIP.
                        // TAPI BUAT DATA DARURAT AGAR KITA TAHU ADA DATA RUSAK
                        Product(
                            id = doc.id,
                            name = "Data Rusak",
                            category = "Error",
                            status = "Expired"
                        )
                    }
                }
                trySend(products)
            }
        }
        awaitClose { listener.remove() }
    }

    // 2. CREATE (Tambah data)
    suspend fun addProduct(product: Product) {
        // Simpan ke: users/{userId}/products/
        firestore.collection("users").document(product.userId)
            .collection("products")
            .add(product)
            .await()
    }

    // 3. UPDATE (Edit data)
    suspend fun updateProduct(product: Product) {
        firestore.collection("users").document(product.userId)
            .collection("products")
            .document(product.id)
            .set(product)
            .await()
    }

    // 4. DELETE (Hapus data)
    suspend fun deleteProduct(userId: String, productId: String) {
        firestore.collection("users").document(userId)
            .collection("products")
            .document(productId)
            .delete()
            .await()
    }

    suspend fun getProductById(userId: String, productId: String): Product? {
        val snapshot = firestore.collection("users").document(userId)
            .collection("products")
            .document(productId)
            .get()
            .await()
        return snapshot.toObject(Product::class.java)?.copy(id = snapshot.id)
    }
}