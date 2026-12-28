package com.redeyesforge.jiraanswer

import java.io.File

data class AnsweredCall(val atMillis: Long, val number: String)

private fun file(dir: File) = File(dir, "answered_calls.txt")

fun recordAnswered(dir: File, call: AnsweredCall) =
    file(dir).appendText("${call.atMillis} ${call.number}\n")

/** Newest first. */
fun answeredCalls(dir: File): List<AnsweredCall> {
    if (!file(dir).exists()) return emptyList()
    return file(dir).readLines().asReversed().map {
        val (at, number) = it.split(" ", limit = 2)
        AnsweredCall(at.toLong(), number)
    }
}
