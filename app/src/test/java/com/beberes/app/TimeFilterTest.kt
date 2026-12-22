package com.beberes.app

import com.beberes.app.domain.TimeFilter
import com.beberes.app.domain.range
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class TimeFilterTest {
    private val now = ZonedDateTime.of(2026, 12, 22, 10, 0, 0, 0, ZoneId.of("UTC"))

    @Test fun all() = assertEquals(0L to Long.MAX_VALUE, TimeFilter.ALL.range(now))

    @Test fun thisMonthStartsOnFirst() {
        val (from, to) = TimeFilter.THIS_MONTH.range(now)
        assertEquals(ZonedDateTime.of(2026, 12, 1, 0, 0, 0, 0, ZoneId.of("UTC")).toInstant().toEpochMilli(), from)
        assertEquals(Long.MAX_VALUE, to)
    }

    @Test fun olderThanYearEndsOneYearAgo() {
        val (from, to) = TimeFilter.OLDER_THAN_1Y.range(now)
        assertEquals(0L, from)
        assertTrue(to < now.toInstant().toEpochMilli())
        assertEquals(now.minusYears(1).toInstant().toEpochMilli(), to)
    }
}
