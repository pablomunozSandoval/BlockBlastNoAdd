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
    val group: String, // ropa: "top", "abajo", "pies", "cabeza", "extra" · apariencia: "base", "eyes", "mouth", "hair"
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
    val freeItems = setOf("zap1", "zap2")
    val shapes = listOf(
        // --- Nivel S (Básicas y muy útiles) ---
        "1|1",           // Barra vertical de 2 (Celeste)
        "1|1|1",         // Barra vertical de 3 (Morada)

        // --- Nivel A (Clásicas) ---
        "11|11",         // Cuadrado 2x2 (Naranja)
        "1|1|1|1",       // Barra vertical de 4 (Azul)

        // --- Nivel B (Formas intermedias y diagonales) ---
        "01|10",         // Diagonal de 2 (Amarilla)
        "10|10|11",      // L vertical de 3x2 (Roja)
        "110|011",       // Z horizontal (Azul claro)
        "010|111",       // T invertida (Verde)

        // --- Nivel C (Grandes y de mayor reto) ---
        "111|001|001",   // Esquina grande 3x3 (Roja)
        "1|1|1|1|1",     // Barra vertical de 5 (Amarilla)
        "11|11|11",      // Rectángulo 3x2 (Naranja)
        "111|111|111",   // Cuadrado grande 3x3 (Amarillo)

        // --- Nivel D (Especial) ---
        "001|010|100"    // Diagonal de 3 (Amarilla)
    )

    val colors = listOf(
        Color(0xFFFF5D8F), Color(0xFFFFB627), Color(0xFF38C172),
        Color(0xFF3FA9F5), Color(0xFF9B6BFF), Color(0xFFFF7A45)
    )

    // APARIENCIA: siempre disponible. Para agregar una imagen, agrega una línea.
    // La primera de cada grupo es la que se usa al comienzo.
    val looks = listOf(
        look("base_1", "base", "Base 1", R.drawable.base_1),
        look("base_2", "base", "Base 2", R.drawable.base_2),
        look("eyes_1", "eyes", "Ojos 1", R.drawable.eyes_1),
        look("eyes_2", "eyes", "Ojos 2", R.drawable.eyes_2),
        look("eyes_3", "eyes", "Ojos 3", R.drawable.eyes_3),
        look("eyes_4", "eyes", "Ojos 4", R.drawable.eyes_4),
        look("eyes_5", "eyes", "Ojos 5", R.drawable.eyes_5),
        look("eyes_6", "eyes", "Ojos 6", R.drawable.eyes_6),

        // look("mouth_1", "mouth", "Boca 1", R.drawable.mouth_1),
        look("hair_1", "hair", "Peinado 1", R.drawable.hair_1),
        look("hair_2", "hair", "Peinado 2", R.drawable.hair_2),
        look("hair_3", "hair", "Peinado 3", R.drawable.hair_3),
        look("hair_4", "hair", "Peinado 4", R.drawable.hair_4)
    )

    // ROPA: se gana con retos.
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
        ClothingItem("polArcoiris", "top", "Polera arcoíris", Color(0xFFB39DDB), R.drawable.cloth_rainbow_tee),
        ClothingItem("pant1", "abajo", "Pantalón 1", Color(0xFF5C85B8), R.drawable.pants_1),
        ClothingItem("pant2", "abajo", "Pantalón 2", Color(0xFF7C52C7), R.drawable.pants_2),
        ClothingItem("zap1", "pies", "Zapatillas rosa", Color(0xFFFFC1DA), R.drawable.shoes_1),
        ClothingItem("zap2", "pies", "Zapatillas negras", Color(0xFF6EC6FF), R.drawable.shoes_2),
        ClothingItem("zap3", "pies", "Zapatillas celeste", Color(0xFF9B6BFF), R.drawable.shoes_3),
        ClothingItem("zap4", "pies", "Zapatillas rojas", Color(0xFF55506A), R.drawable.shoes_4),
        ClothingItem("gorroNegro", "hair", "Gorro negro", Color(0xFF3B3B3F), R.drawable.hat_kuro),
        // ...la prenda anterior, terminada en coma
        ClothingItem("gorroNegro", "cabeza", "Gorro Kuromi", Color(0xFF3B3B3F), R.drawable.hat_kuro),
        ClothingItem("gorroBlanco", "cabeza", "Gorro Cinnamon", Color(0xFFBFE6FF), R.drawable.hat_cina)
       // <- aquí se cierra items
    )

    private fun look(id: String, group: String, label: String, @DrawableRes res: Int) =
        ClothingItem(id, group, label, Color(0xFF9B6BFF), res)
}