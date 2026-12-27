plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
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
    namespace = "com.ivoxavier.kaltracker.wear"
    compileSdk = 37

    defaultConfig {
        // Must match the phone app's applicationId so Wear OS Data Layer pairs them automatically
        applicationId = "com.ivoxavier.kaltracker"
        minSdk = 30
        targetSdk = 36
        // Distinct versionCode scheme from phone app for multi-artifact Play Store releases
        versionCode = 1_000_000 + computeVersionCode(buildVersion)
        versionName = buildVersion
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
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

composeCompiler {
    stabilityConfigurationFiles.add(layout.projectDirectory.file("compose_stability.conf"))
}

dependencies {
    implementation(project(":wear-sync"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)

    // Wear OS Compose
    implementation(libs.androidx.wear.compose.foundation)
    implementation(libs.androidx.wear.compose.material)
    implementation(libs.androidx.wear.compose.navigation)
    implementation(libs.androidx.wear.input)

    // Wear OS Tiles & ProtoLayout
    implementation(libs.androidx.wear.tiles)
    implementation(libs.androidx.wear.protolayout)
    implementation(libs.androidx.wear.protolayout.material)
    implementation(libs.androidx.wear.protolayout.expression)
    implementation(libs.guava)
    implementation(libs.androidx.concurrent.futures)
    implementation(libs.kotlinx.coroutines.guava)

    // Wear OS Data Layer & Coroutines
    implementation(libs.google.play.services.wearable)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.gson)

    debugImplementation(libs.androidx.ui.tooling)
}
