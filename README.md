# Kutira-Kushala

Kutira-Kushala is an Android marketplace app for connecting cottage-industry producers with wholesale buyers. Producers can create a business profile, list products, publish capacity details, and share contact channels. Buyers can browse businesses, filter by category and order availability, and view product and contact details.

## Features

- Google/Firebase sign-in flow with role selection for producers and buyers.
- Producer dashboard for managing business profile, capacity, and product listings.
- Product editor with category, pricing, quantity, capacity, image, and description fields.
- Buyer directory with category filtering and an accepting-orders filter.
- Business detail pages with product summaries, phone dial, and WhatsApp contact actions.
- Firebase Firestore-backed users, businesses, and product collections.
- Firebase Storage-backed image uploads with local image compression.
- Template-based GenAI helper for product descriptions and business taglines.
- Demo catalog merge support for buyer directory browsing.

## Tech Stack

- Kotlin
- Android Jetpack Compose
- Material 3
- Navigation Compose
- Firebase Authentication
- Cloud Firestore
- Firebase Storage
- Coil for image loading
- Kotlin Coroutines and Flow
- Gradle Kotlin DSL

## Project Structure

```text
.
+-- app/
|   +-- src/main/java/com/example/kutira_kushala/
|   |   +-- data/
|   |   |   +-- genai/              # Template-based description/tagline helper
|   |   |   +-- model/              # Business, product, role, and category models
|   |   |   +-- repo/               # Firebase repositories
|   |   |   +-- DemoCatalog.kt
|   |   |   +-- DirectoryFilter.kt
|   |   |   +-- ImageCompressor.kt
|   |   +-- navigation/             # App route definitions
|   |   +-- ui/
|   |   |   +-- screens/            # Compose screens
|   |   |   +-- theme/              # App theme
|   |   |   +-- viewmodel/          # Buyer directory state
|   |   +-- KutiraApp.kt
|   |   +-- MainActivity.kt
|   +-- google-services.json        # Firebase Android config
+-- firebase.json
+-- firestore.rules
+-- firestore.indexes.json
+-- storage.rules
+-- gradle/
```

## Requirements

- Android Studio with Android Gradle Plugin support.
- JDK 11 or newer.
- Android SDK for compile SDK 36.
- Firebase project configured for Android.
- A valid `app/google-services.json` file.

## Getting Started

1. Clone or open the project in Android Studio.
2. Confirm `app/google-services.json` belongs to your Firebase project.
3. Enable these Firebase products:
   - Authentication with Google sign-in.
   - Cloud Firestore.
   - Firebase Storage.
4. Sync Gradle.
5. Build and run the `app` configuration on an emulator or Android device.

## Firebase Deployment

The repository includes Firestore and Storage rules plus Firestore indexes.

```bash
firebase deploy --only firestore:rules,firestore:indexes,storage
```

Firestore structure used by the app:

```text
users/{userId}
businesses/{businessId}
businesses/{businessId}/products/{productId}
```

Storage image uploads are scoped under:

```text
businesses/{businessId}/...
```

## Common Commands

Run unit tests:

```bash
./gradlew test
```

Run Android instrumentation tests:

```bash
./gradlew connectedAndroidTest
```

Build a debug APK:

```bash
./gradlew assembleDebug
```

Build a release APK:

```bash
./gradlew assembleRelease
```

On Windows PowerShell, use:

```powershell
.\gradlew.bat assembleDebug
```

## Main Screens

- `BootstrapScreen` decides the first route based on auth and saved role.
- `SignInScreen` handles Google/Firebase sign-in.
- `RoleSelectScreen` stores whether the user is a producer or buyer.
- `ProducerHomeScreen` shows producer profile and product listings.
- `ProfileEditorScreen` edits business details and capacity.
- `ProductEditorScreen` creates and updates product listings.
- `BuyerDirectoryScreen` lists available producer businesses.
- `BusinessDetailScreen` shows business details, products, and contact actions.

## Notes

- Firestore business document IDs are expected to match the producer user ID for write access.
- Public reads are allowed for businesses and products, while user documents are private to the signed-in user.
- Storage writes are limited to authenticated owners, image content types, and files below 5 MB.
- `GenAiHelper` is currently a template-based MVP layer and can be replaced with Gemini or another remote API when API keys and backend routing are configured.
