package com.example.dairy_app.data.remote

import com.example.dairy_app.data.model.Order
import com.example.dairy_app.data.model.OrderStatus
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseOrderService @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    
    suspend fun createOrder(order: Order): Result<String> {
        return try {
            val orderData = hashMapOf(
                "id" to order.id,
                "customerId" to order.customerId,
                "farmerId" to order.farmerId,
                "items" to order.items.map { item ->
                    hashMapOf(
                        "productId" to item.productId,
                        "productName" to item.productName,
                        "quantity" to item.quantity,
                        "unit" to item.unit.name,
                        "pricePerUnit" to item.pricePerUnit,
                        "totalPrice" to item.totalPrice
                    )
                },
                "totalAmount" to order.totalAmount,
                "deliveryAddress" to hashMapOf(
                    "id" to order.deliveryAddress.id,
                    "street" to order.deliveryAddress.street,
                    "city" to order.deliveryAddress.city,
                    "state" to order.deliveryAddress.state,
                    "pinCode" to order.deliveryAddress.pinCode,
                    "latitude" to order.deliveryAddress.latitude,
                    "longitude" to order.deliveryAddress.longitude,
                    "isDefault" to order.deliveryAddress.isDefault
                ),
                "deliveryTime" to order.deliveryTime,
                "deliveryTimeSlot" to order.deliveryTimeSlot,
                "paymentMethod" to order.paymentMethod.name,
                "paymentStatus" to order.paymentStatus.name,
                "orderStatus" to order.orderStatus.name,
                "deliveryFee" to order.deliveryFee,
                "discount" to order.discount,
                "finalAmount" to order.finalAmount,
                "notes" to order.notes,
                "createdAt" to order.createdAt,
                "updatedAt" to order.updatedAt
            )
            
            val documentReference = firestore.collection("orders")
                .add(orderData)
                .await()
            
            Result.success(documentReference.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateOrderStatus(orderId: String, status: OrderStatus): Result<Unit> {
        return try {
            firestore.collection("orders")
                .document(orderId)
                .update(
                    mapOf(
                        "orderStatus" to status.name,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getOrderById(orderId: String): Result<Order?> {
        return try {
            val document = firestore.collection("orders")
                .document(orderId)
                .get()
                .await()
            
            if (document.exists()) {
                val order = document.toOrder()
                Result.success(order)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun getOrdersByCustomer(customerId: String): Flow<List<Order>> = flow {
        try {
            val snapshot = firestore.collection("orders")
                .whereEqualTo("customerId", customerId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val orders = snapshot.documents.mapNotNull { it.toOrder() }
            emit(orders)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    fun getOrdersByFarmer(farmerId: String): Flow<List<Order>> = flow {
        try {
            val snapshot = firestore.collection("orders")
                .whereEqualTo("farmerId", farmerId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val orders = snapshot.documents.mapNotNull { it.toOrder() }
            emit(orders)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    fun getOrdersByStatus(status: OrderStatus): Flow<List<Order>> = flow {
        try {
            val snapshot = firestore.collection("orders")
                .whereEqualTo("orderStatus", status.name)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val orders = snapshot.documents.mapNotNull { it.toOrder() }
            emit(orders)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    suspend fun getCustomerTotalSpent(customerId: String): Result<Double> {
        return try {
            val snapshot = firestore.collection("orders")
                .whereEqualTo("customerId", customerId)
                .whereEqualTo("orderStatus", OrderStatus.DELIVERED.name)
                .get()
                .await()
            
            val totalSpent = snapshot.documents.sumOf { 
                it.getDouble("finalAmount") ?: 0.0 
            }
            
            Result.success(totalSpent)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getFarmerTotalEarnings(farmerId: String): Result<Double> {
        return try {
            val snapshot = firestore.collection("orders")
                .whereEqualTo("farmerId", farmerId)
                .whereEqualTo("orderStatus", OrderStatus.DELIVERED.name)
                .get()
                .await()
            
            val totalEarnings = snapshot.documents.sumOf { 
                it.getDouble("finalAmount") ?: 0.0 
            }
            
            Result.success(totalEarnings)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun com.google.firebase.firestore.DocumentSnapshot.toOrder(): Order? {
        return try {
            val items = get("items") as? List<Map<String, Any>> ?: emptyList()
            val orderItems = items.map { item ->
                com.example.dairy_app.data.model.OrderItem(
                    productId = item["productId"] as? String ?: "",
                    productName = item["productName"] as? String ?: "",
                    quantity = (item["quantity"] as? Number)?.toDouble() ?: 0.0,
                    unit = com.example.dairy_app.data.model.ProductUnit.valueOf(item["unit"] as? String ?: "LITER"),
                    pricePerUnit = (item["pricePerUnit"] as? Number)?.toDouble() ?: 0.0,
                    totalPrice = (item["totalPrice"] as? Number)?.toDouble() ?: 0.0
                )
            }
            
            val addressData = get("deliveryAddress") as? Map<String, Any>
            val deliveryAddress = addressData?.let { address ->
                com.example.dairy_app.data.model.Address(
                    id = address["id"] as? String ?: "",
                    street = address["street"] as? String ?: "",
                    city = address["city"] as? String ?: "",
                    state = address["state"] as? String ?: "",
                    pinCode = address["pinCode"] as? String ?: "",
                    latitude = address["latitude"] as? Double,
                    longitude = address["longitude"] as? Double,
                    isDefault = address["isDefault"] as? Boolean ?: false
                )
            } ?: throw Exception("Delivery address is required")
            
            Order(
                id = getString("id") ?: "",
                customerId = getString("customerId") ?: "",
                farmerId = getString("farmerId") ?: "",
                items = orderItems,
                totalAmount = getDouble("totalAmount") ?: 0.0,
                deliveryAddress = deliveryAddress,
                deliveryTime = getLong("deliveryTime") ?: 0L,
                deliveryTimeSlot = getString("deliveryTimeSlot") ?: "",
                paymentMethod = com.example.dairy_app.data.model.PaymentMethod.valueOf(getString("paymentMethod") ?: "CASH"),
                paymentStatus = com.example.dairy_app.data.model.PaymentStatus.valueOf(getString("paymentStatus") ?: "PENDING"),
                orderStatus = OrderStatus.valueOf(getString("orderStatus") ?: "PENDING"),
                deliveryFee = getDouble("deliveryFee") ?: 0.0,
                discount = getDouble("discount") ?: 0.0,
                finalAmount = getDouble("finalAmount") ?: 0.0,
                notes = getString("notes"),
                createdAt = getLong("createdAt") ?: 0L,
                updatedAt = getLong("updatedAt") ?: 0L
            )
        } catch (e: Exception) {
            null
        }
    }
} 