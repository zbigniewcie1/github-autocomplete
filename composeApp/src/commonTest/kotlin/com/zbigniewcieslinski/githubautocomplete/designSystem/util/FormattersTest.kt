@file:OptIn(ExperimentalTime::class)

package com.zbigniewcieslinski.githubautocomplete.designSystem.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime

class FormattersTest {

    @Test
    fun formatCompact_below_one_thousand_returns_plain_number() {
        assertEquals("0", 0.formatCompact())
        assertEquals("1", 1.formatCompact())
        assertEquals("999", 999.formatCompact())
    }

    @Test
    fun formatCompact_thousands_use_k_suffix() {
        assertEquals("1k", 1_000.formatCompact())
        assertEquals("1.2k", 1_200.formatCompact())
        assertEquals("12.3k", 12_345.formatCompact())
        assertEquals("999.9k", 999_949.formatCompact())
    }

    @Test
    fun formatCompact_drops_decimal_when_round() {
        assertEquals("5k", 5_000.formatCompact())
        assertEquals("10k", 10_000.formatCompact())
    }

    @Test
    fun formatCompact_millions_use_m_suffix() {
        assertEquals("1M", 1_000_000.formatCompact())
        assertEquals("1.2M", 1_234_567.formatCompact())
        assertEquals("10M", 10_000_000.formatCompact())
    }

    @Test
    fun relativeTime_null_input_returns_null() {
        assertNull(relativeTime(null))
    }

    @Test
    fun relativeTime_invalid_iso_returns_null() {
        assertNull(relativeTime("not-a-date"))
    }

    @Test
    fun relativeTime_under_one_minute_returns_just_now() {
        val iso = (Clock.System.now() - 30.seconds).toString()
        assertEquals("just now", relativeTime(iso))
    }

    @Test
    fun relativeTime_under_one_hour_returns_minutes_ago() {
        val iso = (Clock.System.now() - 5.minutes).toString()
        assertEquals("5m ago", relativeTime(iso))
    }

    @Test
    fun relativeTime_under_one_day_returns_hours_ago() {
        val iso = (Clock.System.now() - 3.hours).toString()
        assertEquals("3h ago", relativeTime(iso))
    }

    @Test
    fun relativeTime_under_thirty_days_returns_days_ago() {
        val iso = (Clock.System.now() - 5.days).toString()
        assertEquals("5d ago", relativeTime(iso))
    }

    @Test
    fun relativeTime_under_one_year_returns_months_ago() {
        val iso = (Clock.System.now() - 90.days).toString()
        assertEquals("3mo ago", relativeTime(iso))
    }

    @Test
    fun relativeTime_over_one_year_returns_years_ago() {
        val iso = (Clock.System.now() - 800.days).toString()
        assertEquals("2y ago", relativeTime(iso))
    }

    @Test
    fun yearOf_null_input_returns_null() {
        assertNull(yearOf(null))
    }

    @Test
    fun yearOf_invalid_iso_returns_null() {
        assertNull(yearOf("not-a-date"))
    }

    @Test
    fun yearOf_extracts_year_from_iso_timestamp() {
        assertEquals("2024", yearOf("2024-06-15T10:30:00Z"))
        assertEquals("1999", yearOf("1999-12-31T23:59:59Z"))
    }
}
