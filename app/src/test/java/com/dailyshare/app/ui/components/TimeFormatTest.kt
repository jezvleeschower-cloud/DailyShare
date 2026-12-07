package com.dailyshare.app.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

class TimeFormatTest {

    @Test
    fun `utc timestamp is converted to the device local time`() {
        val utc = "2026-12-06T15:30:00Z"
        val expected = LocalDateTime.of(2026, 12, 6, 15, 30)
            .atOffset(ZoneOffset.UTC)
            .atZoneSameInstant(ZoneId.systemDefault())
            .toLocalDateTime()
        assertEquals(expected, parseOccurredAt(utc))
    }

    @Test
    fun `naive timestamp is taken as local time`() {
        assertEquals(LocalDateTime.of(2026, 12, 6, 8, 5), parseOccurredAt("2026-12-06T08:05:00"))
        assertEquals("08:05", formatEntryHour("2026-12-06T08:05:00"))
    }

    @Test
    fun `invalid timestamp falls back safely`() {
        assertNull(parseOccurredAt(""))
        assertEquals("--:--", formatEntryHour("no-es-fecha"))
        assertEquals("", formatEntryRelative("no-es-fecha"))
    }

    @Test
    fun `relative labels`() {
        val now = LocalDateTime.of(2026, 12, 6, 12, 0)
        assertEquals("Justo ahora", formatEntryRelative("2026-12-06T11:59:40", now))
        assertEquals("Hace 15 min", formatEntryRelative("2026-12-06T11:45:00", now))
        assertEquals("Hace 3 h", formatEntryRelative("2026-12-06T09:00:00", now))
        assertEquals("Ayer · 20:10", formatEntryRelative("2026-12-05T20:10:00", now))
    }

    @Test
    fun `duration and initials`() {
        assertEquals("1:05", 65.formatDuration())
        assertEquals("ER", initialsOf("  Elena   Rivera López "))
        assertEquals("A", initialsOf("ana"))
        assertEquals("?", initialsOf("   "))
    }
}
