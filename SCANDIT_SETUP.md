# Scandit SDK Setup Instructions

## ⚠️ IMPORTANT: Add Your License Key

Before running the app, you MUST add your Scandit license key!

### Step 1: Add Your License Key

1. Open the file: `app/src/main/java/edu/sjsu/android/nutrical/config/ScanditConfig.java`
2. Find this line:
   ```java
   public static final String SCANDIT_LICENSE_KEY = "YOUR_SCANDIT_LICENSE_KEY_HERE";
   ```
3. Replace `YOUR_SCANDIT_LICENSE_KEY_HERE` with your actual Scandit license key
4. Save the file

### Where to Get Your License Key

1. Go to: https://ssl.scandit.com/dashboard/
2. Sign in to your Scandit account
3. Navigate to "Projects" → Select your project
4. Copy the license key
5. Paste it into `ScanditConfig.java`

---

## 🎉 What Changed

The app has been completely restructured with Scandit SDK and modern navigation!

### New Architecture

**Before:**
```
MainActivity (Home) → BarcodeScannerActivity → ProductResultActivity
                   → HistoryActivity
                   → ProfileActivity
```

**After (Fragment-based with Bottom Navigation):**
```
MainActivity
├── ScannerFragment (default, launches first!) 🎯
├── HomeFragment (recent scans)
├── HistoryFragment (full history)
└── ProfileFragment (settings)

ProductResultActivity (separate full-screen)
```

### Key Improvements

✅ **Immediate Scanner Access** - App launches directly into the scanner
✅ **Bottom Navigation** - Easy access to all features
✅ **Scandit SDK** - Enterprise-grade barcode scanning
✅ **Better UI** - Professional frame overlay (no more white square!)
✅ **Faster Performance** - Scandit handles poor lighting & damaged barcodes better
✅ **Modern Architecture** - Single Activity with Fragments

---

## 📱 New User Flow

1. **App Opens** → Scanner Fragment (ready to scan!)
2. **Scan Barcode** → Fetches product data → Shows results
3. **Navigate** → Use bottom nav to switch between:
   - 📷 Scanner
   - 🏠 Home (recent scans)
   - 📜 History (all scans)
   - 👤 Profile (weight settings)

---

## 🗂️ New File Structure

### Created Files

**Configuration:**
- `config/ScanditConfig.java` - Centralized Scandit settings

**Fragments:**
- `fragments/ScannerFragment.java` - Scandit barcode scanner
- `fragments/HomeFragment.java` - Recent scans list
- `fragments/HistoryFragment.java` - Full scan history
- `fragments/ProfileFragment.java` - User profile & settings

**Layouts:**
- `layout/fragment_scanner.xml`
- `layout/fragment_home.xml`
- `layout/fragment_history.xml`
- `layout/fragment_profile.xml`
- `menu/bottom_navigation_menu.xml`
- `color/bottom_nav_item_color.xml`

### Deleted Files

**Old Activities (replaced by fragments):**
- ❌ `BarcodeScannerActivity.java`
- ❌ `HistoryActivity.java`
- ❌ `ProfileActivity.java`

**Old Layouts:**
- ❌ `activity_barcode_scanner.xml`
- ❌ `activity_history.xml`
- ❌ `activity_profile.xml`
- ❌ `scanner_overlay.xml` (Scandit has built-in overlay)

### Modified Files

**Updated:**
- ✏️ `MainActivity.java` - Now manages fragments & bottom nav
- ✏️ `activity_main.xml` - Contains fragment container & bottom nav
- ✏️ `AndroidManifest.xml` - Added VIBRATE permission, removed old activities
- ✏️ `gradle/libs.versions.toml` - Replaced ML Kit with Scandit
- ✏️ `app/build.gradle.kts` - Updated dependencies

---

## 🔧 Dependencies Added

```gradle
// Scandit Barcode Scanning SDK
implementation 'com.scandit.datacapture:core:7.0.2'
implementation 'com.scandit.datacapture:barcode:7.0.2'
```

**Removed:**
- ML Kit Barcode Scanning
- CameraX libraries (Scandit has its own camera management)

---

## 📋 Permissions

Added to `AndroidManifest.xml`:
```xml
<uses-permission android:name="android.permission.VIBRATE" />
```

This enables haptic feedback when scanning barcodes.

---

## 🚀 How to Run

1. **Add your Scandit license key** (see Step 1 above) ⚠️
2. **Sync Gradle** - Android Studio will download Scandit SDK
3. **Run the app** - Scanner will launch immediately!
4. **Test scanning** - Point at any product barcode

---

## 🎯 Scandit Features Enabled

- **Symbologies:** EAN13, EAN8, UPC-A, UPC-E, Code128, Code39, QR codes
- **Duplicate Filter:** Prevents scanning same code within 500ms
- **Frame Overlay:** Professional green border (BarcodeCaptureOverlayStyle.FRAME)
- **Camera Settings:** Optimized settings recommended by Scandit
- **Error Handling:** Graceful permission requests & error messages

---

## 🐛 Troubleshooting

### Scanner Not Working?

1. **Check license key** - Make sure it's added to `ScanditConfig.java`
2. **Camera permission** - Grant camera permission when prompted
3. **Internet connection** - Required for license validation
4. **Sync Gradle** - Make sure Scandit libraries are downloaded

### Build Errors?

1. **Clean & Rebuild** - `Build` → `Clean Project` → `Rebuild Project`
2. **Invalidate Caches** - `File` → `Invalidate Caches / Restart`
3. **Check Gradle** - Ensure `mavenCentral()` repository is configured

### Scanner Shows Black Screen?

- **Grant camera permission** - Check app settings
- **Hardware acceleration** - Should be enabled in manifest (already configured)

---

## 📚 Resources

- **Scandit Documentation:** https://docs.scandit.com/sdks/android/
- **License Dashboard:** https://ssl.scandit.com/dashboard/
- **Sample Code:** https://github.com/Scandit/datacapture-android-samples
- **Support:** Contact Scandit support if you have license issues

---

## ✅ Next Steps

1. **Add your license key** to `ScanditConfig.java`
2. **Run the app** and test scanning
3. **Customize colors** in `colors.xml` if desired
4. **Adjust MET values** in `ExerciseCalculator.java` if needed
5. **Test with real products** to verify Open Food Facts API integration

---

**Happy Scanning! 📱🔍**
