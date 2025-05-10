plugins {
    // Android application plugin
    id("com.android.application")
    // Google services plugin (for Firebase)
    id("com.google.gms.google-services")
}

android {
    // Your app’s applicationId namespace
    namespace = "com.example.myapp"
    // Android SDK versions
    compileSdk = 35

    defaultConfig {
        // Basic app identifiers and versioning
        applicationId = "com.example.myapp"
        minSdk = 35
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        // Read the Gemini endpoint (including :generateContent and ?key=…) from gradle.properties
        val geminiApiUrl: String by project
        // Expose it into BuildConfig as a String constant
        buildConfigField("String", "GEMINI_API_URL", "\"$geminiApiUrl\"")

        // Instrumentation test runner
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        // Enable generation of BuildConfig fields
        buildConfig = true
    }

    compileOptions {
        // Use Java 11 compatibility (required for Room, etc.)
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // ───────────────────────────────────────────────────────
    // AndroidX core libraries
    // ───────────────────────────────────────────────────────
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("androidx.activity:activity:1.10.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // ───────────────────────────────────────────────────────
    // Room (SQLite ORM) dependencies
    // ───────────────────────────────────────────────────────
    // Runtime library
    implementation("androidx.room:room-runtime:2.5.2")
    implementation(libs.room.external.antlr)
    // Annotation processor to generate the ChatDatabase_Impl class
    annotationProcessor("androidx.room:room-compiler:2.5.2")
    // (Optional) Kotlin Extensions for Room; remove if fully Java
    // implementation("androidx.room:room-ktx:2.5.2")

    // ───────────────────────────────────────────────────────
    // Firebase BOM and Firebase libraries
    // ───────────────────────────────────────────────────────
    implementation(platform("com.google.firebase:firebase-bom:33.13.0"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-messaging")
    implementation("com.google.firebase:firebase-installations")

    // ───────────────────────────────────────────────────────
    // Networking (OkHttp)
    // ───────────────────────────────────────────────────────
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // ───────────────────────────────────────────────────────
    // Testing dependencies
    // ───────────────────────────────────────────────────────
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
