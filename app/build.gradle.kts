plugins {
id("com.android.application")
id("org.jetbrains.kotlin.android")
}

android {
namespace = "com.example.ankiaitutor"
compileSdk = 35

defaultConfig {
    applicationId = "com.example.ankiaitutor"
    minSdk = 26
    targetSdk = 35
    versionCode = 1
    versionName = "1.0"
}

buildFeatures {
    buildConfig = true
}
}

dependencies {
implementation("com.squareup.okhttp3:okhttp:4.12.0")
}
