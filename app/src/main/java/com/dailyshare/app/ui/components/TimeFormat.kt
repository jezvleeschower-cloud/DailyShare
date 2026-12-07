package com.dailyshare.app.ui.components

import java.time.Duration
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val spanish = Locale("es", "MX")
private val hourFormatter = DateTimeFormatter.ofPattern("HH:mm", spanish)
private val dayFormatter = DateTimeFormatter.ofPattern("d 'de' MMMM", spanish)

/**
 * Parses the API timestamp into the device's local time.
 * The backend sends ISO-8601 with offset ("...Z" / "+00:00"); a naive value is taken as local.
 */
fun parseOccurredAt(raw: String): LocalDateTime? =
    runCatching {
        OffsetDateTime.parse(raw).atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime()
    }.recoverCatching {
        LocalDateTime.parse(raw.removeSuffix("Z"))
    }.getOrNull()

/** "14:05" in local time, or "--:--" when the value can't be parsed. */
fun formatEntryHour(raw: String): String =
    parseOccurredAt(raw)?.format(hourFormatter) ?: "--:--"

/** Instagram-style relative label: "Hace 5 min", "Hace 2 h", "Ayer", "3 de diciembre". */
fun formatEntryRelative(raw: String, now: LocalDateTime = LocalDateTime.now()): String {
    val time = parseOccurredAt(raw) ?: return ""
    val elapsed = Duration.between(time, now)
    return when {
        elapsed.isNegative -> "${time.format(dayFormatter)} · ${time.format(hourFormatter)}"
        elapsed.toMinutes() < 1 -> "Justo ahora"
        elapsed.toMinutes() < 60 -> "Hace ${elapsed.toMinutes()} min"
        elapsed.toHours() < 24 && time.toLocalDate() == now.toLocalDate() -> "Hace ${elapsed.toHours()} h"
        time.toLocalDate() == now.toLocalDate().minusDays(1) -> "Ayer · ${time.format(hourFormatter)}"
        else -> time.format(dayFormatter)
    }
}

fun Int.formatDuration(): String = "%d:%02d".format(this / 60, this % 60)
