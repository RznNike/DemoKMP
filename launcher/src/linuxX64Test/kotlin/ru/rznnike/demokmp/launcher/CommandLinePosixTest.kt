package ru.rznnike.demokmp.launcher

import kotlin.test.Test
import kotlin.test.assertEquals

class CommandLinePosixTest {
    @Test
    fun `quotePosixArgument keeps a safe argument unquoted`() {
        assertEquals("/opt/app/application/app.jar", quotePosixArgument("/opt/app/application/app.jar"))
    }

    @Test
    fun `quotePosixArgument keeps an equals separated argument unquoted`() {
        assertEquals("renderApi=vulkan", quotePosixArgument("renderApi=vulkan"))
    }

    @Test
    fun `quotePosixArgument quotes an empty argument`() {
        assertEquals("''", quotePosixArgument(""))
    }

    @Test
    fun `quotePosixArgument quotes an argument with spaces`() {
        assertEquals("'/opt/My App/app.jar'", quotePosixArgument("/opt/My App/app.jar"))
    }

    @Test
    fun `quotePosixArgument escapes a single quote`() {
        assertEquals("'it'\\''s'", quotePosixArgument("it's"))
    }

    @Test
    fun `quotePosixArgument quotes shell metacharacters`() {
        assertEquals("'a;b'", quotePosixArgument("a;b"))
    }

    @Test
    fun `buildPosixCommand joins the executable and arguments`() {
        assertEquals(
            "java -version",
            buildPosixCommand(executable = "java", arguments = listOf("-version"))
        )
    }

    @Test
    fun `buildPosixCommand appends a standard error redirect on request`() {
        assertEquals(
            "java -version 2>&1",
            buildPosixCommand(
                executable = "java",
                arguments = listOf("-version"),
                redirectStandardError = true
            )
        )
    }

    @Test
    fun `buildPosixCommand quotes every unsafe part`() {
        assertEquals(
            "'/opt/My App/java' -jar '/opt/My App/app.jar'",
            buildPosixCommand(
                executable = "/opt/My App/java",
                arguments = listOf("-jar", "/opt/My App/app.jar")
            )
        )
    }
}
