plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.uchistudios.uchiosmobiletest"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.uchistudios.uchiosmobiletest"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }
}
