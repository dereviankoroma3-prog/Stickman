package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

/**
 * Procedural minimalist ambient music & crystalline SFX synthesizer.
 * Runs cleanly on AudioTrack without requiring external audio files.
 */
class AmbientAudioEngine {

    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var renderJob: Job? = null
    private var audioTrack: AudioTrack? = null

    @Volatile var isMuted: Boolean = false
    @Volatile private var isPaused: Boolean = false
    @Volatile private var currentChapter: Int = 0
    @Volatile private var isBossMode: Boolean = false
    @Volatile private var isVictoryMode: Boolean = false

    private class ActiveVoice(
        val freq: Double,
        val amp: Double,
        val startSample: Long,
        val durationSamples: Long,
        val attackSamples: Long,
        val isPad: Boolean,
        val harmonic: Double = 0.0,
        var phase: Double = 0.0,
        var phase2: Double = 0.0,
    )

    private val voices = CopyOnWriteArrayList<ActiveVoice>()
    @Volatile private var globalSample: Long = 0L
    private var nextChordSample: Long = 0L
    private var chordIndex = 0
    private var nextArpSample: Long = 0L

    // Musical scales (Hz) for each 10-level chapter mood
    private val chapterChords: List<List<DoubleArray>> = listOf(
        // 0: Початок — warm C major 9 pentatonic
        listOf(
            doubleArrayOf(130.81, 196.00, 261.63, 329.63),
            doubleArrayOf(110.00, 164.81, 220.00, 293.66),
            doubleArrayOf(146.83, 220.00, 261.63, 329.63),
            doubleArrayOf(130.81, 196.00, 246.94, 392.00),
        ),
        // 1: Відлуння — warm D Dorian
        listOf(
            doubleArrayOf(146.83, 220.00, 261.63, 349.23),
            doubleArrayOf(130.81, 196.00, 261.63, 329.63),
            doubleArrayOf(116.54, 174.61, 220.00, 293.66),
            doubleArrayOf(110.00, 164.81, 246.94, 329.63),
        ),
        // 2: Баланс — F Lydian serene
        listOf(
            doubleArrayOf(174.61, 220.00, 261.63, 329.63),
            doubleArrayOf(196.00, 246.94, 293.66, 392.00),
            doubleArrayOf(164.81, 196.00, 246.94, 329.63),
            doubleArrayOf(146.83, 220.00, 261.63, 349.23),
        ),
        // 3: Потік — G major airy
        listOf(
            doubleArrayOf(196.00, 246.94, 293.66, 369.99),
            doubleArrayOf(164.81, 246.94, 293.66, 392.00),
            doubleArrayOf(130.81, 196.00, 246.94, 329.63),
            doubleArrayOf(146.83, 220.00, 293.66, 369.99),
        ),
        // 4: Плин — A minor calm
        listOf(
            doubleArrayOf(110.00, 164.81, 196.00, 261.63),
            doubleArrayOf(146.83, 220.00, 261.63, 329.63),
            doubleArrayOf(130.81, 196.00, 246.94, 329.63),
            doubleArrayOf(123.47, 164.81, 220.00, 293.66),
        ),
        // 5: Гармонія — Eb major velvet
        listOf(
            doubleArrayOf(155.56, 233.08, 293.66, 392.00),
            doubleArrayOf(130.81, 196.00, 233.08, 311.13),
            doubleArrayOf(174.61, 207.65, 261.63, 349.23),
            doubleArrayOf(116.54, 174.61, 233.08, 293.66),
        ),
        // 6: Тінь — deep E minor reflective
        listOf(
            doubleArrayOf(123.47, 164.81, 246.94, 293.66),
            doubleArrayOf(130.81, 196.00, 246.94, 329.63),
            doubleArrayOf(110.00, 164.81, 196.00, 246.94),
            doubleArrayOf(146.83, 185.00, 220.00, 293.66),
        ),
        // 7: Кристал — sparkling A Lydian
        listOf(
            doubleArrayOf(164.81, 220.00, 277.18, 349.23),
            doubleArrayOf(146.83, 207.65, 246.94, 329.63),
            doubleArrayOf(138.59, 207.65, 246.94, 329.63),
            doubleArrayOf(164.81, 246.94, 277.18, 369.99),
        ),
        // 8: Магніт — warm Bb major
        listOf(
            doubleArrayOf(116.54, 174.61, 233.08, 293.66),
            doubleArrayOf(146.83, 220.00, 261.63, 349.23),
            doubleArrayOf(155.56, 233.08, 293.66, 349.23),
            doubleArrayOf(130.81, 196.00, 233.08, 329.63),
        ),
        // 9: Поріг — solemn C minor dusk
        listOf(
            doubleArrayOf(130.81, 196.00, 233.08, 311.13),
            doubleArrayOf(116.54, 174.61, 233.08, 293.66),
            doubleArrayOf(103.83, 155.56, 207.65, 261.63),
            doubleArrayOf(123.47, 155.56, 196.00, 293.66),
        ),
    )

