package ru.rznnike.demokmp.launcher.utils

internal fun String.format(vararg args: Any?): String {
    val parts = this.split("%s")
    return buildString {
        parts.forEachIndexed { index, part ->
            append(part)
            if ((index <= args.lastIndex) && (index < parts.lastIndex)) {
                append(args[index])
            }
        }
    }
}