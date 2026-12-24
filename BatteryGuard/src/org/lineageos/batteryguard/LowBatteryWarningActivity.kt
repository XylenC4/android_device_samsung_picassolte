/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.batteryguard

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.TypedValue
import android.view.Gravity
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** Full screen low battery warning; closes itself when a charger is connected. */
class LowBatteryWarningActivity : Activity() {

    private lateinit var levelView: TextView

    private val powerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        fun text(sizeSp: Float, bold: Boolean) = TextView(this).apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
            gravity = Gravity.CENTER
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(48, 24, 48, 24)
        }

        levelView = text(40f, false)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(0xC6, 0x28, 0x28))
            addView(text(96f, false).apply { text = "\uD83E\uDEAB" }) // low battery emoji
            addView(text(72f, true).apply { setText(R.string.warn_title) })
            addView(text(44f, true).apply { setText(R.string.warn_text) })
            addView(levelView)
            addView(Button(this@LowBatteryWarningActivity).apply {
                setText(R.string.warn_ok)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 32f)
                setOnClickListener { finish() }
            }, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 48 })
        }
        setContentView(layout)
        window.insetsController?.apply {
            hide(WindowInsets.Type.systemBars())
            systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        registerReceiver(powerReceiver, IntentFilter(Intent.ACTION_POWER_CONNECTED))
        alert(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        alert(intent)
    }

    override fun onDestroy() {
        unregisterReceiver(powerReceiver)
        super.onDestroy()
    }

    private fun alert(intent: Intent) {
        levelView.text = getString(R.string.warn_level, intent.getIntExtra(EXTRA_LEVEL, 0))
        getSystemService(Vibrator::class.java)?.vibrate(
            VibrationEffect.createWaveform(longArrayOf(0, 600, 300, 600, 300, 600), -1)
        )
        RingtoneManager.getRingtone(
            this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        )?.apply {
            audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .build()
            play()
        }
    }

    companion object {
        const val EXTRA_LEVEL = "level"
    }
}
