package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.games.ChessCoord
import com.example.games.ChessEngine
import com.example.games.ChessGameSnapshot
import com.example.games.ChessSide
import com.example.gifts.GiftCatalog
import com.example.gifts.GiftDefinition
import com.example.gifts.GiftTier
import com.example.ui.components.SawtnaCrownMicEmblem
import com.example.ui.components.UserAvatarBadge
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardBorderViolet
import com.example.ui.theme.CardVioletSurface
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.DeepVioletSurface
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.TextSecondaryLavender
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChessRoomScreen(
    playerName: String,
    playerAvatar: String,
    opponentName: String,
    localMicMuted: Boolean,
    onToggleMic: () -> Unit,
    onOpenGiftPicker: () -> Unit,
    onOpenChatSheet: () -> Unit,
    onRecordMatch: (result: String, points: Long, opponent: String) -> Unit,
    onLeave: () -> Unit
) {
    var roundNumber by remember { mutableIntStateOf(1) }
    var snapshot by remember { mutableStateOf(ChessEngine.createInitialSnapshot()) }
    val undoStack = remember { mutableStateListOf<ChessGameSnapshot>() }
    var selectedSquare by remember { mutableStateOf<ChessCoord?>(null) }
    var legalTargets by remember { mutableStateOf<List<ChessCoord>>(emptyList()) }

    // Clocks matching the luxury arena UI (Gold ~ 06:12, Cyan ~ 06:09)
    var playerSeconds by remember { mutableIntStateOf(6 * 60 + 12) }
    var opponentSeconds by remember { mutableIntStateOf(6 * 60 + 9) }
    var recordedWinner by remember { mutableStateOf(false) }

    var showHistorySheet by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showResignDialog by remember { mutableStateOf(false) }
    var aiSmartMode by remember { mutableStateOf(true) }

    // Countdown clock tick
    LaunchedEffect(snapshot.turn, snapshot.winner) {
        while (snapshot.winner == null) {
            delay(1000L)
            if (snapshot.turn == ChessSide.GOLD && playerSeconds > 0) {
                playerSeconds--
            } else if (snapshot.turn == ChessSide.OBSIDIAN && opponentSeconds > 0) {
                opponentSeconds--
            }
        }
    }

    // AI Opponent response when it is OBSIDIAN's turn
    LaunchedEffect(snapshot.turn, snapshot.moveHistory.size) {
        if (snapshot.turn == ChessSide.OBSIDIAN && snapshot.winner == null) {
            delay(560L)
            val reply = ChessEngine.pickOpponentMove(snapshot, smart = aiSmartMode)
            if (reply != null) {
                val next = ChessEngine.applyMove(snapshot, reply.first, reply.second)
                if (next != null) {
                    snapshot = next
                }
            }
        }
    }

    // Record match automatically on win/loss
    LaunchedEffect(snapshot.winner) {
        val winner = snapshot.winner
        if (winner != null && !recordedWinner) {
            recordedWinner = true
            if (winner == ChessSide.GOLD) {
                onRecordMatch("win", 220L, opponentName)
            } else {
                onRecordMatch("loss", 50L, opponentName)
            }
        }
    }

    fun startNewRound(nextRound: Int) {
        roundNumber = nextRound
        snapshot = ChessEngine.createInitialSnapshot()
        undoStack.clear()
        selectedSquare = null
        legalTargets = emptyList()
        playerSeconds = 6 * 60 + 12
        opponentSeconds = 6 * 60 + 9
        recordedWinner = false
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0E0524),
                            Color(0xFF1A0B42),
                            Color(0xFF110628)
                        )
                    )
                )
                .testTag("chess_room_screen")
        ) {
            // Atmospheric luxury chess kings artwork glow behind the arena
            Image(
                painter = painterResource(id = R.drawable.chess_kings_showcase),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .align(Alignment.TopCenter)
                    .alpha(0.16f)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x660E0524),
                                Color(0xAA160938),
                                Color(0xFF1A0B42)
                            )
                        )
                    )
            )

            // Subtle celebratory sparkles matching the Chess Room aesthetic
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stars = listOf(
                    0.08f to 0.18f, 0.92f to 0.22f, 0.14f to 0.44f, 0.88f to 0.48f,
                    0.28f to 0.68f, 0.72f to 0.80f, 0.12f to 0.82f, 0.86f to 0.65f
                )
                stars.forEachIndexed { idx, (xf, yf) ->
                    drawCircle(
                        color = if (idx % 2 == 0) BrightGold.copy(alpha = 0.45f) else ChessCyanGlow.copy(alpha = 0.35f),
                        radius = if (idx % 3 == 0) 5f else 3.5f,
                        center = Offset(size.width * xf, size.height * yf)
                    )
                }
            }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 640.dp)
                .align(Alignment.Center)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Top Header: Back | "غرفة الشطرنج" + Crown Mic | Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onLeave,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("chess_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = TextPrimaryWhite
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "غرفة الشطرنج",
                        style = MaterialTheme.typography.headlineSmall.merge(
                            TextStyle(
                                brush = Brush.verticalGradient(
                                    listOf(Color(0xFFFFF0A8), BrightGold, Color(0xFFD5961C))
                                )
                            )
                        ),
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    SawtnaCrownMicEmblem(size = 38.dp, glowRing = true)
                }

                IconButton(
                    onClick = { showSettingsDialog = true },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("chess_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "إعدادات الطاولة",
                        tint = TextSecondaryLavender
                    )
                }
            }

            // 2. Round Pill ("جولة 1 / 3") overlapping VS Matchup Card
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Surface(
                    color = Color(0xCC22124A),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 13.dp)
                        .border(
                            1.2.dp,
                            Brush.horizontalGradient(listOf(ChessCyanGlow.copy(alpha = 0.6f), BrightGold.copy(alpha = 0.7f))),
                            RoundedCornerShape(20.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, top = 18.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Opponent (first child -> right side in RTL, matches image!)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, ChessCyanGlow, CircleShape)
                                    .padding(2.dp)
                            ) {
                                UserAvatarBadge(opponentName, "avatar_man_1", size = 44.dp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = opponentName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimaryWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatClock(opponentSeconds),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChessCyanGlow,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                CapturedPiecesStrip(
                                    pieces = snapshot.capturedByObsidian,
                                    placeholderSide = ChessSide.GOLD
                                )
                            }
                        }

                        // Center Metallic VS Badge with luminous slash
                        Box(
                            modifier = Modifier.padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(44.dp)) {
                                drawLine(
                                    brush = Brush.linearGradient(
                                        listOf(
                                            Color.Transparent,
                                            ChessCyanGlow.copy(alpha = 0.75f),
                                            BrightGold.copy(alpha = 0.8f),
                                            Color.Transparent
                                        )
                                    ),
                                    start = Offset(size.width * 0.85f, size.height * 0.1f),
                                    end = Offset(size.width * 0.15f, size.height * 0.9f),
                                    strokeWidth = 3.5f
                                )
                            }
                            Text(
                                text = "VS",
                                style = TextStyle(
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Black,
                                    brush = Brush.linearGradient(
                                        listOf(BrightGold, Color(0xFFFFF5CC), ChessCyanGlow)
                                    )
                                )
                            )
                        }

                        // Player "أنت" (second child -> left side in RTL, matches image!)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "أنت",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimaryWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = formatClock(playerSeconds),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BrightGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                CapturedPiecesStrip(
                                    pieces = snapshot.capturedByGold,
                                    placeholderSide = ChessSide.OBSIDIAN
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, BrightGold, CircleShape)
                                    .padding(2.dp)
                            ) {
                                UserAvatarBadge(playerName, playerAvatar, size = 44.dp)
                            }
                        }
                    }
                }

                // Overlapping "جولة 1 / 3" Pill
                Surface(
                    color = Color(0xFF2F1A61),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .border(1.2.dp, BrightGold.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
                ) {
                    Text(
                        text = "‹  جولة $roundNumber / 3  ›",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimaryWhite,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }

            // 3. Top Corner Voice Avatars + Ornate 8x8 Chessboard + Bottom Corner Voice Avatars
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    ChessCornerVoiceSeat(
                        name = opponentName,
                        avatarKey = "avatar_man_1",
                        ringColor = ChessCyanGlow,
                        isSpeaking = snapshot.turn == ChessSide.OBSIDIAN,
                        waveOnStart = false
                    )
                    ChessCornerVoiceSeat(
                        name = "أنت",
                        avatarKey = playerAvatar,
                        ringColor = BrightGold,
                        isSpeaking = !localMicMuted,
                        showCrown = true,
                        waveOnStart = true,
                        isMuted = localMicMuted
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                OrnateChessBoard(
                    snapshot = snapshot,
                    selectedSquare = selectedSquare,
                    legalTargets = legalTargets,
                    onSquareClick = { coord ->
                        if (snapshot.turn != ChessSide.GOLD || snapshot.winner != null) return@OrnateChessBoard
                        val tappedPiece = snapshot.board[coord.row * 8 + coord.col]
                        val currentSelected = selectedSquare
                        if (currentSelected != null && coord in legalTargets) {
                            val next = ChessEngine.applyMove(snapshot, currentSelected, coord)
                            if (next != null) {
                                undoStack.add(snapshot)
                                snapshot = next
                                selectedSquare = null
                                legalTargets = emptyList()
                            }
                        } else if (tappedPiece != null && tappedPiece.side == ChessSide.GOLD) {
                            selectedSquare = coord
                            legalTargets = ChessEngine.legalTargets(snapshot.board, coord)
                        } else {
                            selectedSquare = null
                            legalTargets = emptyList()
                        }
                    },
                    modifier = Modifier.widthIn(max = 440.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    ChessCornerVoiceSeat(
                        name = "علي",
                        avatarKey = "avatar_man_2",
                        ringColor = NeonViolet,
                        isSpeaking = false,
                        waveOnStart = false
                    )
                    ChessCornerVoiceSeat(
                        name = "سارة",
                        avatarKey = "avatar_woman_1",
                        ringColor = NeonViolet,
                        isSpeaking = true,
                        waveOnStart = true
                    )
                }
            }

            // 4. Turn Pill ("دورك للعب") + 3 Tactical Actions Bar (استسلام | تراجع | عرض الحركات)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Surface(
                    color = Color(0xCC211246),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 13.dp)
                        .border(1.dp, CardBorderViolet, RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp, bottom = 10.dp, start = 6.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChessActionBarItem(
                            label = "استسلام",
                            icon = Icons.Filled.Flag,
                            onClick = { showResignDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chess_resign_button")
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(22.dp)
                                .background(CardBorderViolet.copy(alpha = 0.6f))
                        )
                        val canUndo = undoStack.isNotEmpty()
                        ChessActionBarItem(
                            label = "تراجع",
                            icon = Icons.AutoMirrored.Filled.Undo,
                            enabled = canUndo,
                            onClick = {
                                val prev = undoStack.removeLastOrNull()
                                if (prev != null) {
                                    snapshot = prev
                                    selectedSquare = null
                                    legalTargets = emptyList()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chess_undo_button")
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(22.dp)
                                .background(CardBorderViolet.copy(alpha = 0.6f))
                        )
                        ChessActionBarItem(
                            label = if (snapshot.moveHistory.isNotEmpty()) {
                                "عرض الحركات (${snapshot.moveHistory.size})"
                            } else {
                                "عرض الحركات"
                            },
                            icon = Icons.Filled.History,
                            onClick = { showHistorySheet = true },
                            modifier = Modifier
                                .weight(1.15f)
                                .testTag("chess_history_button")
                        )
                    }
                }

                // Floating Turn Badge ("دورك للعب")
                Surface(
                    color = Color(0xFF423117),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .border(1.3.dp, BrightGold, RoundedCornerShape(14.dp))
                ) {
                    Text(
                        text = "«  ${snapshot.statusMessage}  »",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrightGold,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }

            // 5. Bottom Control Row: Mic | إرسال هدية | دردشة | مغادرة
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = Color(0xFF211246),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, CardBorderViolet, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onLeave() }
                        .testTag("chess_leave_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "مغادرة",
                            tint = TextPrimaryWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "مغادرة",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimaryWhite,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    color = Color(0xFF211246),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, CardBorderViolet, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenChatSheet() }
                        .testTag("chess_chat_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = "دردشة",
                            tint = TextSecondaryLavender,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "دردشة",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimaryWhite,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    color = Color(0xFF2A1858),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .border(1.dp, RoyalGold.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenGiftPicker() }
                        .testTag("chess_gift_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = "إرسال هدية",
                            tint = BrightGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "إرسال هدية",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightGold,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                // Glowing Circular Mic Button
                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (localMicMuted) {
                                Brush.linearGradient(listOf(CrimsonDanger, Color(0xFF6E142D)))
                            } else {
                                Brush.linearGradient(listOf(ChessCyanGlow, NeonViolet))
                            }
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                        .clickable { onToggleMic() }
                        .testTag("chess_mic_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (localMicMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = if (localMicMuted) "تشغيل المايك" else "كتم المايك",
                            tint = TextPrimaryWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }

    // Victory / Match Outcome Dialog featuring chess_kings_showcase artwork
    snapshot.winner?.let { winner ->
        AlertDialog(
            onDismissRequest = { startNewRound(if (roundNumber >= 3) 1 else roundNumber + 1) },
            containerColor = DeepVioletSurface,
            title = {
                Text(
                    text = if (winner == ChessSide.GOLD) "انتصار ملكي!" else "حسم الخصم الجولة",
                    color = if (winner == ChessSide.GOLD) BrightGold else ChessCyanGlow,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.chess_kings_showcase),
                        contentDescription = "الملك الذهبي والملك الداكن",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.2.dp, BrightGold.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (winner == ChessSide.GOLD) {
                            "أحسنت! تمكّنت من هزيمة $opponentName وحصدت 220 نقطة."
                        } else {
                            "تفوّق $opponentName في هذه الجولة. استعد للجولة التالية!"
                        },
                        color = TextPrimaryWhite
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { startNewRound(if (roundNumber >= 3) 1 else roundNumber + 1) },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = DeepSpaceVoid)
                ) {
                    Text("جولة جديدة", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onLeave) {
                    Text("مغادرة الغرفة", color = TextSecondaryLavender)
                }
            }
        )
    }

    // Move History Sheet
    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            containerColor = DeepVioletSurface,
            contentColor = TextPrimaryWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.chess_gold_king),
                        contentDescription = null,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "سجل حركات الشطرنج",
                        style = MaterialTheme.typography.titleLarge,
                        color = BrightGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (snapshot.moveHistory.isEmpty()) {
                    Text(
                        text = "لم تُلعب أي حركة بعد. المس أي قطعة ذهبية لبدء اللعب!",
                        color = TextSecondaryLavender,
                        modifier = Modifier.padding(vertical = 18.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(snapshot.moveHistory) { idx, move ->
                            Surface(
                                color = CardVioletSurface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${idx + 1}. ${if (move.movedPiece.side == ChessSide.GOLD) "أنت" else opponentName}",
                                        color = if (move.movedPiece.side == ChessSide.GOLD) BrightGold else ChessCyanGlow,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = move.toArabicNotation(),
                                        color = TextPrimaryWhite,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Resign / New Round Dialog
    if (showResignDialog) {
        AlertDialog(
            onDismissRequest = { showResignDialog = false },
            containerColor = DeepVioletSurface,
            title = { Text("تأكيد الاستسلام", color = BrightGold) },
            text = {
                Text(
                    text = "هل تريد إنهاء الجولة الحالية واحتساب النتيجة للخصم والانتقال لجولة جديدة؟",
                    color = TextPrimaryWhite
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResignDialog = false
                        if (!recordedWinner) {
                            onRecordMatch("loss", 40L, opponentName)
                        }
                        startNewRound(if (roundNumber >= 3) 1 else roundNumber + 1)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonDanger, contentColor = TextPrimaryWhite)
                ) {
                    Text("تأكيد", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResignDialog = false }) {
                    Text("متابعة اللعب", color = TextSecondaryLavender)
                }
            }
        )
    }

    // Settings / New Match Dialog
    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = DeepVioletSurface,
            title = { Text("خيارات غرفة الشطرنج", color = BrightGold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "تحكّم بإعدادات الطاولة أو ابدأ جولة جديدة ضد $opponentName.",
                        color = TextPrimaryWhite
                    )
                    HorizontalDivider(color = CardBorderViolet.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { aiSmartMode = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!aiSmartMode) NeonViolet else CardVioletSurface,
                                contentColor = TextPrimaryWhite
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("مستوى: عادي", fontSize = 12.sp)
                        }
                        Button(
                            onClick = { aiSmartMode = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (aiSmartMode) RoyalGold else CardVioletSurface,
                                contentColor = if (aiSmartMode) DeepSpaceVoid else TextPrimaryWhite
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("مستوى: متقدم", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = {
                            showSettingsDialog = false
                            startNewRound(roundNumber)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CardVioletSurface, contentColor = TextPrimaryWhite),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("إعادة ضبط الرقعة الحالية")
                    }
                    Button(
                        onClick = {
                            showSettingsDialog = false
                            startNewRound(if (roundNumber >= 3) 1 else roundNumber + 1)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = DeepSpaceVoid),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("بدء جولة جديدة", fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("إغلاق", color = TextSecondaryLavender)
                }
            }
        )
    }
    }
}

@Composable
private fun ChessActionBarItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .alpha(if (enabled) 1f else 0.42f)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = TextPrimaryWhite,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimaryWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun formatClock(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
