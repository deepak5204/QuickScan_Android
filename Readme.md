# QuickScan 📷

**QuickScan** is a lightweight Android application for scanning QR codes and product barcodes in real time. It uses CameraX for camera integration and Google ML Kit for barcode recognition, with Room Database for locally storing scan history.

The application is designed to provide a simple, fast, and offline scanning experience.

## ✨ Features

- **Real-Time Scanning:** Scan QR codes and supported product barcodes using the device camera.
- **Offline Barcode Recognition:** Uses **Google's bundled ML Kit** barcode scanning model.
- **Multiple Barcode Formats:** Supports QR Code, EAN-13, EAN-8, UPC-A, and UPC-E.
- **Scan Results:** Displays the decoded content and barcode format.
- **Duplicate Detection:** Prevents consecutive duplicate scan results.
- **Local Scan History:** Automatically saves scan results in a Room database.
- **History Management:** View previous scans and delete individual records.
- **Camera Permission Handling:** Handles camera permission requests and denied-permission scenarios.

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Jetpack Compose | Declarative UI |
| CameraX | Camera preview and image analysis |
| Google ML Kit | QR and barcode recognition |
| Room Database | Local data persistence |
| Hilt | Dependency injection |
| Kotlin Coroutines | Asynchronous operations |
| StateFlow | Reactive UI state management |
| Navigation Compose | Screen navigation |
| MVVM | Application architecture |

## 🏗️ Architecture

QuickScan follows **MVVM with a lightweight Clean Architecture approach**.

## 📂 Project Structure

```text
com.example.quickscan/
│
├── app/
│   └── QuickScanApp.kt
│
├── camera/
│   ├── analysis/
│   ├── barcode/
│   └── controller/
│
├── data/
│   ├── local/
│   │   ├── dao/
│   │   └── entity/
│   └── repository/
│
├── di/
│   ├── DatabaseModule.kt
│   └── RepositoryModule.kt
│
├── domain/
│   ├── model/
│   └── repository/
│
├── presentation/
│   ├── navigation/
│   ├── screen/
│   ├── ScanUiState.kt
│   └── ScanViewModel.kt
│
└── MainActivity.kt
```


### Camera Processing Pipeline

```text
CameraX Preview
      |
      v
ImageAnalysis
      |
      v
FrameAnalyzer
      |
      v
ML Kit Barcode Scanner
      |
      v
BarcodeMapper
      |
      v
ScanViewModel
      |
      ├── Update Scanner UI
      |
      └── Save Result to Room
```

## 📱 Application Screens

### Scanner Screen
- Opens directly when the application launches.
- Displays the live camera preview.
- Detects supported QR codes and barcodes.
- Displays decoded content and barcode format.
- Provides access to scan history.

### History Screen
- Displays previously scanned QR codes and barcodes.
- Shows decoded content, barcode format, and scan date.
- Allows users to delete individual records.


## 🚀 Getting Started

1. Clone the repository:

   ```bash
   git clone https://github.com/deepak5204/QuickScan_Android.git
   ```

2. Open the project in Android Studio.

3. Allow Gradle to sync and download dependencies.

4. Connect an Android device or start an emulator.

5. Run the application.

6. Grant camera permission when prompted.

## 🧪 Testing

The application has been manually tested for:

- Camera permission handling.
- Camera preview initialization.
- QR code and supported barcode recognition.
- Barcode result display.
- Consecutive duplicate detection.
- Saving scan results to local storage.
- Displaying scan history.
- Deleting individual history records.
- Navigation between Scanner and History screens.
- Returning to the scanner after navigating away.

## 🎯 Project Goals

This project was developed to gain practical experience with:

- CameraX camera integration.
- Real-time image analysis.
- ML Kit barcode recognition.
- Managing camera resources and image frames.
- MVVM and lightweight Clean Architecture.
- Room database integration with Kotlin Flow.
- Dependency injection using Hilt.
- Reactive UI development with Jetpack Compose.

## 🔮 Future Improvements

Potential improvements include:

- Better handling of long QR code content.
- Improved scanner UI and user feedback.
- Additional barcode format support.
- Further camera lifecycle and performance optimization.
