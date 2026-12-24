/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.batteryguard

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import androidx.preference.PreferenceManager

/**
 * Turns the device off when it is not charging and the battery level drops to
 * the selected threshold (5-30 %), or the voltage stays below VOLTAGE_FLOOR_MV.
 * The condition has to hold for CONFIRM_MS, so a single low reading (e.g. a
 * voltage dip under load) does not turn the device off.
 */
class BatteryGuardApp : Application() {

    private var lowSince = 0L
    private var lastWarned = -1
    private val handler = Handler(Looper.getMainLooper())
    private val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)

    // BATTERY_CHANGED only arrives when a value changes, so re-check the
    // sticky broadcast while a low reading waits for confirmation.
    private val recheck = Runnable { registerReceiver(null, filter)?.let { check(it) } }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = check(intent)
    }

    override fun onCreate() {
        super.onCreate()
        registerReceiver(receiver, filter)
    }

    private fun check(intent: Intent) {
        handler.removeCallbacks(recheck)
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        if (!prefs.getBoolean(KEY_ENABLED, false)) {
            lowSince = 0
            lastWarned = -1
            return
        }
        val threshold = prefs.getInt(KEY_LEVEL, DEFAULT_LEVEL).coerceIn(MIN_LEVEL, MAX_LEVEL)
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val percent = if (level >= 0 && scale > 0) level * 100 / scale else -1
        val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0

        // Full screen warning at threshold + offset, again every WARN_STEP % lower
        val warnLevel = threshold + prefs.getInt(KEY_WARN_OFFSET, DEFAULT_WARN_OFFSET)
            .coerceIn(MIN_WARN_OFFSET, MAX_WARN_OFFSET)
        if (plugged || percent < 0 || percent > warnLevel) {
            lastWarned = -1
        } else if (percent > threshold &&
                (lastWarned < 0 || percent <= lastWarned - WARN_STEP)) {
            lastWarned = percent
            Log.i(TAG, "Warning: $percent % (warn at $warnLevel %, off at $threshold %)")
            try {
                startActivity(Intent(this, LowBatteryWarningActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    .putExtra(LowBatteryWarningActivity.EXTRA_LEVEL, percent))
            } catch (e: Exception) {
                Log.e(TAG, "Cannot show the low battery warning", e)
            }
        }

        val low = !plugged &&
            ((percent in 0..threshold) || (voltage in 1 until VOLTAGE_FLOOR_MV))
        val now = SystemClock.elapsedRealtime()
        if (!low) {
            lowSince = 0
            return
        }
        if (now < BOOT_GRACE_MS) {
            lowSince = 0
            handler.postDelayed(recheck, BOOT_GRACE_MS - now + 1_000L)
            return
        }
        if (lowSince == 0L) {
            lowSince = now
            Log.i(TAG, "Low battery: $percent % (limit $threshold %), $voltage mV")
        }
        if (now - lowSince < CONFIRM_MS) {
            handler.postDelayed(recheck, CONFIRM_MS - (now - lowSince) + 1_000L)
            return
        }
        Log.w(TAG, "Shutting down: $percent % (limit $threshold %), $voltage mV")
        getSystemService(PowerManager::class.java)
            .shutdown(false, "battery_guard_low_battery", false)
    }

    companion object {
        private const val TAG = "BatteryGuard"
        const val KEY_ENABLED = "guard_enabled"
        const val KEY_LEVEL = "guard_level"
        const val DEFAULT_LEVEL = 15
        const val KEY_WARN_OFFSET = "guard_warn_offset"
        const val DEFAULT_WARN_OFFSET = 10
        const val MIN_WARN_OFFSET = 5
        const val MAX_WARN_OFFSET = 20
        private const val WARN_STEP = 5
        const val MIN_LEVEL = 5
        const val MAX_LEVEL = 30
        private const val VOLTAGE_FLOOR_MV = 3400
        private const val BOOT_GRACE_MS = 120_000L
        private const val CONFIRM_MS = 60_000L
    }
}
