
import java.io.File
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.services)
}

// Load private signing configuration from outside the project.
val keystorePropertiesFile = File(
    System.getProperty("user.home"),
    ".android/universe-keystore.properties"
)

val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use {
            load(it)
        }
    }
}

val requiredSigningProperties = listOf(
    "storeFile",
    "storePassword",
    "keyAlias",
    "keyPassword"
)

val signingPropertiesAvailable =
    keystorePropertiesFile.exists() &&
            requiredSigningProperties.all {
                !keystoreProperties.getProperty(it).isNullOrBlank()
            } &&
            File(
                keystoreProperties.getProperty("storeFile") ?: ""
            ).exists()

android {
    namespace = "com.universe.app"

    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.universe.app"
        minSdk = 23
        targetSdk = 36

        versionCode = 2
        versionName = "1.0.2"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    // Configure release signing only when local credentials are available.
    if (signingPropertiesAvailable) {
        signingConfigs {
            create("release") {
                storeFile = file(
                    keystoreProperties.getProperty("storeFile")!!
                )
                storePassword =
                    keystoreProperties.getProperty("storePassword")!!
                keyAlias =
                    keystoreProperties.getProperty("keyAlias")!!
                keyPassword =
                    keystoreProperties.getProperty("keyPassword")!!
            }
        }
    }

    buildTypes {
        release {
            if (signingPropertiesAvailable) {
                signingConfig = signingConfigs.getByName("release")
            }

            isMinifyEnabled = true
            isShrinkResources = true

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

    implementation("androidx.core:core:1.13.1")
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    implementation(platform(libs.firebase.bom))
    implementation("com.google.firebase:firebase-database")
    implementation("com.google.firebase:firebase-auth")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}

// Never allow an unsigned release APK to be packaged.
tasks.configureEach {
    if (name == "packageRelease") {
        doFirst {
            if (!signingPropertiesAvailable) {
                throw GradleException(
                    "Release signing configuration is missing or incomplete. " +
                            "Configure ~/.android/universe-keystore.properties first."
                )
            }
        }
    }
}
