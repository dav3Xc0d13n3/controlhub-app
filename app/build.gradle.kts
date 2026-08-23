/*
 * ControlHub — App Module Build Script
 *
 * Configures the Android application module with all dependencies required for:
 *   - RDP / SSH / SFTP / Tailscale / LAN connections
 *   - Integrated terminal emulator
 *   - File management (SFTP browser)
 *   - Server monitoring dashboard
 *   - Security features (biometric auth, encrypted vault)
 */

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
    id("org.owasp.dependencycheck")
    id("org.jacoco")
}

// ---------------------------------------------------------------------------
// Version metadata (overridden by CI via -P flags)
// ---------------------------------------------------------------------------
val versionNameProp = project.findProperty("versionName") as? String ?: "1.0.0-dev"
val versionCodeProp = (project.findProperty("versionCode") as? String)?.toIntOrNull() ?: 1
val appIdSuffix = project.findProperty("applicationIdSuffix") as? String ?: ""

// ---------------------------------------------------------------------------
// Signing configuration
// ---------------------------------------------------------------------------
val keystorePath = project.findProperty("signingKeystorePath") as? String
val keystorePassword = project.findProperty("signingKeystorePassword") as? String
val keyAlias = project.findProperty("signingKeyAlias") as? String
val keyPassword = project.findProperty("signingKeyPassword") as? String

android {
    namespace = "com.controlhub.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.controlhub.app${appIdSuffix}"
        minSdk = 26
        targetSdk = 34
        versionCode = versionCodeProp
        versionName = versionNameProp

        testInstrumentationRunner = "com.controlhub.app.HiltTestRunner"

        vectorDrawables {
            useSupportLibrary = true
        }

        // Room schema export
        ksp {
            arg("room.schemaLocation", "$projectDir/schemas")
        }

        // Build config fields
        buildConfigField("String", "TAILSCALE_API_BASE", "\"https://api.tailscale.com/api/v2\"")
        buildConfigField("int", "SSH_DEFAULT_PORT", "22")
        buildConfigField("int", "RDP_DEFAULT_PORT", "3389")
        buildConfigField("int", "SFTP_DEFAULT_PORT", "22")
        buildConfigField("int", "CONNECTION_TIMEOUT_MS", "30000")
    }

    signingConfigs {
        if (keystorePath != null && keystorePassword != null && keyAlias != null && keyPassword != null) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = keystorePassword
                keyAlias = keyAlias
                keyPassword = keyPassword
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        debug {
            isDebuggable = true
            isMinifyEnabled = false
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            buildConfigField("Boolean", "ENABLE_LOGGING", "true")
        }

        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            if (keystorePath != null) {
                signingConfig = signingConfigs.getByName("release")
            }

            buildConfigField("Boolean", "ENABLE_LOGGING", "false")

            ndk {
                debugSymbolLevel = "FULL"
            }
        }
    }

    // ABI splits for smaller APK per architecture
    splits {
        abi {
            isEnable = true
            reset()
            include("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
            isUniversalApk = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf(
            "-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi",
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi"
        )
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            isReturnDefaultValues = true
        }
        animationsDisabled = true
    }

    lint {
        abortOnError = false
        checkAllWarnings = true
        warningsAsErrors = false
        htmlReport = true
        xmlReport = true
        disable += listOf("ObsoleteLintCustomCheck")
    }

    packaging {
        resources {
            excludes += listOf(
                "META-INF/LICENSE*",
                "META-INF/NOTICE*",
                "META-INF/DEPENDENCIES",
                "META-INF/*.kotlin_module"
            )
        }
        jniLibs {
            useLegacyPackaging = false
        }
    }

    bundle {
        language {
            enableSplit = true
        }
        density {
            enableSplit = true
        }
        abi {
            enableSplit = true
        }
    }
}

