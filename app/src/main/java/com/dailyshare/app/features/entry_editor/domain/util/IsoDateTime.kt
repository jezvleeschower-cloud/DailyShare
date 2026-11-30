package com.dailyshare.app.features.entry_editor.domain.util

import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit

object IsoDateTime {

    // Seconds are always printed; OffsetDateTime.toString() drops them when they are zero.
    fun now(): String = OffsetDateTime.now()
        .truncatedTo(ChronoUnit.SECONDS)
        .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)

    // Accepts "HH:mm" or "HH:mm:ss" and returns "HH:mm:ss", or null when invalid.
    fun normalizeTime(time: String): String? = try {
        LocalTime.parse(time.trim()).format(DateTimeFormatter.ISO_LOCAL_TIME)
    } catch (e: DateTimeParseException) {
        null
    }

    fun todayAt(time: String): String? = try {
        OffsetDateTime.now()
            .with(LocalTime.parse(time.trim()))
            .truncatedTo(ChronoUnit.SECONDS)
            .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
    } catch (e: DateTimeParseException) {
        null
    }
}
