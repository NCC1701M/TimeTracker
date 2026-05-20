package com.example.timetracker.util

import com.example.timetracker.data.Event
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

data class TimeDifference(
    val years: Long = 0,
    val months: Long = 0,
    val days: Long = 0,
    val hours: Long = 0,
    val minutes: Long = 0,
    val isPast: Boolean = false
)

fun calculateTimeDifference(event: Event, nowMillis: Long = System.currentTimeMillis()): TimeDifference {
    val target = LocalDateTime.ofInstant(Instant.ofEpochMilli(event.targetDateTime), ZoneId.systemDefault())
    val now = LocalDateTime.ofInstant(Instant.ofEpochMilli(nowMillis), ZoneId.systemDefault())

    val isPast = now.isAfter(target)
    val (start, end) = if (isPast) target to now else now to target

    var current = start
    var years: Long = 0
    var months: Long = 0
    var days: Long = 0
    var hours: Long = 0
    var minutes: Long = 0

    if (event.showYears) {
        years = ChronoUnit.YEARS.between(current, end)
        current = current.plusYears(years)
    }

    if (event.showMonths) {
        months = ChronoUnit.MONTHS.between(current, end)
        current = current.plusMonths(months)
    }

    if (event.showDays) {
        days = ChronoUnit.DAYS.between(current, end)
        current = current.plusDays(days)
    }

    if (event.showHours) {
        hours = ChronoUnit.HOURS.between(current, end)
        current = current.plusHours(hours)
    }

    if (event.showMinutes) {
        minutes = ChronoUnit.MINUTES.between(current, end)
        current = current.plusMinutes(minutes)
    }

    return TimeDifference(years, months, days, hours, minutes, isPast)
}
