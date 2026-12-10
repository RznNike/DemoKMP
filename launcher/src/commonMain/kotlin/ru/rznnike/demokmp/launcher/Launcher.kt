package ru.rznnike.demokmp.launcher

import ru.rznnike.demokmp.launcher.localization.Resources
import ru.rznnike.demokmp.launcher.utils.format

private const val CONFIGURATION_FILE_NAME = "launcher_configuration.ini"
private const val APPLICATION_DIRECTORY_NAME = "application"
private const val APPLICATION_JAR_NAME = "app.jar"
private const val DEFAULT_JAVA_COMMAND = "java"
private const val JAVA_VERSION_LAUNCH_ARGUMENT = "-version"
private const val JAR_LAUNCH_ARGUMENT = "-jar"
private const val RENDER_API_ARGUMENT = "renderApi"
private const val MINIMUM_JAVA_MAJOR_VERSION = 21

internal fun runLauncher(resources: Resources) {
    val applicationDirectory = executableDirectory()

    val configString = readTextFile(joinPath(applicationDirectory, CONFIGURATION_FILE_NAME))
    if (configString == null) {
        showErrorMessage(
            header = resources.strings.launchErrorHeader,
            message = resources.strings.configNotFound
        )
        return
    }

    val config = configString.toLauncherConfig()
    val javaCommand = config.javaPath.ifBlank { DEFAULT_JAVA_COMMAND }
    val javaVersion = captureCommandOutput(javaCommand, listOf(JAVA_VERSION_LAUNCH_ARGUMENT))
        ?.let(::parseJavaMajorVersion)

    if (javaVersion == null || javaVersion < MINIMUM_JAVA_MAJOR_VERSION) {
        showErrorMessage(
            header = resources.strings.launchErrorHeader,
            message = resources.strings.javaNotFound.format(
                MINIMUM_JAVA_MAJOR_VERSION,
                javaVersion ?: resources.strings.versionNone
            )
        )
        return
    }

    val jarPath = joinPath(applicationDirectory, APPLICATION_DIRECTORY_NAME, APPLICATION_JAR_NAME)
    if (!pathExists(jarPath)) {
        showErrorMessage(
            header = resources.strings.launchErrorHeader,
            message = resources.strings.exeNotFound
        )
        return
    }

    launchDetached(
        executable = windowlessJavaCommand(javaCommand),
        arguments = buildLaunchArguments(
            jarPath = jarPath,
            renderApi = config.renderApi
        ),
        workingDirectory = applicationDirectory
    )
}

internal fun joinPath(vararg parts: String): String =
    parts.filter { it.isNotEmpty() }.joinToString(pathSeparator.toString())

internal fun buildLaunchArguments(jarPath: String, renderApi: String): List<String> =
    listOf(JAR_LAUNCH_ARGUMENT, jarPath, "$RENDER_API_ARGUMENT=$renderApi")