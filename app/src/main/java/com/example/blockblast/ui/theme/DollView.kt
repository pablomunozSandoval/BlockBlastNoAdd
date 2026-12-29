package com.example.blockblast.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.blockblast.model.ClothingItem
import com.example.blockblast.model.GameCatalog
import com.example.blockblast.model.GameSave
import kotlin.collections.get
import kotlin.text.get

private val LayerOrder = listOf("extra", "abajo", "top", "pies", "cabeza")

@Composable
fun DollView(
    save: GameSave,
    onSelectWho: (String) -> Unit,
    @DrawableRes baseDrawableRes: Int? = null,
    modifier: Modifier = Modifier
) {
    val itemsById = GameCatalog.items.associateBy { it.id }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = save.who == "girl",
                onClick = { onSelectWho("girl") },
                label = { Text("Estilo A") }
            )
            FilterChip(
                selected = save.who == "boy",
                onClick = { onSelectWho("boy") },
                label = { Text("Estilo B") }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .width(220.dp)
                .height(270.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFFF3EFFB)),
            contentAlignment = Alignment.Center
        ) {
            if (baseDrawableRes != null) {
                Image(
                    painter = painterResource(baseDrawableRes),
                    contentDescription = "Base del personaje",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                BaseDollCanvas(who = save.who)
            }

            LayerOrder.forEach { group ->
                val itemId = save.wear[group] ?: return@forEach
                val item = itemsById[itemId] ?: return@forEach
                ClothingLayer(item = item)
            }
        }
    }
}

@Composable
private fun ClothingLayer(item: ClothingItem) {
    if (item.drawableRes != 0) {
        Image(
            painter = painterResource(item.drawableRes),
            contentDescription = item.label,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (item.id) {
                "corona" -> drawCrown(item.color)
                "lentes" -> drawGlasses(item.color)
            }
        }
    }
}

@Composable
private fun BaseDollCanvas(who: String) {
    val skin = if (who == "boy") Color(0xFFF4C9A8) else Color(0xFFF9D5BE)
    val hair = if (who == "boy") Color(0xFF4A3525) else Color(0xFF6B3E2E)

    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width * 0.5f

        // Cabeza
        drawCircle(color = skin, radius = size.minDimension * 0.16f, center = Offset(cx, size.height * 0.24f))
        // Cabello superior simple
        drawArc(
            color = hair,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - size.width * 0.19f, size.height * 0.08f),
            size = Size(size.width * 0.38f, size.height * 0.18f)
        )
        // Torso
        drawRoundRect(
            color = skin,
            topLeft = Offset(cx - size.width * 0.14f, size.height * 0.38f),
            size = Size(size.width * 0.28f, size.height * 0.26f),
            cornerRadius = CornerRadius(28f, 28f)
        )
        // Piernas
        drawRoundRect(
            color = skin,
            topLeft = Offset(cx - size.width * 0.13f, size.height * 0.62f),
            size = Size(size.width * 0.10f, size.height * 0.28f),
            cornerRadius = CornerRadius(16f, 16f)
        )
        drawRoundRect(
            color = skin,
            topLeft = Offset(cx + size.width * 0.03f, size.height * 0.62f),
            size = Size(size.width * 0.10f, size.height * 0.28f),
            cornerRadius = CornerRadius(16f, 16f)
        )
    }
}

private fun DrawScope.drawCrown(color: Color) {
    val cx = size.width * 0.5f
    val baseY = size.height * 0.14f
    val path = Path().apply {
        moveTo(cx - 48f, baseY)
        lineTo(cx - 56f, baseY - 36f)
        lineTo(cx - 20f, baseY - 16f)
        lineTo(cx, baseY - 44f)
        lineTo(cx + 20f, baseY - 16f)
        lineTo(cx + 56f, baseY - 36f)
        lineTo(cx + 48f, baseY)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawGlasses(color: Color) {
    val cx = size.width * 0.5f
    val y = size.height * 0.24f
    drawCircle(color = color, radius = 22f, center = Offset(cx - 32f, y), style = Stroke(width = 6f))
    drawCircle(color = color, radius = 22f, center = Offset(cx + 32f, y), style = Stroke(width = 6f))
    drawLine(color = color, start = Offset(cx - 10f, y), end = Offset(cx + 10f, y), strokeWidth = 6f, cap = StrokeCap.Round)
}