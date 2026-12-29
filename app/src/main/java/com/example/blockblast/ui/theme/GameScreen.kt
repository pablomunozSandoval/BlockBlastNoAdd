package com.example.blockblast.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.blockblast.engine.BoardEngine
import com.example.blockblast.model.ClothingItem
import com.example.blockblast.model.GameCatalog
import com.example.blockblast.model.GameSave
import com.example.blockblast.model.Piece
import kotlin.math.floor
import kotlin.math.roundToInt
import com.example.blockblast.ui.theme.DollView
import com.example.blockblast.ui.theme.LocalAppSkin
import com.example.blockblast.ui.theme.SkinId

private enum class ScreenTab { PLAY, CLOSET }

private data class DragState(
    val pieceIndex: Int,
    val piece: Piece,
    val pointerWindowPos: Offset,
    val hoverCell: Pair<Int, Int>? = null
)

private enum class ChallengeMetric {
    SCORE,
    LINES_CLEARED,
    MAX_COMBO,
    WINS_OR_ROUNDS
}

private data class DressChallenge(
    val id: String,
    val itemId: String,
    val title: String,
    val target: Int,
    val metric: ChallengeMetric
)

private val dressChallenges = listOf(
    DressChallenge("c1", "dress_1", "Suma 150 pts en una partida", 150, ChallengeMetric.SCORE),
    DressChallenge("c2", "dress_2", "Limpia 5 líneas en total", 5, ChallengeMetric.LINES_CLEARED),
    DressChallenge("c3", "dress_3", "Alcanza un combo x2.0", 2, ChallengeMetric.MAX_COMBO),
    DressChallenge("c4", "dress_4", "Suma 400 pts en una partida", 400, ChallengeMetric.SCORE)
)

