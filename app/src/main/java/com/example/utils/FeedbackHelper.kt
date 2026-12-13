package com.example.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.R
import com.example.data.models.TasbihSoundOption
import com.example.data.models.VibrationIntensity
import java.util.concurrent.ConcurrentHashMap

class FeedbackHelper(private val context: Context) {

    private val players = ConcurrentHashMap<Int, MediaPlayer>()
    private val playerLock = Any()

    private val audioAttributes: AudioAttributes by lazy {
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
    }

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun onTasbihTap(
        vibrationEnabled: Boolean,
        vibrationIntensity: VibrationIntensity = VibrationIntensity.MEDIUM,
        soundEnabled: Boolean,
        soundOption: TasbihSoundOption = TasbihSoundOption.WOOD
    ) {
        if (vibrationEnabled) {
            performTapVibration(vibrationIntensity)
        }
        if (soundEnabled) {
            playRawSound(rawResFor(soundOption))
        }
    }

    fun onGoalReached(
        vibrationEnabled: Boolean,
        vibrationIntensity: VibrationIntensity = VibrationIntensity.MEDIUM,
        soundEnabled: Boolean
    ) {
        if (vibrationEnabled) {
            performGoalVibration(vibrationIntensity)
        }
        if (soundEnabled) {
            playRawSound(R.raw.tasbih_goal_chime)
        }
    }

    fun previewSound(soundOption: TasbihSoundOption) {
        playRawSound(rawResFor(soundOption))
    }

    fun previewVibration(intensity: VibrationIntensity) {
        performTapVibration(intensity)
    }

    fun release() {
        synchronized(playerLock) {
            players.values.forEach { mp ->
                runCatching {
                    if (mp.isPlaying) mp.stop()
                    mp.release()
                }
            }
            players.clear()
        }
    }

    private fun rawResFor(option: TasbihSoundOption): Int = when (option) {
        TasbihSoundOption.WOOD -> R.raw.tasbih_wood
        TasbihSoundOption.CRYSTAL -> R.raw.tasbih_crystal
        TasbihSoundOption.SOFT -> R.raw.tasbih_soft
    }

    private fun playRawSound(resId: Int) {
        try {
            synchronized(playerLock) {
                val player = players[resId] ?: createPreparedPlayer(resId)?.also {
                    players[resId] = it
                } ?: return

                if (player.isPlaying) {
                    player.seekTo(0)
                } else {
                    player.seekTo(0)
                    player.start()
                }
            }
        } catch (_: Exception) {
            // Recover cleanly if MediaPlayer entered an invalid state
            synchronized(playerLock) {
                players.remove(resId)?.let { old -> runCatching { old.release() } }
            }
        }
    }

    private fun createPreparedPlayer(resId: Int): MediaPlayer? {
        return try {
            val afd = context.resources.openRawResourceFd(resId) ?: return null
            val mp = MediaPlayer()
            mp.setAudioAttributes(audioAttributes)
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            mp.setOnErrorListener { failedMp, _, _ ->
                synchronized(playerLock) {
                    players.remove(resId)
                }
                runCatching { failedMp.release() }
                true
            }
            mp.prepare()
            mp
        } catch (_: Exception) {
            null
        }
    }

    private fun performTapVibration(intensity: VibrationIntensity) {
        try {
            val vib = vibrator ?: return
            if (!vib.hasVibrator()) return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val primitive = when (intensity) {
                    VibrationIntensity.LIGHT -> VibrationEffect.Composition.PRIMITIVE_TICK
                    VibrationIntensity.MEDIUM -> VibrationEffect.Composition.PRIMITIVE_CLICK
                    VibrationIntensity.STRONG -> VibrationEffect.Composition.PRIMITIVE_CLICK
                }
                if (vib.areAllPrimitivesSupported(primitive)) {
                    val effect = VibrationEffect.startComposition()
                        .addPrimitive(primitive, intensity.primitiveScale)
                        .compose()
                    vib.vibrate(effect)
                    return
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amp = if (vib.hasAmplitudeControl()) {
                    intensity.amplitude
                } else {
                    VibrationEffect.DEFAULT_AMPLITUDE
                }
                vib.vibrate(VibrationEffect.createOneShot(intensity.durationMs, amp))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(intensity.durationMs)
            }
        } catch (_: Exception) {
        }
    }

    private fun performGoalVibration(intensity: VibrationIntensity) {
        try {
            val vib = vibrator ?: return
            if (!vib.hasVibrator()) return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val pClick = VibrationEffect.Composition.PRIMITIVE_CLICK
                if (vib.areAllPrimitivesSupported(pClick)) {
                    val effect = VibrationEffect.startComposition()
                        .addPrimitive(pClick, intensity.primitiveScale)
                        .addPrimitive(pClick, (intensity.primitiveScale * 1.15f).coerceAtMost(1f), 85)
                        .compose()
                    vib.vibrate(effect)
                    return
                }
            }

            val timings = longArrayOf(0, intensity.durationMs + 20L, 75L, intensity.durationMs + 45L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (vib.hasAmplitudeControl()) {
                    val peak = intensity.amplitude.coerceIn(40, 255)
                    val amplitudes = intArrayOf(0, (peak * 0.75f).toInt().coerceAtLeast(30), 0, peak)
                    vib.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
                } else {
                    vib.vibrate(VibrationEffect.createWaveform(timings, -1))
                }
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(timings, -1)
            }
        } catch (_: Exception) {
        }
    }
}
