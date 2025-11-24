plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.carlos.frutipro"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.carlos.frutipro"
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

    // Cliente MQTT actualizado y compatible con AndroidX
    implementation("com.github.hannesa2:paho.mqtt.android:4.2.4")
    implementation("org.eclipse.paho:org.eclipse.paho.client.mqttv3:1.2.5")

    // libreria para las animaciones
    implementation("com.airbnb.android:lottie:3.0.1")

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}