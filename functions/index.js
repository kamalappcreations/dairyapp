/**
 * Import function triggers from their respective submodules:
 *
 * const {onCall} = require("firebase-functions/v2/https");
 * const {onDocumentWritten} = require("firebase-functions/v2/firestore");
 *
 * See a full list of supported triggers at https://firebase.google.com/docs/functions
 */

const {setGlobalOptions} = require("firebase-functions");
const {onCall} = require("firebase-functions/v2/https");
const admin = require("firebase-admin");

// Initialize Firebase Admin
admin.initializeApp();

// For cost control, you can set the maximum number of containers that can be
// running at the same time. This helps mitigate the impact of unexpected
// traffic spikes by instead downgrading performance. This limit is a
// per-function limit. You can override the limit for each function using the
// `maxInstances` option in the function's options, e.g.
// `onRequest({ maxInstances: 5 }, (req, res) => { ... })`.
// NOTE: setGlobalOptions does not apply to functions using the v1 API. V1
// functions should each use functions.runWith({ maxInstances: 10 }) instead.
// In the v1 API, each function can only serve one request per container, so
// this will be the maximum concurrent request count.
setGlobalOptions({maxInstances: 10});

// Initialize Firestore
const db = admin.firestore();

/**
 * Generate 6-digit OTP
 * @return {string} 6-digit OTP
 */
function generateOTP() {
  return Math.floor(100000 + Math.random() * 900000).toString();
}

/**
 * Check rate limiting for OTP requests
 * @param {string} identifier - Email or phone number
 * @param {string} type - Type of OTP (registration/login)
 */
async function checkRateLimit(identifier, type) {
  const rateLimitKey = `rate_limit_${type}_${identifier}`;
  const rateLimitDoc = await db.collection("rate_limits")
      .doc(rateLimitKey).get();

  if (rateLimitDoc.exists) {
    const data = rateLimitDoc.data();
    const now = Date.now();
    const oneHour = 60 * 60 * 1000;

    if (data.count >= 3 && (now - data.lastRequest) < oneHour) {
      throw new Error("Rate limit exceeded. Please try again later.");
    }

    if ((now - data.lastRequest) >= oneHour) {
      // Reset counter after 1 hour
      await db.collection("rate_limits").doc(rateLimitKey).set({
        count: 1,
        lastRequest: now,
      });
    } else {
      // Increment counter
      await db.collection("rate_limits").doc(rateLimitKey).update({
        count: data.count + 1,
        lastRequest: now,
      });
    }
  } else {
    // First request
    await db.collection("rate_limits").doc(rateLimitKey).set({
      count: 1,
      lastRequest: Date.now(),
    });
  }
}

// Generate OTP function
exports.generateOTP = onCall({maxInstances: 10}, async (request) => {
  try {
    const {email, phone, type} = request.data;

    if (!email && !phone) {
      throw new Error("Email or phone number is required");
    }

    if (!type || !["registration", "login"].includes(type)) {
      throw new Error("Invalid OTP type");
    }

    // Check rate limiting
    const identifier = email || phone;
    await checkRateLimit(identifier, type);

    // Generate OTP
    const otp = generateOTP();
    const now = Date.now();
    const expiresAt = now + (10 * 60 * 1000); // 10 minutes

    // Store OTP in Firestore
    const otpData = {
      email: email || null,
      phone: phone || null,
      otp: otp,
      type: type,
      created_at: admin.firestore.FieldValue.serverTimestamp(),
      expires_at: new Date(expiresAt),
      verified: false,
      attempts: 0,
    };

    const otpDoc = await db.collection("otp_verifications").add(otpData);

    return {
      success: true,
      message: email ? "OTP sent to email" : "OTP sent to phone",
      otpId: otpDoc.id,
      otp: otp, // For testing purposes only - remove in production
    };
  } catch (error) {
    console.error("Generate OTP error:", error);
    return {
      success: false,
      message: error.message,
    };
  }
});

// Verify OTP function
exports.verifyOTP = onCall({maxInstances: 10}, async (request) => {
  try {
    const {otpId, otp} = request.data;

    if (!otpId || !otp) {
      throw new Error("OTP ID and OTP are required");
    }

    // Get OTP document
    const otpDoc = await db.collection("otp_verifications").doc(otpId).get();

    if (!otpDoc.exists) {
      throw new Error("Invalid OTP ID");
    }

    const otpData = otpDoc.data();

    // Check if OTP is expired
    if (otpData.expires_at.toDate() < new Date()) {
      throw new Error("OTP has expired");
    }

    // Check if already verified
    if (otpData.verified) {
      throw new Error("OTP already verified");
    }

    // Check attempts limit
    if (otpData.attempts >= 5) {
      throw new Error("Too many attempts. Please request a new OTP");
    }

    // Increment attempts
    await db.collection("otp_verifications").doc(otpId).update({
      attempts: otpData.attempts + 1,
    });

    // Verify OTP
    if (otpData.otp !== otp) {
      throw new Error("Invalid OTP");
    }

    // Mark as verified
    await db.collection("otp_verifications").doc(otpId).update({
      verified: true,
    });

    return {
      success: true,
      message: "OTP verified successfully",
      email: otpData.email,
      phone: otpData.phone,
      type: otpData.type,
    };
  } catch (error) {
    console.error("Verify OTP error:", error);
    return {
      success: false,
      message: error.message,
    };
  }
});

// Resend OTP function
exports.resendOTP = onCall({maxInstances: 10}, async (request) => {
  try {
    const {otpId} = request.data;

    if (!otpId) {
      throw new Error("OTP ID is required");
    }

    // Get OTP document
    const otpDoc = await db.collection("otp_verifications").doc(otpId).get();

    if (!otpDoc.exists) {
      throw new Error("Invalid OTP ID");
    }

    const otpData = otpDoc.data();

    // Check if already verified
    if (otpData.verified) {
      throw new Error("OTP already verified");
    }

    // Check rate limiting
    const identifier = otpData.email || otpData.phone;
    await checkRateLimit(identifier, otpData.type);

    // Generate new OTP
    const newOtp = generateOTP();
    const now = Date.now();
    const expiresAt = now + (10 * 60 * 1000); // 10 minutes

    // Update OTP document
    await db.collection("otp_verifications").doc(otpId).update({
      otp: newOtp,
      created_at: admin.firestore.FieldValue.serverTimestamp(),
      expires_at: new Date(expiresAt),
      attempts: 0,
    });

    return {
      success: true,
      message: otpData.email ? "New OTP sent to email" :
        "New OTP sent to phone",
      otp: newOtp, // For testing purposes only - remove in production
    };
  } catch (error) {
    console.error("Resend OTP error:", error);
    return {
      success: false,
      message: error.message,
    };
  }
});
