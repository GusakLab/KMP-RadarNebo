package com.gusak.lab.radarnebo.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gusak.lab.radarnebo.tracking.DayCount
import org.jetbrains.compose.resources.stringResource
import radarnebo.shared.generated.resources.Res
import radarnebo.shared.generated.resources.status_chart_empty
import radarnebo.shared.generated.resources.status_chart_title

/**
 * Targets per Kyiv day as bars, oldest on the left and today, in the accent colour, on the right. The bars rise one
 * after another when the chart opens; each carries its count, and the day of the month sits under it.
 */
@Composable
internal fun DailyTargetsChart(days: List<DayCount>, modifier: Modifier = Modifier) {
    Column(modifier.width(CHART_WIDTH)) {
        Text(stringResource(Res.string.status_chart_title), color = radarColors.onOverlayMuted, fontSize = 11.sp)
        Spacer(Modifier.height(6.dp))
        if (days.isEmpty()) {
            Text(stringResource(Res.string.status_chart_empty), color = radarColors.onOverlay, fontSize = 11.sp)
            return@Column
        }
        val grow = remember { Animatable(0f) }
        LaunchedEffect(Unit) { grow.animateTo(1f, tween(GROW_MS, easing = FastOutSlowInEasing)) }
        val max = days.maxOf { it.count }.coerceAtLeast(1)
        Row(
            Modifier.fillMaxWidth().height(BAR_AREA + VALUE_HEIGHT),
            horizontalArrangement = Arrangement.spacedBy(BAR_GAP),
            verticalAlignment = Alignment.Bottom,
        ) {
            days.forEachIndexed { index, day ->
                // Bar i rises over the stretch of the animation from i to i + LAG of n + LAG steps.
                val rise = ((grow.value * (days.size + LAG) - index) / LAG).coerceIn(0f, 1f)
                Bar(day.count, day.count.toFloat() / max * rise, rise, isToday = index == days.lastIndex)
            }
        }
        Spacer(Modifier.height(2.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(BAR_GAP)) {
            days.forEachIndexed { index, day ->
                Text(
                    day.date.takeLast(2).trimStart('0'),
                    Modifier.weight(1f),
                    color = if (index == days.lastIndex) radarColors.onOverlay else radarColors.onOverlayMuted,
                    fontSize = 9.sp,
                    fontWeight = if (index == days.lastIndex) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

/** One day's bar, [height] of the full bar area, with its [count] above it fading in as the bar [rise]s. */
@Composable
private fun RowScope.Bar(count: Int, height: Float, rise: Float, isToday: Boolean) {
    val accent = MaterialTheme.colorScheme.primary
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "$count",
            Modifier.alpha(rise),
            color = if (isToday) radarColors.onOverlay else radarColors.onOverlayMuted,
            fontSize = 9.sp,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height((BAR_AREA * height).coerceAtLeast(if (count > 0 && rise > 0f) MIN_BAR else 0.dp))
                .background(
                    if (isToday) accent else accent.copy(alpha = 0.45f),
                    RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp),
                ),
        )
    }
}

private val CHART_WIDTH = 280.dp
private val BAR_AREA = 72.dp
private val VALUE_HEIGHT = 14.dp
private val BAR_GAP = 3.dp
private val MIN_BAR = 2.dp
private const val GROW_MS = 900
/** How many bars rise at once: the larger, the more they overlap. */
private const val LAG = 4f
