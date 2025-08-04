package com.example.dairy_app.data.repository

import com.example.dairy_app.data.local.UserDao
import com.example.dairy_app.data.model.User
import com.example.dairy_app.data.model.UserType
import com.example.dairy_app.data.remote.FirebaseAuthService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val firebaseAuthService: FirebaseAuthService
) {
    
    suspend fun getUserById(userId: String): User? {
        return userDao.getUserById(userId)
    }
    
    suspend fun getUserByPhone(phoneNumber: String): User? {
        return userDao.getUserByPhone(phoneNumber)
    }
    
    fun getUsersByType(userType: UserType): Flow<List<User>> {
        return userDao.getUsersByType(userType)
    }
    
    fun getVerifiedUsers(): Flow<List<User>> {
        return userDao.getVerifiedUsers()
    }
    
    suspend fun insertUser(user: User) {
        userDao.insertUser(user)
    }
    
    suspend fun updateUser(user: User) {
        userDao.updateUser(user)
    }
    
    suspend fun deleteUser(user: User) {
        userDao.deleteUser(user)
    }
    
    suspend fun deleteUserById(userId: String) {
        userDao.deleteUserById(userId)
    }
    
    suspend fun getUserCountByType(userType: UserType): Int {
        return userDao.getUserCountByType(userType)
    }
    
    suspend fun createUser(
        name: String,
        phoneNumber: String,
        email: String?,
        userType: UserType
    ): User {
        val user = User(
            id = generateUserId(),
            name = name,
            phoneNumber = phoneNumber,
            email = email,
            userType = userType
        )
        insertUser(user)
        return user
    }
    
    suspend fun verifyUser(userId: String) {
        getUserById(userId)?.let { user ->
            updateUser(user.copy(isVerified = true))
        }
    }
    
    private fun generateUserId(): String {
        return "user_${System.currentTimeMillis()}_${(0..999).random()}"
    }
    
    // Firebase Authentication Methods
    suspend fun signUpWithEmailAndPassword(
        email: String,
        password: String,
        user: User
    ): Result<com.google.firebase.auth.FirebaseUser> {
        return firebaseAuthService.signUpWithEmailAndPassword(email, password, user)
    }
    
    suspend fun signInWithEmailAndPassword(
        email: String,
        password: String
    ): Result<com.google.firebase.auth.FirebaseUser> {
        return firebaseAuthService.signInWithEmailAndPassword(email, password)
    }
    
    suspend fun signInWithPhoneNumber(
        phoneNumber: String,
        password: String
    ): Result<com.google.firebase.auth.FirebaseUser> {
        return firebaseAuthService.signInWithPhoneNumber(phoneNumber, password)
    }
    
    suspend fun signOut() {
        firebaseAuthService.signOut()
    }
    
    fun getCurrentUser(): com.google.firebase.auth.FirebaseUser? {
        return firebaseAuthService.getCurrentUser()
    }
    
    suspend fun getFirebaseUserData(userId: String): Result<User?> {
        return firebaseAuthService.getUserData(userId)
    }
    
    suspend fun updateFirebaseUserData(userId: String, userData: Map<String, Any>): Result<Unit> {
        return firebaseAuthService.updateUserData(userId, userData)
    }
} 