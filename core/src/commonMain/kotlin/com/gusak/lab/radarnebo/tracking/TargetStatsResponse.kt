package com.gusak.lab.radarnebo.tracking

import kotlinx.serialization.Serializable

/**
 * How many targets were in the air, live or archived, in calendar periods of Kyiv time. A target in the air across
 * midnight counts in both days.
 */
@Serializable
data class TargetStatsResponse(
    val serverTime: Long,
    val today: Int,
    val yesterday: Int,
    val thisMonth: Int,
    /** True when the server serves simulated data; clients must label it as such. */
    val simulated: Boolean = false,
    /** The last [DAYS] days, oldest first, ending with today; empty from older servers. */
    val days: List<DayCount> = emptyList(),
) {
    companion object {
        const val DAYS: Int = 14
    }
}

/** How many targets were in the air on [date], a Kyiv calendar day as ISO-8601 (`2026-11-28`). */
@Serializable
data class DayCount(val date: String, val count: Int)