    private val bossChords: List<DoubleArray> = listOf(
        doubleArrayOf(73.42, 110.00, 146.83, 220.00, 261.63),
        doubleArrayOf(65.41, 98.00, 155.56, 196.00, 233.08),
        doubleArrayOf(58.27, 87.31, 146.83, 207.65, 261.63),
        doubleArrayOf(55.00, 110.00, 164.81, 220.00, 277.18),
    )

    private val victoryChords: List<DoubleArray> = listOf(
        doubleArrayOf(130.81, 196.00, 261.63, 329.63, 392.00, 493.88),
        doubleArrayOf(174.61, 220.00, 261.63, 329.63, 440.00, 523.25),
    )

    private val chimeScale = doubleArrayOf(
        261.63, 293.66, 329.63, 392.00, 440.00,
        523.25, 587.33, 659.25, 783.99, 880.00
    )

    fun setChapter(chapter: Int, boss: Boolean, victory: Boolean = false) {
        if (currentChapter != chapter || isBossMode != boss || isVictoryMode != victory) {
            currentChapter = chapter.coerceIn(0, 9)
            isBossMode = boss
            isVictoryMode = victory
            // Softly cue next chord sooner for smooth harmonic shift
            val sooner = globalSample + (sampleRate * 0.4).toLong()
            if (nextChordSample > sooner) {
                nextChordSample = sooner
            }
        }
    }

    fun start() {
        if (renderJob?.isActive == true) return
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)

        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (_: Exception) {
            return
        }

        audioTrack = track
        try {
            track.play()
        } catch (_: Exception) {
            return
        }

        nextChordSample = globalSample + (sampleRate * 0.15).toLong()
        nextArpSample = globalSample + (sampleRate * 2.4).toLong()

