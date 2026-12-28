package com.redeyesforge.jiraanswer

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AnsweredCallsTest {
    @get:Rule val dir = TemporaryFolder()

    @Test fun emptyBeforeAnyCall() = assertEquals(emptyList<AnsweredCall>(), answeredCalls(dir.root))

    @Test fun listsNewestFirst() {
        val first = AnsweredCall(1_000, "02025550123")
        val second = AnsweredCall(2_000, "+1 254 540 8400")
        recordAnswered(dir.root, first)
        recordAnswered(dir.root, second)
        assertEquals(listOf(second, first), answeredCalls(dir.root))
    }
}
