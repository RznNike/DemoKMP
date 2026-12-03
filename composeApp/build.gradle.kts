import com.android.build.api.dsl.ApkSigningConfig
import com.codingfeline.buildkonfig.compiler.FieldSpec
import com.codingfeline.buildkonfig.gradle.TargetConfigDsl
import kotlinx.kover.gradle.plugin.dsl.AggregationType
import kotlinx.kover.gradle.plugin.dsl.CoverageUnit
import org.gradle.internal.extensions.stdlib.capitalized
import org.gradle.internal.extensions.stdlib.toDefaultLowerCase
import org.gradle.kotlin.dsl.register
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.nativeplatform.platform.internal.DefaultNativePlatform
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.net.URLEncoder

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.buildkonfig)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktorfit)
    alias(libs.plugins.room)
    alias(libs.plugins.kover)
}

private val globalPackageName = "ru.rznnike.demokmp"
private val globalVersionName = "1.0.0"
private val globalVersionCode = 1
private val buildType = BuildType[System.getenv("BUILD_TYPE")]
private val debug = buildType != BuildType.RELEASE
private val runFromIDE = System.getenv("RUN_FROM_IDE").toBoolean()
private val isWindows = DefaultNativePlatform.getCurrentOperatingSystem().isWindows
private val os = if (isWindows) "windows" else "linux"
private val launcherTarget = if (isWindows) "mingwX64" else "linuxX64"
private val launcherExecutableName = if (isWindows) "launcher.exe" else "launcher"
private val launcherSourceFileName = if (isWindows) "launcher.exe" else "launcher.kexe"
private val launcherLinkTask = ":launcher:linkReleaseExecutable" + if (isWindows) "MingwX64" else "LinuxX64"
private val launcherBinaryDir = "${project.rootDir}/launcher/build/bin/$launcherTarget/releaseExecutable"
private val apkName = "DemoKMP"

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }

    jvm("desktop")

    sourceSets {
        val desktopMain = getByName("desktopMain")

        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.ui)
            implementation(libs.compose.ui.backhandler)
            implementation(libs.compose.ui.tooling.preview)

            implementation(libs.compose.material3)

            implementation(libs.compose.viewmodel)

            implementation(libs.compose.navigation)

            implementation(libs.multiplatform.settings)

            implementation(libs.coroutines.core)

            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)

            implementation(libs.kotlinx.serialization)

            implementation(libs.ktorfit)
            implementation(libs.ktor.core)
            implementation(libs.ktor.okhttp)
            implementation(libs.ktor.negotiation)
            implementation(libs.ktor.json)
            implementation(libs.ktor.websockets)
            implementation(libs.okhttp)

            implementation(libs.room.runtime)
            implementation(libs.sqlite.bundled)

            implementation(libs.filekit.core)
            implementation(libs.filekit.dialogs.compose)

            implementation(libs.coil)
            implementation(libs.coil.compose)
            implementation(libs.coil.okhttp)

            implementation(libs.vico.compose)
            implementation(libs.vico.compose.m3)

            implementation(libs.markdown.core)
            implementation(libs.markdown.material)
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.preference)

            implementation(libs.koin.android)

            implementation(libs.permissions)

            implementation(libs.coil.zoomable)

            implementation(libs.camera)
            implementation(libs.camera.lifecycle)
            implementation(libs.camera.compose)
            implementation(libs.camera.mlkit)
            implementation(libs.mlkit.barcode)
        }

        desktopMain.dependencies {
            implementation(libs.coroutines.swing)

            implementation(libs.pdfbox)

            implementation(libs.logback)

            implementation(libs.jna.platform)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.coroutines.test)
            implementation(libs.multiplatform.settings.test)
            implementation(libs.ktor.mock)
            implementation(libs.koin.test)
            implementation(libs.compose.ui.test.junit4)
        }

        getByName("desktopTest").dependencies {
            implementation(libs.compose.ui.test)
        }

        getByName("androidUnitTest").dependencies {
            implementation(libs.robolectric)
            implementation(libs.junit4)
            implementation(libs.androidx.espresso.core)
        }
    }

    room {
        schemaDirectory("$projectDir/schemas")
    }
}

