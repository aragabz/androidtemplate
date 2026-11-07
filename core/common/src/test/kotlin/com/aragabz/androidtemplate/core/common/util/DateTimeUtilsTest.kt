package com.aragabz.androidtemplate.core.common.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneOffset
import java.util.Locale

class DateTimeUtilsTest {
    // 2026-07-30T14:30:00Z
    private val timestamp = 1_785_421_800_000L

    @Test
    fun `formats in the given locale and zone`() {
        assertEquals("Jul 30, 2026", DateTimeUtils.formatDate(timestamp, Locale.US, ZoneOffset.UTC))
        assertTrue(DateTimeUtils.formatDate(timestamp, Locale.forLanguageTag("es"), ZoneOffset.UTC).contains("jul"))
    }

    @Test
    fun `follows the locale passed on each call`() {
        val english = DateTimeUtils.formatDateTime(timestamp, Locale.US, ZoneOffset.UTC)
        val german = DateTimeUtils.formatDateTime(timestamp, Locale.GERMANY, ZoneOffset.UTC)

        assertNotEquals(english, german)
    }

    @Test
    fun `applies the zone`() {
        val utc = DateTimeUtils.formatTime(timestamp, Locale.GERMANY, ZoneOffset.UTC)
        val plusTwo = DateTimeUtils.formatTime(timestamp, Locale.GERMANY, ZoneOffset.ofHours(2))

        assertEquals("14:30", utc)
        assertEquals("16:30", plusTwo)
    }
}
