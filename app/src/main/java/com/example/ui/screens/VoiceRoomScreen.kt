package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FriendEntry
import com.example.data.RoomMessage
import com.example.data.UserProfile
import com.example.data.VoiceRoom
import com.example.gifts.ActiveGiftBanner
import com.example.gifts.GiftCatalog
import com.example.gifts.GiftDefinition
import com.example.gifts.GiftOverlayLayer
import com.example.gifts.GiftTabCategory
import com.example.gifts.GiftUserSettings
import com.example.ui.UiState
import com.example.ui.components.UserAvatarBadge
import com.example.ui.components.VoiceRoomGiftDrawer
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardBorderViolet
import com.example.ui.theme.CardVioletSurface
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.DeepVioletSurface
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoseSupportStart
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.TextSecondaryLavender

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceRoomScreen(
    roomsState: UiState<List<VoiceRoom>>,
    selectedRoomId: String,
    messagesState: UiState<List<RoomMessage>>,
    friendsState: UiState<List<FriendEntry>>,
    profileState: UiState<UserProfile?>,
    currentUserId: String,
    localMicMuted: Boolean,
    stageEffectActive: Boolean,
    activeGiftBanner: ActiveGiftBanner?,
    queuedGiftCount: Int,
    giftSettings: GiftUserSettings,
    onBack: () -> Unit,
    onSelectRoom: (String) -> Unit,
    onToggleMic: () -> Unit,
    onToggleMuteAll: (VoiceRoom) -> Unit,
    onToggleSeat: (VoiceRoom, Int) -> Unit,
    onToggleSeatLock: (VoiceRoom, Int) -> Unit,
    onClearSeat: (VoiceRoom, Int) -> Unit,
    onSendMessage: (String, String) -> Unit,
    onSendGift: (VoiceRoom, GiftDefinition, String) -> Unit,
    onPreviewGift: (GiftDefinition, String) -> Unit,
    onClaimBonusCoins: () -> Unit,
    onToggleMuteSfx: (Boolean) -> Unit,
    onToggleReduceEffects: (Boolean) -> Unit,
    onSaveOwnerSettings: (
        room: VoiceRoom,
        title: String,
        subtitle: String,
        announcement: String,
        visibility: String,
        muteAll: Boolean,
        seatsLocked: Boolean,
        activeMicCount: Long,
        chatEnabled: Boolean,
        giftsEnabled: Boolean,
        showJoinLeaveAlerts: Boolean,
        moderatorNames: List<String>,
        adminSharePercent: Long,
        recipientSharePercent: Long,
        ownerSharePercent: Long,
        onSaved: () -> Unit
    ) -> Unit,
    onClaimOwnerEarnings: (VoiceRoom) -> Unit,
    onInviteFriendToRoom: (FriendEntry, VoiceRoom) -> Unit,
    onCreateRoom: (String, String) -> Unit
) {
    val rooms = (roomsState as? UiState.Success)?.data.orEmpty()
    val activeRoom = rooms.firstOrNull { it.id == selectedRoomId } ?: rooms.firstOrNull()
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val friends = (friendsState as? UiState.Success)?.data?.filter { it.status == "friend" }.orEmpty()
    val profile = (profileState as? UiState.Success)?.data

    val isRoomOwner = activeRoom != null && (activeRoom.hostId == currentUserId || activeRoom.hostId.isBlank())

    var showGiftDrawer by remember { mutableStateOf(true) }
    var showOwnerSettings by remember { mutableStateOf(false) }
    var showInviteDialog by remember { mutableStateOf(false) }
    var showRoomSwitcher by remember { mutableStateOf(false) }
    var showCreateRoomDialog by remember { mutableStateOf(false) }
    var showEmojiBar by remember { mutableStateOf(false) }
    var messageText by remember { mutableStateOf("") }

    var selectedGiftTab by remember { mutableStateOf(GiftTabCategory.MY_GIFTS) }
    var selectedGift by remember { mutableStateOf(GiftCatalog.findByKey("car")) }
    var selectedRecipient by remember(activeRoom?.id) {
        mutableStateOf(activeRoom?.hostName ?: "أبو علي")
    }

    val seatNamesNormalized = remember(activeRoom?.seatNames, activeRoom?.hostName) {
        val raw = activeRoom?.seatNames ?: listOf(activeRoom?.hostName ?: "أبو علي", "سارة", "محمد", "", "", "", "")
        (0 until 7).map { idx ->
            val v = raw.getOrNull(idx).orEmpty()
            if (idx == 0 && v.isBlank()) activeRoom?.hostName ?: "أبو علي" else v
        }
    }
    val recipientsList = remember(seatNamesNormalized, activeRoom?.hostName) {
        seatNamesNormalized.filter { it.isNotBlank() }.ifEmpty { listOf(activeRoom?.hostName ?: "أبو علي") }.distinct()
    }
    val occupiedSpeakersCount = remember(seatNamesNormalized) {
        seatNamesNormalized.count { it.isNotBlank() }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val bokehTransition = rememberInfiniteTransition(label = "roomBokeh")
    val glowPulse by bokehTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "hostHalo"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0A0318),
                        Color(0xFF160730),
                        Color(0xFF100424)
                    )
                )
            )
    ) {
        // Subtle cosmic starry bokeh matching the mockup backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stars = listOf(
                Triple(0.12f, 0.08f, 3f),
                Triple(0.28f, 0.14f, 5f),
                Triple(0.76f, 0.10f, 4f),
                Triple(0.91f, 0.22f, 6f),
                Triple(0.08f, 0.34f, 4f),
                Triple(0.84f, 0.42f, 3.5f),
                Triple(0.48f, 0.28f, 4.5f),
                Triple(0.64f, 0.19f, 3f)
            )
            stars.forEachIndexed { idx, (xf, yf, r) ->
                drawCircle(
                    color = if (idx % 2 == 0) BrightGold.copy(alpha = 0.26f) else NeonViolet.copy(alpha = 0.24f),
                    radius = r,
                    center = Offset(size.width * xf, size.height * yf)
                )
            }
            if (stageEffectActive) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(NeonViolet.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.22f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.5f, size.height * 0.22f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = 680.dp)
                .align(Alignment.Center)
        ) {
            // 1. Top Header Bar: Crown Settings + Count | Title + Waveform + Subtitle | مغادرة
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // RTL Start (Visual Right): Golden Crown Owner Settings + Listener Count Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF281709))
                            .border(1.5.dp, BrightGold, CircleShape)
                            .clickable { showOwnerSettings = true }
                            .testTag("room_owner_crown_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👑", fontSize = 19.sp)
                    }
                    Surface(
                        color = Color(0xFF1D0D3B),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .border(1.dp, CardBorderViolet, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showRoomSwitcher = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Groups,
                                contentDescription = "المستمعون",
                                tint = TextPrimaryWhite,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${activeRoom?.listenersCount ?: 12}",
                                color = TextPrimaryWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // Center: Title + Gold Waveform + Subtitle
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showRoomSwitcher = true }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = activeRoom?.title ?: "غرفة صوتنا",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimaryWhite,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        GoldWaveformMiniBars()
                    }
                    Text(
                        text = "${activeRoom?.subtitle ?: "أهلاً وسهلاً بكم"} 💜",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondaryLavender,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // RTL End (Visual Left): Exit Room Pill (مغادرة)
                Surface(
                    color = Color(0xFF1D0D3B),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .border(1.dp, CardBorderViolet, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onBack() }
                        .testTag("room_back_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "مغادرة",
                            tint = Color(0xFFD946EF),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "مغادرة",
                            color = TextPrimaryWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // 2. Status & Control Pills Row: مباشر الآن | المتحدثين (N) | مشرف | كتم الكل
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusActionPill(
                    modifier = Modifier.weight(1f),
                    onClick = { showRoomSwitcher = true }
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(EmeraldOnline)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("مباشر الآن", color = TextPrimaryWhite, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                }

                StatusActionPill(
                    modifier = Modifier.weight(1.15f),
                    onClick = { activeRoom?.let { showOwnerSettings = true } }
                ) {
                    Icon(Icons.Filled.Groups, contentDescription = null, tint = NeonViolet, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("المتحدثين ($occupiedSpeakersCount)", color = TextPrimaryWhite, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                }

                StatusActionPill(
                    modifier = Modifier.weight(0.82f),
                    onClick = { showOwnerSettings = true },
                    testTag = "room_moderator_settings_pill"
                ) {
                    Icon(Icons.Filled.StarBorder, contentDescription = null, tint = BrightGold, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("مشرف", color = TextPrimaryWhite, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                }

                val isAllMuted = (activeRoom?.muteAll == true) || localMicMuted
                StatusActionPill(
                    modifier = Modifier.weight(0.95f),
                    highlighted = isAllMuted,
                    onClick = {
                        if (activeRoom != null) onToggleMuteAll(activeRoom) else onToggleMic()
                    },
                    testTag = "room_mute_all_pill"
                ) {
                    Icon(
                        imageVector = if (isAllMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                        contentDescription = null,
                        tint = if (isAllMuted) CrimsonDanger else TextPrimaryWhite,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("كتم الكل", color = TextPrimaryWhite, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 3. 8-Slot Mic Grid (2 rows x 4 columns)
            val activeMics = (activeRoom?.activeMicCount ?: 7L).toInt().coerceIn(4, 7)
            val lockedSeats = activeRoom?.lockedSeats.orEmpty()
            val allLocked = activeRoom?.seatsLocked == true

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Row 1: Host (0), Seat 1, Seat 2, Invite Friend (+)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Top
                ) {
                    // Slot 0: Host / Owner
                    VoiceMicGridSlot(
                        name = seatNamesNormalized[0],
                        isOwnerSlot = true,
                        isOccupied = true,
                        isMuted = (activeRoom?.muteAll == true) || (activeRoom?.hostMicMuted == true),
                        isLocked = false,
                        isModerator = true,
                        haloAlpha = glowPulse,
                        onClick = { activeRoom?.let { onToggleSeat(it, 0) } },
                        modifier = Modifier.weight(1f).testTag("speaker_seat_0")
                    )

                    // Slot 1
                    VoiceMicGridSlot(
                        name = seatNamesNormalized[1].ifBlank { "مفتاح 2" },
                        isOwnerSlot = false,
                        isOccupied = seatNamesNormalized[1].isNotBlank(),
                        isMuted = activeRoom?.muteAll == true,
                        isLocked = allLocked || 1 in lockedSeats,
                        isModerator = seatNamesNormalized[1] in (activeRoom?.moderatorNames.orEmpty()),
                        haloAlpha = 1f,
                        onClick = { activeRoom?.let { onToggleSeat(it, 1) } },
                        modifier = Modifier.weight(1f).testTag("speaker_seat_1")
                    )

                    // Slot 2
                    VoiceMicGridSlot(
                        name = seatNamesNormalized[2].ifBlank { "مفتاح 3" },
                        isOwnerSlot = false,
                        isOccupied = seatNamesNormalized[2].isNotBlank(),
                        isMuted = activeRoom?.muteAll == true,
                        isLocked = allLocked || 2 in lockedSeats,
                        isModerator = seatNamesNormalized[2] in (activeRoom?.moderatorNames.orEmpty()),
                        haloAlpha = 1f,
                        onClick = { activeRoom?.let { onToggleSeat(it, 2) } },
                        modifier = Modifier.weight(1f).testTag("speaker_seat_2")
                    )

                    // Slot 3: Invite Friend (+)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showInviteDialog = true }
                            .padding(vertical = 4.dp)
                            .testTag("room_invite_friends_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF15092B))
                                .border(1.2.dp, CardBorderViolet.copy(alpha = 0.7f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "دعوة صديق",
                                tint = TextPrimaryWhite,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "دعوة صديق",
                            color = TextSecondaryLavender,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }

                // Row 2: Seats 3, 4, 5, 6 -> labeled مفتاح 4 .. مفتاح 7 when vacant
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Top
                ) {
                    (3..6).forEach { seatIdx ->
                        val seatOccupant = seatNamesNormalized[seatIdx]
                        val slotDisabledByCount = seatIdx >= activeMics
                        val slotLocked = slotDisabledByCount || allLocked || seatIdx in lockedSeats
                        VoiceMicGridSlot(
                            name = seatOccupant.ifBlank { "مفتاح ${seatIdx + 1}" },
                            isOwnerSlot = false,
                            isOccupied = seatOccupant.isNotBlank(),
                            isMuted = (activeRoom?.muteAll == true) || (seatIdx == 4 && localMicMuted),
                            isLocked = slotLocked,
                            isModerator = seatOccupant in (activeRoom?.moderatorNames.orEmpty()),
                            haloAlpha = 1f,
                            onClick = {
                                if (!slotDisabledByCount) {
                                    activeRoom?.let { onToggleSeat(it, seatIdx) }
                                } else {
                                    showOwnerSettings = true
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("speaker_seat_$seatIdx")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 4. Announcement Megaphone Pill
            Surface(
                color = Color(0xFF1D0D3B).copy(alpha = 0.92f),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .border(
                        width = 1.1.dp,
                        brush = Brush.horizontalGradient(listOf(NeonViolet.copy(alpha = 0.7f), BrightGold.copy(alpha = 0.4f))),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { if (isRoomOwner) showOwnerSettings = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Campaign,
                        contentDescription = null,
                        tint = BrightGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = activeRoom?.announcement ?: "مرحباً بكم في غرفة صوتنا، استمتعوا بالجلسة مع أصدقائكم",
                        color = TextPrimaryWhite,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 5. Event & Chat Feed Pills
            val filteredMessages = remember(messages, activeRoom?.showJoinLeaveAlerts) {
                if (activeRoom?.showJoinLeaveAlerts == false) {
                    messages.filter { it.messageType != "system" }
                } else {
                    messages
                }
            }
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(filteredMessages, key = { it.id }) { msg ->
                    RoomFeedPillRow(msg = msg)
                }
            }

            // 6. Bottom Gift Drawer OR Collapsed Chat / Room Control Dock
            AnimatedVisibility(
                visible = showGiftDrawer,
                enter = slideInVertically(initialOffsetY = { it / 2 }),
                exit = slideOutVertically(targetOffsetY = { it / 2 })
            ) {
                if (activeRoom != null) {
                    VoiceRoomGiftDrawer(
                        room = activeRoom,
                        coinsBalance = profile?.coins ?: 1250L,
                        selectedTab = selectedGiftTab,
                        selectedGift = selectedGift,
                        selectedRecipient = selectedRecipient,
                        recipients = recipientsList,
                        onSelectTab = { tab ->
                            selectedGiftTab = tab
                            val firstInTab = GiftCatalog.forTab(tab).firstOrNull()
                            if (firstInTab != null) selectedGift = firstInTab
                        },
                        onSelectGift = { selectedGift = it },
                        onSelectRecipient = { selectedRecipient = it },
                        onTopUpCoins = onClaimBonusCoins,
                        onPreviewGift = { onPreviewGift(selectedGift, selectedRecipient) },
                        onSendGift = { onSendGift(activeRoom, selectedGift, selectedRecipient) },
                        onClose = { showGiftDrawer = false }
                    )
                }
            }

            if (!showGiftDrawer) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF14082C))
                        .border(1.dp, CardBorderViolet.copy(alpha = 0.55f), RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    // Pull-up handle to re-open Gift Drawer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            color = Color(0xFF27144D),
                            shape = CircleShape,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { showGiftDrawer = true }
                                .testTag("room_gift_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.KeyboardArrowUp, contentDescription = null, tint = BrightGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = RoseSupportStart, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("الهدايا", color = BrightGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    AnimatedVisibility(visible = showEmojiBar) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listOf("😊", "💜", "🔥", "👑", "🌹", "🚗", "🎉", "👏").forEach { emoji ->
                                Text(
                                    text = emoji,
                                    fontSize = 20.sp,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { messageText += emoji }
                                        .padding(4.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { showOwnerSettings = true },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(CardVioletSurface)
                                .testTag("room_settings_bar_button")
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = "إعدادات المالك", tint = BrightGold)
                        }

                        IconButton(
                            onClick = onToggleMic,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(CardVioletSurface)
                                .testTag("room_mic_button")
                        ) {
                            Icon(
                                imageVector = if (localMicMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                contentDescription = "المايك",
                                tint = if (localMicMuted) CrimsonDanger else EmeraldOnline
                            )
                        }

                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            enabled = activeRoom?.chatEnabled != false || isRoomOwner,
                            placeholder = {
                                Text(
                                    text = if (activeRoom?.chatEnabled == false && !isRoomOwner) "الدردشة مقفلة" else stringResource(R.string.write_message_hint),
                                    color = TextSecondaryLavender.copy(alpha = 0.65f),
                                    fontSize = 12.sp
                                )
                            },
                            singleLine = true,
                            trailingIcon = {
                                IconButton(onClick = { showEmojiBar = !showEmojiBar }) {
                                    Icon(Icons.Filled.EmojiEmotions, contentDescription = "إيموجي", tint = BrightGold)
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonViolet,
                                unfocusedBorderColor = CardBorderViolet,
                                focusedTextColor = TextPrimaryWhite,
                                unfocusedTextColor = TextPrimaryWhite,
                                focusedContainerColor = DeepVioletSurface,
                                unfocusedContainerColor = DeepVioletSurface
                            ),
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("room_chat_input")
                        )

                        Surface(
                            color = NeonViolet,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .clickable {
                                    val roomId = activeRoom?.id ?: "room_friends_main"
                                    if (messageText.isNotBlank()) {
                                        onSendMessage(roomId, messageText)
                                        messageText = ""
                                    }
                                }
                                .testTag("room_send_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "إرسال", tint = TextPrimaryWhite, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        // Transparent Touch-Pass-Through Gift Overlay Layer (plays Car Video & VIP effects!)
        GiftOverlayLayer(
            activeGift = activeGiftBanner,
            queuedCount = queuedGiftCount,
            settings = giftSettings,
            modifier = Modifier.fillMaxSize()
        )
    }

    // Complete Room Owner Settings Sheet
    if (showOwnerSettings && activeRoom != null) {
        RoomOwnerSettingsSheet(
            room = activeRoom,
            isOwner = isRoomOwner,
            giftSettings = giftSettings,
            onToggleMuteSfx = onToggleMuteSfx,
            onToggleReduceEffects = onToggleReduceEffects,
            onToggleSeatLock = { seatIdx -> onToggleSeatLock(activeRoom, seatIdx) },
            onClearSeat = { seatIdx -> onClearSeat(activeRoom, seatIdx) },
            onClaimOwnerEarnings = { onClaimOwnerEarnings(activeRoom) },
            onSaveSettings = { t, sub, ann, vis, mAll, sLocked, micCount, cEn, gEn, jAlerts, mods, aPct, rPct, oPct ->
                onSaveOwnerSettings(
                    activeRoom, t, sub, ann, vis, mAll, sLocked, micCount, cEn, gEn, jAlerts, mods, aPct, rPct, oPct
                ) {
                    showOwnerSettings = false
                }
            },
            onDismiss = { showOwnerSettings = false }
        )
    }

    // Room Switcher / Create Room Sheet
    if (showRoomSwitcher) {
        ModalBottomSheet(
            onDismissRequest = { showRoomSwitcher = false },
            containerColor = DeepVioletSurface,
            contentColor = TextPrimaryWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("الغرف الصوتية المتاحة", style = MaterialTheme.typography.titleLarge, color = TextPrimaryWhite)
                    Button(
                        onClick = {
                            showRoomSwitcher = false
                            showCreateRoomDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = DeepSpaceVoid)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إنشاء غرفة", fontWeight = FontWeight.Bold)
                    }
                }
                rooms.forEach { room ->
                    Surface(
                        color = if (room.id == activeRoom?.id) ElectricPurple.copy(alpha = 0.35f) else CardVioletSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSelectRoom(room.id)
                                showRoomSwitcher = false
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(room.title, style = MaterialTheme.typography.titleMedium, color = TextPrimaryWhite)
                                Text("المالك: ${room.hostName}", style = MaterialTheme.typography.bodyMedium, color = TextSecondaryLavender)
                            }
                            Text("🎧 ${room.listenersCount}", color = EmeraldOnline, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Create Room Dialog
    if (showCreateRoomDialog) {
        var newTitle by remember { mutableStateOf("") }
        var newSubtitle by remember { mutableStateOf("أهلاً وسهلاً بكم") }
        AlertDialog(
            onDismissRequest = { showCreateRoomDialog = false },
            containerColor = DeepVioletSurface,
            title = { Text("إنشاء غرفة صوتية جديدة", color = TextPrimaryWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("اسم الغرفة") }, singleLine = true)
                    OutlinedTextField(value = newSubtitle, onValueChange = { newSubtitle = it }, label = { Text("رسالة الترحيب") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTitle.isNotBlank()) {
                            onCreateRoom(newTitle, newSubtitle)
                            showCreateRoomDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = DeepSpaceVoid)
                ) { Text("إنشاء الآن", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateRoomDialog = false }) { Text("إلغاء", color = TextSecondaryLavender) }
            }
        )
    }

    // Invite Friends Dialog
    if (showInviteDialog && activeRoom != null) {
        AlertDialog(
            onDismissRequest = { showInviteDialog = false },
            containerColor = DeepVioletSurface,
            title = { Text("دعوة صديق للغرفة", color = TextPrimaryWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (friends.isEmpty()) {
                        Text("أضف أصدقاء أولاً من تبويب الأصدقاء.", color = TextSecondaryLavender)
                    } else {
                        friends.forEach { friend ->
                            Surface(
                                color = CardVioletSurface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onInviteFriendToRoom(friend, activeRoom)
                                        showInviteDialog = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        UserAvatarBadge(friend.displayName, friend.avatarKey, size = 36.dp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(friend.displayName, color = TextPrimaryWhite)
                                    }
                                    Text("دعوة", color = BrightGold, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showInviteDialog = false }) { Text("إغلاق", color = TextSecondaryLavender) }
            }
        )
    }
}

@Composable
private fun GoldWaveformMiniBars() {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
        listOf(7, 13, 18, 11, 15, 8).forEach { h ->
            Box(
                modifier = Modifier
                    .width(2.4.dp)
                    .height(h.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Brush.verticalGradient(listOf(BrightGold, AmberGlow)))
            )
        }
    }
}

@Composable
private fun StatusActionPill(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: () -> Unit,
    testTag: String? = null,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    Surface(
        color = if (highlighted) Color(0xFF33143F) else Color(0xFF190A36),
        shape = RoundedCornerShape(18.dp),
        modifier = (if (testTag != null) modifier.testTag(testTag) else modifier)
            .border(
                1.dp,
                if (highlighted) CrimsonDanger.copy(alpha = 0.7f) else CardBorderViolet.copy(alpha = 0.7f),
                RoundedCornerShape(18.dp)
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content
        )
    }
}

@Composable
private fun VoiceMicGridSlot(
    name: String,
    isOwnerSlot: Boolean,
    isOccupied: Boolean,
    isMuted: Boolean,
    isLocked: Boolean,
    isModerator: Boolean,
    haloAlpha: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 2.dp, vertical = 2.dp)
    ) {
        Box(contentAlignment = Alignment.TopCenter) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(top = if (isOwnerSlot) 10.dp else 4.dp)
                    .size(if (isOwnerSlot) 62.dp else 56.dp)
            ) {
                // Soft golden outer halo for Room Owner
                if (isOwnerSlot) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(
                                    BrightGold.copy(alpha = 0.36f * haloAlpha),
                                    AmberGlow.copy(alpha = 0.12f),
                                    Color.Transparent
                                )
                            ),
                            radius = size.minDimension * 0.62f
                        )
                    }
                }
                // Dashed or glowing solid ring matching screenshot
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = if (isOwnerSlot) {
                        Stroke(width = 2.4.dp.toPx())
                    } else {
                        Stroke(
                            width = 1.6.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 6f), 0f)
                        )
                    }
                    drawCircle(
                        color = if (isOwnerSlot) BrightGold else RoyalGold.copy(alpha = if (isOccupied) 0.9f else 0.65f),
                        radius = size.minDimension * 0.45f,
                        style = stroke
                    )
                    drawCircle(
                        color = Color(0xFF170933).copy(alpha = 0.92f),
                        radius = size.minDimension * 0.43f
                    )
                }
                Icon(
                    imageVector = when {
                        isLocked && !isOccupied -> Icons.Filled.Lock
                        isMuted -> Icons.Filled.MicOff
                        else -> Icons.Filled.Mic
                    },
                    contentDescription = name,
                    tint = when {
                        isLocked && !isOccupied -> TextSecondaryLavender
                        isMuted -> CrimsonDanger
                        else -> BrightGold
                    },
                    modifier = Modifier.size(if (isOwnerSlot) 28.dp else 24.dp)
                )
            }
            if (isOwnerSlot) {
                Text(
                    text = "👑",
                    fontSize = 18.sp,
                    modifier = Modifier.offset(y = (-2).dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        if (isOccupied) {
            Surface(
                color = if (isOwnerSlot) Color(0xFF32135E) else Color(0xFF210E44),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .border(
                        1.dp,
                        if (isOwnerSlot) NeonViolet else CardBorderViolet.copy(alpha = 0.8f),
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isOwnerSlot || isModerator) {
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .clip(CircleShape)
                                .background(NeonViolet),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = TextPrimaryWhite, modifier = Modifier.size(9.dp))
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = name,
                        color = TextPrimaryWhite,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            Text(
                text = name,
                color = TextSecondaryLavender,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RoomFeedPillRow(msg: RoomMessage) {
    val isSystem = msg.messageType == "system"
    val isGift = msg.messageType == "gift"
    Surface(
        color = if (isGift) Color(0xFF2B1348).copy(alpha = 0.9f) else Color(0xFF170A31).copy(alpha = 0.88f),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = when {
                    isGift -> BrightGold.copy(alpha = 0.65f)
                    else -> CardBorderViolet.copy(alpha = 0.45f)
                },
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSystem) {
                Icon(
                    imageVector = Icons.Filled.Campaign,
                    contentDescription = null,
                    tint = NeonViolet,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                UserAvatarBadge(
                    name = msg.senderName,
                    avatarKey = msg.senderAvatar,
                    size = 28.dp,
                    showCrown = msg.senderCrown
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isSystem) msg.text else "${msg.senderName}: ${msg.text}",
                color = if (isGift) BrightGold else TextSecondaryLavender,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