dependencies {
    add("kspAndroid", libs.room.compiler)
    add("kspDesktop", libs.room.compiler)
    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

kover {
    currentProject {
        sources {
            excludedSourceSets.add("dev")
        }

        createVariant("desktopDebug") {
            add("desktop")
            add("debug")
        }

        copyVariant("domainTier", "desktopDebug")
        copyVariant("dataTier", "desktopDebug")
        copyVariant("appTier", "desktopDebug")
    }

    reports {
        filters {
            excludes {
                // Room / KSP generated code
                classes("*_Impl", "*_Impl$*", "*_Factory", "*_Factory$*", "*Dao_Impl*", "*Database_Impl*")
                // BuildKonfig generated object
                classes("*BuildKonfig", "*BuildKonfigKt")
                // Compose Multiplatform generated resources
                packages("*.generated.resources")
                classes("*Res", "*ResKt", "*_Res")
                // Compose compiler output
                classes("*ComposableSingletons*", "*ComposableSingletons$*", $$"*$ComposableLambda*")
                // Composable previews (tooling only)
                annotatedBy("androidx.compose.ui.tooling.preview.Preview")
            }
        }

        variant("domainTier") {
            filtersAppend {
                includes {
                    packages("ru.rznnike.demokmp.domain")
                }
            }
            verify {
                warningInsteadOfFailure = true
                rule("domain layer — line ratchet (tier target 100)") {
                    bound {
                        minValue = 97
                        coverageUnits = CoverageUnit.LINE
                        aggregationForGroup = AggregationType.COVERED_PERCENTAGE
                    }
                }
            }
        }

        variant("dataTier") {
            filtersAppend {
                includes {
                    packages("ru.rznnike.demokmp.data")
                }
            }
            verify {
                warningInsteadOfFailure = true
                rule("data layer — line ratchet (tier target 80)") {
                    bound {
                        minValue = 93
                        coverageUnits = CoverageUnit.LINE
                        aggregationForGroup = AggregationType.COVERED_PERCENTAGE
                    }
                }
            }
        }

        variant("appTier") {
            filtersAppend {
                includes {
                    packages("ru.rznnike.demokmp.app")
                }
            }
            verify {
                warningInsteadOfFailure = true
                rule("app layer — line ratchet (tier target 90)") {
                    bound {
                        minValue = 40
                        coverageUnits = CoverageUnit.LINE
                        aggregationForGroup = AggregationType.COVERED_PERCENTAGE
                    }
                }
            }
        }
    }
}

android {
    namespace = globalPackageName
//    compileSdk = libs.versions.android.targetSdk.get().toInt()
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    buildToolsVersion = "37.0.0"

    signingConfigs {
        create(
            "config",
            Action<ApkSigningConfig> {
                storeFile = file("../demokmp.jks")
                keyAlias = "demoKey"
                if (project.hasProperty("PROJECT_KEY_PASSWORD") && project.hasProperty("PROJECT_KEYSTORE_PASSWORD")) {
                    keyPassword = project.property("PROJECT_KEY_PASSWORD") as String
                    storePassword = project.property("PROJECT_KEYSTORE_PASSWORD") as String
                } else {
                    throw GradleException("Not found signing config password properties")
                }
            }
        )
    }

    defaultConfig {
        applicationId = globalPackageName
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = globalVersionCode
        versionName = globalVersionName
    }

    packaging {
        resources {
            excludes += "/META-INF/**"
        }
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
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-android.pro")
            signingConfig = signingConfigs.getByName("config")
            versionNameSuffix = ".${globalVersionCode} staging"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-android.pro")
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

    applicationVariants.all {
        outputs
            .map { it as com.android.build.gradle.internal.api.BaseVariantOutputImpl }
            .forEach {
                it.outputFileName = "${apkName}_${globalVersionName}.${globalVersionCode}_${buildType.name}.apk"
            }
    }
    afterEvaluate {
        applicationVariants.configureEach {
            val variantName = name.capitalized()
            if (variantName != "Debug") {
                project.tasks["compile${variantName}Sources"].dependsOn(project.tasks["lint${variantName}"])
            }
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    kotlin {
        jvmToolchain(21)
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            isReturnDefaultValues = true
        }
    }

    @Suppress("UnstableApiUsage")
    bundle.language.enableSplit = false

    dependencies {
        val stagingImplementation = configurations.getByName("stagingImplementation")

        coreLibraryDesugaring(libs.desugaring)

        debugImplementation(libs.chucker)
        stagingImplementation(libs.chucker)
        releaseImplementation(libs.chucker.noop)
    }
}

compose {
    resources {
        packageOfResClass = "$globalPackageName.generated.resources"
    }

    desktop.application {
        mainClass = "$globalPackageName.app.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Deb)
            packageName = globalPackageName
            packageVersion = globalVersionName

            includeAllModules = true

            windows {
                iconFile.set(project.file("src/commonMain/composeResources/drawable/icon.ico"))
            }
            linux {
                iconFile.set(project.file("src/commonMain/composeResources/drawable/icon.png"))
            }
        }

        buildTypes {
            release {
                proguard {
                    obfuscate.set(true)
                    optimize.set(false)
                    configurationFiles.from(project.file("proguard-desktop.pro"))
                }
            }
        }
    }
}

tasks.withType<Test>().configureEach {
    javaLauncher.set(
        javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(21))
        }
    )
    jvmArgs(
        "--add-opens=java.base/java.lang=ALL-UNNAMED",
        "--add-opens=java.base/java.util=ALL-UNNAMED",
        "--add-opens=java.base/java.io=ALL-UNNAMED",
        "--add-opens=java.base/java.net=ALL-UNNAMED",
        "--add-opens=java.base/java.security=ALL-UNNAMED",
        "--add-opens=java.base/java.text=ALL-UNNAMED",
        "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED",
        "--add-opens=java.desktop/java.awt.font=ALL-UNNAMED",
        "--add-opens=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED",
    )
}

