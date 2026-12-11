package com.gusak.lab.radarnebo.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gusak.lab.radarnebo.tracking.DayCount
import org.jetbrains.compose.resources.stringResource
import radarnebo.shared.generated.resources.Res
import radarnebo.shared.generated.resources.status_chart_empty
import radarnebo.shared.generated.resources.status_chart_title

/**
 * Targets per Kyiv day as one line, oldest on the left and today on the right. The Y axis runs from zero to the
 * busiest day, so it rescales with the data. The line draws itself from left to right when the chart opens.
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
        val accent = MaterialTheme.colorScheme.primary
        val muted = radarColors.onOverlayMuted
        val strong = radarColors.onOverlay
        val measurer = rememberTextMeasurer()
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(CHART_HEIGHT)
                .semantics { contentDescription = days.joinToString { "${it.date}: ${it.count}" } }
                .drawWithCache {
                    val max = days.maxOf { it.count }.coerceAtLeast(1)
                    val labelStyle = TextStyle(color = muted, fontSize = 9.sp)
                    val ticks = listOf(0, max / 2, max).distinct().map { it to measurer.measure("$it", labelStyle) }
                    val todayStyle = labelStyle.copy(color = strong, fontWeight = FontWeight.Bold)
                    val dayLabels = days.mapIndexed { index, day ->
                        val style = if (index == days.lastIndex) todayStyle else labelStyle
                        measurer.measure(day.date.takeLast(2).trimStart('0'), style)
                    }
                    val axisGap = AXIS_GAP.toPx()
                    val plot = Rect(
                        left = ticks.maxOf { it.second.size.width } + axisGap,
                        top = ticks.last().second.size.height / 2f,
                        right = size.width,
                        bottom = size.height - dayLabels.maxOf { it.size.height } - axisGap,
                    )
                    val points = chartPoints(days.map { it.count }, max, plot)
                    val line = Path().apply {
                        points.forEachIndexed { index, point ->
                            if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                        }
                    }
                    val stroke = Stroke(LINE_WIDTH.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    onDrawBehind {
                        for ((tick, label) in ticks) {
                            val y = plot.bottom - tick.toFloat() / max * plot.height
                            drawLine(muted.copy(alpha = 0.25f), Offset(plot.left, y), Offset(plot.right, y), 1f)
                            val labelAt = Offset(plot.left - axisGap - label.size.width, y - label.size.height / 2f)
                            drawText(label, topLeft = labelAt)
                        }
                        points.forEachIndexed { index, point ->
                            val label = dayLabels[index]
                            drawText(label, topLeft = Offset(point.x - label.size.width / 2f, plot.bottom + axisGap))
                        }
                        clipRect(right = plot.left + grow.value * plot.width) {
                            drawPath(line, accent, style = stroke)
                            points.forEachIndexed { index, point ->
                                val today = index == points.lastIndex
                                drawCircle(accent, (if (today) TODAY_DOT else DOT).toPx(), point)
                            }
                        }
                    }
                },
        )
    }
}

/**
 * Where each of [counts] sits in [plot]: one evenly spaced column per day with the point in its middle, at zero on
 * the bottom edge and [max] on the top edge.
 */
internal fun chartPoints(counts: List<Int>, max: Int, plot: Rect): List<Offset> {
    val column = plot.width / counts.size
    return counts.mapIndexed { index, count ->
        Offset(plot.left + (index + 0.5f) * column, plot.bottom - count.toFloat() / max * plot.height)
    }
}

private val CHART_WIDTH = 280.dp
private val CHART_HEIGHT = 100.dp
private val AXIS_GAP = 4.dp
private val LINE_WIDTH = 2.dp
private val DOT = 2.dp
private val TODAY_DOT = 3.5.dp
private const val GROW_MS = 900
