plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "pe.edu.upeu.panandino"
    compileSdk = 35
    defaultConfig {
        applicationId = "pe.edu.upeu.panandino"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        val urlApi = providers.gradleProperty("PANANDINO_API_URL").orElse("http://10.0.2.2:18092").get()
        buildConfigField("String", "URL_API", "\"$urlApi\"")
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions { jvmTarget = "11" }
}
dependencies {
    implementation(project(":shared"))
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation(platform("androidx.compose:compose-bom:2025.03.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
}
