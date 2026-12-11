package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.signOutUser
import com.example.data.SawtnaRepository
import com.example.gifts.GiftSettingsRepository
import com.example.ui.SawtnaViewModel
import com.example.ui.UiState
import com.example.ui.components.SawtnaBackdrop
import com.example.ui.components.SawtnaBottomNavBar
import com.example.ui.components.SawtnaCrownMicEmblem
import com.example.ui.components.SawtnaTab
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.FullScreenGameArena
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.VoiceRoomScreen
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.DeepVioletSurface
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SawtnaTheme
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.TextSecondaryLavender
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SawtnaTheme {
                SawtnaRootApp()
            }
        }
    }
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun SawtnaRootApp(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = { })
    } else {
        key(user.uid) {
            SawtnaAuthenticatedShell(currentUserId = user.uid)
        }
    }
}

@Composable
fun SawtnaAuthenticatedShell(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: SawtnaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                SawtnaViewModel(
                    repository = SawtnaRepository(db),
                    giftSettingsRepository = GiftSettingsRepository(app),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val friendsState by viewModel.friendsState.collectAsStateWithLifecycle()
    val roomsState by viewModel.roomsState.collectAsStateWithLifecycle()
    val selectedRoomId by viewModel.selectedRoomId.collectAsStateWithLifecycle()
    val roomMessagesState by viewModel.activeRoomMessagesState.collectAsStateWithLifecycle()
    val selectedFriendId by viewModel.selectedFriendId.collectAsStateWithLifecycle()
    val directMessagesState by viewModel.activeDirectMessagesState.collectAsStateWithLifecycle()
    val gameRecordsState by viewModel.gameRecordsState.collectAsStateWithLifecycle()
    val localMicMuted by viewModel.localMicMuted.collectAsStateWithLifecycle()
    val stageEffectActive by viewModel.stageEffectActive.collectAsStateWithLifecycle()
    val giftSettings by viewModel.giftSettings.collectAsStateWithLifecycle()
    val activeGiftBanner by viewModel.activeGiftBanner.collectAsStateWithLifecycle()
    val queuedGiftCount by viewModel.queuedGiftCount.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: SawtnaTab.HOME.route

    var activeGameType by remember { mutableStateOf<String?>(null) }
    var showCreateRoomDialog by remember { mutableStateOf(false) }

    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            delay(3200L)
            viewModel.dismissStatusBanner()
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    SawtnaBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 720.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = Color(0xFF150A30),
                        contentColor = TextPrimaryWhite,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        SawtnaCrownMicEmblem(size = 44.dp, glowRing = true)
                        Spacer(modifier = Modifier.height(18.dp))
                        SawtnaTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (tab == SawtnaTab.ROOMS) Icons.Filled.GraphicEq else tab.icon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = TextPrimaryWhite,
                                    selectedTextColor = BrightGold,
                                    indicatorColor = NeonViolet,
                                    unselectedIconColor = TextSecondaryLavender,
                                    unselectedTextColor = TextSecondaryLavender
                                )
                            )
                        }
                    }
                }

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (!isExpanded) {
                            SawtnaBottomNavBar(
                                currentRoute = currentRoute,
                                onSelectTab = { tab -> navigateToTab(tab.route) }
                            )
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = SawtnaTab.HOME.route,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable(SawtnaTab.HOME.route) {
                                HomeScreen(
                                    profileState = profileState,
                                    roomsState = roomsState,
                                    friendsState = friendsState,
                                    onJoinRoom = { roomId ->
                                        viewModel.selectRoom(roomId)
                                        navigateToTab(SawtnaTab.ROOMS.route)
                                    },
                                    onCreateRoomClick = { showCreateRoomDialog = true },
                                    onNavigateToRooms = { navigateToTab(SawtnaTab.ROOMS.route) },
                                    onNavigateToGames = { navigateToTab(SawtnaTab.GAMES.route) },
                                    onNavigateToFriends = { navigateToTab(SawtnaTab.FRIENDS.route) },
                                    onNavigateToProfile = { navigateToTab(SawtnaTab.PROFILE.route) },
                                    onOpenGame = { gameType ->
                                        activeGameType = gameType
                                        navigateToTab(SawtnaTab.GAMES.route)
                                    },
                                    onSupportGiftClick = {
                                        viewModel.claimDailyCoins()
                                    }
                                )
                            }

                            composable(SawtnaTab.ROOMS.route) {
                                VoiceRoomScreen(
                                    roomsState = roomsState,
                                    selectedRoomId = selectedRoomId,
                                    messagesState = roomMessagesState,
                                    friendsState = friendsState,
                                    profileState = profileState,
                                    currentUserId = currentUserId,
                                    localMicMuted = localMicMuted,
                                    stageEffectActive = stageEffectActive,
                                    activeGiftBanner = activeGiftBanner,
                                    queuedGiftCount = queuedGiftCount,
                                    giftSettings = giftSettings,
                                    onBack = { navigateToTab(SawtnaTab.HOME.route) },
                                    onSelectRoom = { viewModel.selectRoom(it) },
                                    onToggleMic = { viewModel.toggleLocalMic() },
                                    onToggleMuteAll = { viewModel.toggleRoomMuteAll(it) },
                                    onToggleSeat = { room, idx -> viewModel.toggleSeat(room, idx) },
                                    onToggleSeatLock = { room, idx -> viewModel.toggleSeatLock(room, idx) },
                                    onClearSeat = { room, idx -> viewModel.clearSeat(room, idx) },
                                    onSendMessage = { roomId, text -> viewModel.sendRoomChat(roomId, text) },
                                    onSendGift = { room, gift, recipient ->
                                        viewModel.sendGiftInRoom(room, gift, recipient)
                                    },
                                    onPreviewGift = { gift, recipient ->
                                        viewModel.previewGiftInRoom(gift, recipient)
                                    },
                                    onClaimBonusCoins = { viewModel.claimDailyCoins() },
                                    onToggleMuteSfx = { viewModel.setMuteGiftSfx(it) },
                                    onToggleReduceEffects = { viewModel.setReduceGiftEffects(it) },
                                    onSaveOwnerSettings = { room, title, subtitle, announcement, visibility, muteAll, seatsLocked, activeMicCount, chatEnabled, giftsEnabled, showJoinLeaveAlerts, moderatorNames, adminSharePercent, recipientSharePercent, ownerSharePercent, onSaved ->
                                        viewModel.updateRoomOwnerSettings(
                                            room = room,
                                            title = title,
                                            subtitle = subtitle,
                                            announcement = announcement,
                                            visibility = visibility,
                                            muteAll = muteAll,
                                            seatsLocked = seatsLocked,
                                            activeMicCount = activeMicCount,
                                            chatEnabled = chatEnabled,
                                            giftsEnabled = giftsEnabled,
                                            showJoinLeaveAlerts = showJoinLeaveAlerts,
                                            moderatorNames = moderatorNames,
                                            adminSharePercent = adminSharePercent,
                                            recipientSharePercent = recipientSharePercent,
                                            ownerSharePercent = ownerSharePercent,
                                            onSaved = onSaved
                                        )
                                    },
                                    onClaimOwnerEarnings = { viewModel.claimRoomOwnerEarnings(it) },
                                    onInviteFriendToRoom = { friend, room ->
                                        viewModel.sendDirectMessage(
                                            friendId = friend.id,
                                            text = "أدعوك للانضمام معي الآن في ${room.title} 🎙️"
                                        )
                                        viewModel.sendRoomChat(room.id, "تمت دعوة ${friend.displayName} للانضمام إلى الغرفة 🎉")
                                    },
                                    onCreateRoom = { title, subtitle ->
                                        viewModel.createRoom(title, subtitle) { }
                                    }
                                )
                            }

                            composable(SawtnaTab.FRIENDS.route) {
                                FriendsScreen(
                                    friendsState = friendsState,
                                    selectedFriendId = selectedFriendId,
                                    directMessagesState = directMessagesState,
                                    onSelectFriendChat = { viewModel.selectFriendForChat(it) },
                                    onSendDirectMessage = { fId, text, gift ->
                                        viewModel.sendDirectMessage(fId, text, gift)
                                    },
                                    onAddFriend = { viewModel.addFriend(it) },
                                    onAcceptRequest = { viewModel.acceptFriend(it) },
                                    onDeclineRequest = { viewModel.declineFriend(it) },
                                    onBack = { navigateToTab(SawtnaTab.HOME.route) }
                                )
                            }

                            composable(SawtnaTab.GAMES.route) {
                                GamesScreen(
                                    gameRecordsState = gameRecordsState,
                                    onSelectGame = { activeGameType = it },
                                    onBack = { navigateToTab(SawtnaTab.HOME.route) }
                                )
                            }

                            composable(SawtnaTab.PROFILE.route) {
                                ProfileScreen(
                                    profileState = profileState,
                                    giftSettings = giftSettings,
                                    onToggleMuteSfx = { viewModel.setMuteGiftSfx(it) },
                                    onToggleReduceEffects = { viewModel.setReduceGiftEffects(it) },
                                    onUpdateDisplayName = { viewModel.updateDisplayName(it) },
                                    onClaimDailyCoins = { viewModel.claimDailyCoins() },
                                    onSignOut = {
                                        signOutUser(credentialManager = credentialManager, scope = scope)
                                    },
                                    onBack = { navigateToTab(SawtnaTab.HOME.route) }
                                )
                            }
                        }
                    }
                }
            }

            // Full-Screen Game Arena covering bottom navigation & navigation rail completely
            activeGameType?.let { openGame ->
                val roomsList = (roomsState as? UiState.Success)?.data.orEmpty()
                val activeRoom = roomsList.firstOrNull { it.id == selectedRoomId } ?: roomsList.firstOrNull()
                val currentProfile = (profileState as? UiState.Success)?.data
                val roomMessages = (roomMessagesState as? UiState.Success)?.data.orEmpty()
                FullScreenGameArena(
                    gameType = openGame,
                    profile = currentProfile,
                    activeRoom = activeRoom,
                    roomMessages = roomMessages,
                    localMicMuted = localMicMuted,
                    activeGiftBanner = activeGiftBanner,
                    queuedGiftCount = queuedGiftCount,
                    giftSettings = giftSettings,
                    onToggleMic = { viewModel.toggleLocalMic() },
                    onSendRoomMessage = { rId, txt -> viewModel.sendRoomChat(rId, txt) },
                    onSendGift = { room, gift, recipient ->
                        viewModel.sendGiftInRoom(room, gift, recipient)
                    },
                    onRecordMatch = { gType, res, pts, opp ->
                        viewModel.recordGameMatch(gType, res, pts, opp)
                    },
                    onClose = { activeGameType = null }
                )
            }

            // Floating Status Toast Banner above all screens including full-screen games
            androidx.compose.animation.AnimatedVisibility(
                visible = statusBanner != null,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .safeDrawingPadding()
                    .padding(top = 8.dp, start = 20.dp, end = 20.dp)
            ) {
                Surface(
                    color = DeepVioletSurface.copy(alpha = 0.96f),
                    shape = RoundedCornerShape(18.dp),
                    tonalElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = statusBanner ?: "",
                        color = BrightGold,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }

    if (showCreateRoomDialog) {
        var newTitle by remember { mutableStateOf("") }
        var newSubtitle by remember { mutableStateOf("أهلاً وسهلاً بكم") }
        AlertDialog(
            onDismissRequest = { showCreateRoomDialog = false },
            containerColor = DeepVioletSurface,
            title = { Text("إنشاء غرفة صوتية", color = TextPrimaryWhite) },
            text = {
                Column {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("اسم الغرفة") },
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newSubtitle,
                        onValueChange = { newSubtitle = it },
                        label = { Text("الترحيب") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTitle.isNotBlank()) {
                            viewModel.createRoom(newTitle, newSubtitle) {
                                showCreateRoomDialog = false
                                navigateToTab(SawtnaTab.ROOMS.route)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = DeepSpaceVoid)
                ) {
                    Text("بدء الغرفة", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateRoomDialog = false }) {
                    Text("إلغاء", color = TextSecondaryLavender)
                }
            }
        )
    }
}