        renderJob = scope.launch {
            val chunkSize = 512
            val buffer = ShortArray(chunkSize)
            val twoPiOverSr = 2.0 * PI / sampleRate

            while (isActive) {
                if (isPaused || isMuted) {
                    buffer.fill(0)
                    try {
                        track.write(buffer, 0, chunkSize)
                    } catch (_: Exception) {
                        break
                    }
                    globalSample += chunkSize
                    if (nextChordSample < globalSample) {
                        nextChordSample = globalSample + sampleRate
                    }
                    continue
                }

                // Trigger ambient chords
                if (globalSample >= nextChordSample) {
                    spawnAmbientChord()
                    val chordLenSec = when {
                        isBossMode -> 4.6
                        isVictoryMode -> 5.8
                        else -> 5.4
                    }
                    nextChordSample = globalSample + (sampleRate * chordLenSec).toLong()
                }

                // Trigger delicate distant shimmer note
                if (globalSample >= nextArpSample) {
                    val notes = if (isBossMode) {
                        doubleArrayOf(293.66, 349.23, 440.00, 523.25)
                    } else {
                        chimeScale
                    }
                    val f = notes[(chordIndex * 3 + (globalSample / 7000L).toInt()).mod(notes.size)]
                    addVoice(
                        freq = f * if (isBossMode) 0.75 else 1.0,
                        amp = if (isBossMode) 0.035 else 0.025,
                        durationSec = 2.6,
                        attackSec = 0.08,
                        isPad = false,
                        harmonic = 0.18
                    )
                    val gapSec = if (isBossMode) 2.2 else 3.2
                    nextArpSample = globalSample + (sampleRate * gapSec).toLong()
                }

                val activeSnapshot = voices
                for (i in 0 until chunkSize) {
                    val s = globalSample + i
                    var mix = 0.0

                    for (v in activeSnapshot) {
                        val age = s - v.startSample
                        if (age < 0L) continue
                        if (age >= v.durationSamples) {
                            activeSnapshot.remove(v)
                            continue
                        }
                        val env = if (v.isPad) {
                            when {
                                age < v.attackSamples -> (age.toDouble() / v.attackSamples).pow(1.4)
                                else -> {
                                    val rem = (v.durationSamples - age).toDouble() /
                                        (v.durationSamples - v.attackSamples).coerceAtLeast(1L)
                                    rem.pow(1.3)
                                }
                            }
                        } else {
                            if (age < v.attackSamples) {
                                age.toDouble() / v.attackSamples
                            } else {
                                val t = (age - v.attackSamples).toDouble() / sampleRate
                                exp(-t * 2.2)
                            }
                        }

                        v.phase += v.freq * twoPiOverSr
                        if (v.phase > 2.0 * PI) v.phase -= 2.0 * PI
                        val fundamental = sin(v.phase)
                        var sampleVal = fundamental
                        if (v.harmonic > 0.0) {
                            v.phase2 += v.freq * 2.0 * twoPiOverSr
                            if (v.phase2 > 2.0 * PI) v.phase2 -= 2.0 * PI
                            sampleVal += sin(v.phase2) * v.harmonic
                        }
                        mix += sampleVal * v.amp * env
                    }

                    // Soft tanh-like limiter to guarantee warm non-clipping output
                    val clamped = (mix / (1.0 + kotlin.math.abs(mix) * 0.45)).coerceIn(-0.92, 0.92)
                    buffer[i] = (clamped * 32767.0).toInt().toShort()
                }
                globalSample += chunkSize

                try {
                    track.write(buffer, 0, chunkSize)
                } catch (_: Exception) {
                    break
                }
            }
        }
    }

    private fun spawnAmbientChord() {
        val chordList = when {
            isVictoryMode -> victoryChords
            isBossMode -> bossChords
            else -> chapterChords[currentChapter.coerceIn(0, chapterChords.lastIndex)]
        }
        val chord = chordList[chordIndex % chordList.size]
        chordIndex++
        val dur = if (isBossMode) 6.2 else 7.4
        val perVoiceAmp = (if (isBossMode) 0.068 else 0.055) / (chord.size * 0.35 + 0.65)
        for (freq in chord) {
            addVoice(
                freq = freq,
                amp = perVoiceAmp,
                durationSec = dur,
                attackSec = 2.2,
                isPad = true,
                harmonic = if (isBossMode) 0.14 else 0.08
            )
        }
    }

    private fun addVoice(
        freq: Double,
        amp: Double,
        durationSec: Double,
        attackSec: Double,
        isPad: Boolean,
        harmonic: Double = 0.0,
    ) {
        if (voices.size > 28) {
            // Keep polyphony light and silky
            voices.firstOrNull { it.isPad }?.let { voices.remove(it) }
        }
        voices.add(
            ActiveVoice(
                freq = freq,
                amp = amp,
                startSample = globalSample,
                durationSamples = (durationSec * sampleRate).toLong().coerceAtLeast(100L),
                attackSamples = (attackSec * sampleRate).toLong().coerceAtLeast(24L),
                isPad = isPad,
                harmonic = harmonic
            )
        )
    }

    fun playTap(index: Int = 0) {
        if (isMuted || isPaused) return
        val f = chimeScale[index.mod(chimeScale.size)]
        addVoice(f, 0.11, 0.9, 0.012, isPad = false, harmonic = 0.22)
    }

    fun playTone(toneIdx: Int) {
        if (isMuted || isPaused) return
        val f = chimeScale[(toneIdx * 2).mod(chimeScale.size)]
        addVoice(f, 0.13, 1.15, 0.015, isPad = false, harmonic = 0.25)
    }

    fun playSlide() {
        if (isMuted || isPaused) return
        addVoice(220.0, 0.06, 0.32, 0.02, isPad = false, harmonic = 0.1)
        addVoice(330.0, 0.05, 0.35, 0.04, isPad = false, harmonic = 0.08)
    }

    fun playError() {
        if (isMuted || isPaused) return
        addVoice(146.83, 0.12, 0.5, 0.015, isPad = false, harmonic = 0.15)
        addVoice(138.59, 0.10, 0.55, 0.02, isPad = false, harmonic = 0.1)
    }

    fun playSealBreak() {
        if (isMuted || isPaused) return
        val chord = doubleArrayOf(110.0, 220.0, 329.63, 440.0, 659.25)
        chord.forEachIndexed { idx, freq ->
            voices.add(
                ActiveVoice(
                    freq = freq,
                    amp = 0.10,
                    startSample = globalSample + (idx * sampleRate * 0.07).toLong(),
                    durationSamples = (2.4 * sampleRate).toLong(),
                    attackSamples = (0.03 * sampleRate).toLong(),
                    isPad = false,
                    harmonic = 0.20
                )
            )
        }
    }

    fun playLevelComplete() {
        if (isMuted || isPaused) return
        val arp = doubleArrayOf(261.63, 329.63, 392.00, 523.25)
        arp.forEachIndexed { idx, freq ->
            voices.add(
                ActiveVoice(
                    freq = freq,
                    amp = 0.095,
                    startSample = globalSample + (idx * sampleRate * 0.085).toLong(),
                    durationSamples = (1.6 * sampleRate).toLong(),
                    attackSamples = (0.02 * sampleRate).toLong(),
                    isPad = false,
                    harmonic = 0.24
                )
            )
        }
    }

    fun playBossVictory() {
        if (isMuted || isPaused) return
        val arp = doubleArrayOf(196.00, 261.63, 329.63, 392.00, 493.88, 523.25, 659.25, 783.99)
        arp.forEachIndexed { idx, freq ->
            voices.add(
                ActiveVoice(
                    freq = freq,
                    amp = 0.11,
                    startSample = globalSample + (idx * sampleRate * 0.12).toLong(),
                    durationSamples = (3.8 * sampleRate).toLong(),
                    attackSamples = (0.04 * sampleRate).toLong(),
                    isPad = false,
                    harmonic = 0.22
                )
            )
        }
    }

    fun playJump() {
        if (isMuted || isPaused) return
        addVoice(280.0, 0.08, 0.16, 0.008, isPad = false, harmonic = 0.18)
        addVoice(420.0, 0.06, 0.18, 0.025, isPad = false, harmonic = 0.12)
    }

    fun playButtonClick() {
        if (isMuted || isPaused) return
        addVoice(520.0, 0.10, 0.18, 0.005, isPad = false, harmonic = 0.25)
        addVoice(392.0, 0.07, 0.14, 0.01, isPad = false, harmonic = 0.1)
    }

    fun playKeyPickup() {
        if (isMuted || isPaused) return
        val notes = doubleArrayOf(523.25, 659.25, 783.99)
        notes.forEachIndexed { idx, freq ->
            voices.add(
                ActiveVoice(
                    freq = freq,
                    amp = 0.10,
                    startSample = globalSample + (idx * sampleRate * 0.055).toLong(),
                    durationSamples = (0.7 * sampleRate).toLong(),
                    attackSamples = (0.01 * sampleRate).toLong(),
                    isPad = false,
                    harmonic = 0.24
                )
            )
        }
    }

    fun playDoorOpen() {
        if (isMuted || isPaused) return
        addVoice(196.0, 0.08, 0.55, 0.02, isPad = false, harmonic = 0.18)
        addVoice(293.66, 0.09, 0.65, 0.05, isPad = false, harmonic = 0.2)
    }

    fun playDeath() {
        if (isMuted || isPaused) return
        addVoice(165.0, 0.12, 0.35, 0.008, isPad = false, harmonic = 0.2)
        addVoice(110.0, 0.11, 0.42, 0.03, isPad = false, harmonic = 0.14)
    }

    fun playSpring() {
        if (isMuted || isPaused) return
        addVoice(240.0, 0.10, 0.22, 0.01, isPad = false, harmonic = 0.22)
        addVoice(480.0, 0.09, 0.28, 0.03, isPad = false, harmonic = 0.18)
        addVoice(640.0, 0.07, 0.26, 0.05, isPad = false, harmonic = 0.12)
    }

    fun playPortal() {
        if (isMuted || isPaused) return
        addVoice(349.23, 0.09, 0.38, 0.02, isPad = false, harmonic = 0.3)
        addVoice(523.25, 0.08, 0.42, 0.04, isPad = false, harmonic = 0.2)
    }

    fun playBossBeam() {
        if (isMuted || isPaused) return
        addVoice(146.83, 0.13, 0.7, 0.01, isPad = false, harmonic = 0.3)
        addVoice(293.66, 0.11, 0.85, 0.02, isPad = false, harmonic = 0.24)
        addVoice(587.33, 0.10, 0.95, 0.04, isPad = false, harmonic = 0.2)
    }

    fun onPause() {
        isPaused = true
    }

    fun onResume() {
        isPaused = false
    }

    fun release() {
        renderJob?.cancel()
        renderJob = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (_: Exception) {
        }
        audioTrack = null
        voices.clear()
    }
}
