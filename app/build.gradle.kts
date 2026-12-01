import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val localProps = Properties().apply {
    val file = rootProject.file("gradle.properties-local")
    if (file.exists()) {
        file.reader(Charsets.UTF_8).use { load(it) }
    }
}

fun secret(property: String, env: String): String =
    localProps.getProperty(property)?.takeIf { it.isNotBlank() }
        ?: System.getenv(env)?.takeIf { it.isNotBlank() }
        ?: ""

val releaseStoreFile = secret("RELEASE_STORE_FILE", "ASSISTANT_TOGGLE_STORE_FILE")
    .ifBlank { "keystore/assistant-toggle.jks" }
    .let { rootProject.file(it) }
val releaseStorePassword = secret("RELEASE_STORE_PASSWORD", "ASSISTANT_TOGGLE_STORE_PASSWORD")
val releaseKeyAlias = secret("RELEASE_KEY_ALIAS", "ASSISTANT_TOGGLE_KEY_ALIAS")
val releaseKeyPassword = secret("RELEASE_KEY_PASSWORD", "ASSISTANT_TOGGLE_KEY_PASSWORD")
val hasReleaseSigning = releaseStoreFile.isFile &&
    releaseStorePassword.isNotEmpty() &&
    releaseKeyAlias.isNotEmpty() &&
    releaseKeyPassword.isNotEmpty()

android {
    namespace = "com.yiner.assistanttoggle"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "com.yiner.assistanttoggle"
        minSdk = 26
        targetSdk = 36
        versionCode = 7
        versionName = "1.6.0"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("sideload") {
                storeFile = releaseStoreFile
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("sideload")
            }
        }
        debug {
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("sideload")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        buildConfig = true
        compose = true
        aidl = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.activity:activity-compose:1.12.2")
    implementation(platform("androidx.compose:compose-bom:2026.11.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
}
