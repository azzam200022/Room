package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.games.ChessCoord
import com.example.games.ChessGameSnapshot
import com.example.games.ChessPiece
import com.example.games.ChessPieceType
import com.example.games.ChessSide
import com.example.ui.components.UserAvatarBadge
import com.example.ui.theme.BrightGold
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextPrimaryWhite

val ChessCyanGlow = Color(0xFF38E8FF)

// Exact fractional insets of the inner 8x8 marble squares inside R.drawable.chess_board_ornate
private const val BOARD_GRID_LEFT_FRAC = 0.115f
private const val BOARD_GRID_TOP_FRAC = 0.138f
private const val BOARD_GRID_RIGHT_FRAC = 0.118f
private const val BOARD_GRID_BOTTOM_FRAC = 0.113f

fun chessPieceDrawableRes(piece: ChessPiece): Int {
    return when (piece.side) {
        ChessSide.GOLD -> when (piece.type) {
            ChessPieceType.KING -> R.drawable.chess_gold_king
            ChessPieceType.QUEEN -> R.drawable.chess_gold_queen
            ChessPieceType.BISHOP -> R.drawable.chess_gold_bishop
            ChessPieceType.KNIGHT -> R.drawable.chess_gold_knight
            ChessPieceType.ROOK -> R.drawable.chess_gold_rook
            ChessPieceType.PAWN -> R.drawable.chess_gold_pawn
        }
        ChessSide.OBSIDIAN -> when (piece.type) {
            ChessPieceType.KING -> R.drawable.chess_dark_king
            ChessPieceType.QUEEN -> R.drawable.chess_dark_queen
            ChessPieceType.BISHOP -> R.drawable.chess_dark_bishop
            ChessPieceType.KNIGHT -> R.drawable.chess_dark_knight
            ChessPieceType.ROOK -> R.drawable.chess_dark_rook
            ChessPieceType.PAWN -> R.drawable.chess_dark_pawn
        }
    }
}

private fun chessPieceWidthFraction(type: ChessPieceType): Float = when (type) {
    ChessPieceType.KING -> 0.90f
    ChessPieceType.QUEEN -> 0.92f
    ChessPieceType.BISHOP -> 0.88f
    ChessPieceType.KNIGHT -> 0.98f
    ChessPieceType.ROOK -> 0.90f
    ChessPieceType.PAWN -> 0.84f
}

private fun chessPieceAspectRatio(piece: ChessPiece): Float = when (piece.side) {
    ChessSide.GOLD -> when (piece.type) {
        ChessPieceType.KING -> 0.379f
        ChessPieceType.QUEEN -> 0.425f
        ChessPieceType.BISHOP -> 0.415f
        ChessPieceType.KNIGHT -> 0.594f
        ChessPieceType.ROOK -> 0.529f
        ChessPieceType.PAWN -> 0.537f
    }
    ChessSide.OBSIDIAN -> when (piece.type) {
        ChessPieceType.KING -> 0.379f
        ChessPieceType.QUEEN -> 0.435f
        ChessPieceType.BISHOP -> 0.429f
        ChessPieceType.KNIGHT -> 0.566f
        ChessPieceType.ROOK -> 0.527f
        ChessPieceType.PAWN -> 0.543f
    }
}

