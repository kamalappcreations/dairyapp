package com.example.dairy_app.data.remote

import com.example.dairy_app.data.model.Product
import com.example.dairy_app.data.model.ProductCategory
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseProductService @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    
    suspend fun addProduct(product: Product): Result<String> {
        return try {
            val productData = hashMapOf(
                "id" to product.id,
                "farmerId" to product.farmerId,
                "name" to product.name,
                "description" to product.description,
                "category" to product.category.name,
                "price" to product.price,
                "unit" to product.unit.name,
                "quantity" to product.quantity,
                "availableQuantity" to product.availableQuantity,
                "images" to product.images,
                "quality" to product.quality.name,
                "isOrganic" to product.isOrganic,
                "isAvailable" to product.isAvailable,
                "minimumOrderQuantity" to product.minimumOrderQuantity,
                "productionDate" to product.productionDate,
                "expiryDate" to product.expiryDate,
                "rating" to product.rating,
                "reviewCount" to product.reviewCount,
                "createdAt" to product.createdAt,
                "updatedAt" to product.updatedAt
            )
            
            val documentReference = firestore.collection("products")
                .add(productData)
                .await()
            
            Result.success(documentReference.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateProduct(product: Product): Result<Unit> {
        return try {
            val productData = hashMapOf(
                "name" to product.name,
                "description" to product.description,
                "category" to product.category.name,
                "price" to product.price,
                "unit" to product.unit.name,
                "quantity" to product.quantity,
                "availableQuantity" to product.availableQuantity,
                "images" to product.images,
                "quality" to product.quality.name,
                "isOrganic" to product.isOrganic,
                "isAvailable" to product.isAvailable,
                "minimumOrderQuantity" to product.minimumOrderQuantity,
                "productionDate" to product.productionDate,
                "expiryDate" to product.expiryDate,
                "rating" to product.rating,
                "reviewCount" to product.reviewCount,
                "updatedAt" to product.updatedAt
            )
            
            firestore.collection("products")
                .document(product.id)
                .update(productData)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteProduct(productId: String): Result<Unit> {
        return try {
            firestore.collection("products")
                .document(productId)
                .delete()
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getProductById(productId: String): Result<Product?> {
        return try {
            val document = firestore.collection("products")
                .document(productId)
                .get()
                .await()
            
            if (document.exists()) {
                val product = document.toProduct()
                Result.success(product)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun getProductsByFarmer(farmerId: String): Flow<List<Product>> = flow {
        try {
            val snapshot = firestore.collection("products")
                .whereEqualTo("farmerId", farmerId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val products = snapshot.documents.mapNotNull { it.toProduct() }
            emit(products)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    fun getProductsByCategory(category: ProductCategory): Flow<List<Product>> = flow {
        try {
            val snapshot = firestore.collection("products")
                .whereEqualTo("category", category.name)
                .whereGreaterThan("availableQuantity", 0.0)
                .orderBy("availableQuantity", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val products = snapshot.documents.mapNotNull { it.toProduct() }
            emit(products)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    fun getAllProducts(): Flow<List<Product>> = flow {
        try {
            val snapshot = firestore.collection("products")
                .whereGreaterThan("availableQuantity", 0.0)
                .orderBy("availableQuantity", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val products = snapshot.documents.mapNotNull { it.toProduct() }
            emit(products)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    fun searchProducts(query: String): Flow<List<Product>> = flow {
        try {
            val snapshot = firestore.collection("products")
                .whereGreaterThanOrEqualTo("name", query)
                .whereLessThanOrEqualTo("name", query + '\uf8ff')
                .whereGreaterThan("availableQuantity", 0.0)
                .orderBy("availableQuantity", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val products = snapshot.documents.mapNotNull { it.toProduct() }
            emit(products)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    suspend fun updateProductQuantity(productId: String, newQuantity: Double): Result<Unit> {
        return try {
            firestore.collection("products")
                .document(productId)
                .update(
                    mapOf(
                        "availableQuantity" to newQuantity,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun com.google.firebase.firestore.DocumentSnapshot.toProduct(): Product? {
        return try {
            val images = get("images") as? List<String> ?: emptyList()
            
            Product(
                id = getString("id") ?: "",
                farmerId = getString("farmerId") ?: "",
                name = getString("name") ?: "",
                description = getString("description") ?: "",
                category = ProductCategory.valueOf(getString("category") ?: "MILK"),
                price = getDouble("price") ?: 0.0,
                unit = com.example.dairy_app.data.model.ProductUnit.valueOf(getString("unit") ?: "LITER"),
                quantity = getDouble("quantity") ?: 0.0,
                availableQuantity = getDouble("availableQuantity") ?: 0.0,
                images = images,
                quality = com.example.dairy_app.data.model.ProductQuality.valueOf(getString("quality") ?: "REGULAR"),
                isOrganic = getBoolean("isOrganic") ?: false,
                isAvailable = getBoolean("isAvailable") ?: true,
                minimumOrderQuantity = getDouble("minimumOrderQuantity") ?: 1.0,
                productionDate = getLong("productionDate"),
                expiryDate = getLong("expiryDate"),
                rating = (getDouble("rating") ?: 0.0).toFloat(),
                reviewCount = getLong("reviewCount")?.toInt() ?: 0,
                createdAt = getLong("createdAt") ?: 0L,
                updatedAt = getLong("updatedAt") ?: 0L
            )
        } catch (e: Exception) {
            null
        }
    }
} 