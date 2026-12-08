plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.abhiraj.expertbrowser"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.abhiraj.expertbrowser"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
