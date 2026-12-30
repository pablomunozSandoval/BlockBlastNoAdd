package com.example.blockblast.ui.wardrobe

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blockblast.model.ClothingItem
import com.example.blockblast.model.GameCatalog
import com.example.blockblast.model.GameSave

@Composable
internal fun ClosetContent(
    save: GameSave,
    dollContent: @Composable (GameSave, (String) -> Unit) -> Unit,
    onToggleWear: (ClothingItem) -> Unit,
    onSelectWho: (String) -> Unit
) {
    val grupos = mapOf("ropa" to "top", "abajo" to "abajo", "pies" to "pies", "cabeza" to "cabeza")
    var category by rememberSaveable { mutableStateOf("ropa") }
    val categories = listOf("ropa" to "Ropa", "abajo" to "Pantalones", "pies" to "Zapatos", "cabeza" to "Gorros") +
            listOf("base" to "Base", "eyes" to "Ojos", "mouth" to "Boca", "hair" to "Peinado")
                .filter { (group, _) -> GameCatalog.looks.any { it.group == group } }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        dollContent(save, onSelectWho)
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { (key, name) ->
                FilterChip(
                    selected = category == key,
                    onClick = { category = key },
                    label = { Text(name) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            if (category in grupos) {
                val prendas = GameCatalog.items.filter {
                    it.group == grupos[category] }
                items(prendas) { item ->
                    ClothingCard(
                        item = item,
                        owned = item.id in save.own || item.id in GameCatalog.freeItems,
                        wearing = save.wear[item.group] == item.id,
                        onClick = { onToggleWear(item) }
                    )
                }
            } else {
                val options = GameCatalog.looks.filter { it.group == category }
                items(options) { item ->
                    val selected = item.id == (save.wear[category] ?: options.first().id)
                    LookCard(item, selected) { if (!selected) onToggleWear(item) }
                }
            }
        }
    }
}

@Composable
private fun LookCard(item: ClothingItem, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier.height(110.dp).clip(shape).background(Color.White)
            .border(if (selected) 3.dp else 1.dp, if (selected) item.color else Color(0xFFD8D0E5), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(item.drawableRes),
            contentDescription = item.label,
            // acerca la vista a la cabeza; ajusta estos números si hace falta
            modifier = Modifier.fillMaxSize().graphicsLayer(
                scaleX = 2f, scaleY = 2f, transformOrigin = TransformOrigin(0.5f, 0.25f)
            )
        )
    }
}

@Composable
private fun ClothingCard(item: ClothingItem, owned: Boolean, wearing: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    val background = when {
        wearing -> item.color.copy(alpha = 0.22f)
        owned -> Color.White
        else -> Color(0xFFECE8F2)
    }
    Row(
        Modifier.clip(shape).background(background)
            .border(if (wearing) 2.dp else 1.dp, if (wearing) item.color else Color(0xFFD8D0E5), shape)
            .clickable(enabled = owned, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier.size(16.dp).clip(RoundedCornerShape(4.dp))
                .background(if (owned) item.color else Color(0xFFB5AEC4))
        )
        Text(
            if (owned) item.label else "Bloqueada",
            fontSize = 13.sp,
            fontWeight = if (wearing) FontWeight.Bold else FontWeight.Normal,
            color = if (owned) Color(0xFF2D2645) else Color(0xFF8A8299)
        )
    }
}