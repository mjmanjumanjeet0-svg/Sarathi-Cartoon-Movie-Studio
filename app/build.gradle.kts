plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.sarathi.cartoonstudio"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.sarathi.cartoonstudio"
        minSdk = 24
        targetSdk = 35
        versionCode = 38
        versionName = "0.38.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
