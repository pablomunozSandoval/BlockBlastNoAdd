package com.example.blockblast.ui.wardrobe

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.blockblast.model.GameCatalog
import com.example.blockblast.model.GameSave

// De atrás hacia adelante
private val LayerOrder =
    listOf("base", "eyes", "mouth", "abajo", "top", "pies", "hair", "cabeza", "extra")

@Suppress("UNUSED_PARAMETER")
@Composable
fun DollView(
    save: GameSave,
    onSelectWho: (String) -> Unit,
    @DrawableRes baseDrawableRes: Int? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(240.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFF3EFFB)),
        contentAlignment = Alignment.Center
    ) {

        val top = GameCatalog.items.firstOrNull { it.id == save.wear["top"] }
        val wear = if (save.wear["abajo"] == null && top?.label?.startsWith("Polera") == true)
            save.wear + ("abajo" to "pant1") else save.wear

        LayerOrder.forEach { group ->
            // Apariencia sin elegir: se usa la primera. Ropa sin elegir: nada.
            val item = (GameCatalog.looks + GameCatalog.items)
                .firstOrNull { it.id == save.wear[group] }
                ?: GameCatalog.looks.firstOrNull { it.group == group }
                ?: return@forEach

            Image(
                painter = painterResource(item.drawableRes),
                contentDescription = item.label,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}