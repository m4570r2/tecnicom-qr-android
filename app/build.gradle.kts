plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
 namespace = "cl.tecnicom.qr"
 compileSdk = 35
 defaultConfig { applicationId = "cl.tecnicom.qr"; minSdk = 26; targetSdk = 35; versionCode = 10100; versionName = "1.1.0" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
dependencies {
 implementation("androidx.core:core-ktx:1.15.0")
 implementation("androidx.activity:activity-ktx:1.9.3")
 implementation("com.journeyapps:zxing-android-embedded:4.3.0")
 implementation("com.google.zxing:core:3.5.3")
}
