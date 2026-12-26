plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

fun computeVersionCode(version: String): Int {
    val parts = version.split(".")
        .mapNotNull { it.takeWhile(Char::isDigit).toIntOrNull() }
    val major = parts.getOrElse(0) { 1 }
    val minor = parts.getOrElse(1) { 0 }
    val patch = parts.getOrElse(2) { 0 }
    return (major * 10000) + (minor * 100) + patch
}

fun resolveBuildVersion(): String {
    val minVersion = "1.16.1"
    val envVersion = System.getenv("BUILD_VERSION")?.trim()?.removePrefix("v")?.removePrefix("V")
    if (!envVersion.isNullOrEmpty()) {
        return envVersion
    }
    val gitTagVersion = try {
        val process = ProcessBuilder("git", "describe", "--tags", "--abbrev=0")
            .directory(rootProject.projectDir.parentFile)
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().readText().trim()
        val exitCode = process.waitFor()
        if (exitCode == 0 && output.isNotEmpty()) {
            output.removePrefix("v").removePrefix("V")
        } else {
            minVersion
        }
    } catch (_: Exception) {
        minVersion
    }
    return if (computeVersionCode(gitTagVersion) >= computeVersionCode(minVersion)) {
        gitTagVersion
    } else {
        minVersion
    }
}

val buildVersion = resolveBuildVersion()

android {
    namespace = "com.ivoxavier.kaltracker"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.ivoxavier.kaltracker"
        minSdk = 26
        targetSdk = 36
        versionCode = computeVersionCode(buildVersion)
        versionName = buildVersion

        buildConfigField("String", "BUILD_VERSION", "\"$buildVersion\"")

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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)

    // DataStore Preferences
    implementation(libs.androidx.datastore.preferences)

    // Retrofit + OkHttp + Gson
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)

    // Google Code Scanner (Google / Android standard barcode scanning via Play Services & ML Kit)
    implementation(libs.google.code.scanner)
    implementation(libs.google.play.services.base)

    // Wear OS Data Layer sync
    implementation(project(":wear-sync"))
    implementation(libs.google.play.services.wearable)

    // Coil + SVG support for Ubuntu Touch SVG icons & OpenFoodFacts product images
    implementation(libs.coil.compose)
    implementation(libs.coil.svg)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)

    // Jetpack AppFunctions
    implementation(libs.androidx.appfunctions)
    ksp(libs.androidx.appfunctions.compiler)

    debugImplementation(libs.androidx.ui.tooling)
}
