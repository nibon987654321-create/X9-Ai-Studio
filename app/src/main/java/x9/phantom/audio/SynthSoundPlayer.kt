package x9.phantom.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundKeyType {
    NUMBER,
    OPERATOR,
    CLEAR,
    DELETE,
    PERCENT,
    EQUALS
}

class SynthSoundPlayer {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val toneCache: Map<SoundKeyType, ShortArray> = mapOf(
        SoundKeyType.NUMBER to synthTone(startHz = 620.0, endHz = 440.0, durationMs = 28, amplitude = 0.20),
        SoundKeyType.OPERATOR to synthTone(startHz = 780.0, endHz = 960.0, durationMs = 34, amplitude = 0.22),
        SoundKeyType.PERCENT to synthTone(startHz = 880.0, endHz = 1120.0, durationMs = 36, amplitude = 0.22),
        SoundKeyType.DELETE to synthTone(startHz = 500.0, endHz = 280.0, durationMs = 34, amplitude = 0.20),
        SoundKeyType.CLEAR to synthTone(startHz = 420.0, endHz = 170.0, durationMs = 60, amplitude = 0.24),
        SoundKeyType.EQUALS to synthChordTone(durationMs = 85, amplitude = 0.26)
    )

    fun play(type: SoundKeyType) {
        val pcm = toneCache[type] ?: return
        scope.launch {
            runCatching {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.setNotificationMarkerPosition(pcm.size)
                track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                    override fun onMarkerReached(audioTrack: AudioTrack?) {
                        runCatching {
                            audioTrack?.stop()
                            audioTrack?.release()
                        }
                    }

                    override fun onPeriodicNotification(audioTrack: AudioTrack?) = Unit
                })
                track.play()
            }
        }
    }

    private fun synthTone(
        startHz: Double,
        endHz: Double,
        durationMs: Int,
        amplitude: Double
    ): ShortArray {
        val samples = (sampleRate * durationMs) / 1000
        val out = ShortArray(samples)
        var phase = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / samples
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-t * 5.2) * (1.0 - exp(-t * 55.0))
            val wave = sin(phase) + 0.18 * sin(phase * 2.0)
            out[i] = (wave * env * amplitude * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return out
    }

    private fun synthChordTone(durationMs: Int, amplitude: Double): ShortArray {
        val samples = (sampleRate * durationMs) / 1000
        val out = ShortArray(samples)
        for (i in 0 until samples) {
            val t = i.toDouble() / samples
            val sec = i.toDouble() / sampleRate
            val env = exp(-t * 4.0) * (1.0 - exp(-t * 60.0))
            val wave = (
                sin(2.0 * PI * 523.25 * sec) * 0.50 +
                    sin(2.0 * PI * 783.99 * sec) * 0.35 +
                    sin(2.0 * PI * 1046.50 * sec) * 0.25
                )
            out[i] = (wave * env * amplitude * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return out
    }
}
