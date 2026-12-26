plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

/*
 * Production signing — Techy Player
 *
 * The production signing identity is the owner-provided Keystore. Credentials
 * are NEVER stored in the repository. They are read, in this order, from:
 *
 *   1. environment variables (GitHub Actions, local shell), or
 *   2. Gradle properties supplied on the command line (-PNAME=value).
 *
 * Required values:
 *   ANDROID_KEYSTORE_PATH      absolute path to the decoded .jks file
 *   ANDROID_KEYSTORE_PASSWORD  Keystore password
 *   ANDROID_KEY_ALIAS          key alias inside the Keystore
 *   ANDROID_KEY_PASSWORD       key password
 *
 * A release build fails with an explicit error when any of them is missing.
 * Debug builds are unaffected and continue to use the debug signing identity.
 */
val signingPropertyNames = listOf(
    "ANDROID_KEYSTORE_PATH",
    "ANDROID_KEYSTORE_PASSWORD",
    "ANDROID_KEY_ALIAS",
    "ANDROID_KEY_PASSWORD",
)

fun signingValue(name: String): String? =
    providers.environmentVariable(name).orNull?.takeIf { it.isNotBlank() }
        ?: providers.gradleProperty(name).orNull?.takeIf { it.isNotBlank() }

val signingValues = signingPropertyNames.associateWith(::signingValue)
val missingSigningValues = signingPropertyNames.filter { signingValues[it] == null }
val releaseSigningReady = missingSigningValues.isEmpty()

val releaseStoreFile = signingValues["ANDROID_KEYSTORE_PATH"]?.let { rootProject.file(it) }
val releaseStorePassword = signingValues["ANDROID_KEYSTORE_PASSWORD"]
val releaseKeyAlias = signingValues["ANDROID_KEY_ALIAS"]
val releaseKeyPassword = signingValues["ANDROID_KEY_PASSWORD"]

/*
 * Appodeal application key.
 *
 * Supplied through the APPODEAL_APP_KEY environment variable (GitHub Actions
 * secret) or a -P Gradle property for local debug builds. It is never printed,
 * never committed, and defaults to an empty string so the application still
 * builds and runs with advertising disabled when the value is absent.
 */
fun javaStringLiteral(value: String): String = buildString {
    append('"')
    value.forEach { character ->
        when (character) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(character)
        }
    }
    append('"')
}

val appodealAppKey = (
    providers.environmentVariable("APPODEAL_APP_KEY").orNull?.takeIf { it.isNotBlank() }
        ?: providers.gradleProperty("APPODEAL_APP_KEY").orNull?.takeIf { it.isNotBlank() }
        ?: ""
    ).trim()

// Tasks that produce, install or aggregate production artifacts. These must
// never run without the production signing identity.
val productionTaskNames = setOf(
    "assemblerelease",
    "bundlerelease",
    "packagerelease",
    "installrelease",
    "uninstallrelease",
    "assemble",
    "bundle",
    "build",
)
val isProductionBuildRequested = gradle.startParameter.taskNames.any { requestedTask ->
    requestedTask.substringAfterLast(':').lowercase() in productionTaskNames
}

if (isProductionBuildRequested && !releaseSigningReady) {
    throw GradleException(
        "Production signing is not configured. Missing: ${missingSigningValues.joinToString()}. " +
            "Provide ANDROID_KEYSTORE_PATH, ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_ALIAS and " +
            "ANDROID_KEY_PASSWORD as environment variables (or -P Gradle properties). " +
            "The owner-provided Keystore is required; no key is generated automatically.",
    )
}

if (isProductionBuildRequested && releaseStoreFile != null && !releaseStoreFile.isFile) {
    throw GradleException(
        "ANDROID_KEYSTORE_PATH does not point to an existing Keystore file: ${releaseStoreFile.absolutePath}. " +
            "Refusing to build a production artifact without the owner-provided Keystore.",
    )
}

android {
    namespace = "com.techvisiondz.techyplayer"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    lint {
        disable.add("PropertyEscape")
    }

    defaultConfig {
        applicationId = "com.techvisiondz.techyplayer"
        minSdk = 24
        targetSdk = 36
        versionCode = 11
        versionName = "1.3.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "APPODEAL_APP_KEY", javaStringLiteral(appodealAppKey))
    }

    signingConfigs {
        create("release") {
            if (releaseSigningReady) {
                storeFile = releaseStoreFile
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            optimization {
                enable = true
            }
            signingConfig = if (releaseSigningReady) {
                signingConfigs.getByName("release")
            } else {
                null
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

/**
 * Machine-readable build metadata used by the release workflow to verify the
 * package identity and version of the produced artifacts.
 */
tasks.register("printVersionInfo") {
    group = "help"
    description = "Prints applicationId, versionCode and versionName as key=value lines."
    val applicationIdValue = android.defaultConfig.applicationId
    val versionCodeValue = android.defaultConfig.versionCode
    val versionNameValue = android.defaultConfig.versionName
    doLast {
        println("applicationId=$applicationIdValue")
        println("versionCode=$versionCodeValue")
        println("versionName=$versionNameValue")
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.session)
    implementation(libs.androidx.media3.common)
    implementation(libs.androidx.media3.ui)
    implementation(libs.appodeal.core)
    implementation(libs.appodeal.adapter.iab)
    implementation(libs.appodeal.adapter.applovin) {
        // The AppLovin adapter POM pulls legacy ExoPlayer 2.17.1 transitively,
        // but neither the adapter nor AppLovin SDK references it. Media3 is used instead.
        exclude(group = "com.google.android.exoplayer")
    }
    implementation(libs.appodeal.adapter.bidmachine)
    implementation(libs.appodeal.adapter.bigo.ads)
    implementation(libs.appodeal.adapter.dt.exchange)
    implementation(libs.appodeal.adapter.mintegral)
    implementation(libs.appodeal.adapter.mobilefuse)
    implementation(libs.appodeal.adapter.unity.ads)
    implementation(libs.appodeal.adapter.vungle)
    implementation(libs.bidmachine.network.mintegral)
    implementation(libs.bidmachine.network.vungle)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}