package ru.rznnike.demokmp.launcher.utils

import kotlin.test.Test
import kotlin.test.assertEquals

class StringUtilsTest {
    @Test
    fun `format replaces both placeholders`() {
        assertEquals(
            "Java 21+ required for launch, current version - 11",
            "Java %s+ required for launch, current version - %s".format(21, 11)
        )
    }

    @Test
    fun `format returns the input when there are no placeholders`() {
        assertEquals("Launch error", "Launch error".format(1))
    }

    @Test
    fun `format replaces only as many placeholders as there are arguments`() {
        assertEquals("A 1 B ", "A %s B %s".format(1))
    }

    @Test
    fun `format ignores extra arguments`() {
        assertEquals("A 1", "A %s".format(1, 2))
    }

    @Test
    fun `format handles placeholders at the start and the end`() {
        assertEquals("1/2", "%s/%s".format(1, 2))
    }

    @Test
    fun `format renders a null argument`() {
        val value: Any? = null

        assertEquals("value = null", "value = %s".format(value))
    }

    @Test
    fun `format leaves an empty string unchanged`() {
        assertEquals("", "".format(1))
    }
}
