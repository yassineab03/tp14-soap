plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "ma.projet.soapclient"
    compileSdk = 35

    defaultConfig {
        applicationId = "ma.projet.soapclient"
        minSdk = 21
        targetSdk = 34
        val endpoint = providers.gradleProperty("soapUrl").orElse("http://10.0.2.2:8082/ws")
        buildConfigField("String", "SOAP_URL", "\"${endpoint.get()}\"")
    }

    buildFeatures { buildConfig = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("com.google.android.material:material:1.4.0")
    implementation("com.google.code.ksoap2-android:ksoap2-android:3.6.4")
}