// ---------------------------------------------------------------------------
// JaCoCo test coverage
// ---------------------------------------------------------------------------
jacoco {
    toolVersion = "0.8.12"
}

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
    val fileFilter = listOf(
        "**/R.class", "**/R$*.class", "**/BuildConfig.*",
        "**/Manifest*.*", "**/*Test*.*", "**/databinding/*",
        "**/android/databinding/*", "**/di/*", "**/*Module*"
    )
    val debugTree = fileTree("${layout.buildDirectory}/tmp/kotlin-classes/debug") {
        exclude(fileFilter)
    }
    classDirectories.setFrom(files(debugTree))
    sourceDirectories.setFrom(files("src/main/java", "src/main/kotlin"))
    executionData.setFrom(fileTree(layout.buildDirectory) {
        include("jacoco/testDebugUnitTest.exec")
    })
}

// ---------------------------------------------------------------------------
// Dependencies
// ---------------------------------------------------------------------------
dependencies {

    // ── Core Android ────────────────────────────────────────────────────
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.2")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("androidx.work:work-runtime-ktx:2.9.0")

    // ── Jetpack Compose (BOM) ──────────────────────────────────────────
    val composeBom = platform("androidx.compose:compose-bom:2024.06.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.animation:animation")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    // ── Dependency Injection (Hilt) ────────────────────────────────────
    implementation("com.google.dagger:hilt-android:2.51.1")
    ksp("com.google.dagger:hilt-compiler:2.51.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
    implementation("androidx.hilt:hilt-work:1.2.0")
    ksp("androidx.hilt:hilt-compiler:1.2.0")

    // ── Room (local database) ──────────────────────────────────────────
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // ── Networking ─────────────────────────────────────────────────────
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // ── SSH / SFTP (Apache MINA SSHD) ──────────────────────────────────
    implementation("org.apache.sshd:sshd-core:2.13.1")
    implementation("org.apache.sshd:sshd-sftp:2.13.1")
    implementation("org.apache.sshd:sshd-common:2.13.1")

    // ── RDP (FreeRDP wrapper) ──────────────────────────────────────────
    implementation("com.github.ligi:libfreerdp-android:2.0.0")

    // ── Terminal Emulator ──────────────────────────────────────────────
    implementation("com.github.termux:terminal-emulator:v0.118.1")
    implementation("com.github.termux:terminal-view:v0.118.1")

    // ── Tailscale ──────────────────────────────────────────────────────
    implementation("com.tailscale:tailscale-client-android:1.62.0")

    // ── Server Monitoring ──────────────────────────────────────────────
    implementation("io.ktor:ktor-client-core:2.3.12")
    implementation("io.ktor:ktor-client-okhttp:2.3.12")
    implementation("io.ktor:ktor-client-content-negotiation:2.3.12")
    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.12")

    // ── Charts / Graphs (monitoring dashboards) ────────────────────────
    implementation("com.patrykandpatrick.vico:compose-m3:2.0.0-alpha.20")

    // ── Serialization ──────────────────────────────────────────────────
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.1")
    implementation("com.google.code.gson:gson:2.11.0")

    // ── Coroutines ─────────────────────────────────────────────────────
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")

    // ── Image Loading ──────────────────────────────────────────────────
    implementation("io.coil-kt:coil-compose:2.7.0")

    // ── Logging ────────────────────────────────────────────────────────
    implementation("com.jakewharton.timber:timber:5.0.1")

    // ── Firebase (optional — only if google-services.json present) ─────
    implementation(platform("com.google.firebase:firebase-bom:33.1.1"))
    implementation("com.google.firebase:firebase-crashlytics-ktx")
    implementation("com.google.firebase:firebase-analytics-ktx")

    // ── Testing ────────────────────────────────────────────────────────
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    testImplementation("io.mockk:mockk:1.13.12")
    testImplementation("app.cash.turbine:turbine:1.1.0")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    testImplementation("androidx.room:room-testing:2.6.1")

    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("com.google.dagger:hilt-android-testing:2.51.1")
    kspAndroidTest("com.google.dagger:hilt-android-compiler:2.51.1")
}
