# 🔥 Firebase Authentication Troubleshooting Guide

## 🚨 Issue: Not Seeing Login Data in Firebase Console

Let's systematically troubleshoot this step by step.

---

## 🔍 Step 1: Verify Firebase Console Setup

### Check Authentication is Enabled:
1. **Go to Firebase Console**: https://console.firebase.google.com/
2. **Select your project**: `dairy-products-app`
3. **Click "Authentication"** in the left sidebar
4. **Check if you see "Get started"** or if Authentication is already enabled

### If Authentication is NOT enabled:
1. Click **"Get started"**
2. Go to **"Sign-in method"** tab
3. Click on **"Email/Password"**
4. Toggle **"Enable"** to ON
5. Click **"Save"**

### If Authentication IS enabled:
1. Go to **"Users"** tab
2. You should see a list of users (even if empty)
3. Go to **"Sign-in method"** tab
4. Verify **"Email/Password"** is enabled

---

## 🔍 Step 2: Check App Configuration

### Verify google-services.json:
1. **File location**: `app/google-services.json` ✅
2. **File content**: Should contain your project details
3. **Package name**: Should match `com.example.dairy_app`

### Check Project ID Match:
- **Console Project ID**: `dairy-products-app`
- **google-services.json Project ID**: Should be `dairy-products-app`

---

## 🔍 Step 3: Test App Registration

### Test User Registration:
1. **Open the app** on your emulator
2. **Navigate to registration**:
   - Splash screen → User type selection → Registration screen
3. **Register with test data**:
   - Name: `Test User`
   - Phone: `+1234567890`
   - Email: `test@example.com`
   - Password: `password123`
   - User Type: `Customer` or `Farmer`

### What to Watch For:
1. **App behavior**: Does registration complete successfully?
2. **Error messages**: Any error dialogs or messages?
3. **Navigation**: Does it go to the next screen after registration?

---

## 🔍 Step 4: Check Firebase Console in Real-Time

### Open Multiple Tabs:
1. **Authentication → Users** (to see registered users)
2. **Firestore Database → Data** (to see user data)
3. **Analytics → Events** (to see user actions)

### What to Look For:
1. **New user appears** in Authentication → Users
2. **User data appears** in Firestore → users collection
3. **Events appear** in Analytics → Events

---

## 🔍 Step 5: Common Issues and Solutions

### Issue 1: "Authentication not enabled"
**Solution**: Enable Email/Password in Firebase Console

### Issue 2: "Network error"
**Solutions**:
- Check emulator internet connection
- Verify app has INTERNET permission
- Try on a physical device

### Issue 3: "Invalid email format"
**Solution**: Use valid email format (e.g., `test@example.com`)

### Issue 4: "User already exists"
**Solution**: Use a different email address

### Issue 5: "Weak password"
**Solution**: Use a stronger password (at least 6 characters)

---

## 🔍 Step 6: Debug Steps

### Check App Logs:
1. **Open Android Studio**
2. **Open Logcat** (View → Tool Windows → Logcat)
3. **Filter by "Firebase"**
4. **Try registration again**
5. **Look for error messages**

### Common Error Messages:
```
FirebaseAuth: INVALID_EMAIL
FirebaseAuth: WEAK_PASSWORD
FirebaseAuth: EMAIL_ALREADY_IN_USE
FirebaseAuth: NETWORK_ERROR
```

---

## 🔍 Step 7: Alternative Testing

### Test with Different Data:
1. **Use a different email**: `test2@example.com`
2. **Use a stronger password**: `Password123!`
3. **Try different user type**: Switch between Farmer/Customer

### Test on Physical Device:
1. **Install app on physical device**
2. **Test registration**
3. **Check if data appears in Firebase Console**

---

## 🔍 Step 8: Verify Firebase Project

### Check Project Settings:
1. **Go to Firebase Console**
2. **Click gear icon** (Project settings)
3. **Go to "Your apps"** tab
4. **Verify Android app is listed**:
   - Package name: `com.example.dairy_app`
   - App ID: `1:813294465460:android:ccb5923e932f9558b282e1`

### Check google-services.json Content:
```json
{
  "project_info": {
    "project_number": "813294465460",
    "project_id": "dairy-products-app",
    "storage_bucket": "dairy-products-app.firebasestorage.app"
  },
  "client": [
    {
      "client_info": {
        "mobilesdk_app_id": "1:813294465460:android:ccb5923e932f9558b282e1",
        "android_client_info": {
          "package_name": "com.example.dairy_app"
        }
      }
    }
  ]
}
```

---

## 🔍 Step 9: Manual Test

### Create Test User in Console:
1. **Go to Firebase Console → Authentication → Users**
2. **Click "Add user"**
3. **Enter test data**:
   - Email: `manual@test.com`
   - Password: `password123`
4. **Click "Add user"**
5. **Check if user appears in the list**

### If manual user creation works:
- The issue is with the app
- Check app logs and configuration

### If manual user creation fails:
- The issue is with Firebase Console setup
- Check project configuration

---

## 🔍 Step 10: Reset and Retry

### Clear App Data:
1. **Go to emulator settings**
2. **Apps → Dairy Products App**
3. **Storage → Clear data**
4. **Try registration again**

### Reinstall App:
1. **Uninstall app** from emulator
2. **Rebuild and install**:
   ```bash
   ./gradlew installDebug
   ```
3. **Try registration again**

---

## 📞 Get Help

### If Still Not Working:
1. **Check all steps above**
2. **Take screenshots** of:
   - Firebase Console Authentication page
   - App registration screen
   - Any error messages
3. **Note the exact steps** you followed
4. **Check if you have internet** on the emulator

### Common Success Indicators:
- ✅ User appears in Authentication → Users
- ✅ User data in Firestore → users collection
- ✅ No error messages in app
- ✅ Registration completes successfully

---

## 🎯 Quick Checklist

- [ ] Firebase Authentication enabled in Console
- [ ] Email/Password sign-in method enabled
- [ ] google-services.json in correct location
- [ ] App has internet permission
- [ ] Emulator has internet connection
- [ ] Registration completes without errors
- [ ] Firebase Console tabs open and refreshed

**Follow this guide step by step to identify and fix the issue! 🔧** 