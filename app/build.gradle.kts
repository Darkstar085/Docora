import org.gradle.api.tasks.Exec
import java.util.Properties
import java.io.FileInputStream

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val engineDir = rootDir.resolve("engine")
val signingPropertiesFile = rootProject.file("keystore.properties")
val signingProperties = Properties().apply {
    if (signingPropertiesFile.exists()) {
        signingPropertiesFile.inputStream().use { load(it) }
    }
}
val nativeOutput = layout.buildDirectory.dir("rust/jniLibs")
val generatedBindings = layout.buildDirectory.dir("generated/uniffi")
val cargoExecutable = run {
    val executable = if (System.getProperty("os.name").lowercase().startsWith("windows")) "cargo.exe" else "cargo"
    val rustupCargo = File(System.getProperty("user.home"), ".cargo/bin/$executable")
    providers.environmentVariable("CARGO").orNull
        ?: if (rustupCargo.isFile) rustupCargo.absolutePath else "cargo"
}
val sdkDir = run {
    val propFile = rootProject.file("local.properties")
    if (propFile.exists()) {
        val props = Properties()
        FileInputStream(propFile).use { props.load(it) }
        props.getProperty("sdk.dir")
    } else null
} ?: System.getenv("ANDROID_SDK_ROOT") ?: System.getenv("ANDROID_HOME") ?: File(System.getProperty("user.home"), "AppData/Local/Android/Sdk").absolutePath

val ndkVersionStr = "30.0.16138531"

val ndkPath = providers.environmentVariable("ANDROID_NDK_HOME").orNull
    ?: providers.environmentVariable("NDK_HOME").orNull
    ?: File(sdkDir, "ndk/$ndkVersionStr").absolutePath

val buildRust = tasks.register<Exec>("buildRust") {
    group = "build"
    description = "Build the Docora Rust document engines for arm64 Android."
    workingDir(engineDir)

    doFirst {
        val cargoFile = File(cargoExecutable)
        val exists = cargoFile.isFile || run {
            try {
                val p = ProcessBuilder(cargoExecutable, "--version").start()
                p.waitFor() == 0
            } catch (e: Exception) {
                false
            }
        }
        if (!exists) {
            throw GradleException("Cargo executable ('$cargoExecutable') not found. Please install Rust 1.99.0 and cargo-ndk as specified in README.md.")
        }
    }

    environment("ANDROID_NDK_HOME", ndkPath)
    commandLine(
        cargoExecutable, "ndk", "-t", "arm64-v8a", "--platform", "29",
        "-o", nativeOutput.get().asFile.absolutePath,
        "build", "--release", "-p", "docora-engine", "--lib"
    )
    inputs.files(fileTree(engineDir) {
        include("Cargo.toml", "Cargo.lock", "src/**", "bindgen/**")
    })
    outputs.dir(nativeOutput)
}

val generateBindings = tasks.register<Exec>("generateUniFFIBindings") {
    group = "build"
    description = "Generate Kotlin bindings for the native Docora engine."
    dependsOn(buildRust)
    workingDir(engineDir)
    val library = nativeOutput.map { it.file("arm64-v8a/libdocora_engine.so") }
    commandLine(
        cargoExecutable, "run", "--manifest-path", engineDir.resolve("bindgen/Cargo.toml").absolutePath,
        "--", "generate", library.get().asFile.absolutePath,
        "--language", "kotlin", "--out-dir", generatedBindings.get().asFile.absolutePath, "--no-format"
    )
    inputs.file(library)
    outputs.dir(generatedBindings)
}

android {
    namespace = "com.sipun.docora"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }
    ndkVersion = "30.0.16138531"

    defaultConfig {
        applicationId = "com.sipun.docora"
        minSdk = 29
        targetSdk = 36
        versionCode = 2
        versionName = "2.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        ndk { abiFilters += listOf("arm64-v8a") }
    }

    signingConfigs {
        create("release") {
            val keystorePath = signingProperties.getProperty("storeFile")
                ?.takeIf { it.isNotBlank() }
                ?: System.getenv("ANDROID_KEYSTORE_FILE")
            if (!keystorePath.isNullOrBlank()) {
                storeFile = rootProject.file(keystorePath)
            }
            storePassword = signingProperties.getProperty("storePassword")
                ?.takeIf { it.isNotBlank() }
                ?: System.getenv("ANDROID_KEYSTORE_PASSWORD")
            keyAlias = signingProperties.getProperty("keyAlias")
                ?.takeIf { it.isNotBlank() }
                ?: System.getenv("ANDROID_KEY_ALIAS")
            keyPassword = signingProperties.getProperty("keyPassword")
                ?.takeIf { it.isNotBlank() }
                ?: System.getenv("ANDROID_KEY_PASSWORD")
        }
    }

    buildTypes {
        debug {}
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        jniLibs { useLegacyPackaging = false }
    }

    sourceSets.getByName("main").apply {
        jniLibs.directories.add(nativeOutput.get().asFile.absolutePath)
        kotlin.directories.add(generatedBindings.get().asFile.absolutePath)
    }
}

tasks.named("preBuild").configure {
    dependsOn(generateBindings)
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.lottie.compose)
    implementation(libs.vitro)
    implementation(libs.jna) {
        artifact {
            type = "aar"
        }
    }

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
