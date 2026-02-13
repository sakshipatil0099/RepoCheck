plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.ssmad"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.ssmad"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // RepoCheck Dependencies - Networking
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    
    // RepoCheck Dependencies - JSON Parsing
    implementation("com.google.code.gson:gson:2.10.1")
    
    // RepoCheck Dependencies - Google Generative AI (Gemini)
    implementation("com.google.ai.client.generativeai:generativeai:0.7.0")
    
    // Guava - Required by Gemini SDK for async operations
    implementation("com.google.guava:guava:32.1.3-android")
    
    // RepoCheck Dependencies - AndroidX Lifecycle & ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.6.2")
    implementation("androidx.lifecycle:lifecycle-livedata:2.6.2")
    implementation("androidx.lifecycle:lifecycle-runtime:2.6.2")
    
    // CardView for results display
    implementation("androidx.cardview:cardview:1.0.0")
}