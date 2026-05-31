# Government Digital Public Regulatory Feedback App

An Android application for browsing public regulations, collecting citizen feedback, and helping government administrators review responses. The app was built as a COMP2100/COMP6442 group project and combines Firebase-backed data storage, local XML/JSON seed data, search/filter tools, user/admin workflows, and an AI chat assistant.

## Features

- User and administrator login flows with role-based dashboards.
- Regulation browsing by category, detail pages, and keyword/category search.
- Public feedback submission, feedback detail views, comments, likes, and personal feedback management.
- User profile editing, privacy controls, and account deletion support.
- Administrator tools for viewing users, managing regulations, searching feedback, and reviewing summary charts.
- AI chat assistant powered by Gemini, with local chat history persisted through Room.
- Initial data import from XML/JSON assets into Firebase Firestore.
- Unit, integration, UI, and coverage tasks configured with JUnit, Mockito, Espresso, UiAutomator, and JaCoCo.

## Tech Stack

- Language: Java
- Platform: Android, min SDK 31, target SDK 35
- Build system: Gradle Kotlin DSL
- Backend services: Firebase Firestore, Firebase Analytics, Firebase Messaging, Firebase Installations
- Local persistence: Room
- Networking: OkHttp
- Charts: MPAndroidChart
- Testing: JUnit 4, Mockito, AndroidX Test, Espresso, UiAutomator, JaCoCo

## Project Structure

```text
.
├── README.md
├── gpSpec/                  # Original assignment specification
├── items/                   # Reports, media, APK, meeting notes, and project artifacts
└── src/                     # Android Studio project root
    ├── app/
    │   ├── src/main/assets/ # XML seed data
    │   ├── src/main/java/com/example/myapp/
    │   │   ├── ai/          # Gemini client and chat prompt code
    │   │   ├── data/        # Parsers, data sources, uploaders, and Room chat storage
    │   │   ├── model/       # Data models
    │   │   ├── parser/      # Tokenizer/parser for search expressions
    │   │   ├── repository/  # Firestore repositories and AVL-backed data access
    │   │   ├── search/      # Search helpers for regulations, feedback, and users
    │   │   ├── service/     # App business logic
    │   │   ├── util/        # AVL tree, mappers, and data utilities
    │   │   ├── view/        # Activities and RecyclerView adapters
    │   │   └── viewmodel/   # Chat view model
    │   ├── src/test/        # Local unit tests
    │   └── src/androidTest/ # Instrumented, integration, and UI tests
    └── gradle/              # Gradle wrapper files
```

## Getting Started

### Prerequisites

- Android Studio
- JDK 11 or later
- Android SDK 35
- A Firebase project with Firestore enabled
- A Gemini API key if the AI chat feature is used

### Setup

1. Clone the repository.

   ```bash
   git clone https://github.com/TonyYoung0418/Government-Digital-Public-Regulatory-Feedback-App.git
   cd Government-Digital-Public-Regulatory-Feedback-App/src
   ```

2. Add Firebase configuration.

   Place your Android Firebase `google-services.json` file at:

   ```text
   src/app/google-services.json
   ```

3. Configure the Gemini endpoint.

   In `src/gradle.properties`, define:

   ```properties
   geminiApiUrl=https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=YOUR_API_KEY
   ```

4. Open `src/` in Android Studio, let Gradle sync, and run the `app` configuration on an emulator or Android device.

## Build and Test

Run commands from the Android project directory:

```bash
cd src
```

Build a debug APK:

```bash
./gradlew assembleDebug
```

Run local unit tests:

```bash
./gradlew testDebugUnitTest
```

Run instrumented tests on a connected emulator/device:

```bash
./gradlew connectedDebugAndroidTest
```

Generate JaCoCo unit-test coverage:

```bash
./gradlew jacocoTestReport
```

Generate merged coverage:

```bash
./gradlew jacocoMergedReport
```

Coverage reports are written under `src/app/build/reports/`.

## Seed Data

The app includes local seed data in `src/app/src/main/assets/`:

- `admin.xml`
- `user.xml`
- `categories.xml`
- `feedback.xml`
- `comments.xml`

`UploadManager` coordinates initial upload into Firebase using the uploader classes under `data/uploader/`.

## Default Marker Accounts

The project report lists the following marker accounts:

| Role | Username | Password |
| --- | --- | --- |
| User | `comp2100@anu.edu.au` | `comp2100` |
| User | `comp6442@anu.edu.au` | `comp6442` |

Availability depends on the connected Firebase data set.

## Notes

- The Android project lives in the `src/` directory, so Gradle commands should be run from there.
- Firebase and Gemini credentials should be treated as private project configuration for any public deployment.
- Additional project documentation, diagrams, reports, and demo media are kept in `items/`.
