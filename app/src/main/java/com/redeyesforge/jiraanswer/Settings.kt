package com.redeyesforge.jiraanswer

import android.content.Context
import java.time.LocalTime

data class Settings(
    val enabled: Boolean,
    val from: LocalTime,
    val to: LocalTime,
    val keys: List<KeyPress>,
    val numbers: String,
) {
    fun save(context: Context) = prefs(context).edit()
        .putBoolean("enabled", enabled)
        .putString("from", from.toString())
        .putString("to", to.toString())
        .putString("keys", formatKeys(keys))
        .putString("numbers", numbers)
        .apply()

    companion object {
        private fun prefs(context: Context) =
            context.getSharedPreferences("settings", Context.MODE_PRIVATE)

        fun load(context: Context) = prefs(context).run {
            Settings(
                enabled = getBoolean("enabled", false),
                from = LocalTime.parse(getString("from", "22:00")),
                to = LocalTime.parse(getString("to", "07:00")),
                // Versions before 1.2 always pressed 3 and 0, and stored only the two waits.
                keys = getString("keys", null)?.let(::parseKeys) ?: listOf(
                    KeyPress('3', getInt("secondsTo3", 15)),
                    KeyPress('0', getInt("secondsTo0", 5)),
                ),
                numbers = getString("numbers", null) ?: context.getString(R.string.default_numbers),
            )
        }
    }
}

/** [to] is exclusive. A window that ends before it starts runs past midnight; equal ends mean all day. */
fun inWindow(now: LocalTime, from: LocalTime, to: LocalTime) =
    if (from < to) now >= from && now < to else now >= from || now < to
