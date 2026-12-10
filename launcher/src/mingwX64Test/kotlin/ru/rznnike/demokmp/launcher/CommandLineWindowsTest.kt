package ru.rznnike.demokmp.launcher

import kotlin.test.Test
import kotlin.test.assertEquals

class CommandLineWindowsTest {
    @Test
    fun `quoteWindowsArgument keeps a safe argument unquoted`() {
        assertEquals("renderApi=vulkan", quoteWindowsArgument("renderApi=vulkan"))
    }

    @Test
    fun `quoteWindowsArgument quotes an empty argument`() {
        assertEquals("\"\"", quoteWindowsArgument(""))
    }

    @Test
    fun `quoteWindowsArgument keeps single quotes unquoted`() {
        assertEquals("it's", quoteWindowsArgument("it's"))
    }

    @Test
    fun `quoteWindowsArgument quotes an argument with spaces`() {
        assertEquals("\"C:\\Program Files\\App\"", quoteWindowsArgument("C:\\Program Files\\App"))
    }

    @Test
    fun `quoteWindowsArgument doubles a trailing backslash of a quoted argument`() {
        assertEquals("\"C:\\Temp Dir\\\\\"", quoteWindowsArgument("C:\\Temp Dir\\"))
    }

    @Test
    fun `quoteWindowsArgument escapes embedded quotes`() {
        assertEquals("\"say \\\"hi\\\"\"", quoteWindowsArgument("say \"hi\""))
    }

    @Test
    fun `quoteWindowsArgument escapes a quote preceded by a backslash`() {
        assertEquals("\"a\\\\\\\"b\"", quoteWindowsArgument("a\\\"b"))
    }

    @Test
    fun `buildWindowsCommandLine joins the executable and arguments`() {
        assertEquals(
            "javaw.exe -jar C:\\App\\application\\app.jar renderApi=",
            buildWindowsCommandLine(
                executable = "javaw.exe",
                arguments = listOf("-jar", "C:\\App\\application\\app.jar", "renderApi=")
            )
        )
    }

    @Test
    fun `buildWindowsCommandLine quotes an executable with spaces`() {
        assertEquals(
            "\"C:\\Program Files\\Java\\javaw.exe\"",
            buildWindowsCommandLine(
                executable = "C:\\Program Files\\Java\\javaw.exe",
                arguments = emptyList()
            )
        )
    }
}
