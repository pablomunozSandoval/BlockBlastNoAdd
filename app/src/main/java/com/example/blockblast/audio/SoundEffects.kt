package com.example.blockblast.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.blockblast.R

object SoundEffects {
    private var pool: SoundPool? = null
    private val ids = mutableMapOf<Int, Int>() // recurso -> id en SoundPool

    fun init(context: Context) {
        if (pool != null) return

        val newPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()

        listOf(
            R.raw.select_006,
            R.raw.close_002,
            R.raw.confirmation_004,
            R.raw.minimize_006,
            R.raw.select_001,
            R.raw.confirmation_001
        ).forEach { res -> ids[res] = newPool.load(context.applicationContext, res, 1) }

        pool = newPool
    }

    fun place() = play(R.raw.select_006, 0.6f)
    fun clearLine() = play(R.raw.close_002, 0.8f)
    fun win() = play(R.raw.confirmation_004, 1f)
    fun gameOver() = play(R.raw.minimize_006, 0.7f)
    fun wear() = play(R.raw.select_001, 0.7f)
    fun click() = play(R.raw.confirmation_001, 0.5f)

    private fun play(res: Int, volume: Float) {
        val id = ids[res] ?: return
        pool?.play(id, volume, volume, 1, 0, 1f)
    }
}