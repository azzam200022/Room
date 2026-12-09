package com.example.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.UserProfile
import com.example.data.VoiceRoom
import com.example.ui.UiState
import com.example.ui.components.GameCardArtwork
import com.example.ui.components.SawtnaCrownMicEmblem
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardBorderViolet
import com.example.ui.theme.CardVioletSurface
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoseSupportEnd
import com.example.ui.theme.RoseSupportStart
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.TealCardEnd
import com.example.ui.theme.TealCardStart
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.TextSecondaryLavender

@Composable
fun HomeScreen(
    profileState: UiState<UserProfile?>,
    roomsState: UiState<List<VoiceRoom>>,
    friendsState: UiState<List<FriendEntry>>,
    onJoinRoom: (String) -> Unit,
    onCreateRoomClick: () -> Unit,
    onNavigateToRooms: () -> Unit,
    onNavigateToGames: () -> Unit,
    onNavigateToFriends: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onOpenGame: (String) -> Unit,
    onSupportGiftClick: () -> Unit
) {
    val pendingRequestsCount = (friendsState as? UiState.Success)?.data
        ?.count { it.status == "request_incoming" } ?: 0
    val rooms = (roomsState as? UiState.Success)?.data.orEmpty()
    val profile = (profileState as? UiState.Success)?.data

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onNavigateToProfile,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = "القائمة",
                        tint = TextPrimaryWhite
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    SawtnaCrownMicEmblem(size = 36.dp, glowRing = true)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = BrightGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(contentAlignment = Alignment.TopEnd) {
                    IconButton(
                        onClick = onNavigateToFriends,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_notifications_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "الإشعارات",
                            tint = TextPrimaryWhite
                        )
                    }
                    if (pendingRequestsCount > 0) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp, end = 6.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(CrimsonDanger),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = pendingRequestsCount.toString(),
                                color = TextPrimaryWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Hero Banner: غرف صوتية مفتوحة الآن
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .height(156.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, CardBorderViolet.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
                    .clickable {
                        val firstRoomId = rooms.firstOrNull()?.id ?: "room_friends_main"
                        onJoinRoom(firstRoomId)
                    }
                    .testTag("hero_join_room_banner")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_rooms_1796838341860),
                    contentDescription = stringResource(R.string.hero_rooms_title),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xEE140831),
                                    Color(0x991D0B44),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = stringResource(R.string.hero_rooms_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimaryWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${rooms.size.coerceAtLeast(2)} غرف نشطة • ${profile?.coins ?: 2500} عملة",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondaryLavender
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val firstRoomId = rooms.firstOrNull()?.id ?: "room_friends_main"
                            onJoinRoom(firstRoomId)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalGold,
                            contentColor = DeepSpaceVoid
                        ),
                        shape = RoundedCornerShape(22.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("hero_join_now_button")
                    ) {
                        Text(
                            text = stringResource(R.string.hero_join_now),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // 4 Colorful Category Tiles
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickCategoryTile(
                    title = stringResource(R.string.cat_voice_rooms),
                    icon = Icons.Filled.Headphones,
                    gradient = listOf(Color(0xFF7B3CF2), Color(0xFF471B9C)),
                    onClick = onNavigateToRooms,
                    modifier = Modifier.weight(1f).testTag("cat_voice_rooms")
                )
                QuickCategoryTile(
                    title = stringResource(R.string.cat_games),
                    icon = Icons.Filled.SportsEsports,
                    gradient = listOf(Color(0xFFE3A018), Color(0xFF9C5D07)),
                    onClick = onNavigateToGames,
                    modifier = Modifier.weight(1f).testTag("cat_games")
                )
                QuickCategoryTile(
                    title = stringResource(R.string.cat_friends),
                    icon = Icons.Filled.Group,
                    gradient = listOf(TealCardStart, TealCardEnd),
                    onClick = onNavigateToFriends,
                    modifier = Modifier.weight(1f).testTag("cat_friends")
                )
                QuickCategoryTile(
                    title = stringResource(R.string.cat_support),
                    icon = Icons.Filled.Favorite,
                    gradient = listOf(RoseSupportStart, RoseSupportEnd),
                    onClick = onSupportGiftClick,
                    modifier = Modifier.weight(1f).testTag("cat_support")
                )
            }
        }

        // Popular Games Header + 4 Game Cards + View All CTA
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.SportsEsports,
                            contentDescription = null,
                            tint = NeonViolet,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.popular_games),
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimaryWhite
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeGameThumbCard("لودو", "ludo", Modifier.weight(1f)) { onOpenGame("ludo") }
                    HomeGameThumbCard("شطرنج", "chess", Modifier.weight(1f)) { onOpenGame("chess") }
                    HomeGameThumbCard("زهر", "dice", Modifier.weight(1f)) { onOpenGame("dice") }
                    HomeGameThumbCard("طرنيب", "tarneeb", Modifier.weight(1f)) { onOpenGame("tarneeb") }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onNavigateToGames,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonViolet,
                        contentColor = TextPrimaryWhite
                    ),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("view_all_games_button")
                ) {
                    Text(
                        text = stringResource(R.string.view_all_games),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Open Live Voice Rooms Carousel
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = BrightGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "الغرف الصوتية المباشرة",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimaryWhite
                    )
                }
                Surface(
                    color = ElectricPurple.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onCreateRoomClick() }
                        .testTag("home_create_room_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "إنشاء غرفة",
                            tint = BrightGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "غرفة جديدة",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrightGold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        items(rooms, key = { it.id }) { room ->
            Surface(
                color = CardVioletSurface.copy(alpha = 0.85f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .border(1.dp, CardBorderViolet.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onJoinRoom(room.id) }
                    .testTag("home_room_card_${room.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        SawtnaCrownMicEmblem(size = 50.dp, glowRing = true)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = room.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimaryWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (room.verified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    VerifiedBadgeIcon()
                                }
                            }
                            Text(
                                text = "المضيف: ${room.hostName} • ${room.subtitle}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondaryLavender,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        color = EmeraldOnline.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "🎧 ${room.listenersCount}",
                            color = EmeraldOnline,
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickCategoryTile(
    title: String,
    icon: ImageVector,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .aspectRatio(0.95f)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(gradient))
            .clickable { onClick() }
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = TextPrimaryWhite,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimaryWhite,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HomeGameThumbCard(
    title: String,
    gameType: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CardVioletSurface)
            .border(1.dp, CardBorderViolet.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("home_game_$gameType"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameCardArtwork(
            gameType = gameType,
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontSize = 13.sp,
            color = TextPrimaryWhite,
            maxLines = 1,
            modifier = Modifier.padding(vertical = 6.dp)
        )
    }
}