configureBuildKonfigFlavorFromAndroidTasks()

buildkonfig {
    packageName = globalPackageName

    defaultConfigs {
        buildConfigField(FieldSpec.Type.STRING, "BUILD_TYPE", buildType.tag)
        buildConfigField(FieldSpec.Type.BOOLEAN, "DEBUG", "$debug")
        buildConfigField(FieldSpec.Type.BOOLEAN, "RUN_FROM_IDE", "$runFromIDE")
        buildConfigField(FieldSpec.Type.STRING, "OS", "")
        buildConfigField(FieldSpec.Type.STRING, "API_MAIN", "https://dog.ceo/")
        buildConfigField(FieldSpec.Type.STRING, "API_WEBSOCKETS", "wss://echo.websocket.org/")
        buildConfigField(FieldSpec.Type.STRING, "VERSION_NAME", globalVersionName)
        buildConfigField(FieldSpec.Type.INT, "VERSION_CODE", globalVersionCode.toString())
    }

    targetConfigs {
        create(
            "android",
            Action<TargetConfigDsl> {
                buildConfigField(FieldSpec.Type.STRING, "OS", "android")
            }
        )
        create(
            "desktop",
            Action<TargetConfigDsl> {
                buildConfigField(FieldSpec.Type.STRING, "OS", os)
            }
        )
    }

    targetConfigs("debug") {
        create(
            "android",
            Action<TargetConfigDsl> {
                buildConfigField(FieldSpec.Type.STRING, "BUILD_TYPE", BuildType.DEBUG.tag)
                buildConfigField(FieldSpec.Type.BOOLEAN, "DEBUG", "true")
            }
        )
    }
    targetConfigs("staging") {
        create(
            "android",
            Action<TargetConfigDsl> {
                buildConfigField(FieldSpec.Type.STRING, "BUILD_TYPE", BuildType.STAGING.tag)
                buildConfigField(FieldSpec.Type.BOOLEAN, "DEBUG", "true")
            }
        )
    }
    targetConfigs("release") {
        create(
            "android",
            Action<TargetConfigDsl> {
                buildConfigField(FieldSpec.Type.STRING, "BUILD_TYPE", BuildType.RELEASE.tag)
                buildConfigField(FieldSpec.Type.BOOLEAN, "DEBUG", "false")
            }
        )
    }
}