@Composable
fun OrnateChessBoard(
    snapshot: ChessGameSnapshot,
    selectedSquare: ChessCoord?,
    legalTargets: List<ChessCoord>,
    onSquareClick: (ChessCoord) -> Unit,
    modifier: Modifier = Modifier
) {
    val legalSet = remember(legalTargets) { legalTargets.toSet() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.02f)
            .padding(top = 18.dp, bottom = 10.dp)
            .testTag("chess_board"),
        contentAlignment = Alignment.Center
    ) {
        // Wide cyan + violet neon atmospheric glow radiating behind the 3D board
        Box(
            modifier = Modifier
                .fillMaxSize(1.02f)
                .offset(y = 10.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            ChessCyanGlow.copy(alpha = 0.48f),
                            NeonViolet.copy(alpha = 0.36f),
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
        )

        // 3D Perspective Stage (Compose cameraDistance uses dp units internally; 9f gives true trapezoid 3D depth)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .graphicsLayer {
                    rotationX = 22f
                    transformOrigin = TransformOrigin(0.5f, 0.56f)
                    cameraDistance = 9.0f
                }
        ) {
            val boardWidth = maxWidth
            val boardHeight = maxHeight
            val gridLeftPad = boardWidth * BOARD_GRID_LEFT_FRAC
            val gridTopPad = boardHeight * BOARD_GRID_TOP_FRAC
            val gridRightPad = boardWidth * BOARD_GRID_RIGHT_FRAC
            val gridBottomPad = boardHeight * BOARD_GRID_BOTTOM_FRAC

            val innerGridWidth = boardWidth - gridLeftPad - gridRightPad
            val innerGridHeight = boardHeight - gridTopPad - gridBottomPad
            val cellWidth = innerGridWidth / 8f
            val cellHeight = innerGridHeight / 8f

            // Outer Neon Cyan Rim Halo wrapping left, right, and bottom of the 3D board
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = 6.dp)
                    .border(
                        width = 4.5.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                ChessCyanGlow.copy(alpha = 0.18f),
                                ChessCyanGlow.copy(alpha = 0.68f),
                                ChessCyanGlow.copy(alpha = 0.94f)
                            )
                        ),
                        shape = RoundedCornerShape(19.dp)
                    )
            )

            // 3D Lower Plinth Slab + Bright Cyan Bottom Edge Lighting beneath the tilted board
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = 14.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF240F4A), Color(0xFF14072D), Color(0xFF0A0318))
                        )
                    )
                    .border(
                        width = 2.4.dp,
                        brush = Brush.horizontalGradient(
                            listOf(
                                ChessCyanGlow.copy(alpha = 0.82f),
                                BrightGold.copy(alpha = 0.94f),
                                ChessCyanGlow,
                                BrightGold.copy(alpha = 0.94f),
                                ChessCyanGlow.copy(alpha = 0.82f)
                            )
                        ),
                        shape = RoundedCornerShape(18.dp)
                    )
            )

            // Middle Beveled Gold-Bronze Ledge for solid 3D slab depth
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = 7.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF6B4812), Color(0xFFE0B458), Color(0xFF7D5518))
                        )
                    )
                    .border(
                        width = 1.4.dp,
                        color = ChessCyanGlow.copy(alpha = 0.66f),
                        shape = RoundedCornerShape(17.dp)
                    )
            )

            // Main Ornate Marble & Gold Board Texture with Cyan Neon Border Strips
            Image(
                painter = painterResource(id = R.drawable.chess_board_ornate),
                contentDescription = "رقعة الشطرنج الملكية",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        width = 1.8.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                BrightGold.copy(alpha = 0.95f),
                                ChessCyanGlow.copy(alpha = 0.94f),
                                BrightGold.copy(alpha = 0.95f)
                            )
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
            )

            // Keep 8x8 square grid in LTR so files A..H strictly match the board artwork
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = gridLeftPad,
                            top = gridTopPad,
                            end = gridRightPad,
                            bottom = gridBottomPad
                        )
                ) {
                    // 8x8 interactive cells ordered top-to-bottom so front rows overlap back rows naturally
                    Column(modifier = Modifier.fillMaxSize()) {
                        for (r in 0 until 8) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .zIndex(r.toFloat())
                            ) {
                                for (c in 0 until 8) {
                                    val coord = ChessCoord(r, c)
                                    val piece = snapshot.board[r * 8 + c]
                                    val isSelected = selectedSquare == coord
                                    val isLastMove = snapshot.lastMove?.from == coord || snapshot.lastMove?.to == coord
                                    val isLastMoveDest = snapshot.lastMove?.to == coord
                                    val isLegal = coord in legalSet

                                    ChessSquareCell(
                                        coord = coord,
                                        piece = piece,
                                        cellWidth = cellWidth,
                                        cellHeight = cellHeight,
                                        isSelected = isSelected,
                                        isLastMove = isLastMove,
                                        isLastMoveDest = isLastMoveDest,
                                        isLegalTarget = isLegal,
                                        onClick = { onSquareClick(coord) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .zIndex(if (isSelected) 20f else c.toFloat() * 0.1f)
                                    )
                                }
                            }
                        }
                    }

                    // Luminous trajectory arc floating cleanly above the squares for the latest move
                    snapshot.lastMove?.let { move ->
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(12f)
                        ) {
                            val cellW = size.width / 8f
                            val cellH = size.height / 8f
                            val startX = (move.from.col + 0.5f) * cellW
                            val startY = (move.from.row + 0.55f) * cellH
                            val endX = (move.to.col + 0.5f) * cellW
                            val endY = (move.to.row + 0.55f) * cellH
                            val midX = (startX + endX) / 2f
                            val midY = minOf(startY, endY) - cellH * 0.65f

                            val arc = Path().apply {
                                moveTo(startX, startY)
                                quadraticTo(midX, midY, endX, endY)
                            }
                            drawPath(
                                path = arc,
                                color = ChessCyanGlow.copy(alpha = 0.36f),
                                style = Stroke(width = 11f, cap = StrokeCap.Round)
                            )
                            drawPath(
                                path = arc,
                                brush = Brush.linearGradient(
                                    listOf(
                                        BrightGold.copy(alpha = 0.88f),
                                        Color.White.copy(alpha = 0.96f),
                                        ChessCyanGlow
                                    )
                                ),
                                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                            )
                            drawCircle(
                                color = ChessCyanGlow.copy(alpha = 0.45f),
                                radius = cellW * 0.22f,
                                center = Offset(startX, startY)
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.88f),
                                radius = cellW * 0.08f,
                                center = Offset(startX, startY)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChessSquareCell(
    coord: ChessCoord,
    piece: ChessPiece?,
    cellWidth: Dp,
    cellHeight: Dp,
    isSelected: Boolean,
    isLastMove: Boolean,
    isLastMoveDest: Boolean,
    isLegalTarget: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showCyanHighlight = isSelected || isLastMove
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .then(
                if (showCyanHighlight) {
                    Modifier
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    ChessCyanGlow.copy(alpha = if (isSelected || isLastMoveDest) 0.46f else 0.22f),
                                    ChessCyanGlow.copy(alpha = if (isSelected) 0.20f else 0.08f)
                                )
                            )
                        )
                        .border(
                            width = if (isSelected || isLastMoveDest) 2.2.dp else 1.4.dp,
                            color = if (isSelected || isLastMoveDest) ChessCyanGlow else ChessCyanGlow.copy(alpha = 0.78f)
                        )
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("chess_sq_${coord.row}_${coord.col}"),
        contentAlignment = Alignment.Center
    ) {
        if (isLegalTarget && piece == null) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(cellWidth * 0.38f)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color.White, ChessCyanGlow.copy(alpha = 0.94f))
                        )
                    )
                    .border(1.4.dp, Color(0xFF0A1F38), CircleShape)
            )
        } else if (isLegalTarget && piece != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize(0.92f)
                    .align(Alignment.Center)
                    .border(2.5.dp, BrightGold, RoundedCornerShape(6.dp))
                    .background(BrightGold.copy(alpha = 0.20f), RoundedCornerShape(6.dp))
            )
        }

        if (piece != null) {
            ChessPiece3DSprite(
                piece = piece,
                cellWidth = cellWidth,
                cellHeight = cellHeight,
                isSelected = isSelected,
                isHighlighted = isLastMoveDest
            )
        }
    }
}

