package com.example.dairy_app.data.remote

import com.example.dairy_app.data.model.User
import com.example.dairy_app.data.model.UserType
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthService @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    
    suspend fun signUpWithEmailAndPassword(
        email: String,
        password: String,
        user: User
    ): Result<FirebaseUser> {
        return try {
            println("FirebaseAuthService: Starting signUpWithEmailAndPassword")
            println("FirebaseAuthService: Email: $email, Password: $password")
            println("FirebaseAuthService: User object: $user")
            
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            println("FirebaseAuthService: Firebase auth result: $result")
            
            result.user?.let { firebaseUser ->
                println("FirebaseAuthService: Firebase user created with UID: ${firebaseUser.uid}")
                
                // Save user data to Firestore
                val userData = hashMapOf(
                    "id" to user.id,
                    "name" to user.name,
                    "phoneNumber" to user.phoneNumber,
                    "email" to user.email,
                    "userType" to user.userType.name,
                    "isVerified" to user.isVerified,
                    "createdAt" to user.createdAt,
                    "updatedAt" to user.updatedAt
                )
                
                println("FirebaseAuthService: Saving user data to Firestore: $userData")
                
                firestore.collection("users")
                    .document(firebaseUser.uid)
                    .set(userData)
                    .await()
                
                println("FirebaseAuthService: User data saved to Firestore successfully")
            }
            
            println("FirebaseAuthService: Registration completed successfully")
            Result.success(result.user!!)
        } catch (e: Exception) {
            println("FirebaseAuthService: Registration FAILED!")
            println("FirebaseAuthService: Error message: ${e.message}")
            println("FirebaseAuthService: Exception type: ${e.javaClass.simpleName}")
            e.printStackTrace()
            Result.failure(e)
        }
    }
    
    suspend fun signInWithEmailAndPassword(
        email: String,
        password: String
    ): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            Result.success(result.user!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun signInWithPhoneNumber(
        phoneNumber: String,
        password: String
    ): Result<FirebaseUser> {
        return try {
            // First, find user by phone number in Firestore
            val userQuery = firestore.collection("users")
                .whereEqualTo("phoneNumber", phoneNumber)
                .get()
                .await()
            
            if (userQuery.isEmpty) {
                throw Exception("User not found")
            }
            
            val userDoc = userQuery.documents.first()
            val email = userDoc.getString("email") ?: throw Exception("Email not found")
            
            // Sign in with email and password
            val result = auth.signInWithEmailAndPassword(email, password).await()
            Result.success(result.user!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun signOut() {
        auth.signOut()
    }
    
    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }
    
    suspend fun getUserData(userId: String): Result<User?> {
        return try {
            val document = firestore.collection("users")
                .document(userId)
                .get()
                .await()
            
            if (document.exists()) {
                val user = User(
                    id = document.getString("id") ?: "",
                    name = document.getString("name") ?: "",
                    phoneNumber = document.getString("phoneNumber") ?: "",
                    email = document.getString("email"),
                    userType = UserType.valueOf(document.getString("userType") ?: "CUSTOMER"),
                    isVerified = document.getBoolean("isVerified") ?: false,
                    createdAt = document.getLong("createdAt") ?: 0L,
                    updatedAt = document.getLong("updatedAt") ?: 0L
                )
                Result.success(user)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateUserData(userId: String, userData: Map<String, Any>): Result<Unit> {
        return try {
            firestore.collection("users")
                .document(userId)
                .update(userData)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
} 