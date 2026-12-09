package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DirectMessage
import com.example.data.FriendEntry
import com.example.gifts.GiftCatalog
import com.example.gifts.GiftDefinition
import com.example.ui.UiState
import com.example.ui.components.UserAvatarBadge
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardBorderViolet
import com.example.ui.theme.CardVioletSurface
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.DeepVioletSurface
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.TextMutedPlum
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.TextSecondaryLavender

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsScreen(
    friendsState: UiState<List<FriendEntry>>,
    selectedFriendId: String?,
    directMessagesState: UiState<List<DirectMessage>>,
    onSelectFriendChat: (String?) -> Unit,
    onSendDirectMessage: (String, String, GiftDefinition?) -> Unit,
    onAddFriend: (String) -> Unit,
    onAcceptRequest: (String) -> Unit,
    onDeclineRequest: (String) -> Unit,
    onBack: () -> Unit
) {
    val allEntries = (friendsState as? UiState.Success)?.data.orEmpty()
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: All, 1: Online, 2: Requests
    var showAddFriendDialog by remember { mutableStateOf(false) }

    val friendRequestsCount = allEntries.count { it.status == "request_incoming" }
    val filteredFriends = remember(allEntries, searchQuery, selectedTab) {
        val base = when (selectedTab) {
            1 -> allEntries.filter { it.status == "friend" && it.presence == "online" }
            2 -> allEntries.filter { it.status == "request_incoming" }
            else -> allEntries.filter { it.status == "friend" }
        }
        if (searchQuery.isBlank()) base
        else base.filter { it.displayName.contains(searchQuery.trim(), ignoreCase = true) }
    }

    val activeChatFriend = allEntries.firstOrNull { it.id == selectedFriendId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .widthIn(max = 640.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "رجوع",
                    tint = TextPrimaryWhite
                )
            }
            Text(
                text = stringResource(R.string.my_friends),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimaryWhite
            )
            IconButton(
                onClick = { showAddFriendDialog = true },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("friends_top_add_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.PersonAdd,
                    contentDescription = stringResource(R.string.add_friend),
                    tint = TextPrimaryWhite
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = stringResource(R.string.search_friend),
                    color = TextSecondaryLavender.copy(alpha = 0.65f)
                )
            },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondaryLavender)
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonViolet,
                unfocusedBorderColor = CardBorderViolet,
                focusedContainerColor = DeepVioletSurface,
                unfocusedContainerColor = DeepVioletSurface,
                focusedTextColor = TextPrimaryWhite,
                unfocusedTextColor = TextPrimaryWhite
            ),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("friends_search_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Tabs Row: جميع الأصدقاء | متصل الآن | طلبات الصداقة (badge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            FriendTabItem(
                label = stringResource(R.string.tab_all_friends),
                selected = selectedTab == 0,
                badgeCount = 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.weight(1f).testTag("tab_all_friends")
            )
            FriendTabItem(
                label = stringResource(R.string.tab_online_now),
                selected = selectedTab == 1,
                badgeCount = 0,
                onClick = { selectedTab = 1 },
                modifier = Modifier.weight(1f).testTag("tab_online_friends")
            )
            FriendTabItem(
                label = stringResource(R.string.tab_friend_requests),
                selected = selectedTab == 2,
                badgeCount = friendRequestsCount,
                onClick = { selectedTab = 2 },
                modifier = Modifier.weight(1.1f).testTag("tab_friend_requests")
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(CardBorderViolet.copy(alpha = 0.5f))
        )

        // Friends List
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filteredFriends.isEmpty()) {
                item {
                    Surface(
                        color = CardVioletSurface.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (selectedTab == 2) "لا توجد طلبات صداقة معلقة حالياً"
                            else "لا يوجد أصدقاء مطابقون للبحث",
                            color = TextSecondaryLavender,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }
            items(filteredFriends, key = { it.id }) { friend ->
                FriendRowCard(
                    friend = friend,
                    onChatClick = { onSelectFriendChat(friend.id) },
                    onAcceptClick = { onAcceptRequest(friend.id) },
                    onDeclineClick = { onDeclineRequest(friend.id) }
                )
            }
        }

        // Bottom Add Friend CTA matching mockup
        Button(
            onClick = { showAddFriendDialog = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonViolet,
                contentColor = TextPrimaryWhite
            ),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
                .height(50.dp)
                .testTag("add_friend_bottom_button")
        ) {
            Icon(Icons.Filled.PersonAdd, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.add_friend),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }

    // Add Friend Dialog
    if (showAddFriendDialog) {
        var newFriendName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddFriendDialog = false },
            containerColor = DeepVioletSurface,
            title = { Text("إضافة صديق جديد", color = TextPrimaryWhite) },
            text = {
                OutlinedTextField(
                    value = newFriendName,
                    onValueChange = { newFriendName = it },
                    label = { Text("اسم الصديق أو المعرف") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newFriendName.isNotBlank()) {
                            onAddFriend(newFriendName)
                            showAddFriendDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = DeepSpaceVoid)
                ) {
                    Text("إضافة", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddFriendDialog = false }) {
                    Text("إلغاء", color = TextSecondaryLavender)
                }
            }
        )
    }

    // 1-on-1 Direct Friend Chat Sheet
    if (activeChatFriend != null) {
        val messages = (directMessagesState as? UiState.Success)?.data.orEmpty()
        var chatInput by remember { mutableStateOf("") }
        val chatListState = rememberLazyListState()
        LaunchedEffect(messages.size) {
            if (messages.isNotEmpty()) chatListState.animateScrollToItem(messages.lastIndex)
        }
        ModalBottomSheet(
            onDismissRequest = { onSelectFriendChat(null) },
            containerColor = DeepVioletSurface,
            contentColor = TextPrimaryWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(440.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        UserAvatarBadge(
                            name = activeChatFriend.displayName,
                            avatarKey = activeChatFriend.avatarKey,
                            size = 44.dp,
                            showOnlineDot = true,
                            online = activeChatFriend.presence == "online"
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(activeChatFriend.displayName, style = MaterialTheme.typography.titleMedium, color = TextPrimaryWhite)
                            Text(
                                text = activeChatFriend.lastSeenLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (activeChatFriend.presence == "online") EmeraldOnline else TextSecondaryLavender
                            )
                        }
                    }
                    Surface(
                        color = CardVioletSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onSendDirectMessage(activeChatFriend.id, "", GiftCatalog.findByKey("rose"))
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = "إهداء", tint = BrightGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("إرسال وردة 🌹", color = BrightGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    state = chatListState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.fromSelf) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                color = if (msg.fromSelf) ElectricPurple else CardVioletSurface,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Text(
                                    text = if (msg.giftLabel != null) "🎁 ${msg.text}" else msg.text,
                                    color = TextPrimaryWhite,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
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
                        placeholder = { Text("اكتب رسالة لـ ${activeChatFriend.displayName}...") },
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
                                onSendDirectMessage(activeChatFriend.id, chatInput, null)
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
private fun FriendTabItem(
    label: String,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) TextPrimaryWhite else TextMutedPlum,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
            if (badgeCount > 0) {
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(CrimsonDanger),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeCount.toString(),
                        color = TextPrimaryWhite,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(3.dp)
                .clip(CircleShape)
                .background(if (selected) NeonViolet else Color.Transparent)
        )
    }
}

@Composable
private fun FriendRowCard(
    friend: FriendEntry,
    onChatClick: () -> Unit,
    onAcceptClick: () -> Unit,
    onDeclineClick: () -> Unit
) {
    val isOnline = friend.presence == "online"
    Surface(
        color = CardVioletSurface.copy(alpha = 0.78f),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorderViolet.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = friend.status == "friend") { onChatClick() }
            .testTag("friend_row_${friend.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                UserAvatarBadge(
                    name = friend.displayName,
                    avatarKey = friend.avatarKey,
                    size = 48.dp,
                    showOnlineDot = true,
                    online = isOnline
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = friend.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimaryWhite
                    )
                    Text(
                        text = "• ${friend.lastSeenLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isOnline) EmeraldOnline else TextSecondaryLavender
                    )
                }
            }

            if (friend.status == "request_incoming") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onAcceptClick,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(EmeraldOnline.copy(alpha = 0.2f))
                            .testTag("accept_friend_${friend.id}")
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = "قبول", tint = EmeraldOnline)
                    }
                    IconButton(
                        onClick = onDeclineClick,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(CrimsonDanger.copy(alpha = 0.2f))
                            .testTag("decline_friend_${friend.id}")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "رفض", tint = CrimsonDanger)
                    }
                }
            } else {
                IconButton(
                    onClick = onChatClick,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(NeonViolet.copy(alpha = 0.22f))
                        .testTag("chat_friend_${friend.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = "دردشة",
                        tint = NeonViolet
                    )
                }
            }
        }
    }
}
