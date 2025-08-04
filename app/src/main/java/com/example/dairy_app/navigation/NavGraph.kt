package com.example.dairy_app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.dairy_app.ui.screens.auth.LoginScreen
import com.example.dairy_app.ui.screens.auth.RegisterScreen
import com.example.dairy_app.ui.screens.auth.UserTypeSelectionScreen
import com.example.dairy_app.ui.screens.auth.OTPVerificationScreen
import com.example.dairy_app.ui.screens.customer.CustomerHomeScreen
import com.example.dairy_app.ui.screens.customer.ProductDetailScreen
import com.example.dairy_app.ui.screens.customer.CartScreen
import com.example.dairy_app.ui.screens.customer.OrdersScreen
import com.example.dairy_app.ui.screens.customer.ProfileScreen
import com.example.dairy_app.ui.screens.farmer.FarmerHomeScreen
import com.example.dairy_app.ui.screens.farmer.AddProductScreen
import com.example.dairy_app.ui.screens.farmer.FarmerOrdersScreen
import com.example.dairy_app.ui.screens.farmer.FarmerProfileScreen
import com.example.dairy_app.ui.screens.common.SplashScreen

@Composable
fun DairyAppNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Splash Screen
        composable(Screen.Splash.route) {
            SplashScreen(navController = navController)
        }
        
        // Authentication Screens
        composable(Screen.UserTypeSelection.route) {
            UserTypeSelectionScreen(navController = navController)
        }
        
        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }
        
        composable(Screen.Register.route) {
            RegisterScreen(navController = navController)
        }
        
        composable(Screen.OTPVerification.route) {
            OTPVerificationScreen(
                onNavigateBack = { navController.popBackStack() },
                onVerificationSuccess = {
                    // Navigate based on the OTP type (registration or login)
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.OTPVerification.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Customer Screens
        composable(Screen.CustomerHome.route) {
            CustomerHomeScreen(navController = navController)
        }
        
        composable(Screen.ProductDetail.route + "/{productId}") { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")
            ProductDetailScreen(
                productId = productId ?: "",
                navController = navController
            )
        }
        
        composable(Screen.Cart.route) {
            CartScreen(navController = navController)
        }
        
        composable(Screen.CustomerOrders.route) {
            OrdersScreen(navController = navController)
        }
        
        composable(Screen.CustomerProfile.route) {
            ProfileScreen(navController = navController)
        }
        
        // Farmer Screens
        composable(Screen.FarmerHome.route) {
            FarmerHomeScreen(navController = navController)
        }
        
        composable(Screen.AddProduct.route) {
            AddProductScreen(navController = navController)
        }
        
        composable(Screen.FarmerOrders.route) {
            FarmerOrdersScreen(navController = navController)
        }
        
        composable(Screen.FarmerProfile.route) {
            FarmerProfileScreen(navController = navController)
        }
    }
} 