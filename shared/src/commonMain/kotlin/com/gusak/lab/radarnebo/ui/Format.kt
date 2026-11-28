package com.gusak.lab.radarnebo.ui

import androidx.compose.runtime.Composable
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import radarnebo.shared.generated.resources.Res
import radarnebo.shared.generated.resources.duration_hours
import radarnebo.shared.generated.resources.duration_hours_minutes
import radarnebo.shared.generated.resources.duration_minutes
import radarnebo.shared.generated.resources.time_days_ago
import radarnebo.shared.generated.resources.time_hours_minutes_ago
import radarnebo.shared.generated.resources.time_just_now
import radarnebo.shared.generated.resources.time_minutes_ago
import radarnebo.shared.generated.resources.unit_km
import radarnebo.shared.generated.resources.unit_km_decimal
import radarnebo.shared.generated.resources.unit_m
import kotlin.math.roundToLong
import kotlin.time.Instant

internal fun formatTime(instant: Instant): String {
    val t = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    return "${t.hour.toString().padStart(2, '0')}:${t.minute.toString().padStart(2, '0')}"
}

/** Local wall-clock time with seconds, e.g. `23:14:05`, for an epoch-millisecond timestamp. */
fun formatClock(epochMs: Long): String {
    val t = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    return listOf(t.hour, t.minute, t.second).joinToString(":") { it.toString().padStart(2, '0') }
}

/** How long before [now] (local time) [instant] was, in the units [formatAgo] words it in. */
internal sealed interface Ago {
    data object JustNow : Ago
    data class Minutes(val minutes: Long) : Ago
    data class HoursMinutes(val hours: Long, val minutes: Long) : Ago
    data class Days(val days: Long) : Ago
}

internal fun agoOf(instant: Instant, now: Instant): Ago {
    val minutes = (now - instant).inWholeMinutes
    return when {
        minutes < 1 -> Ago.JustNow
        minutes < 60 -> Ago.Minutes(minutes)
        minutes < 24 * 60 -> Ago.HoursMinutes(minutes / 60, minutes % 60)
        else -> Ago.Days(minutes / (24 * 60))
    }
}

/** "just now", "5 min ago", "1 h 20 min ago", "3 d ago", in the device's language. */
@Composable
internal fun formatAgo(instant: Instant, now: Instant): String = when (val ago = agoOf(instant, now)) {
    Ago.JustNow -> stringResource(Res.string.time_just_now)
    is Ago.Minutes -> stringResource(Res.string.time_minutes_ago, ago.minutes)
    is Ago.HoursMinutes -> stringResource(Res.string.time_hours_minutes_ago, ago.hours, ago.minutes)
    is Ago.Days -> stringResource(Res.string.time_days_ago, ago.days)
}

/** "10 min", "1 h", "1 h 30 min". */
@Composable
internal fun formatDuration(minutes: Int): String = when {
    minutes < 60 -> stringResource(Res.string.duration_minutes, minutes)
    minutes % 60 == 0 -> stringResource(Res.string.duration_hours, minutes / 60)
    else -> stringResource(Res.string.duration_hours_minutes, minutes / 60, minutes % 60)
}

/** "50 m", "2 km", "1.5 km". */
@Composable
internal fun formatAltitude(meters: Int): String = when {
    meters < 1_000 -> stringResource(Res.string.unit_m, meters)
    meters % 1_000 == 0 -> stringResource(Res.string.unit_km, meters / 1_000)
    else -> stringResource(Res.string.unit_km_decimal, "${meters / 1_000}.${meters % 1_000 / 100}")
}

internal fun formatCoord(value: Double): String {
    val scaled = (value * 10_000).roundToLong()
    val whole = scaled / 10_000
    val fraction = (kotlin.math.abs(scaled) % 10_000).toString().padStart(4, '0')
    return "$whole.$fraction"
}
