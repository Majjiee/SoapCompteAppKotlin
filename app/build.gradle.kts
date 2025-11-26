plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "ma.projet.soapclient"
    compileSdk = 36

    defaultConfig {
        applicationId = "ma.projet.soapclient"
        minSdk = 21
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        manifestPlaceholders["cleartextTrafficPermitted"] = "true"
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

    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("com.google.android.material:material:1.12.0")

    // SOAP library
    implementation("com.github.simpligility.ksoap2-android:ksoap2-base:3.6.4") {
        exclude(group = "net.sourceforge.kobjects", module = "kobjects-j2me")
        exclude(group = "net.sourceforge.kxml", module = "kxml")
    }
    implementation("com.github.simpligility.ksoap2-android:ksoap2-j2se:3.6.4") {
        exclude(group = "net.sourceforge.kobjects", module = "kobjects-j2me")
        exclude(group = "net.sourceforge.kxml", module = "kxml")
    }
    implementation("net.sf.kxml:kxml2:2.3.0")

    // REMOVE ALL COMPOSE DEPENDENCIES
    // REMOVE material3.android
    // REMOVE ui.graphics.android
    // REMOVE foundation.android

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
