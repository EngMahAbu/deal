package com.korashigroup.deal.core.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.util.Locale

/**
 * A server date (ISO-8601, date or date-time) as "Oct 26, 2026" in English or "26 أكتوبر 2026" in Arabic, always with
 * Latin digits like the website. Null when the text is not a date.
 */
fun formatDate(iso: String?, language: String): String? {
    val date =
        iso?.take(ISO_DATE_LENGTH)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            ?: return null
    val formatter = if (language == "en") {
        DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH)
    } else {
        DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("ar-EG"))
    }
    return date.format(formatter.withDecimalStyle(DecimalStyle.STANDARD))
}

/** A server date without the year, as the iOS bell writes it: "October 28" or "28 أكتوبر", Latin digits. */
fun formatDayMonth(iso: String?, language: String): String? {
    val date =
        iso?.take(ISO_DATE_LENGTH)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            ?: return null
    val formatter = if (language == "en") {
        DateTimeFormatter.ofPattern("MMMM d", Locale.ENGLISH)
    } else {
        DateTimeFormatter.ofPattern("d MMMM", Locale.forLanguageTag("ar-EG"))
    }
    return date.format(formatter.withDecimalStyle(DecimalStyle.STANDARD))
}

/** A server date-time as an instant. Times without an offset are read as UTC, the server's clock. */
fun parseServerInstant(iso: String?): Instant? {
    if (iso.isNullOrBlank()) return null
    return runCatching { OffsetDateTime.parse(iso).toInstant() }.getOrNull()
        ?: runCatching { LocalDateTime.parse(iso).toInstant(ZoneOffset.UTC) }.getOrNull()
}

/** An instant in the phone's time zone as the website's offer history writes it: "28 Oct, 3:15 PM", Latin digits. */
fun formatDayTime(instant: Instant, language: String): String {
    val formatter = if (language == "en") {
        DateTimeFormatter.ofPattern("d MMM, h:mm a", Locale.ENGLISH)
    } else {
        DateTimeFormatter.ofPattern("d MMM، h:mm a", Locale.forLanguageTag("ar-EG"))
    }
    return instant.atZone(ZoneId.systemDefault())
        .format(formatter.withDecimalStyle(DecimalStyle.STANDARD))
}

private const val ISO_DATE_LENGTH = 10
