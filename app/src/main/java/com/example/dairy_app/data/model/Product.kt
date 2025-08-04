package com.example.dairy_app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Parcelize
@Entity(tableName = "products")
data class Product(
    @PrimaryKey val id: String,
    val farmerId: String,
    val name: String,
    val description: String,
    val category: ProductCategory,
    val price: Double,
    val unit: ProductUnit,
    val quantity: Double,
    val availableQuantity: Double,
    val images: List<String> = emptyList(),
    val quality: ProductQuality = ProductQuality.REGULAR,
    val isOrganic: Boolean = false,
    val isAvailable: Boolean = true,
    val minimumOrderQuantity: Double = 1.0,
    val productionDate: Long? = null,
    val expiryDate: Long? = null,
    val rating: Float = 0.0f,
    val reviewCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Parcelable

enum class ProductCategory {
    MILK,
    CURD,
    BUTTER,
    GHEE,
    PANEER,
    CHEESE,
    CREAM,
    YOGURT,
    MILK_POWDER,
    OTHER
}

enum class ProductUnit {
    LITER,
    KILOGRAM,
    GRAM,
    PIECE,
    PACKET
}

enum class ProductQuality {
    REGULAR,
    PREMIUM,
    ORGANIC,
    A2_MILK,
    HOMEMADE
}

@Parcelize
data class ProductBundle(
    val id: String,
    val name: String,
    val description: String,
    val products: List<BundleItem>,
    val totalPrice: Double,
    val discountedPrice: Double? = null,
    val isAvailable: Boolean = true
) : Parcelable

@Parcelize
data class BundleItem(
    val productId: String,
    val quantity: Double,
    val unit: ProductUnit
) : Parcelable 