package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class ChaosAudioEngine(context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val appContext = context.applicationContext

    @Volatile
    var musicEnabled: Boolean = true
        private set

    @Volatile
    var sfxEnabled: Boolean = true
        private set

    private var musicJob: Job? = null
    private var currentMusicTrack: String = ""
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val arResult = tts?.setLanguage(Locale("ar", "DZ"))
                    if (arResult == TextToSpeech.LANG_MISSING_DATA || arResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                        tts?.setLanguage(Locale("fr", "FR"))
                    }
                    ttsReady = true
                }
            }
        } catch (_: Throwable) {
            ttsReady = false
        }
    }

    fun setSettings(music: Boolean, sfx: Boolean) {
        musicEnabled = music
        sfxEnabled = sfx
        if (!musicEnabled) {
            stopMusic()
        } else if (currentMusicTrack.isNotEmpty()) {
            startMusic(currentMusicTrack)
        }
    }

    fun startMusic(mode: String) {
        currentMusicTrack = mode
        if (!musicEnabled) return
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            // Upbeat original Algerian-inspired pentatonic & darbuka groove synthesized cleanly offline
            val menuNotes = floatArrayOf(293.66f, 349.23f, 392.00f, 440.00f, 392.00f, 349.23f, 329.63f, 293.66f)
            val gameNotes = floatArrayOf(329.63f, 392.00f, 440.00f, 523.25f, 493.88f, 440.00f, 392.00f, 440.00f)
            var step = 0
            while (isActive && musicEnabled) {
                val notes = if (currentMusicTrack == "menu") menuNotes else gameNotes
                val freq = notes[step % notes.size]
                val isBass = step % 2 == 0
                playSynthBuffer(
                    freqStart = freq,
                    freqEnd = freq,
                    durationMs = 150,
                    volume = if (isBass) 0.09f else 0.06f,
                    waveType = 1,
                    addKick = isBass
                )
                step++
                delay(if (currentMusicTrack == "menu") 280L else 210L)
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    fun playHit() {
        if (!sfxEnabled) return
        scope.launch { playSynthBuffer(220f, 80f, 110, 0.28f, waveType = 2, addKick = true) }
    }

    fun playCoin() {
        if (!sfxEnabled) return
        scope.launch {
            playSynthBuffer(784f, 1046f, 95, 0.22f, waveType = 0)
        }
    }

    fun playGoal() {
        if (!sfxEnabled) return
        scope.launch {
            playSynthBuffer(392f, 523f, 140, 0.28f, waveType = 1)
            delay(110)
            playSynthBuffer(523f, 659f, 140, 0.28f, waveType = 1)
            delay(110)
            playSynthBuffer(659f, 784f, 280, 0.30f, waveType = 1)
        }
    }

    fun playFall() {
        if (!sfxEnabled) return
        scope.launch { playSynthBuffer(640f, 160f, 240, 0.25f, waveType = 0) }
    }

    fun playBeep(high: Boolean = false) {
        if (!sfxEnabled) return
        scope.launch {
            playSynthBuffer(if (high) 880f else 440f, if (high) 880f else 440f, 90, 0.22f, waveType = 0)
        }
    }

    fun playVictory() {
        if (!sfxEnabled) return
        scope.launch {
            val fanfare = listOf(523.25f, 659.25f, 783.99f, 1046.5f)
            for (f in fanfare) {
                playSynthBuffer(f, f * 1.02f, 130, 0.26f, waveType = 1)
                delay(115)
            }
        }
    }

    fun playMeme(pitchHz: Float, patternType: Int, spokenText: String? = null) {
        if (!sfxEnabled) return
        scope.launch {
            when (patternType) {
                0 -> {
                    playSynthBuffer(pitchHz, pitchHz * 1.25f, 120, 0.25f, 1)
                    delay(100)
                    playSynthBuffer(pitchHz * 1.15f, pitchHz * 1.4f, 140, 0.25f, 1)
                }
                1 -> {
                    playSynthBuffer(pitchHz, pitchHz * 0.9f, 160, 0.27f, 2, addKick = true)
                }
                2 -> {
                    playSynthBuffer(pitchHz * 1.2f, pitchHz * 0.6f, 240, 0.25f, 0)
                }
                3 -> {
                    playSynthBuffer(pitchHz, pitchHz * 1.5f, 90, 0.24f, 1)
                    delay(85)
                    playSynthBuffer(pitchHz * 1.5f, pitchHz, 120, 0.24f, 1)
                }
                else -> {
                    playSynthBuffer(pitchHz, pitchHz * 1.33f, 180, 0.26f, 1, addKick = true)
                }
            }
        }
        if (ttsReady && !spokenText.isNullOrBlank()) {
            try {
                tts?.setPitch(1.12f)
                tts?.setSpeechRate(1.08f)
                tts?.speak(spokenText, TextToSpeech.QUEUE_FLUSH, null, "meme_${System.currentTimeMillis()}")
            } catch (_: Throwable) {
            }
        }
    }

    private fun playSynthBuffer(
        freqStart: Float,
        freqEnd: Float,
        durationMs: Int,
        volume: Float,
        waveType: Int, // 0=sine, 1=triangle/bright, 2=square/punchy
        addKick: Boolean = false
    ) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs) / 1000
        if (count <= 0) return
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count.toFloat()
            val freq = freqStart + (freqEnd - freqStart) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = exp((-3.5f * t).toDouble()).toFloat() * (1f - t * 0.15f)
            val raw = when (waveType) {
                0 -> sin(phase)
                1 -> (2.0 / PI) * kotlin.math.asin(sin(phase))
                else -> if (sin(phase) >= 0.0) 0.7 else -0.7
            }
            val kick = if (addKick && t < 0.35f) {
                val kickFreq = 130.0 * (1.0 - t * 2.0) + 45.0
                sin(2.0 * PI * kickFreq * (i.toDouble() / sampleRate)) * exp(-12.0 * t)
            } else 0.0
            val mixed = ((raw * env + kick * 0.8) * volume).coerceIn(-0.95, 0.95)
            samples[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
        }
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 20L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
        }
    }

    fun release() {
        stopMusic()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
        }
    }
}
