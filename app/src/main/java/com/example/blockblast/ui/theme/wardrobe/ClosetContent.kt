package com.example.blockblast.ui.theme.wardrobe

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
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        dollContent(save, onSelectWho)
        Spacer(Modifier.height(14.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(GameCatalog.items) { item ->
                ClothingCard(
                    item = item,
                    owned = item.id in save.own,
                    wearing = save.wear[item.group] == item.id,
                    onClick = { onToggleWear(item) }
                )
            }
        }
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