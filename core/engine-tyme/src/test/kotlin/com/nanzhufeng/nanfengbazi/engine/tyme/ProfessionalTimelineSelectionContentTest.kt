package com.nanzhufeng.nanfengbazi.engine.tyme

import com.nanzhufeng.nanfengbazi.domain.ProfessionalFortuneLayer
import com.nanzhufeng.nanfengbazi.domain.ProfessionalFortuneSelection
import com.nanzhufeng.nanfengbazi.domain.model.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfessionalTimelineSelectionContentTest {
    private val resolver = TymeProfessionalFortuneResolver()
    private suspend fun chart() = TymeBaziEngine().calculate(
        BirthInput(
            calendarInput = BirthCalendarInput.Solar(CivilDateTime(1990, 1, 1, 0, 0, 0)),
            sexForFortuneDirection = SexForFortuneDirection.MAN,
            timePrecision = TimePrecision.EXACT_TO_SECOND,
        ),
        CalculationProfile.tymeDefault(),
    )

    @Test fun `首次定位选中流日仍显示星期`() = runTest {
        val position = resolver.locate(chart(), CivilDateTime(2026, 12, 15, 9, 0, 0))
        assertEquals("周二", position.dailyTimeline.single { it.selected }.subtitle)
    }

    @Test fun `切换流日保留新旧日期原有的星期信息`() = runTest {
        val chart = chart()
        val current = resolver.locate(chart, CivilDateTime(2026, 12, 15, 9, 0, 0))
        val next = current.dailyTimeline.single { it.key == "day_2026-12-16" }
        val selected = resolver.select(chart, current,
            ProfessionalFortuneSelection(ProfessionalFortuneLayer.DAILY, next.observedAt))
        assertEquals("周三", selected.dailyTimeline.single { it.selected }.subtitle)
        assertEquals("周二", selected.dailyTimeline.single { it.key == "day_2026-12-15" }.subtitle)
        assertEquals(current.dailyTimeline.map { it.key }, selected.dailyTimeline.map { it.key })
    }
}
