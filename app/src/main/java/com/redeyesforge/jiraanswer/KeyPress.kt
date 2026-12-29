package com.redeyesforge.jiraanswer

/** Press [key] once [waitSeconds] have passed since the call was answered, or since the previous key. */
data class KeyPress(val key: Char, val waitSeconds: Int)

val PHONE_KEYS = "0123456789*#".toList()

fun formatKeys(keys: List<KeyPress>) = keys.joinToString(" ") { "${it.key}:${it.waitSeconds}" }

fun parseKeys(text: String) =
    text.split(" ").filter { it.isNotEmpty() }.map { KeyPress(it[0], it.substring(2).toInt()) }
