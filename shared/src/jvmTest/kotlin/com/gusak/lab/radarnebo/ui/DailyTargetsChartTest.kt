package com.gusak.lab.radarnebo.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import kotlin.test.Test
import kotlin.test.assertEquals

class DailyTargetsChartTest {
    @Test
    fun theBusiestDayTouchesTheTopAndAnEmptyDayTheBottom() {
        val plot = Rect(left = 10f, top = 0f, right = 50f, bottom = 100f)

        val points = chartPoints(listOf(0, 50, 200, 100), max = 200, plot = plot)

        assertEquals(listOf(Offset(15f, 100f), Offset(25f, 75f), Offset(35f, 0f), Offset(45f, 50f)), points)
    }
}
