package com.example.dairy_app.navigation

sealed class Screen(val route: String) {
    // Common Screens
    object Splash : Screen("splash")
    
    // Authentication Screens
    object UserTypeSelection : Screen("user_type_selection")
    object Login : Screen("login")
    object Register : Screen("register")
    object OTPVerification : Screen("otp_verification")
    
    // Customer Screens
    object CustomerHome : Screen("customer_home")
    object ProductDetail : Screen("product_detail")
    object Cart : Screen("cart")
    object CustomerOrders : Screen("customer_orders")
    object CustomerProfile : Screen("customer_profile")
    
    // Farmer Screens
    object FarmerHome : Screen("farmer_home")
    object AddProduct : Screen("add_product")
    object FarmerOrders : Screen("farmer_orders")
    object FarmerProfile : Screen("farmer_profile")
    
    // Helper function to create route with arguments
    fun createRoute(vararg args: String): String {
        return buildString {
            append(route)
            args.forEach { arg ->
                append("/$arg")
            }
        }
    }
} 