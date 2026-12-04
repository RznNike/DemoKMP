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
    alias(libs.plugins.android.library)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.buildkonfig)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktorfit)
    alias(libs.plugins.room)
    alias(libs.plugins.kover)
}

private val globalPackageName = libs.versions.global.packageName.get()
private val globalVersionName =  libs.versions.global.versionName.get()
private val globalVersionCode = libs.versions.global.versionCode.get().toInt()
private val globalMinSdk = libs.versions.android.minSdk.get().toInt()
private val globalTargetSdk = libs.versions.android.targetSdk.get().toInt()
private val globalTargetSdkMinor = libs.versions.android.targetSdkMinor.get().toInt()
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

kotlin {
    jvmToolchain(21)

    android {
        namespace = "$globalPackageName.shared"
        minSdk = globalMinSdk
        compileSdk { version = release(globalTargetSdk) { minorApiLevel = globalTargetSdkMinor } }

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }

        androidResources {
            enable = true
        }

        withHostTest {
            isIncludeAndroidResources = true
            isReturnDefaultValues = true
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
            implementation(libs.coil.zoomable)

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

            implementation(libs.camera)
            implementation(libs.camera.lifecycle)
            implementation(libs.camera.compose)
            implementation(libs.camera.mlkit)
            implementation(libs.mlkit.barcode)

            compileOnly(libs.chucker)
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

        getByName("androidHostTest").dependencies {
            implementation(libs.robolectric)
            implementation(libs.junit4)
            implementation(libs.androidx.espresso.core)
            implementation(libs.androidx.ui.test.manifest)
        }
    }

    room {
        schemaDirectory("$projectDir/schemas")
    }
}

dependencies {
    add("kspAndroid", libs.room.compiler)
    add("kspDesktop", libs.room.compiler)
    androidRuntimeClasspath(libs.compose.ui.tooling)
}

kover {
    currentProject {
        sources {
            excludedSourceSets.add("dev")
        }

        createVariant("desktopDebug") {
            add("desktop")
            add("android")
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

compose {
    resources {
        packageOfResClass = "$globalPackageName.generated.resources"
        publicResClass = true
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
    val pattern = ":androidApp:[assemble|install|generate].*(Debug|Staging|Release)"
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
