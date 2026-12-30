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
            .setMaxStreams(6) // Subido a 6 para que no se corten los sonidos en jugadas rápidas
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

    /**
     * Reproduce un sonido distinto según cuántas líneas limpió y su racha de combo:
     * - 1 línea (Strike): close_002 con tono normal + ligero aumento por combo
     * - 2 líneas (Doble): close_002 más agudo +confirmation_001 brillante
     * - 3 líneas (Triple): confirmation_004 festivo con tono alto
     * - 4+ líneas o All Clear (Superior): fanfarria combinada
     */
    fun playClear(lines: Int, combo: Int = 1, isAllClear: Boolean = false) {
        if (lines <= 0) return

        // Aumenta el tono progresivamente según el combo (máx +35%)
        val comboBoost = ((combo - 1).coerceAtLeast(0) * 0.06f).coerceAtMost(0.35f)

        when {
            // SUPERIOR (4+ líneas o tablero vacío)
            isAllClear || lines >= 4 -> {
                play(R.raw.close_002, volume = 0.85f, rate = 1.35f)
                play(R.raw.confirmation_004, volume = 1.0f, rate = 1.25f)
            }
            // TRIPLE (3 líneas)
            lines == 3 -> {
                play(R.raw.close_002, volume = 0.85f, rate = 1.22f + comboBoost)
                play(R.raw.confirmation_004, volume = 0.9f, rate = 1.1f)
            }
            // DOBLE (2 líneas)
            lines == 2 -> {
                play(R.raw.close_002, volume = 0.85f, rate = 1.12f + comboBoost)
                play(R.raw.confirmation_001, volume = 0.75f, rate = 1.2f)
            }
            // STRIKE (1 línea)
            else -> {
                play(R.raw.close_002, volume = 0.8f, rate = 1.0f + comboBoost)
            }
        }
    }

    private fun play(res: Int, volume: Float, rate: Float = 1f) {
        val id = ids[res] ?: return
        pool?.play(id, volume, volume, 1, 0, rate)
    }
}
