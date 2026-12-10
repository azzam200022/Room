package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RoomMessage
import com.example.data.UserProfile
import com.example.data.VoiceRoom
import com.example.gifts.ActiveGiftBanner
import com.example.gifts.GiftCatalog
import com.example.gifts.GiftDefinition
import com.example.gifts.GiftOverlayLayer
import com.example.gifts.GiftTier
import com.example.gifts.GiftUserSettings
import com.example.ui.components.SawtnaCrownMicEmblem
import com.example.ui.components.UserAvatarBadge
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardBorderViolet
import com.example.ui.theme.CardVioletSurface
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.DeepVioletSurface
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.TextSecondaryLavender
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullScreenGameArena(
    gameType: String,
    profile: UserProfile?,
    activeRoom: VoiceRoom?,
    roomMessages: List<RoomMessage>,
    localMicMuted: Boolean,
    activeGiftBanner: ActiveGiftBanner?,
    queuedGiftCount: Int,
    giftSettings: GiftUserSettings,
    onToggleMic: () -> Unit,
    onSendRoomMessage: (String, String) -> Unit,
    onSendGift: (VoiceRoom, GiftDefinition, String) -> Unit,
    onRecordMatch: (gameType: String, result: String, points: Long, opponent: String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val playerName = profile?.displayName ?: "أنت"
    val playerAvatar = profile?.avatarKey ?: "crown_mic"
    val opponentName = remember(gameType) {
        listOf("أحمد", "سارة", "أسد العرب", "نور الهدى").random()
    }

    var showGiftSheet by remember { mutableStateOf(false) }
    var showChatSheet by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("fullscreen_game_arena_$gameType")
    ) {
        if (gameType == "chess") {
            ChessRoomScreen(
                playerName = playerName,
                playerAvatar = playerAvatar,
                opponentName = opponentName,
                localMicMuted = localMicMuted,
                onToggleMic = onToggleMic,
                onOpenGiftPicker = { showGiftSheet = true },
                onOpenChatSheet = { showChatSheet = true },
                onRecordMatch = { result, pts, opp ->
                    onRecordMatch("chess", result, pts, opp)
                },
                onLeave = onClose
            )
        } else {
            FullScreenCasualGameTable(
                gameType = gameType,
                playerName = playerName,
                playerAvatar = playerAvatar,
                opponentName = opponentName,
                localMicMuted = localMicMuted,
                onToggleMic = onToggleMic,
                onOpenGiftPicker = { showGiftSheet = true },
                onRecordMatch = { result, pts, opp ->
                    onRecordMatch(gameType, result, pts, opp)
                },
                onClose = onClose
            )
        }

        // Transparent Touch-Pass-Through Gift Overlay Layer floats above any full-screen game
        GiftOverlayLayer(
            activeGift = activeGiftBanner,
            queuedCount = queuedGiftCount,
            settings = giftSettings,
            modifier = Modifier.fillMaxSize()
        )
    }

    // In-Game Gift Sheet (uses fallback room if Firestore room snapshot is still initializing)
    if (showGiftSheet) {
        val targetRoom = activeRoom ?: VoiceRoom(
            id = "room_friends_main",
            hostName = opponentName,
            title = "غرفة الشطرنج"
        )
        ModalBottomSheet(
            onDismissRequest = { showGiftSheet = false },
            containerColor = DeepVioletSurface,
            contentColor = TextPrimaryWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "إرسال هدية في غرفة اللعب 🎁",
                        style = MaterialTheme.typography.titleLarge,
                        color = BrightGold
                    )
                    Text(
                        text = "رصيدك: ${profile?.coins ?: 5000} 🪙",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondaryLavender
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 340.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    GiftCatalog.definitions.chunked(4).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { gift ->
                                val isVip = gift.tier == GiftTier.VIP
                                val accent = Color(gift.accentColorHex)
                                Surface(
                                    color = if (isVip) Color(0xFF28144D) else CardVioletSurface,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(
                                            width = if (isVip) 1.4.dp else 1.dp,
                                            color = if (isVip) BrightGold.copy(alpha = 0.8f) else CardBorderViolet,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            onSendGift(targetRoom, gift, opponentName)
                                            showGiftSheet = false
                                        }
                                        .testTag("game_gift_option_${gift.key}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Surface(
                                            color = if (isVip) RoyalGold else accent.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = if (isVip) "VIP" else "سريعة",
                                                color = if (isVip) DeepSpaceVoid else TextPrimaryWhite,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        if (gift.artworkRes != null) {
                                            Image(
                                                painter = painterResource(id = gift.artworkRes),
                                                contentDescription = gift.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .border(
                                                        width = 1.dp,
                                                        color = BrightGold.copy(alpha = 0.7f),
                                                        shape = RoundedCornerShape(10.dp)
                                                    )
                                            )
                                        } else {
                                            Text(gift.emoji, fontSize = 26.sp)
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = gift.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextPrimaryWhite,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${gift.coinsPrice} 🪙",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrightGold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                            repeat(4 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }

    // In-Game Quick Room Chat Sheet
    if (showChatSheet) {
        val roomId = activeRoom?.id ?: "room_friends_main"
        var chatInput by remember { mutableStateOf("") }
        val chatListState = rememberLazyListState()
        LaunchedEffect(roomMessages.size) {
            if (roomMessages.isNotEmpty()) {
                chatListState.animateScrollToItem(roomMessages.lastIndex)
            }
        }
        ModalBottomSheet(
            onDismissRequest = { showChatSheet = false },
            containerColor = DeepVioletSurface,
            contentColor = TextPrimaryWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "دردشة الطاولة 💬",
                    style = MaterialTheme.typography.titleLarge,
                    color = BrightGold,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    state = chatListState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(roomMessages, key = { it.id }) { msg ->
                        Surface(
                            color = CardVioletSurface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = msg.senderName,
                                    color = BrightGold,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = msg.text,
                                    color = TextPrimaryWhite,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        placeholder = { Text("أكتب رسالة...") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonViolet,
                            unfocusedBorderColor = CardBorderViolet,
                            focusedTextColor = TextPrimaryWhite,
                            unfocusedTextColor = TextPrimaryWhite
                        ),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (chatInput.isNotBlank()) {
                                onSendRoomMessage(roomId, chatInput)
                                chatInput = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(NeonViolet)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "إرسال", tint = TextPrimaryWhite)
                    }
                }
            }
        }
    }
}

@Composable
private fun FullScreenCasualGameTable(
    gameType: String,
    playerName: String,
    playerAvatar: String,
    opponentName: String,
    localMicMuted: Boolean,
    onToggleMic: () -> Unit,
    onOpenGiftPicker: () -> Unit,
    onRecordMatch: (result: String, points: Long, opponent: String) -> Unit,
    onClose: () -> Unit
) {
    val gameTitle = when (gameType) {
        "dice" -> "غرفة تحدي الزهر 🎲"
        "ludo" -> "غرفة سباق لودو 🏁"
        else -> "غرفة طاولة طرنيب 🃏"
    }

    var myScore by remember(gameType) { mutableIntStateOf(0) }
    var opponentScore by remember(gameType) { mutableIntStateOf(0) }
    var round by remember(gameType) { mutableIntStateOf(1) }
    var statusText by remember(gameType) { mutableStateOf("دورك الآن! ابدأ الجولة") }
    var matchFinished by remember(gameType) { mutableStateOf(false) }

    var myLudoSteps by remember(gameType) { mutableIntStateOf(0) }
    var oppLudoSteps by remember(gameType) { mutableIntStateOf(0) }
    var lastMyRoll by remember(gameType) { mutableIntStateOf(6) }
    var lastOppRoll by remember(gameType) { mutableIntStateOf(4) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF100729), Color(0xFF1A0B42), Color(0xFF0E0522))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 640.dp)
                .align(Alignment.Center)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = TextPrimaryWhite)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SawtnaCrownMicEmblem(size = 36.dp, glowRing = true)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = gameTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = BrightGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.width(48.dp))
            }

            // VS Scoreboard Card
            Surface(
                color = CardVioletSurface.copy(alpha = 0.92f),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.4.dp, BrightGold.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        UserAvatarBadge(opponentName, "avatar_man_1", size = 48.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(opponentName, color = TextPrimaryWhite, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (gameType == "ludo") "$oppLudoSteps / 20" else "$opponentScore نقطة",
                                color = ChessCyanGlow,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Text("VS", color = BrightGold, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("أنت", color = BrightGold, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (gameType == "ludo") "$myLudoSteps / 20" else "$myScore نقطة",
                                color = BrightGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        UserAvatarBadge(playerName, playerAvatar, size = 48.dp, showCrown = true)
                    }
                }
            }

            // Center Full-Screen Arena Surface
            Surface(
                color = Color(0xCC211246),
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 16.dp)
                    .border(1.4.dp, CardBorderViolet, RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (gameType == "ludo") {
                        Text("سباق القلعة الملكية", style = MaterialTheme.typography.titleLarge, color = BrightGold)
                        Spacer(modifier = Modifier.height(18.dp))
                        Text("تقدمك نحو القلعة ($myLudoSteps / 20)", color = TextPrimaryWhite)
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (myLudoSteps / 20f).coerceIn(0f, 1f) },
                            color = EmeraldOnline,
                            trackColor = DeepSpaceVoid,
                            modifier = Modifier.fillMaxWidth().height(16.dp).clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Text("تقدم $opponentName ($oppLudoSteps / 20)", color = TextSecondaryLavender)
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (oppLudoSteps / 20f).coerceIn(0f, 1f) },
                            color = CrimsonDanger,
                            trackColor = DeepSpaceVoid,
                            modifier = Modifier.fillMaxWidth().height(16.dp).clip(CircleShape)
                        )
                    } else {
                        Text(
                            text = "جولة $round / 3",
                            color = BrightGold,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Surface(
                                color = CardVioletSurface,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .size(116.dp)
                                    .border(1.5.dp, ChessCyanGlow, RoundedCornerShape(20.dp))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(if (gameType == "tarneeb") "🃏" else "🎲", fontSize = 36.sp)
                                    Text("$lastOppRoll", color = ChessCyanGlow, fontSize = 24.sp, fontWeight = FontWeight.Black)
                                    Text(opponentName, color = TextSecondaryLavender, fontSize = 11.sp)
                                }
                            }
                            Surface(
                                color = CardVioletSurface,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .size(116.dp)
                                    .border(1.5.dp, BrightGold, RoundedCornerShape(20.dp))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(if (gameType == "tarneeb") "♠️" else "🎲", fontSize = 36.sp)
                                    Text("$lastMyRoll", color = BrightGold, fontSize = 24.sp, fontWeight = FontWeight.Black)
                                    Text("أنت", color = TextPrimaryWhite, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = statusText,
                        color = TextPrimaryWhite,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    if (!matchFinished) {
                        Button(
                            onClick = {
                                if (gameType == "ludo") {
                                    val myRoll = Random.nextInt(1, 7)
                                    val oppRoll = Random.nextInt(1, 7)
                                    lastMyRoll = myRoll
                                    lastOppRoll = oppRoll
                                    myLudoSteps = (myLudoSteps + myRoll).coerceAtMost(20)
                                    oppLudoSteps = (oppLudoSteps + oppRoll).coerceAtMost(20)
                                    statusText = "رميت $myRoll • خصمك رمى $oppRoll"
                                    if (myLudoSteps >= 20 || oppLudoSteps >= 20) {
                                        matchFinished = true
                                        val res = if (myLudoSteps >= oppLudoSteps) "win" else "loss"
                                        val pts = if (res == "win") 200L else 60L
                                        statusText = if (res == "win") "وصلت للقلعة أولاً! فوز 🏆" else "سبقك الخصم للقلعة!"
                                        onRecordMatch(res, pts, opponentName)
                                    }
                                } else {
                                    val myVal = Random.nextInt(2, 13)
                                    val oppVal = Random.nextInt(2, 13)
                                    lastMyRoll = myVal
                                    lastOppRoll = oppVal
                                    myScore += myVal
                                    opponentScore += oppVal
                                    statusText = if (gameType == "tarneeb") "ورقتك: $myVal • ورقة الخصم: $oppVal" else "مجموع نردك: $myVal • الخصم: $oppVal"
                                    if (round >= 3) {
                                        matchFinished = true
                                        val res = when {
                                            myScore > opponentScore -> "win"
                                            myScore == opponentScore -> "draw"
                                            else -> "loss"
                                        }
                                        val pts = when (res) {
                                            "win" -> 150L
                                            "draw" -> 80L
                                            else -> 40L
                                        }
                                        statusText = when (res) {
                                            "win" -> "انتهت الجولات — مبروك الفوز 🏆"
                                            "draw" -> "تعادل متقارب!"
                                            else -> "انتهت الجولات — حظاً أوفر"
                                        }
                                        onRecordMatch(res, pts, opponentName)
                                    } else {
                                        round++
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = DeepSpaceVoid),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.82f)
                                .height(52.dp)
                                .testTag("play_round_button")
                        ) {
                            Icon(Icons.Filled.Casino, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (gameType) {
                                    "ludo" -> "ارمِ النرد وتقدّم"
                                    "tarneeb" -> "العب الورقة الأقوى"
                                    else -> "ارمِ النرد الآن"
                                },
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                myScore = 0
                                opponentScore = 0
                                round = 1
                                myLudoSteps = 0
                                oppLudoSteps = 0
                                matchFinished = false
                                statusText = "جولة جديدة! دورك الآن"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonViolet, contentColor = TextPrimaryWhite),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth(0.82f).height(52.dp)
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = BrightGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("لعب جولة أخرى", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Bottom Full-Screen Bar: Leave | Gift | Mic
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFF211246),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, CardBorderViolet, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onClose() }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "مغادرة", tint = TextPrimaryWhite, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("مغادرة", color = TextPrimaryWhite, fontWeight = FontWeight.Bold)
                    }
                }

                Surface(
                    color = Color(0xFF2A1858),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, RoyalGold.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenGiftPicker() }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = "إرسال هدية", tint = BrightGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إرسال هدية", color = BrightGold, fontWeight = FontWeight.Bold)
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (localMicMuted) CrimsonDanger else NeonViolet)
                        .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                        .clickable { onToggleMic() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (localMicMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = "المايك",
                            tint = TextPrimaryWhite
                        )
                    }
                }
            }
        }
    }
}
