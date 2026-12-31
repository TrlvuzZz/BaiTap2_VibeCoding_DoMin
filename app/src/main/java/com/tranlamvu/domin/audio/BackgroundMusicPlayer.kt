package com.tranlamvu.domin.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class BackgroundMusicPlayer {

    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var playJob: Job? = null

    @Volatile
    private var audioTrack: AudioTrack? = null

    private val loopPcm: ShortArray by lazy { generateAmbientLoop() }

    @Synchronized
    fun start() {
        if (playJob?.isActive == true) return

        val minBufBytes = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = runCatching {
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
                .setBufferSizeInBytes(minBufBytes * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull() ?: return

        audioTrack = track
        runCatching { track.play() }

        playJob = scope.launch {
            val chunkSize = 1024
            var offset = 0
            val buffer = ShortArray(chunkSize)

            while (isActive) {
                for (i in 0 until chunkSize) {
                    buffer[i] = loopPcm[offset]
                    offset++
                    if (offset >= loopPcm.size) offset = 0
                }
                val written = runCatching {
                    track.write(buffer, 0, chunkSize, AudioTrack.WRITE_BLOCKING)
                }.getOrDefault(-1)
                if (written < 0) break
            }
        }
    }

    @Synchronized
    fun stop() {
        playJob?.cancel()
        playJob = null

        audioTrack?.let { track ->
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.pause()
                    track.flush()
                }
                track.stop()
                track.release()
            }
        }
        audioTrack = null
    }

    fun release() {
        stop()
        scope.cancel()
    }

    private fun generateAmbientLoop(): ShortArray {
        val noteDurationSec = 0.5
        val samplesPerNote = (sampleRate * noteDurationSec).toInt()
        val melodyFreqs = doubleArrayOf(
            523.25, 659.25, 783.99, 659.25,
            587.33, 659.25, 880.00, 783.99,
            523.25, 587.33, 659.25, 783.99,
            659.25, 587.33, 523.25, 392.00
        )
        val bassFreqs = doubleArrayOf(
            130.81, 130.81, 130.81, 130.81,
            146.83, 146.83, 146.83, 146.83,
            164.81, 164.81, 164.81, 164.81,
            196.00, 196.00, 130.81, 130.81
        )

        val totalSamples = samplesPerNote * melodyFreqs.size
        val output = ShortArray(totalSamples)
        var phaseMelody = 0.0
        var phaseHarmonic = 0.0
        var phaseBass = 0.0

        for (noteIdx in melodyFreqs.indices) {
            val fMelody = melodyFreqs[noteIdx]
            val fBass = bassFreqs[noteIdx]

            for (i in 0 until samplesPerNote) {
                val tLocal = i.toDouble() / sampleRate
                val attack = (tLocal / 0.03).coerceAtMost(1.0)
                val release = ((noteDurationSec - tLocal) / 0.05).coerceIn(0.0, 1.0)
                val env = attack * release * exp(-2.4 * tLocal)

                phaseMelody += 2.0 * PI * fMelody / sampleRate
                phaseHarmonic += 2.0 * PI * (fMelody * 2.0) / sampleRate
                phaseBass += 2.0 * PI * fBass / sampleRate

                val melodyWave = 0.65 * sin(phaseMelody) + 0.15 * sin(phaseHarmonic)
                val bassWave = 0.30 * sin(phaseBass)
                val mixed = (melodyWave * env + bassWave * 0.45) * 0.22

                val sampleIndex = noteIdx * samplesPerNote + i
                output[sampleIndex] = (mixed * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
        }
        return output
    }
}
