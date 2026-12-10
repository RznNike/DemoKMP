package ru.rznnike.demokmp.launcher.localization

internal enum class Resources(
    val languageTag: String,
    val strings: StringResources
) {
    EN(
        languageTag = "en",
        strings = StringResources(
            launchErrorHeader = "Launch error",
            errorUnknown = "Unknown error",
            configNotFound = "Launcher configuration not found",
            exeNotFound = "Executable file not found",
            javaNotFound = "Java %s+ required for launch, current version - %s",
            versionNone = "none"
        )
    ),
    RU(
        languageTag = "ru",
        strings = StringResources(
            launchErrorHeader = "Ошибка запуска",
            errorUnknown = "Неизвестная ошибка",
            configNotFound = "Конфигурация запуска не найдена",
            exeNotFound = "Исполняемый файл не найден",
            javaNotFound = "Для запуска требуется Java %s+, текущая версия - %s",
            versionNone = "отсутствует"
        )
    );

    companion object {
        val default = EN

        operator fun get(tag: String?) = entries.find { it.languageTag == tag } ?: default
    }
}