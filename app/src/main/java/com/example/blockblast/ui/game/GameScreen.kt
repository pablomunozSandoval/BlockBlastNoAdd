package com.example.blockblast.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import com.example.blockblast.audio.SoundEffects
import com.example.blockblast.model.GameCatalog
import com.example.blockblast.model.GameSave
import com.example.blockblast.ui.game.ComboBanner
import com.example.blockblast.ui.game.DragGhost
import com.example.blockblast.ui.game.GameDialogs
import com.example.blockblast.ui.game.PlayContent
import com.example.blockblast.ui.wardrobe.DollView
import com.example.blockblast.ui.theme.LocalAppSkin
import com.example.blockblast.ui.theme.SkinId
import com.example.blockblast.ui.wardrobe.ClosetContent

private enum class ScreenTab { PLAY, CLOSET }

@Composable
fun GameScreen(
    save: GameSave,
    currentSkin: SkinId = SkinId.CINNAMON,
    onCycleSkin: () -> Unit = {},
    onSaveChanged: (GameSave) -> Unit,

    dollContent: @Composable (GameSave, (String) -> Unit) -> Unit = { currentSave, onSelectWho ->
        DollView(save = currentSave, onSelectWho = onSelectWho)
    }
) {
    val skin = LocalAppSkin.current
    var tab by remember { mutableStateOf(ScreenTab.PLAY) }
    val game = remember { com.example.blockblast.ui.game.GameState() }
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    fun openTab(newTab: ScreenTab) {
        SoundEffects.click()
        tab = newTab
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(skin.background)
            .onGloballyPositioned { rootOrigin = it.boundsInWindow().topLeft }
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(skin.trayBg)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TabButton("Jugar", tab == ScreenTab.PLAY, Modifier.weight(1f)) {
                    openTab(ScreenTab.PLAY)
                }
                TabButton(
                    "Vestidor (${(save.own + GameCatalog.freeItems).toSet().size}/${GameCatalog.items.size})",
                    tab == ScreenTab.CLOSET,
                    Modifier.weight(1f)
                ) { openTab(ScreenTab.CLOSET) }
            }

            Spacer(Modifier.height(12.dp))

            AnimatedContent(targetState = tab, label = "tabSwitch") { current ->
                if (current == ScreenTab.PLAY) {
                    PlayContent(
                        game = game,
                        save = save,
                        currentSkin = currentSkin,
                        onCycleSkin = onCycleSkin,

                        onDrop = { game.tryDrop(save)?.let(onSaveChanged) }
                    )
                } else {
                    ClosetContent(
                        save = save,
                        dollContent = dollContent,
                        onToggleWear = { item ->
                            SoundEffects.wear() // <- aquí va el sonido de la ropa
                            val newId = if (save.wear[item.group] == item.id) null else item.id
                            onSaveChanged(save.copy(wear = save.wear + (item.group to newId)))
                        },
                        onSelectWho = { who ->
                            SoundEffects.click()
                            onSaveChanged(save.copy(who = who))
                        }
                    )
                }
            }
        }

        ComboBanner(game)
        DragGhost(game, rootOrigin)
    }

    GameDialogs(game, onGoToCloset = { tab = ScreenTab.CLOSET })
}

@Composable
private fun TabButton(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val skin = LocalAppSkin.current
    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) skin.surface else Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) skin.textPrimary else skin.textMuted,
                maxLines = 1
            )
        }
    }
}