package ru.rznnike.demokmp.launcher

import kotlin.test.Test
import kotlin.test.assertEquals

class LauncherTest {
    @Test
    fun `buildLaunchArguments appends the render api argument`() {
        // Act
        val arguments = buildLaunchArguments(
            jarPath = "/opt/app/application/app.jar",
            renderApi = "vulkan"
        )

        // Assert
        assertEquals(
            listOf("-jar", "/opt/app/application/app.jar", "renderApi=vulkan"),
            arguments
        )
    }

    @Test
    fun `buildLaunchArguments keeps an empty render api argument`() {
        // Act
        val arguments = buildLaunchArguments(
            jarPath = "C:\\App\\application\\app.jar",
            renderApi = ""
        )

        // Assert
        assertEquals(
            listOf("-jar", "C:\\App\\application\\app.jar", "renderApi="),
            arguments
        )
    }

    @Test
    fun `joinPath joins parts with the platform separator`() {
        assertEquals("a${pathSeparator}b", joinPath("a", "b"))
    }

    @Test
    fun `joinPath skips empty parts`() {
        assertEquals("a${pathSeparator}b", joinPath("a", "", "b"))
    }

    @Test
    fun `joinPath returns a single part unchanged`() {
        assertEquals("a", joinPath("a"))
    }

    @Test
    fun `joinPath returns an empty string when there are no parts`() {
        assertEquals("", joinPath())
    }
}