@Composable
fun ChessPiece3DSprite(
    piece: ChessPiece,
    cellWidth: Dp,
    cellHeight: Dp,
    isSelected: Boolean,
    isHighlighted: Boolean = false
) {
    val liftOffset by animateDpAsState(
        targetValue = if (isSelected) (-5).dp else 0.dp,
        animationSpec = tween(180),
        label = "pieceLift"
    )
    val pieceName = "${if (piece.side == ChessSide.GOLD) "ذهبي" else "داكن"} - ${piece.type.arabicName}"
    val pieceWidth = cellWidth * chessPieceWidthFraction(piece.type)
    val pieceHeight = pieceWidth / chessPieceAspectRatio(piece)
    // Tightly-cropped PNGs have 0px bottom margin; seat pedestal cleanly at y ≈ 86% of square while crown rises above
    val pedestalYOffset = (-cellHeight * 0.14f) + liftOffset

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // 1. Directional cast shadow across the marble square
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(x = cellWidth * 0.11f, y = (-cellHeight * 0.04f))
                .width(cellWidth * if (isSelected) 0.72f else 0.88f)
                .height(cellHeight * 0.27f)
                .background(
                    brush = Brush.radialGradient(
                        listOf(
                            Color(0xB803000B),
                            Color(0x52070216),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // 2. Deep contact shadow hugging the circular pedestal base
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-cellHeight * 0.09f))
                .width(cellWidth * if (isSelected) 0.58f else 0.74f)
                .height(cellHeight * 0.20f)
                .background(
                    brush = Brush.radialGradient(
                        listOf(
                            Color(0xF0020008),
                            Color(0x99050112),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // 3. Glowing neon cyan pedestal ring beneath selected or active piece
        if (isSelected || isHighlighted) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = (-cellHeight * 0.08f))
                    .width(cellWidth * 0.84f)
                    .height(cellHeight * 0.25f)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                ChessCyanGlow.copy(alpha = if (isSelected) 0.50f else 0.34f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
                    .border(
                        width = if (isSelected) 2.dp else 1.4.dp,
                        color = ChessCyanGlow.copy(alpha = 0.95f),
                        shape = CircleShape
                    )
            )
        }

        // 4. Statuesque 3D piece image rendered unclipped at full sculptural proportions rising above its square
        Image(
            painter = painterResource(id = chessPieceDrawableRes(piece)),
            contentDescription = pieceName,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .requiredSize(width = pieceWidth, height = pieceHeight)
                .offset(y = pedestalYOffset)
                .graphicsLayer {
                    rotationX = -17f
                    transformOrigin = TransformOrigin(0.5f, 0.95f)
                    cameraDistance = 9.0f
                }
        )
    }
}

@Composable
fun ChessCornerVoiceSeat(
    name: String,
    avatarKey: String,
    ringColor: Color,
    isSpeaking: Boolean,
    showCrown: Boolean = false,
    waveOnStart: Boolean = true,
    isMuted: Boolean = false
) {
    val waveTransition = rememberInfiniteTransition(label = "voiceWave")
    val wavePhase by waveTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "waveAmp"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (waveOnStart) {
                AudioBarsIndicator(color = ringColor, active = isSpeaking && !isMuted, phase = wavePhase)
                Spacer(modifier = Modifier.width(6.dp))
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(56.dp)
            ) {
                if (isSpeaking && !isMuted) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .border(1.4.dp, ringColor.copy(alpha = 0.45f * wavePhase), CircleShape)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(2.2.dp, if (isMuted) ringColor.copy(alpha = 0.45f) else ringColor, CircleShape)
                        .padding(2.dp)
                ) {
                    UserAvatarBadge(
                        name = name,
                        avatarKey = avatarKey,
                        size = 44.dp,
                        showCrown = showCrown
                    )
                }
            }
            if (!waveOnStart) {
                Spacer(modifier = Modifier.width(6.dp))
                AudioBarsIndicator(color = ringColor, active = isSpeaking && !isMuted, phase = wavePhase)
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = if (isMuted) "$name (مكتوم)" else name,
            style = MaterialTheme.typography.labelSmall,
            color = if (isMuted) TextPrimaryWhite.copy(alpha = 0.65f) else TextPrimaryWhite,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AudioBarsIndicator(color: Color, active: Boolean, phase: Float) {
    val heights = listOf(0.45f, 0.9f, 0.6f, 1f, 0.55f, 0.8f)
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(22.dp)
    ) {
        heights.forEachIndexed { idx, base ->
            val factor = if (active) {
                ((base * phase) + (if (idx % 2 == 0) 0.25f else 0.1f)).coerceIn(0.25f, 1f)
            } else {
                0.22f
            }
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height((18 * factor).dp)
                    .clip(CircleShape)
                    .background(if (active) color else color.copy(alpha = 0.35f))
            )
        }
    }
}

@Composable
fun CapturedPiecesStrip(
    pieces: List<ChessPiece>,
    placeholderSide: ChessSide
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(20.dp)
    ) {
        if (pieces.isEmpty()) {
            val previewTypes = listOf(
                ChessPieceType.PAWN,
                ChessPieceType.KNIGHT,
                ChessPieceType.BISHOP,
                ChessPieceType.ROOK
            )
            previewTypes.forEach { type ->
                Image(
                    painter = painterResource(
                        id = chessPieceDrawableRes(ChessPiece(type, placeholderSide))
                    ),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .height(16.dp)
                        .alpha(0.32f)
                )
            }
        } else {
            pieces.take(8).forEach { captured ->
                Image(
                    painter = painterResource(id = chessPieceDrawableRes(captured)),
                    contentDescription = captured.type.arabicName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(18.dp)
                )
            }
        }
    }
}
