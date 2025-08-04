package com.example.dairy_app.data.local

import androidx.room.*
import com.example.dairy_app.data.model.Product
import com.example.dairy_app.data.model.ProductCategory
import com.example.dairy_app.data.model.ProductQuality
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    
    @Query("SELECT * FROM products WHERE id = :productId")
    suspend fun getProductById(productId: String): Product?
    
    @Query("SELECT * FROM products WHERE farmerId = :farmerId")
    fun getProductsByFarmer(farmerId: String): Flow<List<Product>>
    
    @Query("SELECT * FROM products WHERE category = :category AND isAvailable = 1")
    fun getProductsByCategory(category: ProductCategory): Flow<List<Product>>
    
    @Query("SELECT * FROM products WHERE isAvailable = 1")
    fun getAllAvailableProducts(): Flow<List<Product>>
    
    @Query("SELECT * FROM products WHERE isOrganic = 1 AND isAvailable = 1")
    fun getOrganicProducts(): Flow<List<Product>>
    
    @Query("SELECT * FROM products WHERE quality = :quality AND isAvailable = 1")
    fun getProductsByQuality(quality: ProductQuality): Flow<List<Product>>
    
    @Query("SELECT * FROM products WHERE price BETWEEN :minPrice AND :maxPrice AND isAvailable = 1")
    fun getProductsByPriceRange(minPrice: Double, maxPrice: Double): Flow<List<Product>>
    
    @Query("SELECT * FROM products WHERE name LIKE '%' || :searchQuery || '%' AND isAvailable = 1")
    fun searchProducts(searchQuery: String): Flow<List<Product>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<Product>)
    
    @Update
    suspend fun updateProduct(product: Product)
    
    @Delete
    suspend fun deleteProduct(product: Product)
    
    @Query("DELETE FROM products WHERE farmerId = :farmerId")
    suspend fun deleteProductsByFarmer(farmerId: String)
    
    @Query("UPDATE products SET availableQuantity = :newQuantity WHERE id = :productId")
    suspend fun updateProductQuantity(productId: String, newQuantity: Double)
    
    @Query("UPDATE products SET isAvailable = :isAvailable WHERE id = :productId")
    suspend fun updateProductAvailability(productId: String, isAvailable: Boolean)
} 