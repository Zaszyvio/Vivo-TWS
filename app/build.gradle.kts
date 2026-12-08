plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val keystoreEnvPath = System.getenv("ANDROID_KEYSTORE_PATH")
val keystoreEnvFile = if (!keystoreEnvPath.isNullOrBlank()) file(keystoreEnvPath) else null
val hasKeystore = keystoreEnvFile != null && keystoreEnvFile.exists() && keystoreEnvFile.length() > 0L

android {
    namespace = "com.example.vivotws"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.vivotws"
        minSdk = 25
        targetSdk = 37
        versionCode = 22
        versionName = "v1.14.2"
    }

    signingConfigs {
        if (hasKeystore) {
            create("unified") {
                storeFile = keystoreEnvFile
                storePassword = System.getenv("ANDROID_STORE_PASSWORD") ?: ""
                keyAlias = System.getenv("ANDROID_KEY_ALIAS")
                    ?: System.getenv("ANDROID_KEYALIAS")
                    ?: ""
                keyPassword = System.getenv("ANDROID_KEY_PASSWORD") ?: ""
            }
        }
    }

    buildTypes {
        debug {
            if (hasKeystore) {
                signingConfig = signingConfigs.getByName("unified")
            }
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasKeystore) {
                signingConfig = signingConfigs.getByName("unified")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.06.01"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("com.github.styropyr0:PrismalAGSL:1.0.7")
}
