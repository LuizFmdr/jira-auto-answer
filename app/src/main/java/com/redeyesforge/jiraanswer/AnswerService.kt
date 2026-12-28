package com.redeyesforge.jiraanswer

import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.telecom.Call
import android.telecom.InCallService
import android.telecom.VideoProfile
import android.telephony.PhoneNumberUtils
import android.telephony.TelephonyManager
import android.util.Log
import java.io.IOException
import java.time.LocalTime

private const val TONE_MS = 300L

class AnswerService : InCallService() {
    private val handler = Handler(Looper.getMainLooper())
    private var answered: Call? = null

    // The phone may sleep during a call with the screen off, which would freeze the key timers.
    private val wakeLock by lazy {
        getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "jiraanswer:keys")
            .apply { setReferenceCounted(false) }
    }

    override fun onCallAdded(call: Call) {
        val settings = Settings.load(this)
        val number = call.details.handle?.schemeSpecificPart
        if (!settings.enabled || number == null || call.details.state != Call.STATE_RINGING) return
        if (calls.size > 1) return // answering would put the user's current call on hold
        if (!inWindow(LocalTime.now(), settings.from, settings.to)) return
        if (!isListed(number, settings.numbers)) return

        Log.i(TAG, "answering")
        answered = call
        call.registerCallback(object : Call.Callback() {
            override fun onStateChanged(call: Call, state: Int) {
                if (state != Call.STATE_ACTIVE) return
                call.unregisterCallback(this)
                pressKeys(call, settings.keys)
                record(number)
            }
        })
        call.answer(VideoProfile.STATE_AUDIO_ONLY)
    }

    override fun onCallRemoved(call: Call) {
        if (call != answered) return
        answered = null
        handler.removeCallbacksAndMessages(null)
        wakeLock.release()
    }

    // A crash here would cancel the pending key presses, so a failed write is only logged.
    private fun record(number: String) = try {
        recordAnswered(filesDir, AnsweredCall(System.currentTimeMillis(), number))
    } catch (e: IOException) {
        Log.w(TAG, "could not save the answered call", e)
    }

    private fun pressKeys(call: Call, keys: List<KeyPress>) {
        var atMs = 0L
        for ((key, waitSeconds) in keys) {
            atMs += waitSeconds * 1000L
            press(call, key, atMs)
        }
        wakeLock.acquire(atMs + 5_000)
    }

    private fun press(call: Call, key: Char, atMs: Long) {
        handler.postDelayed({
            Log.i(TAG, "pressing $key")
            call.playDtmfTone(key)
        }, atMs)
        handler.postDelayed({ call.stopDtmfTone() }, atMs + TONE_MS)
    }

    private fun isListed(number: String, numbers: String): Boolean {
        // SIM, not network: the network country can be empty on Wi-Fi calling.
        val country = getSystemService(TelephonyManager::class.java).simCountryIso
        return numbers.lines().any { PhoneNumberUtils.areSamePhoneNumber(it, number, country) }
    }

    private companion object {
        const val TAG = "JiraAnswer"
    }
}
