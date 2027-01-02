package com.undertow.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StatsTest {

    private fun ev(
        t: Long,
        intensity: Int = 3,
        tags: List<String> = emptyList(),
        surf: Int = 0,
        outcome: String? = null
    ) = Event("id-$t-$outcome", t, intensity, tags, surf, outcome)

    @Test
    fun clockFormatsMinutesAndSeconds() {
        assertEquals("0:00", clock(0))
        assertEquals("0:07", clock(7))
        assertEquals("3:00", clock(180))
        assertEquals("12:05", clock(725))
    }

    @Test
    fun hourLabelFormatsBoundaries() {
        assertEquals("12am", hourLabel(0))
        assertEquals("9am", hourLabel(9))
        assertEquals("12pm", hourLabel(12))
        assertEquals("11pm", hourLabel(23))
    }

    @Test
    fun rodePercentIsWithheldBelowSampleSize() {
        val few = listOf(ev(1, outcome = "rode"), ev(2, outcome = "gave"))
        assertNull(rodePercent(few))
    }

    @Test
    fun rodePercentComputesAboveSampleSize() {
        val many = (1..8).map { ev(it.toLong(), outcome = if (it <= 6) "rode" else "gave") }
        assertEquals(75, rodePercent(many)!!)
    }

    @Test
    fun undecidedEventsDoNotCount() {
        val events = (1..8).map { ev(it.toLong(), outcome = "rode") } + ev(99, outcome = null)
        assertEquals(100, rodePercent(events)!!)
        assertEquals(8, decided(events).size)
    }

    @Test
    fun longestSurfTakesTheMaximum() {
        assertEquals(0, longestSurf(emptyList()))
        assertEquals(240, longestSurf(listOf(ev(1, surf = 30), ev(2, surf = 240))))
    }

    @Test
    fun topTagsRanksByFrequencyAndLimits() {
        val events = listOf(
            ev(1, tags = listOf("lonely", "late night")),
            ev(2, tags = listOf("lonely")),
            ev(3, tags = listOf("bored"))
        )
        val top = topTags(events, 2)
        assertEquals(2, top.size)
        assertEquals("lonely", top[0].first)
        assertEquals(2, top[0].second)
    }

    @Test
    fun peakHourIsNullWithoutEvents() {
        assertNull(peakHour(emptyList()))
    }

    @Test
    fun last14DaysAlwaysReturns14Buckets() {
        assertEquals(14, last14Days(emptyList(), 1_700_000_000_000L).size)
    }

    @Test
    fun dayBoundariesSeparateTodayFromYesterday() {
        val now = 1_700_000_000_000L
        val today = startOfDay(now)
        val events = listOf(ev(today + 1000), ev(today - 1000))
        assertEquals(1, todayCount(events, now))
    }
}
