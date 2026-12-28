package com.redeyesforge.jiraanswer

import android.annotation.SuppressLint
import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
import android.telecom.TelecomManager
import android.text.Editable
import android.text.TextWatcher
import android.text.format.DateFormat
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class MainActivity : Activity() {
    private lateinit var settings: Settings

    @SuppressLint("BatteryLife") // a Play Store rule, and this app is not published there
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main)
        settings = Settings.load(this)

        findViewById<Switch>(R.id.enabled).apply {
            isChecked = settings.enabled
            setOnCheckedChangeListener { _, on -> update(settings.copy(enabled = on)) }
        }
        findViewById<View>(R.id.from).setOnClickListener {
            pickTime(settings.from) { settings.copy(from = it) }
        }
        findViewById<View>(R.id.to).setOnClickListener {
            pickTime(settings.to) { settings.copy(to = it) }
        }
        findViewById<TextView>(R.id.command).text = getString(R.string.permission_command, packageName)
        findViewById<Button>(R.id.battery_allow).setOnClickListener {
            startActivity(
                Intent(ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.fromParts("package", packageName, null)),
            )
        }
        findViewById<View>(R.id.history).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
        settings.keys.forEach(::addKeyRow)
        findViewById<Button>(R.id.add_key).setOnClickListener {
            addKeyRow(KeyPress('0', 5))
            saveKeys()
        }
        findViewById<EditText>(R.id.numbers).apply {
            setText(settings.numbers)
            onTextChanged { update(settings.copy(numbers = it)) }
        }
    }

    override fun onResume() {
        super.onResume()
        showSchedule()
        val granted = getSystemService(TelecomManager::class.java).hasManageOngoingCallsPermission()
        val exempt = getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(packageName)
        findViewById<View>(R.id.setup).visibility = if (granted && exempt) View.GONE else View.VISIBLE
        findViewById<View>(R.id.permission).visibility = if (granted) View.GONE else View.VISIBLE
        findViewById<View>(R.id.battery).visibility = if (exempt) View.GONE else View.VISIBLE
    }

    private fun update(new: Settings) {
        settings = new
        new.save(this)
    }

    private fun addKeyRow(press: KeyPress) {
        val rows = findViewById<LinearLayout>(R.id.keys)
        val labels = findViewById<View>(R.id.key_labels)
        labels.visibility = View.VISIBLE
        val row = layoutInflater.inflate(R.layout.key_row, rows, false)
        row.findViewById<EditText>(R.id.seconds).apply {
            setText(press.waitSeconds.toString())
            onTextChanged { saveKeys() }
        }
        row.findViewById<Spinner>(R.id.key).apply {
            adapter = ArrayAdapter(context, R.layout.key_value, PHONE_KEYS).apply {
                setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
            setSelection(PHONE_KEYS.indexOf(press.key))
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) = saveKeys()
                override fun onNothingSelected(parent: AdapterView<*>) = Unit
            }
        }
        row.findViewById<View>(R.id.remove).setOnClickListener {
            rows.removeView(row)
            if (rows.childCount == 0) labels.visibility = View.GONE
            saveKeys()
        }
        rows.addView(row)
    }

    private fun saveKeys() {
        val rows = findViewById<LinearLayout>(R.id.keys)
        val keys = (0 until rows.childCount).map { rows.getChildAt(it) }.map { row ->
            val seconds = row.findViewById<EditText>(R.id.seconds).text.toString().toIntOrNull() ?: 0
            KeyPress(
                key = row.findViewById<Spinner>(R.id.key).selectedItem as Char,
                waitSeconds = seconds.coerceAtLeast(1), // so one key is released before the next is pressed
            )
        }
        update(settings.copy(keys = keys))
    }

    private fun showSchedule() {
        val format = DateTimeFormatter.ofPattern(if (DateFormat.is24HourFormat(this)) "HH:mm" else "h:mm a")
        findViewById<TextView>(R.id.from_time).text = settings.from.format(format)
        findViewById<TextView>(R.id.to_time).text = settings.to.format(format)
        val hint = when {
            settings.from == settings.to -> R.string.all_day
            settings.from > settings.to -> R.string.overnight
            else -> R.string.same_day
        }
        findViewById<TextView>(R.id.schedule_hint).setText(hint)
    }

    private fun pickTime(time: LocalTime, with: (LocalTime) -> Settings) {
        TimePickerDialog(this, { _, hour, minute ->
            update(with(LocalTime.of(hour, minute)))
            showSchedule()
        }, time.hour, time.minute, DateFormat.is24HourFormat(this)).show()
    }

    private fun EditText.onTextChanged(action: (String) -> Unit) =
        addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable) = action(s.toString())
        })
}
