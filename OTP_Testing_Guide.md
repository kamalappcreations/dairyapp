# OTP Testing Guide & Manual Actions Required

## ✅ **What's Fixed:**

1. **Circular Call Issue**: Fixed the infinite loop that was causing app crashes
2. **Firebase Functions**: Re-enabled Firebase Functions dependency
3. **OTP Service**: Re-enabled and fixed all OTP methods
4. **AuthViewModel**: Updated to use proper OTP flow instead of direct authentication
5. **Compilation Errors**: Fixed all type mismatches in OTP state management

## 🔧 **Manual Actions Required:**

### **1. Firebase Console Setup**

#### **A. Test Phone Numbers**
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project: `dairy-products-app`
3. Navigate to **Authentication** → **Sign-in method**
4. Click on **Phone** provider
5. In **Phone numbers for testing**, add:
   - `+917032084133` (your phone number)
   - Add any other test numbers you want to use
6. **Save** the changes

#### **B. Firestore Security Rules**
1. Go to **Firestore Database** → **Rules**
2. Update the rules to include OTP collection:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Users collection
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
      allow read: if request.auth != null; // Allow reading other users for phone lookup
    }
    
    // OTP verifications collection
    match /otp_verifications/{otpId} {
      allow read, write: if request.auth != null;
      allow create: if true; // Allow creating OTP records
    }
    
    // Products collection
    match /products/{productId} {
      allow read: if true;
      allow write: if request.auth != null;
    }
    
    // Orders collection
    match /orders/{orderId} {
      allow read, write: if request.auth != null;
    }
  }
}
```

#### **C. Email Service Setup (Optional - for email OTP)**
1. Go to **Functions** → **Configuration** → **Environment variables**
2. Add these variables:
   - `GMAIL_USER`: Your Gmail address
   - `GMAIL_PASS`: Your Gmail App Password (not regular password)
3. **Redeploy functions** after adding environment variables

### **2. Test the OTP Functionality**

#### **A. Registration with OTP**
1. Open the app
2. Click **"Create Account"**
3. Fill in the registration form:
   - Name: `Test User`
   - Phone: `7032084133`
   - Email: `test@example.com`
   - Password: `password123`
   - Select user type (Farmer or Customer)
4. Click **"Create Account"**
5. **Expected Behavior**: 
   - OTP should be sent to your phone/email
   - App should navigate to OTP verification screen
   - Enter the OTP received
   - After verification, user should be registered

#### **B. Login with OTP**
1. Go to Login screen
2. Choose **"Sign in with email OTP"** or **"Sign in with phone OTP"**
3. Enter your email or phone number
4. Click **"Sign In"**
5. **Expected Behavior**:
   - OTP should be sent
   - Navigate to OTP verification screen
   - Enter OTP
   - After verification, should log in successfully

## 🔍 **Troubleshooting**

### **If OTP is not received:**

1. **Check Firebase Functions Logs**:
   ```bash
   firebase functions:log
   ```

2. **Check Phone Number Format**:
   - Use international format: `+917032084133`
   - Make sure it's added to test numbers in Firebase Console

3. **Check Email Setup**:
   - Verify Gmail App Password is correct
   - Check spam folder for emails

### **If App Crashes:**

1. **Check Logcat**:
   ```bash
   adb logcat | findstr "AuthViewModel\|OTPService\|Firebase"
   ```

2. **Common Issues**:
   - Firebase Functions not deployed
   - Security rules blocking access
   - Invalid phone/email format

## 📱 **Current OTP Flow:**

### **Registration Flow:**
1. User fills registration form
2. Clicks "Create Account"
3. `startOTPRegistration()` called
4. Firebase Function `generateOTP` called
5. OTP sent to phone/email
6. User navigates to OTP verification screen
7. User enters OTP
8. `verifyOTP()` called
9. Firebase Function `verifyOTP` called
10. If successful, `completeRegistrationAfterOTP()` called
11. User registered in Firebase Auth + Firestore

### **Login Flow:**
1. User enters email/phone
2. Clicks "Sign In"
3. `startOTPLogin()` called
4. Firebase Function `generateOTP` called
5. OTP sent to phone/email
6. User navigates to OTP verification screen
7. User enters OTP
8. `verifyOTP()` called
9. Firebase Function `verifyOTP` called
10. If successful, `completeLoginAfterOTP()` called
11. User logged in

## 🎯 **Next Steps:**

1. **Perform the manual actions** listed above
2. **Test registration** with your phone number
3. **Test login** with email and phone
4. **Check Firebase Console** to see if users are created
5. **Monitor logs** for any errors

## 📞 **Support:**

If you encounter any issues:
1. Check the logcat output
2. Verify Firebase Console setup
3. Ensure phone numbers are in test list
4. Check Firebase Functions are deployed

The OTP functionality should now work properly! 🎉 