package com.example.dairy_app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Parcelize
@Entity(tableName = "orders")
data class Order(
    @PrimaryKey val id: String,
    val customerId: String,
    val farmerId: String,
    val items: List<OrderItem>,
    val totalAmount: Double,
    val deliveryAddress: Address,
    val deliveryTime: Long,
    val deliveryTimeSlot: String,
    val paymentMethod: PaymentMethod,
    val paymentStatus: PaymentStatus = PaymentStatus.PENDING,
    val orderStatus: OrderStatus = OrderStatus.PENDING,
    val deliveryFee: Double = 0.0,
    val discount: Double = 0.0,
    val finalAmount: Double,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Parcelable

@Parcelize
data class OrderItem(
    val productId: String,
    val productName: String,
    val quantity: Double,
    val unit: ProductUnit,
    val pricePerUnit: Double,
    val totalPrice: Double
) : Parcelable

enum class OrderStatus {
    PENDING,
    CONFIRMED,
    PREPARING,
    READY,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED,
    REFUNDED
}

enum class PaymentStatus {
    PENDING,
    COMPLETED,
    FAILED,
    REFUNDED,
    CANCELLED
}

@Parcelize
data class Subscription(
    val id: String,
    val customerId: String,
    val farmerId: String,
    val items: List<SubscriptionItem>,
    val frequency: SubscriptionFrequency,
    val deliveryDays: List<String>,
    val deliveryTimeSlot: String,
    val startDate: Long,
    val endDate: Long? = null,
    val isActive: Boolean = true,
    val totalAmount: Double,
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable

@Parcelize
data class SubscriptionItem(
    val productId: String,
    val quantity: Double,
    val unit: ProductUnit
) : Parcelable

enum class SubscriptionFrequency {
    DAILY,
    WEEKLY,
    MONTHLY
} 