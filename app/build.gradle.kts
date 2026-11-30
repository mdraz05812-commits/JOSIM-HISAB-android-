plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android") version "2.0.21"
}



dependencies {
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("androidx.webkit:webkit:1.12.1")
}
android {
    namespace = "com.josim.hisab"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.josim.hisab"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
