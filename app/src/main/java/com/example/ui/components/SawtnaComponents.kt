package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BlueGameEnd
import com.example.ui.theme.BlueGameStart
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardBorderViolet
import com.example.ui.theme.CardVioletSurface
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.DeepVioletSurface
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlowingMagenta
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalIndigoBg
import com.example.ui.theme.TextMutedPlum
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.TextSecondaryLavender
import kotlin.math.abs

@Composable
fun SawtnaBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        RoyalIndigoBg,
                        DeepSpaceVoid,
                        Color(0xFF0A0318)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonViolet.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.2f, size.height * 0.14f),
                    radius = size.width * 0.7f
                ),
                radius = size.width * 0.7f,
                center = Offset(size.width * 0.2f, size.height * 0.14f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GlowingMagenta.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.75f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.85f, size.height * 0.75f)
            )
        }
        content()
    }
}

@Composable
fun SawtnaCrownMicEmblem(
    size: Dp = 112.dp,
    glowRing: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (glowRing) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .shadow(16.dp, CircleShape, ambientColor = NeonViolet, spotColor = RoyalGold)
                    .clip(CircleShape)
                    .border(
                        width = 2.5.dp,
                        brush = Brush.linearGradient(listOf(BrightGold, NeonViolet, GlowingMagenta)),
                        shape = CircleShape
                    )
            )
        }
        Image(
            painter = painterResource(id = R.drawable.sawtna_icon_fg_1796838341175),
            contentDescription = "شعار صوتنا",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp)
                .clip(CircleShape)
        )
    }
}

@Composable
fun AnimatedSoundWaveform(
    barCount: Int = 22,
    modifier: Modifier = Modifier,
    barColorStart: Color = NeonViolet,
    barColorEnd: Color = GlowingMagenta
) {
    val transition = rememberInfiniteTransition(label = "waveform")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wavePhase"
    )

    Canvas(modifier = modifier) {
        val barWidth = (size.width / (barCount * 1.8f)).coerceAtLeast(3f)
        val spacing = (size.width - barWidth * barCount) / (barCount - 1).coerceAtLeast(1)
        val centerIdx = barCount / 2f
        for (i in 0 until barCount) {
            val dist = 1f - (abs(i - centerIdx) / centerIdx).coerceIn(0f, 0.88f)
            val ripple = ((i % 3) * 0.25f + phase * 0.7f) % 1f
            val heightRatio = (0.22f + dist * (0.4f + ripple * 0.38f)).coerceIn(0.15f, 1f)
            val barH = size.height * heightRatio
            val x = i * (barWidth + spacing)
            val y = (size.height - barH) / 2f
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(barColorEnd, barColorStart)),
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun UserAvatarBadge(
    name: String,
    avatarKey: String,
    size: Dp = 48.dp,
    showOnlineDot: Boolean = false,
    online: Boolean = true,
    showCrown: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = when (avatarKey) {
        "crown_mic" -> listOf(RoyalGold, ElectricPurple)
        "avatar_lion" -> listOf(Color(0xFFE68A1E), Color(0xFF7B3208))
        "avatar_rose" -> listOf(Color(0xFFE91E63), Color(0xFF880E4F))
        "avatar_woman_1" -> listOf(Color(0xFFA259FF), Color(0xFF512DA8))
        "avatar_woman_2" -> listOf(Color(0xFFEC407A), Color(0xFF6A1B9A))
        "avatar_man_2" -> listOf(Color(0xFF26A69A), Color(0xFF00695C))
        else -> listOf(Color(0xFF3982F7), Color(0xFF1A3A8A))
    }
    val glyph = when (avatarKey) {
        "avatar_lion" -> "🦁"
        "avatar_rose" -> "🌹"
        "crown_mic" -> "👑"
        else -> name.trim().firstOrNull()?.toString() ?: "ص"
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        if (avatarKey == "crown_mic") {
            SawtnaCrownMicEmblem(size = size, glowRing = true)
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Brush.linearGradient(palette))
                    .border(
                        width = if (showCrown) 2.dp else 1.5.dp,
                        color = if (showCrown) BrightGold else CardBorderViolet,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = glyph,
                    color = TextPrimaryWhite,
                    fontSize = (size.value * 0.4f).sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (showOnlineDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size((size.value * 0.28f).dp.coerceAtLeast(10.dp))
                    .clip(CircleShape)
                    .background(if (online) EmeraldOnline else Color(0xFF38BDF8))
                    .border(1.5.dp, DeepSpaceVoid, CircleShape)
            )
        }
        if (showCrown && avatarKey != "crown_mic") {
            Text(
                text = "👑",
                fontSize = 14.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-6).dp)
            )
        }
    }
}

