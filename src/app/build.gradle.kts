// File: app/build.gradle.kts

import org.gradle.testing.jacoco.tasks.JacocoReport

plugins {
    // Android application plugin
    id("com.android.application")
    // Google services plugin (for Firebase)
    id("com.google.gms.google-services")
    // JaCoCo plugin for code coverage
    id("jacoco")
}

android {
    namespace = "com.example.myapp"
    compileSdk = 35

    defaultConfig {
        // Application identifiers and versioning
        applicationId = "com.example.myapp"
        minSdk = 35
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        // Inject Gemini API URL from gradle.properties into BuildConfig
        val geminiApiUrl: String by project
        buildConfigField("String", "GEMINI_API_URL", "\"$geminiApiUrl\"")

        // Instrumentation test runner for Espresso
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        // Generate BuildConfig so we can reference GEMINI_API_URL
        buildConfig = true
    }

    compileOptions {
        // Use Java 11 compatibility required by Room, etc.
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildTypes {
        debug {
            // Enable coverage collection for instrumentation tests
            isTestCoverageEnabled = true
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

// Configure JaCoCo tool version globally
jacoco {
    toolVersion = "0.8.12"
}

dependencies {
    // ───────────────────────────────────────────────────────
    // AndroidX Core & UI libraries
    // ───────────────────────────────────────────────────────
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("androidx.activity:activity:1.10.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

    // ───────────────────────────────────────────────────────
    // Room (SQLite ORM)
    // ───────────────────────────────────────────────────────
    implementation("androidx.room:room-runtime:2.5.2")
    implementation(libs.room.external.antlr)
    implementation(libs.androidx.espresso.intents)
    implementation(libs.androidx.uiautomator)
    testImplementation(libs.androidx.junit)
    annotationProcessor("androidx.room:room-compiler:2.5.2")
    // (Optional) Kotlin extensions – remove if fully Java
    // implementation("androidx.room:room-ktx:2.5.2")

    // ───────────────────────────────────────────────────────
    // Firebase BoM + individual libraries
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
    // Unit & Instrumentation testing
    // ───────────────────────────────────────────────────────
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito:mockito-core:4.8.0")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    testImplementation("org.hamcrest:hamcrest-library:2.2")

    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.uiautomator:uiautomator:2.2.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}

// ────────────────────────────────────────────────────────────
// Task: Generate JaCoCo coverage report for unit tests
// ────────────────────────────────────────────────────────────
tasks.register<JacocoReport>("jacocoTestReport") {
    // Make sure unit tests run first
    dependsOn("testDebugUnitTest")
    group = "verification"
    description = "Generate JaCoCo coverage reports for unit tests."

    // Filter out auto-generated and irrelevant classes
    val fileFilter = listOf(
        "**/R.class",
        "**/R$*.class",
        "**/BuildConfig.*",
        "**/Manifest*.*",
        "**/*Test*.*"
    )

    // Locate compiled class files
    val debugTree = fileTree("${buildDir}/intermediates/javac/debug") {
        exclude(fileFilter)
    }

    // Specify source directories
    sourceDirectories.setFrom(files("src/main/java"))
    classDirectories.setFrom(files(debugTree))

    // Execution data from unit test run
    executionData.setFrom(
        fileTree(buildDir) {
            include("jacoco/testDebugUnitTest.exec")
        }
    )

    reports {
        // Generate HTML report
        html.required.set(true)
        html.outputLocation.set(layout.buildDirectory.dir("reports/jacoco/html"))

        // Generate XML report (for CI integration)
        xml.required.set(true)
        xml.outputLocation.set(layout.buildDirectory.file("reports/jacoco/report.xml"))

        // CSV not needed
        csv.required.set(false)
    }
}

// ────────────────────────────────────────────────────────────
// Task: Generate JaCoCo coverage report for Espresso (instrumentation) tests
// ────────────────────────────────────────────────────────────
tasks.register<JacocoReport>("jacocoAndroidTestReport") {
    // Optionally depend on instrumentation test execution
    dependsOn("connectedDebugAndroidTest")

    group = "verification"
    description = "Generate JaCoCo coverage reports for Espresso (instrumentation) tests."

    // Specify source directories
    sourceDirectories.setFrom(files("src/main/java"))

    // Specify class directories and exclude auto-generated classes
    classDirectories.setFrom(
        fileTree("$buildDir/intermediates/javac/debug") {
            exclude(
                "**/R.class",
                "**/R$*.class",
                "**/BuildConfig.*",
                "**/Manifest*.*"
            )
        }
    )

    // Execution data from connectedDebugAndroidTest
    executionData.setFrom(
        fileTree("$buildDir/outputs/code_coverage/") {
            include("**/*.ec")
        }
    )

    reports {
        // Generate HTML report
        html.required.set(true)
        html.outputLocation.set(layout.buildDirectory.dir("reports/jacoco/androidHtml"))

        // Generate XML report (for CI integration)
        xml.required.set(true)
        xml.outputLocation.set(layout.buildDirectory.file("reports/jacoco/android.xml"))
    }
}
