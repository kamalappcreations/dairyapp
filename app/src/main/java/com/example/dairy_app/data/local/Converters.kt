package com.example.dairy_app.data.local

import androidx.room.TypeConverter
import com.example.dairy_app.data.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    
    private val gson = Gson()
    
    // UserType converters
    @TypeConverter
    fun fromUserType(userType: UserType): String {
        return userType.name
    }
    
    @TypeConverter
    fun toUserType(value: String): UserType {
        return UserType.valueOf(value)
    }
    
    // ProductCategory converters
    @TypeConverter
    fun fromProductCategory(category: ProductCategory): String {
        return category.name
    }
    
    @TypeConverter
    fun toProductCategory(value: String): ProductCategory {
        return ProductCategory.valueOf(value)
    }
    
    // ProductUnit converters
    @TypeConverter
    fun fromProductUnit(unit: ProductUnit): String {
        return unit.name
    }
    
    @TypeConverter
    fun toProductUnit(value: String): ProductUnit {
        return ProductUnit.valueOf(value)
    }
    
    // ProductQuality converters
    @TypeConverter
    fun fromProductQuality(quality: ProductQuality): String {
        return quality.name
    }
    
    @TypeConverter
    fun toProductQuality(value: String): ProductQuality {
        return ProductQuality.valueOf(value)
    }
    
    // OrderStatus converters
    @TypeConverter
    fun fromOrderStatus(status: OrderStatus): String {
        return status.name
    }
    
    @TypeConverter
    fun toOrderStatus(value: String): OrderStatus {
        return OrderStatus.valueOf(value)
    }
    
    // PaymentStatus converters
    @TypeConverter
    fun fromPaymentStatus(status: PaymentStatus): String {
        return status.name
    }
    
    @TypeConverter
    fun toPaymentStatus(value: String): PaymentStatus {
        return PaymentStatus.valueOf(value)
    }
    
    // List<String> converters
    @TypeConverter
    fun fromStringList(list: List<String>): String {
        return gson.toJson(list)
    }
    
    @TypeConverter
    fun toStringList(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }
    
    // List<OrderItem> converters
    @TypeConverter
    fun fromOrderItemList(list: List<OrderItem>): String {
        return gson.toJson(list)
    }
    
    @TypeConverter
    fun toOrderItemList(value: String): List<OrderItem> {
        val listType = object : TypeToken<List<OrderItem>>() {}.type
        return gson.fromJson(value, listType)
    }
    
    // Address converter
    @TypeConverter
    fun fromAddress(address: Address): String {
        return gson.toJson(address)
    }
    
    @TypeConverter
    fun toAddress(value: String): Address {
        return gson.fromJson(value, Address::class.java)
    }
} 