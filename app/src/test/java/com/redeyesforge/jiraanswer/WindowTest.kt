package com.redeyesforge.jiraanswer

import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class WindowTest {
    private fun check(now: String, from: String, to: String, expected: Boolean) = assertEquals(
        "$now in $from-$to", expected,
        inWindow(LocalTime.parse(now), LocalTime.parse(from), LocalTime.parse(to)),
    )

    @Test fun sameDay() {
        check("08:59", "09:00", "17:00", false)
        check("09:00", "09:00", "17:00", true)
        check("16:59", "09:00", "17:00", true)
        check("17:00", "09:00", "17:00", false)
    }

    @Test fun overnight() {
        check("21:59", "22:00", "07:00", false)
        check("22:00", "22:00", "07:00", true)
        check("00:00", "22:00", "07:00", true)
        check("06:59", "22:00", "07:00", true)
        check("07:00", "22:00", "07:00", false)
    }

    @Test fun equalEndsMeanAllDay() {
        check("03:00", "08:00", "08:00", true)
        check("08:00", "08:00", "08:00", true)
        check("20:00", "08:00", "08:00", true)
    }
}
