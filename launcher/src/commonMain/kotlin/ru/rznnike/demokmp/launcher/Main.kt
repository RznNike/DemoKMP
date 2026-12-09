package ru.rznnike.demokmp.launcher

import ru.rznnike.demokmp.launcher.localization.Resources

fun main() {
    val resources = Resources[""] // TODO find current system language
    try {
        runLauncher(resources)
    } catch (error: Throwable) {
        showErrorMessage(
            header = resources.strings.launchErrorHeader,
            message = (error.message ?: "").ifBlank { resources.strings.errorUnknown }
        )
    }
}
