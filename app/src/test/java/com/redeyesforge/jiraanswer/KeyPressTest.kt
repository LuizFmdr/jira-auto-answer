package com.redeyesforge.jiraanswer

import org.junit.Assert.assertEquals
import org.junit.Test

class KeyPressTest {
    private fun checkRoundTrip(vararg keys: KeyPress) =
        assertEquals(keys.toList(), parseKeys(formatKeys(keys.toList())))

    @Test fun keepsOrderRepeatsAndSymbols() =
        checkRoundTrip(KeyPress('*', 1), KeyPress('3', 10), KeyPress('3', 999), KeyPress('#', 2))

    @Test fun keepsAnEmptyList() = checkRoundTrip()
}
