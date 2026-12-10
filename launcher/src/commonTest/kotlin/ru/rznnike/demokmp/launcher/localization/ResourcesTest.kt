package ru.rznnike.demokmp.launcher.localization

import ru.rznnike.demokmp.launcher.utils.format
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ResourcesTest {
    @Test
    fun `get resolves english resources by tag`() {
        assertEquals(Resources.EN, Resources["en"])
    }

    @Test
    fun `get resolves russian resources by tag`() {
        assertEquals(Resources.RU, Resources["ru"])
    }

    @Test
    fun `get falls back to default for a null tag`() {
        assertEquals(Resources.default, Resources[null])
    }

    @Test
    fun `get falls back to default for an unknown tag`() {
        assertEquals(Resources.default, Resources["de"])
    }

    @Test
    fun `get falls back to default for a blank tag`() {
        assertEquals(Resources.default, Resources[""])
    }

    @Test
    fun `get falls back to default for a non normalized tag`() {
        assertEquals(Resources.default, Resources["RU"])
    }

    @Test
    fun `default resources are english`() {
        assertEquals(Resources.EN, Resources.default)
    }

    @Test
    fun `language tags are unique`() {
        val tags = Resources.entries.map { it.languageTag }

        assertEquals(tags.size, tags.distinct().size)
    }

    @Test
    fun `all localized messages are not blank`() {
        Resources.entries.forEach { resources ->
            val strings = resources.strings
            val messages = listOf(
                strings.launchErrorHeader,
                strings.errorUnknown,
                strings.configNotFound,
                strings.exeNotFound,
                strings.javaNotFound,
                strings.versionNone
            )

            assertTrue(messages.all { it.isNotBlank() }, "resources=${resources.name}")
        }
    }

    @Test
    fun `every java error message has two placeholders`() {
        Resources.entries.forEach { resources ->
            assertEquals(
                expected = 2,
                actual = resources.strings.javaNotFound.split("%s").size - 1,
                message = "resources=${resources.name}"
            )
        }
    }

    @Test
    fun `english java error message includes the current version`() {
        assertEquals(
            "Java 21+ required for launch, current version - 11",
            Resources.EN.strings.javaNotFound.format(21, 11)
        )
    }

    @Test
    fun `english java error message reports none when the version is unknown`() {
        assertEquals(
            "Java 21+ required for launch, current version - none",
            Resources.EN.strings.javaNotFound.format(21, Resources.EN.strings.versionNone)
        )
    }

    @Test
    fun `russian java error message includes the current version`() {
        assertEquals(
            "Для запуска требуется Java 21+, текущая версия - 11",
            Resources.RU.strings.javaNotFound.format(21, 11)
        )
    }

    @Test
    fun `russian java error message reports none when the version is unknown`() {
        assertEquals(
            "Для запуска требуется Java 21+, текущая версия - отсутствует",
            Resources.RU.strings.javaNotFound.format(21, Resources.RU.strings.versionNone)
        )
    }
}
