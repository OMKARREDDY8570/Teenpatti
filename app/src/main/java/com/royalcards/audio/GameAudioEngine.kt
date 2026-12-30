package com.royalcards.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin\nimport kotlin.math.pow

enum class AudioCue { BUTTON, CARD_DEAL, CARD_FLIP, CARD_SLIDE, CHIP, POT, TURN, SUCCESS, ERROR, VICTORY, DEFEAT }
enum class MusicTheme { MENU, TEEN_PATTI, RUMMY, RESULTS }

/**
 * Lightweight original procedural audio. It synthesizes short UI/game cues and
 * an ambient chord bed locally, so offline play has no asset downloads.
 */
class GameAudioEngine(context: Context) {
    private val app = context.applicationContext
    private val audioManager = app.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22_050
    private var musicJob: Job? = null
    private var musicTrack: AudioTrack? = null
    @Volatile private var musicVolume = 0.55f
    @Volatile private var sfxVolume = 0.85f
    @Volatile private var muted = false
    private var focusRequest: AudioFocusRequest? = null

    fun setMusicVolume(value: Float) { musicVolume = value.coerceIn(0f, 1f); musicTrack?.setVolume(if (muted) 0f else musicVolume) }
    fun setSfxVolume(value: Float) { sfxVolume = value.coerceIn(0f, 1f) }
    fun setMuted(value: Boolean) { muted = value; musicTrack?.setVolume(if (muted) 0f else musicVolume) }

    fun play(cue: AudioCue) {
        if (muted || sfxVolume <= 0f) return
        scope.launch {
            val (duration, startHz, endHz, waveform) = when (cue) {
                AudioCue.BUTTON -> Cue(55, 880.0, 660.0, 0)
                AudioCue.CARD_DEAL -> Cue(95, 620.0, 420.0, 1)
                AudioCue.CARD_FLIP -> Cue(120, 460.0, 920.0, 0)
                AudioCue.CARD_SLIDE -> Cue(80, 330.0, 540.0, 1)
                AudioCue.CHIP -> Cue(100, 740.0, 1_050.0, 0)
                AudioCue.POT -> Cue(160, 390.0, 780.0, 0)
                AudioCue.TURN -> Cue(180, 660.0, 880.0, 0)
                AudioCue.SUCCESS -> Cue(260, 523.25, 783.99, 0)
                AudioCue.ERROR -> Cue(170, 240.0, 150.0, 1)
                AudioCue.VICTORY -> Cue(650, 523.25, 1_046.5, 0)
                AudioCue.DEFEAT -> Cue(500, 330.0, 165.0, 1)
            }
            val samples = synthCue(duration, startHz, endHz, waveform)
            val track = AudioTrack.Builder()
                .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(sampleRate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(samples.size * 2)
                .build()
            try {
                track.setVolume(sfxVolume)
                track.write(samples, 0, samples.size)
                track.play()
                delay(duration.toLong() + 40)
            } finally {
                runCatching { track.stop() }
                track.release()
            }
        }
    }

    fun startMusic(theme: MusicTheme) {
        stopMusic()
        if (muted || musicVolume <= 0f) return
        requestFocus()
        musicJob = scope.launch {
            val (notes, tempo) = when (theme) {
                MusicTheme.MENU -> listOf(130.81, 164.81, 196.0, 246.94) to 2_800
                MusicTheme.TEEN_PATTI -> listOf(110.0, 146.83, 174.61, 220.0) to 2_500
                MusicTheme.RUMMY -> listOf(146.83, 185.0, 220.0, 293.66) to 2_700
                MusicTheme.RESULTS -> listOf(164.81, 196.0, 246.94, 329.63) to 2_300
            }
            val samples = synthAmbient(notes, tempo)
            val track = AudioTrack.Builder()
                .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(sampleRate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(samples.size * 2)
                .build()
            musicTrack = track
            try {
                track.setVolume(if (muted) 0f else musicVolume)
                track.play()
                while (isActive) {
                    val written = track.write(samples, 0, samples.size)
                    if (written < 0) break
                }
            } catch (_: CancellationException) {
                throw
            } finally {
                runCatching { track.pause(); track.flush(); track.stop() }
                track.release()
                if (musicTrack === track) musicTrack = null
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    fun release() {
        stopMusic()
        scope.cancel()
        abandonFocus()
    }

    private fun requestFocus() {
        if (Build.VERSION.SDK_INT >= 26) {
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                .setOnAudioFocusChangeListener { change ->
                    if (change <= AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) musicTrack?.setVolume(0f)
                    else musicTrack?.setVolume(if (muted) 0f else musicVolume)
                }.build()
            focusRequest = request
            audioManager.requestAudioFocus(request)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        }
    }

    private fun abandonFocus() {
        if (Build.VERSION.SDK_INT >= 26) focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(null)
        }
    }

    private fun synthCue(ms: Int, from: Double, to: Double, waveform: Int): ShortArray {
        val count = sampleRate * ms / 1_000
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / count.coerceAtLeast(1)
            val frequency = from + (to - from) * progress
            val envelope = (1.0 - progress).coerceAtLeast(0.0).pow(1.8) * minOf(1.0, progress * 14.0)
            val fundamental = sin(2.0 * PI * frequency * t)
            val overtone = sin(2.0 * PI * frequency * 2.01 * t) * 0.22
            val signal = if (waveform == 0) fundamental * 0.78 + overtone else fundamental * 0.6 + overtone * 0.4
            (signal * envelope * 12_000).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun synthAmbient(notes: List<Double>, durationMs: Int): ShortArray {
        val count = sampleRate * durationMs / 1_000
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val phase = (t / (durationMs / 1_000.0)) * notes.size
            val chord = (phase.toInt() % notes.size)
            val root = notes[chord]
            val fade = minOf(1.0, t / 0.8, (durationMs / 1_000.0 - t) / 0.8).coerceAtLeast(0.0)
            val slow = 0.78 + 0.22 * sin(2.0 * PI * 0.12 * t)
            val wave = sin(2.0 * PI * root * t) * 0.45 +
                sin(2.0 * PI * root * 1.5 * t) * 0.20 +
                sin(2.0 * PI * root * 2.0 * t) * 0.08
            (wave * fade * slow * 3_200).toInt().toShort()
        }
    }

    private data class Cue(val duration: Int, val start: Double, val end: Double, val wave: Int) {
        operator fun component1() = duration
        operator fun component2() = start
        operator fun component3() = end
        operator fun component4() = wave
    }
}
