package com.example.dairy_app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Parcelize
@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
    val name: String,
    val phoneNumber: String,
    val email: String? = null,
    val userType: UserType,
    val profileImageUrl: String? = null,
    val isVerified: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Parcelable

@Parcelize
data class FarmerProfile(
    val userId: String,
    val farmName: String? = null,
    val livestockCount: Int = 0,
    val livestockType: LivestockType = LivestockType.COW,
    val yearsOfExperience: Int = 0,
    val dailyProductionCapacity: Double = 0.0,
    val businessType: BusinessType = BusinessType.INDIVIDUAL,
    val address: Address,
    val deliveryRadius: Int = 10, // in kilometers
    val qualityCertificates: List<String> = emptyList(),
    val isOrganicCertified: Boolean = false,
    val hygienePractices: List<String> = emptyList()
) : Parcelable

@Parcelize
data class CustomerProfile(
    val userId: String,
    val familySize: Int = 1,
    val dietaryPreferences: List<DietaryPreference> = emptyList(),
    val allergies: List<String> = emptyList(),
    val healthGoals: List<String> = emptyList(),
    val addresses: List<Address> = emptyList(),
    val defaultAddressIndex: Int = 0,
    val preferredDeliveryTimes: List<String> = emptyList(),
    val paymentMethods: List<PaymentMethod> = emptyList()
) : Parcelable

@Parcelize
data class Address(
    val id: String,
    val street: String,
    val city: String,
    val state: String,
    val pinCode: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isDefault: Boolean = false
) : Parcelable

enum class UserType {
    FARMER,
    CUSTOMER
}

enum class LivestockType {
    COW,
    BUFFALO,
    MIXED
}

enum class BusinessType {
    INDIVIDUAL,
    FAMILY,
    PARTNERSHIP
}

enum class DietaryPreference {
    ORGANIC,
    REGULAR,
    A2_MILK,
    LACTOSE_FREE,
    VEGETARIAN
}

enum class PaymentMethod {
    CASH,
    UPI,
    CARD,
    DIGITAL_WALLET
} 