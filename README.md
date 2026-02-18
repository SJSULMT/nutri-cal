# NutriCal - Nutrition & Exercise Calculator App
### By Tiffany Huynh, Nay Htet, Tyler Biesemeyer, Lu Maw Tun

A barcode-scanning nutrition and exercise calculator app that helps users understand the nutritional content of packaged foods and automatically calculates the amount of exercise needed to burn off the calories they consume.
APK included in repo called "Nutri-Cal.apk"
Backlog included as well called "Group 3 Backlog.pdf"

### Hardware Requirements

#### Android API Level

- **Minimum SDK**: API 29 (Android 10)
- **Target SDK**: API 36
- **Compile SDK**: API 36

#### Required Hardware Features

- **Camera**: Required for barcode scanning functionality (optional)
   - Camera autofocus support (recommended)
- **Internet Connectivity**: Required for fetching nutrition data from Open Food Facts API
- **Storage**: Required for local Room database (scan history and user profile)

#### Optional Hardware Features
- **Vibration**: Used for haptic feedback

#### Software Requirements

- **Java Version**: Java 11

- **Runtime**: Android Runtime (ART)


## Features

### Core Functionality

1. **Barcode Scanning**
   - Real-time barcode scanning using ML Kit
   - Supports UPC, EAN-8, EAN-13 formats
   - Camera integration with CameraX

2. **Nutrition Database Integration**
   - Integration with Open Food Facts API
   - Displays complete nutrition facts
   - Shows Nutri-Score health ratings (A-E)
   - Product information including ingredients and allergens

3. **Exercise Calculation Engine**
   - Calculates exercise duration needed to burn calories
   - Uses MET (Metabolic Equivalent of Task) formula
   - Multiple exercise options:
     - Running (8 mph) - 11.5 METs
     - Cycling - 9.5 METs
     - Light Jogging (5 mph) - 6.0 METs
     - Push-ups - 3.8 METs
     - Sit-ups - 3.8 METs
     - Walking (3-4 mph) - 3.5 METs
     - And more!

4. **User Profile Management**
   - Weight tracking (kg or lbs)
   - Metric/Imperial unit support
   - Personalized exercise calculations

5. **Scan History**
   - Local database storage using Room
   - View all previously scanned products
   - Quick access to past scans

## Technical Architecture

### Technologies Used

- **Language**: Java
- **Minimum SDK**: 29 (Android 10)
- **Target SDK**: 36

### Libraries & Dependencies

- **CameraX**: Camera integration for barcode scanning
- **ML Kit**: Barcode scanning API
- **Retrofit**: REST API client for Open Food Facts
- **Room**: Local database for storing products and user profile
- **Glide**: Image loading and caching
- **Material Design Components**: Modern UI components
- **Lifecycle Components**: ViewModel and LiveData

### Architecture Components

1. **Models**
   - `Product`: Product data model with nutrition information
   - `Exercise`: Exercise with MET values
   - `UserProfile`: User weight and preferences
   - API response models for Open Food Facts

2. **Database (Room)**
   - `ProductDao`: Data access for products
   - `UserProfileDao`: Data access for user profile
   - `AppDatabase`: Main database class

3. **Repository Pattern**
   - `ProductRepository`: Manages product data and API calls
   - `UserProfileRepository`: Manages user profile data

4. **ViewModels**
   - `ProductViewModel`: Manages product-related UI data
   - `UserProfileViewModel`: Manages user profile UI data

5. **Activities**
   - `MainActivity`: Home screen with recent scans
   - `BarcodeScannerActivity`: Camera-based barcode scanner
   - `ProductResultActivity`: Product details and exercise calculations
   - `ProfileActivity`: User profile settings
   - `HistoryActivity`: Full scan history

## Project Structure

```
app/src/main/java/edu/sjsu/android/nutrical/
├── models/
│   ├── Product.java
│   ├── Exercise.java
│   ├── UserProfile.java
│   └── api/
│       ├── OpenFoodFactsResponse.java
│       ├── ProductData.java
│       └── Nutriments.java
├── database/
│   ├── AppDatabase.java
│   ├── ProductDao.java
│   └── UserProfileDao.java
├── repository/
│   ├── ProductRepository.java
│   └── UserProfileRepository.java
├── viewmodels/
│   ├── ProductViewModel.java
│   └── UserProfileViewModel.java
├── adapters/
│   └── ProductAdapter.java
├── api/
│   ├── OpenFoodFactsApi.java
│   └── RetrofitClient.java
├── utils/
│   └── ExerciseCalculator.java
├── MainActivity.java
├── BarcodeScannerActivity.java
├── ProductResultActivity.java
├── ProfileActivity.java
└── HistoryActivity.java
```

## How It Works

### MET Calculation Formula

The app uses the Metabolic Equivalent of Task (MET) formula to calculate exercise duration:

```
Calories Burned = MET × Body Weight (kg) × Duration (hours)
```

Rearranged to calculate duration:

```
Duration (minutes) = (Calories / (MET × Weight)) × 60
```

### Example Calculation

For a 400-calorie food item and a 70kg person:
- **Running (11.5 METs)**: 400 = 11.5 × 70 × hours → **30 minutes**
- **Walking (3.5 METs)**: 400 = 3.5 × 70 × hours → **96 minutes**

## Setup Instructions

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an Existing Project"
   - Navigate to the NutriCal directory

3. **Sync Gradle**
   - Android Studio will automatically sync Gradle dependencies
   - If not, click "File" → "Sync Project with Gradle Files"

4. **Run the App**
   - Connect an Android device or start an emulator
   - Click "Run" (green play button) or press Shift+F10

## Permissions

The app requires the following permissions:
- **CAMERA**: For scanning barcodes
- **INTERNET**: For fetching nutrition data from Open Food Facts API
- **ACCESS_NETWORK_STATE**: To check network connectivity

## API Integration

### Open Food Facts API

- **Base URL**: `https://world.openfoodfacts.org/`
- **Endpoint**: `/api/v0/product/{barcode}.json`
- **Authentication**: Not required
- **Documentation**: https://wiki.openfoodfacts.org/API

## Features in Detail

### Home Screen
- Large "Scan Barcode" button
- Recent scans list (shows last 10 scans)
- Quick access to Profile and History
- Empty state when no scans yet

### Barcode Scanner
- Live camera preview
- Real-time barcode detection
- Visual scanning overlay
- Loading indicator during API fetch
- Automatic transition to results

### Product Results
- Product image, name, and brand
- Nutri-Score with color coding (A=green, E=red)
- Complete nutrition facts panel
- Exercise calculator with dropdown selection
- Dynamic duration calculations
- Ingredients list

### Profile Settings
- Weight input with validation
- Toggle between metric (kg) and imperial (lbs)
- Automatic unit conversion
- Clear history option
- Information about MET calculations

### History
- Chronological list of all scanned products
- Click to view full product details
- Persistent storage using Room database

## Future Enhancements

Potential features for future versions:
- Daily calorie tracking
- Meal planning
- Custom exercise MET values
- Barcode scanning from gallery images
- Export scan history
- Nutritional goals and progress tracking
- Multiple user profiles
- Dark mode support

## Contributing

Contributions are welcome! Please feel free to submit issues or pull requests.

## License

This project is created for educational purposes.

## Credits

- **Open Food Facts**: Nutrition database API
- **Google ML Kit**: Barcode scanning
- **Material Design**: UI components and guidelines

## Support

For issues or questions, please open an issue on the GitHub repository.

---

**Built with ❤️ for better nutrition awareness**
