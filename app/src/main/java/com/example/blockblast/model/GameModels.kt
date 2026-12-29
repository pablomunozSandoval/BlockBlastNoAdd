package com.example.blockblast.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.blockblast.R

data class Piece(
    val matrix: List<String>,
    val color: Color
)

data class ClothingItem(
    val id: String,
    val group: String, // "top", "abajo", "pies", "cabeza", "extra"
    val label: String,
    val color: Color,
    @DrawableRes val drawableRes: Int
)

data class GameSave(
    val wins: Int = 0,
    val own: List<String> = emptyList(),
    val wear: Map<String, String?> = emptyMap(),
    val who: String = "girl"
)

object GameCatalog {
    val shapes = listOf(
        "1", "11", "1|1", "111", "1|1|1", "11|11", "11|10", "11|01", "10|11", "01|11",
        "1111", "1|1|1|1", "111|010", "010|111", "111|100", "111|001", "110|011", "011|110",
        "111|111", "111|111|111"
    )

    val colors = listOf(
        Color(0xFFFF5D8F), Color(0xFFFFB627), Color(0xFF38C172),
        Color(0xFF3FA9F5), Color(0xFF9B6BFF), Color(0xFFFF7A45)
    )

    val items = listOf(
        ClothingItem("vMenta", "top", "Vestido menta", Color(0xFFA8E6CF), R.drawable.cloth_mint_dress),
        ClothingItem("polCeleste", "top", "Polera celeste", Color(0xFF6EC6FF), R.drawable.cloth_sky_tee),
        ClothingItem("vLila", "top", "Vestido lila", Color(0xFFC39BFF), R.drawable.cloth_lilac_dress),
        ClothingItem("vGotico", "top", "Vestido negro/rosa", Color(0xFFFF4D8D), R.drawable.cloth_goth_dress),
        ClothingItem("vCoral", "top", "Vestido coral", Color(0xFFFF7A7A), R.drawable.cloth_coral_dress),
        ClothingItem("vCuadros", "top", "Vestido cuadros rojos", Color(0xFFE8475F), R.drawable.cloth_red_gingham_dress),
        ClothingItem("vMarinero", "top", "Vestido marinero", Color(0xFF3B6FB6), R.drawable.cloth_sailor_dress),
        ClothingItem("polConejito", "top", "Polera conejito", Color(0xFFFFE599), R.drawable.cloth_bunny_tee),
        ClothingItem("polMenta", "top", "Polera menta", Color(0xFF7FD8BE), R.drawable.cloth_mint_tee),
        ClothingItem("vMezclilla", "top", "Jardinera mezclilla", Color(0xFF5C85B8), R.drawable.cloth_denim_overall_dress),
        ClothingItem("polRosa", "top", "Polera rosa", Color(0xFFFF8FAB), R.drawable.cloth_pink_tee),
        ClothingItem("vDurazno", "top", "Vestido durazno", Color(0xFFFFC2A1), R.drawable.cloth_peach_dress),
        ClothingItem("polOscura", "top", "Polera oscura", Color(0xFF343A40), R.drawable.cloth_dark_tee),
        ClothingItem("vAmarillo", "top", "Vestido amarillo", Color(0xFFFFC531), R.drawable.cloth_gold_dress),
        ClothingItem("vPastel", "top", "Vestido pastel", Color(0xFFD7B9FF), R.drawable.cloth_pastel_dress),
        ClothingItem("polArcoiris", "top", "Polera arcoíris", Color(0xFFB39DDB), R.drawable.cloth_rainbow_tee)
    )
}