@Composable
fun VerifiedBadgeIcon(modifier: Modifier = Modifier) {
    Icon(
        imageVector = Icons.Filled.CheckCircle,
        contentDescription = "موثق",
        tint = NeonViolet,
        modifier = modifier.size(16.dp)
    )
}

@Composable
fun GameCardArtwork(
    gameType: String,
    modifier: Modifier = Modifier
) {
    when (gameType) {
        "tarneeb" -> {
            // Emerald-gold card table with crisp playing cards
            Box(
                modifier = modifier.background(
                    Brush.linearGradient(
                        listOf(Color(0xFF1D8C57), Color(0xFF0E4D2F))
                    )
                ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                    val cardW = size.width * 0.36f
                    val cardH = size.height * 0.62f
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.44f
                    // Left card
                    drawRoundRect(
                        color = Color(0xFFF9FAFB),
                        topLeft = Offset(cx - cardW * 0.95f, cy - cardH * 0.45f),
                        size = Size(cardW, cardH),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    // Right card
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(cx - cardW * 0.1f, cy - cardH * 0.55f),
                        size = Size(cardW, cardH),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    // Red diamond / heart pip
                    drawCircle(
                        color = Color(0xFFE53935),
                        radius = cardW * 0.22f,
                        center = Offset(cx + cardW * 0.4f, cy - cardH * 0.08f)
                    )
                    drawCircle(
                        color = Color(0xFF1E293B),
                        radius = cardW * 0.16f,
                        center = Offset(cx - cardW * 0.45f, cy + cardH * 0.05f)
                    )
                }
            }
        }
        "dice" -> {
            // Teal gradient with crisp 3D-look die + golden star
            Box(
                modifier = modifier.background(
                    Brush.linearGradient(
                        listOf(Color(0xFF18987B), Color(0xFF0A4947))
                    )
                ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                    val dieSize = minOf(size.width, size.height) * 0.62f
                    val left = (size.width - dieSize) / 2f
                    val top = (size.height - dieSize) / 2f - 4f
                    drawRoundRect(
                        color = Color(0xFFF8FAFC),
                        topLeft = Offset(left, top),
                        size = Size(dieSize, dieSize),
                        cornerRadius = CornerRadius(18f, 18f)
                    )
                    val dotR = dieSize * 0.09f
                    val spots = listOf(
                        Offset(left + dieSize * 0.28f, top + dieSize * 0.28f),
                        Offset(left + dieSize * 0.72f, top + dieSize * 0.28f),
                        Offset(left + dieSize * 0.5f, top + dieSize * 0.5f),
                        Offset(left + dieSize * 0.28f, top + dieSize * 0.72f),
                        Offset(left + dieSize * 0.72f, top + dieSize * 0.72f)
                    )
                    spots.forEach { pt ->
                        drawCircle(color = Color(0xFF1F2937), radius = dotR, center = pt)
                    }
                    // Gold sparkle accent
                    drawCircle(
                        color = BrightGold,
                        radius = dieSize * 0.14f,
                        center = Offset(left + dieSize * 0.92f, top + dieSize * 0.15f)
                    )
                }
            }
        }
        "chess" -> {
            // Deep royal gold-navy sunset with chess pieces silhouette
            Box(
                modifier = modifier.background(
                    Brush.linearGradient(
                        listOf(Color(0xFF3E4C8A), Color(0xFF191D3A))
                    )
                ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    // Checkerboard floor hint
                    val cols = 4
                    val cellW = size.width / cols
                    val floorTop = size.height * 0.62f
                    for (c in 0 until cols) {
                        drawRect(
                            color = if (c % 2 == 0) Color(0xFFCBD5E1).copy(alpha = 0.35f)
                            else Color(0xFF0F172A).copy(alpha = 0.5f),
                            topLeft = Offset(c * cellW, floorTop),
                            size = Size(cellW, size.height * 0.28f)
                        )
                    }
                    // Golden king silhouette
                    val kingX = size.width * 0.36f
                    val baseY = size.height * 0.76f
                    drawPath(
                        path = Path().apply {
                            moveTo(kingX - 24f, baseY)
                            lineTo(kingX + 24f, baseY)
                            lineTo(kingX + 14f, baseY - 56f)
                            lineTo(kingX - 14f, baseY - 56f)
                            close()
                        },
                        brush = Brush.verticalGradient(listOf(BrightGold, AmberHighlight))
                    )
                    drawCircle(color = BrightGold, radius = 16f, center = Offset(kingX, baseY - 68f))
                    // Dark queen/knight silhouette
                    val qX = size.width * 0.67f
                    drawPath(
                        path = Path().apply {
                            moveTo(qX - 22f, baseY)
                            lineTo(qX + 22f, baseY)
                            lineTo(qX + 12f, baseY - 48f)
                            lineTo(qX - 12f, baseY - 48f)
                            close()
                        },
                        color = Color(0xFF0F172A)
                    )
                    drawCircle(color = Color(0xFF334155), radius = 14f, center = Offset(qX, baseY - 58f))
                }
            }
        }
        else -> {
            // Ludo vibrant 4-quadrant board
            Box(
                modifier = modifier.background(
                    Brush.linearGradient(
                        listOf(BlueGameStart, BlueGameEnd)
                    )
                ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                    val boardS = minOf(size.width, size.height) * 0.76f
                    val left = (size.width - boardS) / 2f
                    val top = (size.height - boardS) / 2f
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(left, top),
                        size = Size(boardS, boardS),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    val q = boardS * 0.42f
                    val pad = boardS * 0.04f
                    // Red, Green, Yellow, Blue corners
                    drawRoundRect(Color(0xFFEF4444), Offset(left + pad, top + pad), Size(q, q), CornerRadius(8f, 8f))
                    drawRoundRect(Color(0xFF22C55E), Offset(left + boardS - q - pad, top + pad), Size(q, q), CornerRadius(8f, 8f))
                    drawRoundRect(Color(0xFFFACC15), Offset(left + pad, top + boardS - q - pad), Size(q, q), CornerRadius(8f, 8f))
                    drawRoundRect(Color(0xFF3B82F6), Offset(left + boardS - q - pad, top + boardS - q - pad), Size(q, q), CornerRadius(8f, 8f))
                }
            }
        }
    }
}

private val AmberHighlight = Color(0xFFD97706)

enum class SawtnaTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    HOME("home", "الرئيسية", Icons.Filled.Home, "nav_home"),
    ROOMS("rooms", "الغرف", Icons.Filled.Headphones, "nav_rooms"),
    FRIENDS("friends", "الأصدقاء", Icons.Filled.Group, "nav_friends"),
    GAMES("games", "الألعاب", Icons.Filled.SportsEsports, "nav_games"),
    PROFILE("profile", "حسابي", Icons.Filled.Person, "nav_profile")
}

@Composable
fun SawtnaBottomNavBar(
    currentRoute: String,
    onSelectTab: (SawtnaTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xFF150A30).copy(alpha = 0.97f),
        tonalElevation = 8.dp
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(CardBorderViolet.copy(alpha = 0.55f))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SawtnaTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val isCenterRooms = tab == SawtnaTab.ROOMS
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectTab(tab) }
                            .testTag(tab.testTag)
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (isCenterRooms && selected) 40.dp else 34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) {
                                            Brush.linearGradient(listOf(NeonViolet, ElectricPurple))
                                        } else {
                                            Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                        }
                                    )
                                    .then(
                                        if (selected) Modifier.border(1.dp, BrightGold.copy(alpha = 0.45f), CircleShape)
                                        else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isCenterRooms) Icons.Filled.GraphicEq else tab.icon,
                                    contentDescription = tab.label,
                                    tint = if (selected) TextPrimaryWhite else TextSecondaryLavender.copy(alpha = 0.72f),
                                    modifier = Modifier.size(if (isCenterRooms) 22.dp else 20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) TextPrimaryWhite else TextMutedPlum,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
