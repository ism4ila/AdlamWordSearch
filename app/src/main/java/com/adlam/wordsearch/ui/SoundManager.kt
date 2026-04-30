package com.adlam.wordsearch.ui

import android.content.Context
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.adlam.wordsearch.R
import com.adlam.wordsearch.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SoundManager(private val context: Context) {
    private val settingsRepo = SettingsRepository(context.applicationContext)
    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
    
    private var clickPlayer: MediaPlayer? = null
    private var successPlayer: MediaPlayer? = null
    private var victoryPlayer: MediaPlayer? = null

    init {
        try {
            // Use runCatching to prevent any crash during init from blocking the app
            clickPlayer = createPlayer(R.raw.click)
            successPlayer = createPlayer(R.raw.success)
            victoryPlayer = createPlayer(R.raw.victory)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun vibrate(pattern: LongArray) {
        if (settingsRepo.hapticEnabled.value) {
            try {
                vibrator?.let { v ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        v.vibrate(VibrationEffect.createWaveform(pattern, -1))
                    } else {
                        @Suppress("DEPRECATION")
                        v.vibrate(pattern, -1)
                    }
                }
            } catch (e: Exception) {
                // Ignore vibration errors
            }
        }
    }

    private fun createPlayer(resId: Int): MediaPlayer? {
        return try {
            MediaPlayer.create(context, resId)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun playClick() {
        if (settingsRepo.soundEnabled.value) {
            safePlay(clickPlayer)
        }
        vibrate(longArrayOf(0, 10))
    }

    fun playSuccess() {
        if (settingsRepo.soundEnabled.value) {
            safePlay(successPlayer)
        }
        vibrate(longArrayOf(0, 20, 50, 20))
    }
    
    fun playVictory() {
        if (settingsRepo.soundEnabled.value) {
            safePlay(victoryPlayer)
        }
        vibrate(longArrayOf(0, 50, 100, 50, 100, 50))
    }

    private fun safePlay(player: MediaPlayer?) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                player?.let {
                    if (it.isPlaying) {
                        it.pause()
                    }
                    it.seekTo(0)
                    it.start()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun release() {
        try {
            clickPlayer?.release()
            successPlayer?.release()
            victoryPlayer?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        clickPlayer = null
        successPlayer = null
        victoryPlayer = null
    }
}