@Composable
fun GameScreen(
    save: GameSave,
    currentSkin: SkinId = SkinId.CINNAMOROLL,
    onCycleSkin: () -> Unit = {},
    onSaveChanged: (GameSave) -> Unit,
    dollContent: @Composable (GameSave, (String) -> Unit) -> Unit = { currentSave, onSelectWho ->
        DollView(save = currentSave, onSelectWho = onSelectWho)
    }
) {

    val skin = LocalAppSkin.current
    var tab by remember { mutableStateOf(ScreenTab.PLAY) }

    var grid by remember { mutableStateOf(BoardEngine.emptyGrid()) }
    var pieces by remember { mutableStateOf(BoardEngine.dealPieces(grid)) }
    var score by remember { mutableIntStateOf(0) }
    var comboStreak by remember { mutableIntStateOf(0) }
    var totalLinesCleared by remember { mutableIntStateOf(0) }
    var maxComboStreak by remember { mutableIntStateOf(1) }
    var unlockedQueue by remember { mutableStateOf<List<ClothingItem>>(emptyList()) }

    var lastMultiplier by remember { mutableFloatStateOf(1f) }
    var comboBannerId by remember { mutableIntStateOf(0) }
    var showComboBanner by remember { mutableStateOf(false) }
    var bannerStreak by remember { mutableIntStateOf(0) }
    var bannerMultiplier by remember { mutableFloatStateOf(1f) }

    var dragState by remember { mutableStateOf<DragState?>(null) }
    var boardBounds by remember { mutableStateOf<Rect?>(null) }

    var gameOver by remember { mutableStateOf(false) }

    val density = LocalDensity.current
    val liftPx = with(density) { 78.dp.toPx() }
    var rootOriginInWindow by remember { mutableStateOf(Offset.Zero) }




    fun updateSave(newSave: GameSave) {
        onSaveChanged(newSave)
    }

    fun restartRound() {
        val empty = BoardEngine.emptyGrid()
        comboBannerId = 0
        showComboBanner = false
        grid = empty
        pieces = BoardEngine.dealPieces(grid = empty)
        score = 0
        gameOver = false
        dragState = null
        comboStreak = 0
        lastMultiplier = 1f
        totalLinesCleared = 0
        maxComboStreak = 1
        unlockedQueue = emptyList()
    }

    fun cellFromWindowPos(pos: Offset, piece: Piece, liftPx: Float): Pair<Int, Int>? {
        val bounds = boardBounds ?: return null
        val cellW = bounds.width / 8f
        val cellH = bounds.height / 8f
        if (cellW <= 0f || cellH <= 0f) return null

        val rows = piece.matrix.size
        val cols = piece.matrix.maxOfOrNull { it.length } ?: 1

        // Base anterior (posición fantasma aproximada)
        val adjustedY = pos.y - liftPx
        val baseR = floor((adjustedY - bounds.top) / cellH - rows / 2f).toInt()
        val baseC = floor((pos.x - bounds.left) / cellW - cols / 2f).toInt()

        if (BoardEngine.fits(grid, piece.matrix, baseR, baseC)) {
            return baseR to baseC
        }

        // Rango ampliado (radio 2) para enganchar al hueco válido más cercano
        val radius = 2
        var bestCell: Pair<Int, Int>? = null
        var bestScore = Int.MAX_VALUE

        for (dr in -radius..radius) {
            for (dc in -radius..radius) {
                if (dr == 0 && dc == 0) continue
                val r = baseR + dr
                val c = baseC + dc
                if (BoardEngine.fits(grid, piece.matrix, r, c)) {
                    // Peso leve extra a moverse en Y para que se sienta natural al arrastrar
                    val score = dr * dr * 2 + dc * dc
                    if (score < bestScore) {
                        bestScore = score
                        bestCell = r to c
                    }
                }
            }
        }

        return bestCell
    }



    fun tryDrop(state: DragState) {
        val target = state.hoverCell
        if (target == null) {
            dragState = null
            return
        }

        val result = BoardEngine.placePiece(grid, state.piece, target.first, target.second)
        grid = result.grid

        if (result.clearedLines > 0) {
            totalLinesCleared += result.clearedLines
            comboStreak += 1
            val multiplier = 1f + 0.5f * (comboStreak - 1)
            lastMultiplier = multiplier
            maxComboStreak = maxOf(maxComboStreak, comboStreak)
            score += (result.pointsEarned * multiplier).roundToInt()

            bannerStreak = comboStreak
            bannerMultiplier = multiplier
            comboBannerId += 1
            showComboBanner = true
        } else {
            comboStreak = 0
            lastMultiplier = 1f
            score += result.pointsEarned
        }

        // Evaluar retos pendientes (sin reiniciar la partida)
        val newlyUnlocked = mutableListOf<ClothingItem>()
        var nextOwn = save.own
        var nextWear = save.wear

        for (challenge in dressChallenges) {
            if (challenge.itemId in nextOwn) continue
            val completed = when (challenge.metric) {
                ChallengeMetric.SCORE -> score >= challenge.target
                ChallengeMetric.LINES_CLEARED -> totalLinesCleared >= challenge.target
                ChallengeMetric.MAX_COMBO -> maxComboStreak >= challenge.target
                ChallengeMetric.WINS_OR_ROUNDS -> false
            }
            if (completed) {
                val item = GameCatalog.items.firstOrNull { it.id == challenge.itemId }
                if (item != null) {
                    nextOwn = nextOwn + item.id
                    nextWear = nextWear + (item.group to item.id)
                    newlyUnlocked += item
                }
            }
        }

        if (newlyUnlocked.isNotEmpty()) {
            updateSave(save.copy(own = nextOwn, wear = nextWear))
            unlockedQueue = unlockedQueue + newlyUnlocked
        }

        // Consumir pieza y repartir tanda nueva si se agotan las 3
        val nextPieces = pieces.toMutableList()
        nextPieces[state.pieceIndex] = null
        pieces = if (nextPieces.all { it == null }) {
            BoardEngine.dealPieces(grid)
        } else {
            nextPieces
        }

        // En modo infinito solo termina cuando ya no cabe ninguna pieza
        val canMove = pieces.any { p -> p != null && BoardEngine.anyFit(grid, p.matrix) }
        if (!canMove) gameOver = true

        dragState = null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(skin.background)
            .onGloballyPositioned { coords ->
                rootOriginInWindow = coords.boundsInWindow().topLeft
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Selector superior: Jugar / Vestidor
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(skin.trayBg)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)

            ) {
                TabButton(
                    text = "Jugar",
                    selected = tab == ScreenTab.PLAY,
                    modifier = Modifier.weight(1f),
                    onClick = { tab = ScreenTab.PLAY }
                )
                TabButton(
                    text = "Vestidor (${save.own.size}/${GameCatalog.items.size})",
                    selected = tab == ScreenTab.CLOSET,
                    modifier = Modifier.weight(1f),
                    onClick = { tab = ScreenTab.CLOSET }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedContent(targetState = tab, label = "tabSwitch") { currentTab ->
                if (currentTab == ScreenTab.PLAY) {
                    val unlockedCount = dressChallenges.count { it.itemId in save.own }
                    val nextChallenge = dressChallenges.firstOrNull { it.itemId !in save.own }
                    val challengeProgress = nextChallenge?.let { ch ->
                        val currentValue = when (ch.metric) {
                            ChallengeMetric.SCORE -> score
                            ChallengeMetric.LINES_CLEARED -> totalLinesCleared
                            ChallengeMetric.MAX_COMBO -> maxComboStreak
                            ChallengeMetric.WINS_OR_ROUNDS -> save.wins
                        }
                        (currentValue.toFloat() / ch.target.coerceAtLeast(1)).coerceIn(0f, 1f)
                    } ?: 1f

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Puntos: $score",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = skin.textPrimary
                            )
                            Text(
                                text = "Retos: $unlockedCount/${dressChallenges.size}  •  Líneas: $totalLinesCleared",
                                fontSize = 14.sp,
                                color = skin.textMuted
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LinearProgressIndicator(
                            progress = { challengeProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = skin.accent,
                            trackColor = skin.trayBg
                        )

                        if (nextChallenge != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Siguiente: ${nextChallenge.title}",
                                fontSize = 12.sp,
                                color = skin.textMuted,
                                maxLines = 1,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Tablero 8x8
                        val previewCells = remember(dragState) {
                            val ds = dragState
                            val hover = ds?.hoverCell
                            if (ds == null || hover == null) {
                                emptySet()
                            } else {
                                buildSet {
                                    ds.piece.matrix.forEachIndexed { y, row ->
                                        row.forEachIndexed { x, ch ->
                                            if (ch == '1') add((hover.first + y) to (hover.second + x))
                                        }
                                    }
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(skin.boardBg)
                                .padding(6.dp)
                                .onGloballyPositioned { coords ->
                                    boardBounds = coords.boundsInWindow()
                                }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                for (r in 0..7) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        for (c in 0..7) {
                                            val placedColor = grid[r][c]
                                            val isPreview = (r to c) in previewCells
                                            val cellColor = when {
                                                placedColor != null -> placedColor
                                                isPreview -> dragState?.piece?.color?.copy(alpha = 0.45f)
                                                    ?: skin.cellEmpty
                                                else -> skin.trayBg
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(cellColor)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Bandeja de 3 piezas arrastrables
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFEDE6F8))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            pieces.forEachIndexed { index, piece ->
                                val isBeingDragged = dragState?.pieceIndex == index
                                var slotOriginInWindow by remember { mutableStateOf(Offset.Zero) }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .onGloballyPositioned { coords ->
                                            slotOriginInWindow = coords.boundsInWindow().topLeft
                                        }
                                        .pointerInput(piece, index, grid) {
                                            if (piece == null) return@pointerInput
                                            detectDragGestures(
                                                onDragStart = { startOffset ->
                                                    val pos = slotOriginInWindow + startOffset
                                                    dragState = DragState(
                                                        pieceIndex = index,
                                                        piece = piece,
                                                        pointerWindowPos = pos,
                                                        hoverCell = cellFromWindowPos(pos, piece, liftPx)
                                                    )
                                                },
                                                onDrag = { change, _ ->
                                                    change.consume()
                                                    val pos = slotOriginInWindow + change.position
                                                    dragState = dragState?.copy(
                                                        pointerWindowPos = pos,
                                                        hoverCell = cellFromWindowPos(pos, piece, liftPx)
                                                    )
                                                },
                                                onDragEnd = {
                                                    dragState?.let { tryDrop(it) }
                                                },
                                                onDragCancel = {
                                                    dragState = null
                                                }
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (piece != null && !isBeingDragged) {
                                        PiecePreview(piece = piece, cellSize = 18.dp)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(onClick = { restartRound() }) {
                            Text("Reiniciar tablero")
                        }

                        OutlinedButton(
                            onClick = onCycleSkin,
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = skin.trayBg,
                                contentColor = skin.textPrimary
                            )
                        ) {
                            Text("Skin: ${currentSkin.label}")
                        }
                    }
                } else {
                    // Pestaña Vestidor
                    ClosetContent(
                        save = save,
                        dollContent = dollContent,
                        onToggleWear = { item ->
                            val current = save.wear[item.group]
                            val nextWear = save.wear + (item.group to if (current == item.id) null else item.id)
                            updateSave(save.copy(wear = nextWear))
                        },
                        onSelectWho = { who ->
                            updateSave(save.copy(who = who))
                        }
                    )
                }
            }
        }

        // Pieza flotante mientras se arrastra
        dragState?.let { ds ->

            LaunchedEffect(comboBannerId) {
                if (comboBannerId == 0) return@LaunchedEffect
                showComboBanner = true
                kotlinx.coroutines.delay(950L)
                if (comboBannerId > 0) {
                    showComboBanner = false
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = showComboBanner && bannerStreak >= 1,
                modifier = Modifier
                    .align(Alignment.Center)
                    .zIndex(30f),
                enter = androidx.compose.animation.fadeIn(tween(120)) + androidx.compose.animation.scaleIn(initialScale = 0.85f),
                exit = androidx.compose.animation.fadeOut(tween(220)) + androidx.compose.animation.scaleOut(targetScale = 1.08f)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = skin.surface.copy(alpha = 0.95f),
                    shadowElevation = 8.dp,
                    modifier = Modifier.border(2.dp, skin.accent, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
//                        Text(
//                            text = if (bannerStreak > 1) {
//                                "COMBO x${String.format(java.util.Locale.US, "%.1f", bannerMultiplier)}"
//                            } else {
//                                "¡LÍNEA!"
//                            },
//                            fontSize = 24.sp,
//                            fontWeight = FontWeight.ExtraBold,
//                            color = skin.accent
//                        )
                        if (bannerStreak > 1) {
                            Text(
                                text = "Racha: $bannerStreak",
                                fontSize = 13.sp,
                                color = skin.textMuted
                            )
                        }
                    }
                }
            }

            val density = LocalDensity.current
            val cellPx = with(density) { 28.dp.toPx() }
            val liftPx = with(density) { 96.dp.toPx() } // sube bien por encima del dedo
            val rows = ds.piece.matrix.size
            val cols = ds.piece.matrix.maxOfOrNull { it.length } ?: 1

            val localX = ds.pointerWindowPos.x - rootOriginInWindow.x
            val localY = ds.pointerWindowPos.y - rootOriginInWindow.y

            val offsetX = (localX - (cols * cellPx) / 2f).roundToInt()
            val offsetY = (localY - rows * cellPx - liftPx).roundToInt()

            Box(
                modifier = Modifier
                    .zIndex(10f)
                    .offset { IntOffset(offsetX, offsetY) }
            ) {
                PiecePreview(piece = ds.piece, cellSize = 28.dp)
            }
        }
    }

    if (unlockedQueue.isNotEmpty()) {
        val reward = unlockedQueue.first()
        AlertDialog(
            onDismissRequest = {},
            title = { Text("¡Reto completado!") },
            text = { Text("Desbloqueaste una nueva prenda: ${reward.label}") },
            confirmButton = {
                Button(onClick = { unlockedQueue = unlockedQueue.drop(1) }) {
                    Text("Seguir jugando")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    unlockedQueue = emptyList()
                    tab = ScreenTab.CLOSET
                }) {
                    Text("Ir al vestidor")
                }
            }
        )
    }

    if (gameOver) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Sin movimientos") },
            text = {
                Text(
                    "Llegaste a $score puntos  •  Líneas: $totalLinesCleared  •  Combo máx: x${
                        String.format(java.util.Locale.US, "%.1f", 1f + 0.5f * (maxComboStreak - 1))
                    }"
                )
            },
            confirmButton = {
                Button(onClick = { restartRound() }) {
                    Text("Reintentar")
                }
            }
        )
    }
}

@Composable
private fun TabButton(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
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

@Composable
private fun PiecePreview(
    piece: Piece,
    cellSize: Dp
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        piece.matrix.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                row.forEach { ch ->
                    Box(
                        modifier = Modifier
                            .size(cellSize)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (ch == '1') piece.color else Color.Transparent)
                    )
                }
            }
        }
    }
}

@Composable
private fun ClosetContent(
    save: GameSave,
    dollContent: @Composable (GameSave, (String) -> Unit) -> Unit,
    onToggleWear: (ClothingItem) -> Unit,
    onSelectWho: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        dollContent(save, onSelectWho)

        Spacer(modifier = Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(GameCatalog.items) { item ->
                val owned = item.id in save.own
                val wearing = save.wear[item.group] == item.id
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when {
                                wearing -> item.color.copy(alpha = 0.22f)
                                owned -> Color.White
                                else -> Color(0xFFECE8F2)
                            }
                        )
                        .border(
                            width = if (wearing) 2.dp else 1.dp,
                            color = if (wearing) item.color else Color(0xFFD8D0E5),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable(enabled = owned) { onToggleWear(item) }
                        .padding(horizontal = 10.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (owned) item.color else Color(0xFFB5AEC4))
                    )
                    Text(
                        text = if (owned) item.label else "Bloqueada",
                        fontSize = 13.sp,
                        fontWeight = if (wearing) FontWeight.Bold else FontWeight.Normal,
                        color = if (owned) Color(0xFF2D2645) else Color(0xFF8A8299)
                    )
                }
            }
        }
    }
}