fun configureBuildKonfigFlavorFromAndroidTasks() {
    val pattern = ":composeApp:[assemble|install|generate].*(Debug|Staging|Release)"
    val runningTasks = project.gradle.startParameter.taskNames
    runningTasks.firstOrNull { it.matches(pattern.toRegex()) }?.let { matchingTask ->
        val matcher = pattern.toPattern().matcher(matchingTask)
        if (matcher.find()) {
            val flavor = matcher.group(1).toDefaultLowerCase()
            project.setProperty("buildkonfig.flavor", flavor)
        }
    }
}

tasks.register("clearAppBuildJarsDir") {
    description = "Delete previous build results"
    doLast {
        delete("${project.rootDir}/composeApp/build/compose/jars")
    }
}

tasks.register("generateReleaseApp") {
    description = "Generate release app folder"
    dependsOn("clearAppBuildJarsDir", "packageReleaseUberJarForCurrentOS", launcherLinkTask)

    doLast {
        val outputPath = "${project.rootDir}/distributableOutput/$globalVersionCode"
        val executablePath = "$outputPath/application"

        delete(outputPath)
        File(executablePath).mkdirs()

        File("${project.rootDir}/composeApp/build/compose/jars")
            .listFiles()
            ?.firstOrNull()
            ?.copyTo(File("$executablePath/app.jar"))

        val launcherSource = File("$launcherBinaryDir/$launcherSourceFileName")
        check(launcherSource.isFile) {
            "Launcher executable not found: ${launcherSource.path}. Build it with $launcherLinkTask"
        }
        val launcherDestination = File("$outputPath/$launcherExecutableName")
        launcherSource.copyTo(launcherDestination)
        launcherDestination.setExecutable(true)

        copy {
            from("${project.rootDir}/runtimeFiles/${os}")
            into(outputPath)
        }

        File("$outputPath/launcher_configuration.ini").writeText(
            """
                java_path=
                render_api=
                single_instance_port=62740
            """.trimIndent()
        )
    }
}

tasks.register<Zip>("generateReleaseArchive") {
    description = "Generate release app folder and zip it"
    dependsOn("generateReleaseApp")

    val flags = mutableListOf(buildType.tag)
    archiveFileName = "DemoKMP_${os.capitalized()}_v${globalVersionName}.${globalVersionCode}_${flags.joinToString(separator = "_")}.zip"
    destinationDirectory = file("${project.rootDir}/distributableArchive")

    val linuxExecutableFiles = if (isWindows) emptyList() else listOf(
        launcherExecutableName,
        "create_desktop_shortcut.sh"
    )
    from("${project.rootDir}/distributableOutput/${globalVersionCode}") {
        exclude(linuxExecutableFiles)
    }
    linuxExecutableFiles.forEach { fileName ->
        from("${project.rootDir}/distributableOutput/${globalVersionCode}/$fileName") {
            filePermissions {
                unix("0755")
            }
        }
    }

    doLast {
        val rootDirPath = project.rootDir.invariantSeparatorsPath.removePrefix("/")
        val encodedOutputPath = "file:///%s/distributableArchive".format(
            URLEncoder.encode(rootDirPath, Charsets.UTF_8)
        )
            .replace("%2F", "/")
            .replace("%3A", ":")
        println("Generated archive folder: $encodedOutputPath")
    }
}

private enum class BuildType(
    val tag: String
) {
    DEBUG("debug"),
    STAGING("staging"),
    RELEASE("release");

    companion object {
        val default = DEBUG

        operator fun get(tag: String?) = entries.find { it.tag == tag } ?: default
    }
}
