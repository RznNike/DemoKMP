package ru.rznnike.demokmp.launcher.localization

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LanguageTagTest {
    @Test
    fun `normalizeLanguageTag keeps a plain language code`() {
        assertEquals("en", normalizeLanguageTag("en"))
    }

    @Test
    fun `normalizeLanguageTag lowercases the language code`() {
        assertEquals("en", normalizeLanguageTag("EN"))
    }

    @Test
    fun `normalizeLanguageTag strips a POSIX locale suffix`() {
        assertEquals("ru", normalizeLanguageTag("ru_RU.UTF-8"))
    }

    @Test
    fun `normalizeLanguageTag strips a dash separated region`() {
        assertEquals("ru", normalizeLanguageTag("ru-RU"))
    }

    @Test
    fun `normalizeLanguageTag strips a modifier suffix`() {
        assertEquals("ru", normalizeLanguageTag("ru_RU@euro"))
    }

    @Test
    fun `normalizeLanguageTag strips a script subtag`() {
        assertEquals("sr", normalizeLanguageTag("sr_Latn_RS"))
    }

    @Test
    fun `normalizeLanguageTag strips an encoding suffix`() {
        assertEquals("de", normalizeLanguageTag("de_DE.ISO-8859-1"))
    }

    @Test
    fun `normalizeLanguageTag returns null for the C locale`() {
        assertNull(normalizeLanguageTag("C"))
    }

    @Test
    fun `normalizeLanguageTag returns null for the POSIX locale`() {
        assertNull(normalizeLanguageTag("POSIX"))
    }

    @Test
    fun `normalizeLanguageTag returns null for the C UTF-8 locale`() {
        assertNull(normalizeLanguageTag("C.UTF-8"))
    }

    @Test
    fun `normalizeLanguageTag returns null for a blank tag`() {
        assertNull(normalizeLanguageTag(" "))
    }

    @Test
    fun `normalizeLanguageTag returns null for a null tag`() {
        assertNull(normalizeLanguageTag(null))
    }
}
