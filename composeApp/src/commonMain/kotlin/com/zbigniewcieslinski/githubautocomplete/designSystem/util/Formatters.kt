@file:OptIn(ExperimentalTime::class)

package com.zbigniewcieslinski.githubautocomplete.designSystem.util

import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

fun Int.formatCompact(): String {
    if (this < 1_000) return toString()
    if (this < 1_000_000) {
        val tenths = (this + 50) / 100
        val whole = tenths / 10
        val rest = tenths % 10
        return if (rest == 0) "${whole}k" else "$whole.${rest}k"
    }
    val tenths = (this + 50_000) / 100_000
    val whole = tenths / 10
    val rest = tenths % 10
    return if (rest == 0) "${whole}M" else "$whole.${rest}M"
}

fun relativeTime(isoTimestamp: String?): String? {
    if (isoTimestamp == null) return null
    val instant = runCatching { Instant.parse(isoTimestamp) }.getOrNull() ?: return null
    val diff = Clock.System.now() - instant
    val minutes = diff.inWholeMinutes
    val hours = diff.inWholeHours
    val days = diff.inWholeDays
    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 30 -> "${days}d ago"
        days < 365 -> "${days / 30}mo ago"
        else -> "${days / 365}y ago"
    }
}

fun yearOf(isoTimestamp: String?): String? {
    if (isoTimestamp == null) return null
    val instant = runCatching { Instant.parse(isoTimestamp) }.getOrNull() ?: return null
    return instant.toString().take(4)
}
