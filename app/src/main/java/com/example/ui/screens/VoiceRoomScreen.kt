package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.gifts.GiftTier
import com.example.gifts.GiftUserSettings
import com.example.ui.UiState
import com.example.ui.components.SawtnaCrownMicEmblem
import com.example.ui.components.UserAvatarBadge
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardBorderViolet
import com.example.ui.theme.CardVioletSurface
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.DeepVioletSurface
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlowingMagenta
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
    localMicMuted: Boolean,
    stageEffectActive: Boolean,
    activeGiftBanner: ActiveGiftBanner?,
    queuedGiftCount: Int,
    giftSettings: GiftUserSettings,
    onBack: () -> Unit,
    onSelectRoom: (String) -> Unit,
    onToggleMic: () -> Unit,
    onToggleSeat: (VoiceRoom, Int) -> Unit,
    onSendMessage: (String, String) -> Unit,
    onSendGift: (VoiceRoom, GiftDefinition, String) -> Unit,
    onToggleMuteSfx: (Boolean) -> Unit,
    onToggleReduceEffects: (Boolean) -> Unit,
    onTriggerEffects: () -> Unit,
    onInviteFriendToRoom: (FriendEntry, VoiceRoom) -> Unit,
    onCreateRoom: (String, String) -> Unit
) {
    val rooms = (roomsState as? UiState.Success)?.data.orEmpty()
    val activeRoom = rooms.firstOrNull { it.id == selectedRoomId } ?: rooms.firstOrNull()
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val friends = (friendsState as? UiState.Success)?.data?.filter { it.status == "friend" }.orEmpty()
    val profile = (profileState as? UiState.Success)?.data

    var messageText by remember { mutableStateOf("") }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showInviteDialog by remember { mutableStateOf(false) }
    var showRoomSwitcher by remember { mutableStateOf(false) }
    var showCreateRoomDialog by remember { mutableStateOf(false) }
    var showEmojiBar by remember { mutableStateOf(false) }
    var selectedRecipient by remember(activeRoom?.id) {
        mutableStateOf(activeRoom?.hostName ?: "أسد العرب")
    }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val stageGlow = rememberInfiniteTransition(label = "stageGlow")
    val spotlightAlpha by stageGlow.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "spotlight"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = 700.dp)
                .align(Alignment.Center)
        ) {
            // 1. Stage Header + 5-Seat Neon Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(238.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_stage_bg_1796838342501),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(if (stageEffectActive) spotlightAlpha else 0.72f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x990C051F),
                                    Color(0x66190B3D),
                                    DeepSpaceVoid
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("room_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "رجوع",
                                    tint = TextPrimaryWhite
                                )
                            }
                            Surface(
                                color = CardVioletSurface.copy(alpha = 0.8f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.border(1.dp, CardBorderViolet, RoundedCornerShape(16.dp))
                            ) {
                                Text(
                                    text = "👥 ${(activeRoom?.listenersCount ?: 112) + 16}",
                                    color = TextPrimaryWhite,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showRoomSwitcher = true }
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "👑 ${activeRoom?.title ?: "غرفة الأصدقاء"}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimaryWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${activeRoom?.subtitle ?: "أهلاً وسهلاً بكم"} 💜",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondaryLavender
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = CardVioletSurface.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .border(1.dp, RoyalGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                    .clickable { showRoomSwitcher = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = BrightGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Lv.${activeRoom?.level ?: 5}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrightGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onToggleMuteSfx(!giftSettings.muteSfx) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("room_mute_sfx_button")
                            ) {
                                Icon(
                                    imageVector = if (giftSettings.muteSfx) {
                                        Icons.AutoMirrored.Filled.VolumeOff
                                    } else {
                                        Icons.AutoMirrored.Filled.VolumeUp
                                    },
                                    contentDescription = if (giftSettings.muteSfx) {
                                        "تفعيل صوت الهدايا"
                                    } else {
                                        "كتم صوت الهدايا"
                                    },
                                    tint = if (giftSettings.muteSfx) TextSecondaryLavender else BrightGold
                                )
                            }
                            IconButton(
                                onClick = { showRoomSwitcher = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("room_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MoreVert,
                                    contentDescription = "تبديل أو إنشاء غرفة",
                                    tint = TextPrimaryWhite
                                )
                            }
                        }
                    }

                    // 5-Seat Neon Stage
                    val seats = remember(activeRoom?.seatNames) {
                        val raw = activeRoom?.seatNames ?: listOf("محمود", "علي", "أسد العرب", "سارة", "أحمد")
                        (0 until 5).map { idx -> raw.getOrNull(idx).orEmpty() }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        seats.forEachIndexed { idx, seatName ->
                            val isHostSeat = idx == 2
                            val isMuted = if (isHostSeat) (activeRoom?.hostMicMuted ?: false) else (idx == 0 || idx == 4) && localMicMuted
                            SpeakerPedestalSeat(
                                name = seatName.ifBlank { "مقعد ${idx + 1}" },
                                isOccupied = seatName.isNotBlank(),
                                isHost = isHostSeat,
                                isMuted = isMuted,
                                onClick = {
                                    activeRoom?.let { onToggleSeat(it, idx) }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("speaker_seat_$idx")
                            )
                        }
                    }
                }
            }

            // 2. Invite Friends + Listeners Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = NeonViolet,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { showInviteDialog = true }
                        .testTag("room_invite_friends_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PersonAdd,
                            contentDescription = null,
                            tint = TextPrimaryWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.invite_friends),
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimaryWhite,
                            fontSize = 12.sp
                        )
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy((-6).dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                ) {
                    val listenerAvatars = listOf(
                        "s" to "avatar_woman_1",
                        "r" to "avatar_rose",
                        "l" to "avatar_lion",
                        "a" to "avatar_man_1",
                        "n" to "avatar_woman_2"
                    )
                    items(listenerAvatars) { (label, key) ->
                        UserAvatarBadge(name = label, avatarKey = key, size = 34.dp)
                    }
                }

                Surface(
                    color = CardVioletSurface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.border(1.dp, CardBorderViolet, RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Headphones,
                            contentDescription = null,
                            tint = TextSecondaryLavender,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${activeRoom?.listenersCount ?: 112}",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimaryWhite,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // 3. Highlighted Golden Gift Support Banner + Live Chat Feed
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Golden Support Banner (matches Image 2!)
                    val giftSender = activeRoom?.lastGiftSender ?: "أحمد"
                    val giftName = activeRoom?.lastGiftName ?: "وردة"
                    val giftReceiver = activeRoom?.lastGiftReceiver ?: (activeRoom?.hostName ?: "أسد العرب")
                    Surface(
                        color = Color(0xFF281915).copy(alpha = 0.9f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.2.dp,
                                Brush.horizontalGradient(listOf(BrightGold, AmberGlow, NeonViolet)),
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { showGiftSheet = true }
                            .testTag("room_gift_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🎁", fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.send_support),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BrightGold
                                    )
                                    Text(
                                        text = "$giftSender أرسل $giftName لـ $giftReceiver",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimaryWhite
                                    )
                                }
                            }
                            Text("🌹", fontSize = 24.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            RoomMessageRow(msg = msg)
                        }
                    }
                }
            }

            // 4. Quick Emoji Strip (if opened)
            AnimatedVisibility(visible = showEmojiBar) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepVioletSurface)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("😊", "💜", "🔥", "👑", "🌹", "🎉", "👏", "😂").forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 22.sp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { messageText += emoji }
                                .padding(6.dp)
                        )
                    }
                }
            }

            // 5. Action Buttons + Chat Input Row (Gift, Support, Effects, Mic, Input, Send)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF150A30).copy(alpha = 0.94f))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoomActionChip(
                        label = stringResource(R.string.gift_label),
                        icon = Icons.Filled.CardGiftcard,
                        tint = RoseSupportStart,
                        onClick = { showGiftSheet = true },
                        modifier = Modifier.testTag("room_gift_button")
                    )
                    RoomActionChip(
                        label = stringResource(R.string.support_label),
                        icon = Icons.Filled.Favorite,
                        tint = GlowingMagenta,
                        onClick = {
                            activeRoom?.let { room ->
                                onSendGift(room, GiftCatalog.findByKey("rose"), room.hostName)
                            }
                        },
                        modifier = Modifier.testTag("room_support_button")
                    )
                    RoomActionChip(
                        label = stringResource(R.string.effects_label),
                        icon = Icons.Filled.EmojiEvents,
                        tint = BrightGold,
                        onClick = onTriggerEffects,
                        modifier = Modifier.testTag("room_effects_button")
                    )
                    RoomActionChip(
                        label = stringResource(R.string.mic_label),
                        icon = if (localMicMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                        tint = if (localMicMuted) CrimsonDanger else EmeraldOnline,
                        onClick = onToggleMic,
                        modifier = Modifier.testTag("room_mic_button")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.write_message_hint),
                                color = TextSecondaryLavender.copy(alpha = 0.65f),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(onClick = { showEmojiBar = !showEmojiBar }) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEmotions,
                                    contentDescription = "إيموجي",
                                    tint = BrightGold
                                )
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
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("room_chat_input")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = NeonViolet,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(50.dp)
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
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "إرسال",
                                tint = TextPrimaryWhite
                            )
                        }
                    }
                }
            }
        }

        // Transparent Touch-Pass-Through Gift Overlay Layer rendered above the Voice Room
        GiftOverlayLayer(
            activeGift = activeGiftBanner,
            queuedCount = queuedGiftCount,
            settings = giftSettings,
            modifier = Modifier.fillMaxSize()
        )
    }

    // Gift Picker Bottom Sheet
    if (showGiftSheet && activeRoom != null) {
        val seats = activeRoom.seatNames.filter { it.isNotBlank() }.ifEmpty { listOf(activeRoom.hostName) }
        ModalBottomSheet(
            onDismissRequest = { showGiftSheet = false },
            containerColor = DeepVioletSurface,
            contentColor = TextPrimaryWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "إرسال هدية داخل الغرفة 🎁",
                        style = MaterialTheme.typography.titleLarge,
                        color = BrightGold
                    )
                    Text(
                        text = "رصيدك: ${profile?.coins ?: 5000} 🪙",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondaryLavender
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "اضغط على «دعم» للإرسال السريع وتكوين عدّاد x2, x3, x10",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondaryLavender.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "اختر المستلم:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryLavender
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(seats) { recipient ->
                        val isSelected = selectedRecipient == recipient
                        Surface(
                            color = if (isSelected) NeonViolet else CardVioletSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedRecipient = recipient }
                        ) {
                            Text(
                                text = recipient,
                                color = TextPrimaryWhite,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 310.dp)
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
                                            onSendGift(activeRoom, gift, selectedRecipient)
                                            showGiftSheet = false
                                        }
                                        .testTag("gift_option_${gift.key}")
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
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = CardBorderViolet.copy(alpha = 0.45f))
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "كتم الصوت",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimaryWhite
                        )
                        Switch(
                            checked = giftSettings.muteSfx,
                            onCheckedChange = onToggleMuteSfx,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DeepSpaceVoid,
                                checkedTrackColor = RoyalGold
                            ),
                            modifier = Modifier.testTag("sheet_mute_sfx_switch")
                        )
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "تقليل المؤثرات",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimaryWhite
                        )
                        Switch(
                            checked = giftSettings.reduceEffects,
                            onCheckedChange = onToggleReduceEffects,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DeepSpaceVoid,
                                checkedTrackColor = RoyalGold
                            ),
                            modifier = Modifier.testTag("sheet_reduce_effects_switch")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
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
                    Text(
                        text = "الغرف الصوتية المتاحة",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimaryWhite
                    )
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
                                Text("المضيف: ${room.hostName}", style = MaterialTheme.typography.bodyMedium, color = TextSecondaryLavender)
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
        var newSubtitle by remember { mutableStateOf("أهلاً وسهلاً بالجميع") }
        AlertDialog(
            onDismissRequest = { showCreateRoomDialog = false },
            containerColor = DeepVioletSurface,
            title = { Text("إنشاء غرفة صوتية جديدة", color = TextPrimaryWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("اسم الغرفة") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newSubtitle,
                        onValueChange = { newSubtitle = it },
                        label = { Text("رسالة الترحيب") },
                        singleLine = true
                    )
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
                ) {
                    Text("إنشاء الآن", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateRoomDialog = false }) {
                    Text("إلغاء", color = TextSecondaryLavender)
                }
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
                TextButton(onClick = { showInviteDialog = false }) {
                    Text("إغلاق", color = TextSecondaryLavender)
                }
            }
        )
    }
}

