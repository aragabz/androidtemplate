package com.aragabz.androidtemplate.core.common.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Locale-aware formatting of epoch-millisecond timestamps, using each locale's own conventions
 * (e.g. "Jul 30, 2026" in English, "30 jul 2026" in Spanish).
 *
 * The locale is a parameter, never captured, so text follows in-app language changes: from Compose
 * pass `LocalLocale.current.platformLocale`.
 */
object DateTimeUtils {
    /** Date only, e.g. "Jul 30, 2026". */
    fun formatDate(
        epochMillis: Long,
        locale: Locale,
        zone: ZoneId = ZoneId.systemDefault(),
    ): String = format(epochMillis, DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM), locale, zone)

    /** Date and time, e.g. "Jul 30, 2026, 2:30 PM". */
    fun formatDateTime(
        epochMillis: Long,
        locale: Locale,
        zone: ZoneId = ZoneId.systemDefault(),
    ): String =
        format(epochMillis, DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT), locale, zone)

    /** Time only, e.g. "2:30 PM". */
    fun formatTime(
        epochMillis: Long,
        locale: Locale,
        zone: ZoneId = ZoneId.systemDefault(),
    ): String = format(epochMillis, DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT), locale, zone)

    private fun format(
        epochMillis: Long,
        formatter: DateTimeFormatter,
        locale: Locale,
        zone: ZoneId,
    ): String = formatter.withLocale(locale).withZone(zone).format(Instant.ofEpochMilli(epochMillis))
}
