package com.royalcards.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

enum class HapticCue { TAP, CARD, CHIP, WIN, ERROR }

class GameHaptics(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= 31) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    @Volatile var enabled: Boolean = true

    fun play(cue: HapticCue) {
        if (!enabled || vibrator?.hasVibrator() != true) return
        val pattern = when (cue) {
            HapticCue.TAP -> longArrayOf(0, 12)
            HapticCue.CARD -> longArrayOf(0, 18)
            HapticCue.CHIP -> longArrayOf(0, 10, 35, 12)
            HapticCue.WIN -> longArrayOf(0, 25, 55, 35, 55, 50)
            HapticCue.ERROR -> longArrayOf(0, 45, 35, 45)
        }
        if (Build.VERSION.SDK_INT >= 26) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern, -1)
        }
    }
}
