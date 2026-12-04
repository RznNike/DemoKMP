@file:Suppress("UnstableApiUsage")

import com.android.build.api.dsl.ApkSigningConfig
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

private val globalPackageName = libs.versions.global.packageName.get()
private val globalVersionName =  libs.versions.global.versionName.get()
private val globalVersionCode = libs.versions.global.versionCode.get().toInt()
private val globalMinSdk = libs.versions.android.minSdk.get().toInt()
private val globalTargetSdk = libs.versions.android.targetSdk.get().toInt()
private val globalTargetSdkMinor = libs.versions.android.targetSdkMinor.get().toInt()

android {
    namespace = globalPackageName
    compileSdk { version = release(globalTargetSdk) { minorApiLevel = globalTargetSdkMinor } }
    buildToolsVersion = "37.0.0"

    signingConfigs {
        create(
            "config",
            Action<ApkSigningConfig> {
                storeFile = file("../demokmp.jks")
                keyAlias = "demoKey"
                keyPassword = providers.gradleProperty("PROJECT_KEY_PASSWORD").orNull
                storePassword = providers.gradleProperty("PROJECT_KEYSTORE_PASSWORD").orNull
                if (keyPassword == null || storePassword == null) {
                    throw GradleException("Not found signing config password properties")
                }
            }
        )
    }

    defaultConfig {
        applicationId = globalPackageName
        minSdk = globalMinSdk
        targetSdk = globalTargetSdk
        versionCode = globalVersionCode
        versionName = globalVersionName
    }

    packaging {
        resources {
            excludes += "/META-INF/**"
        }
    }

    buildFeatures {
        compose = true
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("config")
            versionNameSuffix = ".${globalVersionCode} debug"
        }
        register("staging") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "../composeApp/proguard-android.pro"
            )
            signingConfig = signingConfigs.getByName("config")
            versionNameSuffix = ".${globalVersionCode} staging"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "../composeApp/proguard-android.pro"
            )
            signingConfig = signingConfigs.getByName("config")
            versionNameSuffix = ".${globalVersionCode}"
        }
    }

    lint {
        abortOnError = true
        checkAllWarnings = true
        ignoreWarnings = false
        warningsAsErrors = false
        checkDependencies = true
        explainIssues = true
        noLines = false
        disable.add("MissingClass")
        disable.add("NewApi")
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
    }
}

androidComponents {
    beforeVariants { variantBuilder ->
        if (variantBuilder.buildType != "debug") {
            variantBuilder.enableLint = true
        }
    }

    onVariants { variant ->
        variant.outputs.forEach { output ->
            output.outputFileName.set(
                "${libs.versions.android.apkName.get()}_${globalVersionName}.${globalVersionCode}_${variant.name}.apk",
            )
        }

        if (variant.buildType != "debug") {
            val compileSourcesTaskName = variant.computeTaskName("compile", "Sources")
            val lintTaskName = "lint${variant.name.replaceFirstChar { it.uppercase() }}"
            tasks.matching { it.name == compileSourcesTaskName }.configureEach {
                dependsOn(lintTaskName)
            }
        }
    }
}

dependencies {
    val stagingImplementation = configurations.getByName("stagingImplementation")

    implementation(projects.composeApp)

    coreLibraryDesugaring(libs.desugaring)

    implementation(libs.androidx.activity.compose)

    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.components.resources)
    implementation(libs.compose.ui.tooling.preview)

    implementation(libs.compose.viewmodel)

    implementation(libs.coroutines.core)

    implementation(libs.koin.core)
    implementation(libs.koin.android)
    implementation(libs.koin.compose)
    implementation(libs.koin.compose.viewmodel)

    debugImplementation(libs.chucker)
    stagingImplementation(libs.chucker)
    releaseImplementation(libs.chucker.noop)
}
