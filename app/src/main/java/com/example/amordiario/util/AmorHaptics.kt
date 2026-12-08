package com.example.amordiario.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object AmorHaptics {

    @Volatile
    var enabled: Boolean = true

    @Suppress("DEPRECATION")
    private fun getVibrator(context: Context): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Throwable) {
            null
        }
    }

    fun performSoftTap(context: Context) {
        if (!enabled) return
        val vibrator = getVibrator(context) ?: return
        try {
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            } else {
                vibrator.vibrate(VibrationEffect.createOneShot(18L, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } catch (_: Throwable) {
            // Ignore devices without vibration support
        }
    }

    fun performWhisperFeedback(context: Context) {
        if (!enabled) return
        val vibrator = getVibrator(context) ?: return
        try {
            if (!vibrator.hasVibrator()) return
            vibrator.vibrate(VibrationEffect.createOneShot(26L, 90))
        } catch (_: Throwable) {
        }
    }

    fun performHeartbeatPulse(context: Context) {
        if (!enabled) return
        val vibrator = getVibrator(context) ?: return
        try {
            if (!vibrator.hasVibrator()) return
            val timings = longArrayOf(0L, 38L, 75L, 52L)
            val amplitudes = intArrayOf(0, 125, 0, 190)
            if (vibrator.hasAmplitudeControl()) {
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                vibrator.vibrate(VibrationEffect.createOneShot(45L, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } catch (_: Throwable) {
        }
    }
}
