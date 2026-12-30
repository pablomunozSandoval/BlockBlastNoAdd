package com.example.blockblast.audio

import android.content.Context
import android.media.MediaPlayer
import android.os.Build
import com.example.blockblast.R

object BackgroundMusic {
    private var appContext: Context? = null
    private var player: MediaPlayer? = null
    private var isMuted = false
    private var currentSpeed = 1.0f
    private var lastTrackResId: Int? = null

    // Agrega aquí todos los archivos de música que pongas en res/raw
    private val tracks = listOf(
        R.raw.bgm_1,
        R.raw.bgm_2,
    )

    fun init(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
            playRandomTrack()
        }
    }

    /**
     * Elige una canción distinta a la anterior, reinicia la velocidad a 1.0x y la reproduce.
     */
    fun playRandomTrack() {
        val ctx = appContext ?: return
        if (tracks.isEmpty()) return

        // Evita repetir la misma canción dos partidas seguidas (si hay más de 1)
        val candidates = if (tracks.size > 1) {
            tracks.filter { it != lastTrackResId }
        } else {
            tracks
        }
        val nextTrack = candidates.random()
        lastTrackResId = nextTrack

        // Libera la canción anterior antes de cargar la nueva
        player?.release()
        currentSpeed = 1.0f

        player = MediaPlayer.create(ctx, nextTrack)?.apply {
            isLooping = true
            setVolume(0.35f, 0.35f)
        }

        if (!isMuted) {
            player?.start()
            applySpeed(1.0f)
        }
    }

    fun pause() {
        if (player?.isPlaying == true) {
            player?.pause()
        }
    }

    fun resume() {
        if (!isMuted && player != null && player?.isPlaying == false) {
            player?.start()
            applySpeed(currentSpeed)
        }
    }

    fun updateSpeedForStreak(comboStreak: Int) {
        val targetSpeed = (1.0f + comboStreak.coerceAtLeast(0) * 0.03f).coerceIn(1.0f, 1.30f)
        if (targetSpeed == currentSpeed) return
        currentSpeed = targetSpeed
        applySpeed(currentSpeed)
    }

    fun resetSpeed() {
        currentSpeed = 1.0f
        applySpeed(1.0f)
    }

    private fun applySpeed(speed: Float) {
        val p = player ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                p.playbackParams = p.playbackParams.setSpeed(speed).setPitch(1.0f)
            } catch (_: Exception) {
            }
        }
    }

    fun toggleMute(): Boolean {
        isMuted = !isMuted
        if (isMuted) pause() else resume()
        return isMuted
    }

    fun release() {
        player?.release()
        player = null
        appContext = null
    }
}
