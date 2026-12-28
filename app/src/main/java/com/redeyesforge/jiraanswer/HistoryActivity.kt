package com.redeyesforge.jiraanswer

import android.app.Activity
import android.os.Bundle
import android.text.format.DateUtils
import android.view.View
import android.widget.ListView
import android.widget.SimpleAdapter

class HistoryActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.history)
        findViewById<View>(R.id.back).setOnClickListener { finish() }
        findViewById<ListView>(R.id.calls).emptyView = findViewById(R.id.empty)
    }

    override fun onResume() {
        super.onResume()
        val rows = answeredCalls(filesDir).map {
            mapOf("time" to formatTime(it.atMillis), "number" to it.number)
        }
        findViewById<ListView>(R.id.calls).adapter = SimpleAdapter(
            this, rows, R.layout.history_row,
            arrayOf("number", "time"), intArrayOf(android.R.id.text1, android.R.id.text2),
        )
    }

    private fun formatTime(millis: Long) = DateUtils.formatDateTime(
        this, millis,
        DateUtils.FORMAT_SHOW_WEEKDAY or DateUtils.FORMAT_SHOW_DATE or
            DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_ALL,
    )
}
