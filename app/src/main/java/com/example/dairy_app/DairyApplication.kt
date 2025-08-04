package com.example.dairy_app

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DairyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Firebase
        try {
            FirebaseApp.initializeApp(this)
            Log.d("DairyApplication", "Firebase initialized successfully")
            println("DairyApplication: Firebase initialized successfully")
        } catch (e: Exception) {
            Log.e("DairyApplication", "Firebase initialization failed", e)
            println("DairyApplication: Firebase initialization failed: ${e.message}")
            e.printStackTrace()
        }
    }
} 