@Composable
private fun SpeakerPedestalSeat(
    name: String,
    isOccupied: Boolean,
    isHost: Boolean,
    isMuted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 2.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isHost) {
                SawtnaCrownMicEmblem(size = 64.dp, glowRing = true)
            } else {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            if (isOccupied) CardVioletSurface else CardVioletSurface.copy(alpha = 0.45f)
                        )
                        .border(
                            width = 1.8.dp,
                            color = if (isOccupied) NeonViolet else CardBorderViolet.copy(alpha = 0.5f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                        contentDescription = name,
                        tint = if (isOccupied) TextPrimaryWhite else TextSecondaryLavender.copy(alpha = 0.5f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            if (isOccupied) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(if (isMuted) CrimsonDanger else EmeraldOnline)
                        .border(1.5.dp, DeepSpaceVoid, CircleShape)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        if (isHost) {
            Surface(
                color = RoyalGold,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "المضيف",
                    color = DeepSpaceVoid,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
        }
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = if (isHost) BrightGold else TextPrimaryWhite,
            fontWeight = if (isHost) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun RoomMessageRow(msg: RoomMessage) {
    val isGift = msg.messageType == "gift"
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        UserAvatarBadge(
            name = msg.senderName,
            avatarKey = msg.senderAvatar,
            size = 38.dp,
            showCrown = msg.senderCrown
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            color = if (isGift) Color(0xFF331B4D) else CardVioletSurface.copy(alpha = 0.86f),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .weight(1f, fill = false)
                .border(
                    width = 1.dp,
                    color = if (isGift) BrightGold.copy(alpha = 0.7f) else CardBorderViolet.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(18.dp)
                )
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = if (msg.senderCrown) "👑 ${msg.senderName}" else msg.senderName,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isGift) BrightGold else Color(0xFF7DD3FC),
                    fontSize = 12.sp
                )
                Text(
                    text = msg.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimaryWhite,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun RoomActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CardVioletSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .border(1.dp, CardBorderViolet.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimaryWhite,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
