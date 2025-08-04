package com.example.dairy_app.data.local

import androidx.room.*
import com.example.dairy_app.data.model.Order
import com.example.dairy_app.data.model.OrderStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    
    @Query("SELECT * FROM orders WHERE id = :orderId")
    suspend fun getOrderById(orderId: String): Order?
    
    @Query("SELECT * FROM orders WHERE customerId = :customerId ORDER BY createdAt DESC")
    fun getOrdersByCustomer(customerId: String): Flow<List<Order>>
    
    @Query("SELECT * FROM orders WHERE farmerId = :farmerId ORDER BY createdAt DESC")
    fun getOrdersByFarmer(farmerId: String): Flow<List<Order>>
    
    @Query("SELECT * FROM orders WHERE orderStatus = :status ORDER BY createdAt DESC")
    fun getOrdersByStatus(status: OrderStatus): Flow<List<Order>>
    
    @Query("SELECT * FROM orders WHERE customerId = :customerId AND orderStatus = :status ORDER BY createdAt DESC")
    fun getCustomerOrdersByStatus(customerId: String, status: OrderStatus): Flow<List<Order>>
    
    @Query("SELECT * FROM orders WHERE farmerId = :farmerId AND orderStatus = :status ORDER BY createdAt DESC")
    fun getFarmerOrdersByStatus(farmerId: String, status: OrderStatus): Flow<List<Order>>
    
    @Query("SELECT * FROM orders WHERE createdAt >= :startDate AND createdAt <= :endDate ORDER BY createdAt DESC")
    fun getOrdersByDateRange(startDate: Long, endDate: Long): Flow<List<Order>>
    
    @Query("SELECT COUNT(*) FROM orders WHERE customerId = :customerId")
    suspend fun getCustomerOrderCount(customerId: String): Int
    
    @Query("SELECT COUNT(*) FROM orders WHERE farmerId = :farmerId")
    suspend fun getFarmerOrderCount(farmerId: String): Int
    
    @Query("SELECT SUM(finalAmount) FROM orders WHERE customerId = :customerId AND orderStatus = 'DELIVERED'")
    suspend fun getCustomerTotalSpent(customerId: String): Double?
    
    @Query("SELECT SUM(finalAmount) FROM orders WHERE farmerId = :farmerId AND orderStatus = 'DELIVERED'")
    suspend fun getFarmerTotalEarnings(farmerId: String): Double?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order)
    
    @Update
    suspend fun updateOrder(order: Order)
    
    @Delete
    suspend fun deleteOrder(order: Order)
    
    @Query("UPDATE orders SET orderStatus = :newStatus WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: String, newStatus: OrderStatus)
    
    @Query("DELETE FROM orders WHERE customerId = :customerId")
    suspend fun deleteCustomerOrders(customerId: String)
    
    @Query("DELETE FROM orders WHERE farmerId = :farmerId")
    suspend fun deleteFarmerOrders(farmerId: String)
} 