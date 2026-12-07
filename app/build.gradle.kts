import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Χωρίς προσωπική ρύθμιση Firebase το project ανοίγει σε οθόνη οδηγιών.
val firebaseConfigured = file("google-services.json").isFile
if (firebaseConfigured) apply(plugin = "com.google.gms.google-services")
val secrets = Properties()
val secretsFile = rootProject.file("secrets.properties")
if (secretsFile.exists()) secretsFile.inputStream().use { secrets.load(it) }
val mapsApiKey = secrets.getProperty("MAPS_API_KEY", "").trim()
val mapsConfigured = mapsApiKey.isNotEmpty() && mapsApiKey != "YOUR_API_KEY"

android {
    namespace = "gr.edu.samosaed"
    compileSdk = 35
    defaultConfig {
        applicationId = "gr.edu.samosaed"
        minSdk = 23
        targetSdk = 35
        versionCode = 3
        versionName = "3.0-simple"
        manifestPlaceholders["MAPS_API_KEY"] = if (mapsConfigured) mapsApiKey else ""
        buildConfigField("boolean", "MAPS_CONFIGURED", mapsConfigured.toString())
        buildConfigField("boolean", "FIREBASE_CONFIGURED", firebaseConfigured.toString())
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.04.01"))
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("com.google.maps.android:maps-compose:6.4.1")
    implementation(platform("com.google.firebase:firebase-bom:34.4.0"))
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-messaging")
}
