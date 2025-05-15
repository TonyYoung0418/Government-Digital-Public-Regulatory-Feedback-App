// File: app/build.gradle.kts

import org.gradle.testing.jacoco.tasks.JacocoReport

plugins {
    // Android application plugin
    id("com.android.application")
    // Google services plugin for Firebase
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
        // Generate BuildConfig to reference GEMINI_API_URL
        buildConfig = true
    }

    packagingOptions {
        // Include only one copy of the Mockito MockMaker plugin
        pickFirst("mockito-extensions/org.mockito.plugins.MockMaker")
    }

    compileOptions {
        // Use Java 11 compatibility required by Room and other libraries
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildTypes {
        getByName("debug") {
            // Enable coverage collection for unit and instrumentation tests
            enableUnitTestCoverage = true
            enableAndroidTestCoverage = true
        }
        getByName("release") {
            // Disable code shrinking for release builds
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
    // AndroidX Core and UI libraries
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("androidx.activity:activity:1.10.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

    // Room persistence library
    implementation("androidx.room:room-runtime:2.5.2")
    implementation(libs.androidx.espresso.intents)
    annotationProcessor("androidx.room:room-compiler:2.5.2")

    // Firebase BoM and individual libraries
    implementation(platform("com.google.firebase:firebase-bom:33.13.0"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-messaging")
    implementation("com.google.firebase:firebase-installations")

    // Networking (OkHttp)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Unit testing libraries
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito:mockito-core:4.8.0")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    testImplementation("org.hamcrest:hamcrest-library:2.2")
    testImplementation("androidx.test:core:1.4.0")

    // Android instrumentation testing libraries
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.uiautomator:uiautomator:2.2.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("org.mockito:mockito-android:4.+")
    androidTestImplementation("com.linkedin.dexmaker:dexmaker-mockito:2.+")
}

// Task: Generate JaCoCo coverage report for unit tests
tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")

    reports {
        // Enable HTML and XML reports
        html.required.set(true)
        xml.required.set(true)
        csv.required.set(false)
    }

    val fileFilter = listOf(
        "**/R.class",
        "**/R$*.class",
        "**/BuildConfig.*",
        "**/Manifest*.*",
        "**/*Test*.*",
        "android/**/*.*"
    )
    val kotlinDebugTree = fileTree("$buildDir/tmp/kotlin-classes/debug") {
        exclude(fileFilter)
    }
    val javaDebugTree = fileTree("$buildDir/intermediates/javac/debug/classes") {
        exclude(fileFilter)
    }

    classDirectories.setFrom(files(kotlinDebugTree, javaDebugTree))
    sourceDirectories.setFrom(files("src/main/java", "src/main/kotlin"))
    executionData.setFrom(
        fileTree(buildDir) {
            include("**/*.exec", "**/*.ec")
        }
    )
}

// Task: Generate JaCoCo coverage report for Android instrumentation tests
tasks.register<JacocoReport>("jacocoAndroidTestReport") {
    dependsOn("connectedDebugAndroidTest")
    group = "verification"
    description = "Generate JaCoCo coverage report for Android instrumentation tests"

    sourceDirectories.setFrom(files("src/main/java"))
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
    executionData.setFrom(
        fileTree("$buildDir/outputs/code_coverage/") {
            include("**/*.ec")
        }
    )

    reports {
        html.required.set(true)
        html.outputLocation.set(layout.buildDirectory.dir("reports/jacoco/androidHtml"))
        xml.required.set(true)
        xml.outputLocation.set(layout.buildDirectory.file("reports/jacoco/android.xml"))
    }
}

// Task: Generate combined JaCoCo report from unit and instrumentation tests
tasks.register<JacocoReport>("jacocoMergedReport") {
    group = "verification"
    description = "Generate combined coverage report from unit and instrumentation tests"

    dependsOn("testDebugUnitTest", "createDebugCoverageReport")

    val unitTestExec = file("$buildDir/jacoco/testDebugUnitTest.exec")
    val androidTestExec = file("$buildDir/outputs/code_coverage/debugAndroidTest/connected/coverage.ec")
    executionData.setFrom(files(unitTestExec, androidTestExec))

    classDirectories.setFrom(
        fileTree("$buildDir/intermediates/javac/debug/classes") {
            exclude(
                "**/R.class",
                "**/R$*.class",
                "**/BuildConfig.*",
                "**/databinding/**"
            )
        }
    )
    sourceDirectories.setFrom(files("src/main/java", "src/main/kotlin"))

    reports {
        xml.required.set(true)
        html.required.set(true)
        html.outputLocation.set(layout.buildDirectory.dir("reports/coverage"))
    }
}

// Hook merged JaCoCo report into the check lifecycle
tasks.named("check") {
    dependsOn("jacocoMergedReport")
}
