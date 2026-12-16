plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.nbackgame"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.nbackgame"
        minSdk = 26
        targetSdk = 37
        versionCode = 5
        versionName = "1.5"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    flavorDimensions += "edition"
    productFlavors {
        create("clientA") {
            dimension = "edition"
            buildConfigField("boolean", "IS_CLIENT_O", "false")
        }
        create("clientO") {
            dimension = "edition"
            buildConfigField("boolean", "IS_CLIENT_O", "true")
        }
    }

    signingConfigs {
        create("permanentKey") {
            val keystoreFile = file("3dcog_release.jks")
            if (keystoreFile.exists()) {
                storeFile = keystoreFile
                storePassword = "3DCogPass2026"
                keyAlias = "3dcog"
                keyPassword = "3DCogPass2026"
            }
        }
    }

    buildTypes {
        debug {
            val permanent = signingConfigs.getByName("permanentKey")
            if (permanent.storeFile?.exists() == true) {
                signingConfig = permanent
            }
        }
        release {
            isMinifyEnabled = false
            val permanent = signingConfigs.getByName("permanentKey")
            if (permanent.storeFile?.exists() == true) {
                signingConfig = permanent
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_22
        targetCompatibility = JavaVersion.VERSION_22
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

// Новый стандарт настройки таргета для Kotlin 2.0+
kotlin {
    jvmToolchain(22)
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
