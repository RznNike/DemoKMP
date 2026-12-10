package ru.rznnike.demokmp.launcher.localization

private val NON_LANGUAGE_TAGS = setOf("c", "posix")

internal fun normalizeLanguageTag(tag: String?) = tag
    ?.substringBefore('.')
    ?.substringBefore('@')
    ?.substringBefore('_')
    ?.substringBefore('-')
    ?.lowercase()
    ?.takeIf { it.isNotBlank() && it !in NON_LANGUAGE_TAGS }
