plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.nammahub.app"
    compileSdk = 35
    buildToolsVersion = "35.0.0"

    defaultConfig {
        applicationId = "com.nammahub.app"
        minSdk = 24
        targetSdk = 35
        // CI supplies monotonically increasing values after querying Play tracks.
        // Local builds retain these safe development defaults.
        versionCode = providers.gradleProperty("versionCode").orNull?.toIntOrNull() ?: 1
        versionName = providers.gradleProperty("versionName").orNull ?: "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables { useSupportLibrary = true }

        // Debug defaults are Google's official AdMob TEST ids. Release overrides only the
        // configured app id and banner unit; release ad requests remain disabled until the
        // owner completes the privacy URL, consent, and regional-serving release gates.
        manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
        buildConfigField("String", "AD_BANNER_ID", "\"ca-app-pub-3940256099942544/9214589741\"")
        buildConfigField("String", "AD_INTERSTITIAL_ID", "\"ca-app-pub-3940256099942544/1033173712\"")
        buildConfigField("String", "AD_REWARDED_ID", "\"ca-app-pub-3940256099942544/5224354917\"")
        buildConfigField("String", "AD_APP_OPEN_ID", "\"ca-app-pub-3940256099942544/9257395921\"")
        buildConfigField("String", "PRODUCTION_AD_UNIT_ID", "\"\"")
        buildConfigField("String", "PRIVACY_POLICY_URL", "\"\"")
        buildConfigField("boolean", "RELEASE_AD_CONSENT_READY", "false")
        // AdMob geographic behavior must be confirmed in the account; the Android SDK request
        // API does not provide a reliable India-only serving switch for publisher inventory.
        buildConfigField("boolean", "RELEASE_ADS_INDIA_ONLY_CONFIRMED", "false")
    }

    val envStoreFile = System.getenv("NAMMA_HUB_STORE_FILE")
    val envStorePassword = System.getenv("NAMMA_HUB_STORE_PASSWORD")
    val envKeyAlias = System.getenv("NAMMA_HUB_KEY_ALIAS")
    val envKeyPassword = System.getenv("NAMMA_HUB_KEY_PASSWORD")
    val signingInputs = listOf(envStoreFile, envStorePassword, envKeyAlias, envKeyPassword)
    val signingConfigured = signingInputs.all { !it.isNullOrBlank() }
    require(signingConfigured || signingInputs.all { it.isNullOrBlank() }) {
        "Release signing is partially configured. Set all four NAMMA_HUB_* signing variables."
    }
    require(System.getenv("CI") != "true" || signingConfigured) {
        "CI release builds must provide all four NAMMA_HUB_* signing variables."
    }
    if (signingConfigured) {
        signingConfigs {
            create("release") {
                storeFile = file(requireNotNull(envStoreFile))
                storePassword = requireNotNull(envStorePassword)
                keyAlias = requireNotNull(envKeyAlias)
                keyPassword = requireNotNull(envKeyPassword)
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            manifestPlaceholders["admobAppId"] = "ca-app-pub-5188079514897026~6613720125"
            buildConfigField("String", "AD_BANNER_ID", "\"ca-app-pub-5188079514897026/7526687400\"")
            // No production full-screen placements have been approved.
            buildConfigField("String", "AD_INTERSTITIAL_ID", "\"\"")
            buildConfigField("String", "AD_REWARDED_ID", "\"\"")
            buildConfigField("String", "AD_APP_OPEN_ID", "\"\"")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "META-INF/LICENSE*",
                "META-INF/NOTICE*",
                "META-INF/DEPENDENCIES"
            )
        }
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        optIn.add("androidx.compose.material3.ExperimentalMaterial3Api")
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.04.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.5")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")

    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Room 2.6.1's KSP processor fails on suspend DAO methods returning Unit with KSP2
    // (Kotlin 2.3.x), reporting "unexpected jvm signature V". Room 2.8.4 fixes this.
    val room = "2.8.4"
    implementation("androidx.room:room-runtime:$room")
    implementation("androidx.room:room-ktx:$room")
    ksp("androidx.room:room-compiler:$room")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    // QR generation + decoding (offline, Apache-2.0)
    implementation("com.google.zxing:core:3.5.3")
    // Camera preview + frame analysis for the QR/barcode scanner
    val cameraX = "1.4.0"
    implementation("androidx.camera:camera-core:$cameraX")
    implementation("androidx.camera:camera-camera2:$cameraX")
    implementation("androidx.camera:camera-lifecycle:$cameraX")
    implementation("androidx.camera:camera-view:$cameraX")
    implementation("com.google.guava:guava:33.3.1-android")

    // Google Mobile Ads SDK and UMP consent platform. Play policy declarations remain manual.
    // Docs: https://developers.google.com/admob/android/quick-start
    implementation("com.google.android.gms:play-services-ads:25.5.0")
    implementation("com.google.android.ump:user-messaging-platform:4.0.0")

    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("androidx.test.ext:junit:1.2.1")
    testImplementation("androidx.room:room-testing:2.6.1")

    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
