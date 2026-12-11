package com.example.gifts

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.UserAvatarBadge
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.TextSecondaryLavender
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Transparent, non-blocking overlay layer rendered above the Voice Room.
 * Deliberately attaches NO clickable/pointerInput modifiers so all touch events
 * pass seamlessly through to the underlying room seats, mics, chat list, and controls.
 */
@Composable
fun GiftOverlayLayer(
    activeGift: ActiveGiftBanner?,
    queuedCount: Int,
    settings: GiftUserSettings,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // 1. Light / Quick Gift Strip with Combo Counter (x2, x3, x10)
        AnimatedVisibility(
            visible = activeGift != null && activeGift.gift.tier == GiftTier.LIGHT,
            enter = slideInHorizontally(initialOffsetX = { it / 2 }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { -it / 2 }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(top = 248.dp, start = 12.dp, end = 12.dp)
        ) {
            activeGift?.let { banner ->
                LightGiftComboStrip(
                    banner = banner,
                    queuedCount = queuedCount,
                    reduceEffects = settings.reduceEffects
                )
            }
        }

        // 2. Full-Screen Translucent Major / VIP Gift Showcase (mics stay transparently visible behind)
        AnimatedVisibility(
            visible = activeGift != null && activeGift.gift.tier == GiftTier.VIP,
            enter = scaleIn(
                initialScale = if (settings.reduceEffects) 0.96f else 0.86f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            ) + fadeIn(tween(260)),
            exit = scaleOut(targetScale = 0.94f) + fadeOut(tween(300)),
            modifier = Modifier.fillMaxSize()
        ) {
            activeGift?.let { banner ->
                VipFullScreenGiftShowcase(
                    banner = banner,
                    queuedCount = queuedCount,
                    reduceEffects = settings.reduceEffects,
                    muteSfx = settings.muteSfx
                )
            }
        }
    }
}

@Composable
private fun LightGiftComboStrip(
    banner: ActiveGiftBanner,
    queuedCount: Int,
    reduceEffects: Boolean
) {
    val accent = Color(banner.gift.accentColorHex)
    val comboScale = remember { Animatable(1f) }

    LaunchedEffect(banner.comboVersion) {
        if (!reduceEffects && banner.comboCount > 1) {
            comboScale.snapTo(1.42f)
            comboScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    Box(modifier = Modifier.testTag("light_gift_overlay")) {
        if (!reduceEffects && banner.gift.animationType == GiftAnimationType.FLOATING_HEARTS) {
            FloatingHeartsMiniBurst(accent = accent, modifier = Modifier.matchParentSize())
        }

        Surface(
            color = Color(0xEC1B0E3B),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .widthIn(max = 330.dp)
                .border(
                    width = 1.4.dp,
                    brush = Brush.horizontalGradient(listOf(accent, BrightGold, NeonViolet)),
                    shape = RoundedCornerShape(28.dp)
                )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatarBadge(
                    name = banner.senderName,
                    avatarKey = banner.senderAvatar,
                    size = 38.dp,
                    showCrown = false
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = banner.senderName,
                        style = MaterialTheme.typography.labelLarge,
                        color = BrightGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "أرسل ${banner.gift.name} لـ ${banner.recipientName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimaryWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = banner.gift.emoji,
                    fontSize = 26.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                AnimatedContent(
                    targetState = banner.comboCount,
                    transitionSpec = {
                        (scaleIn(spring(dampingRatio = 0.55f)) + fadeIn()) togetherWith fadeOut()
                    },
                    label = "comboCounter"
                ) { count ->
                    Surface(
                        color = accent,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.scale(comboScale.value)
                    ) {
                        Text(
                            text = "x$count",
                            color = TextPrimaryWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                                .testTag("gift_combo_badge")
                        )
                    }
                }
                if (queuedCount > 0) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "+$queuedCount",
                        color = TextSecondaryLavender,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

/**
 * Full-screen major/VIP gift effect filling the Voice Room canvas while keeping
 * the underlying speaker mics clearly visible transparently behind the gift.
 */
@Composable
private fun VipFullScreenGiftShowcase(
    banner: ActiveGiftBanner,
    queuedCount: Int,
    reduceEffects: Boolean,
    muteSfx: Boolean
) {
    val accent = Color(banner.gift.accentColorHex)
    val entranceProgress = remember(banner.playbackId) { Animatable(0f) }

    LaunchedEffect(banner.playbackId) {
        entranceProgress.snapTo(0f)
        entranceProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = if (reduceEffects) 260 else 780,
                easing = FastOutSlowInEasing
            )
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "vipFullScreen")
    val rayRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart),
        label = "rayAngle"
    )
    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "particlePhase"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(780), RepeatMode.Reverse),
        label = "vipPulse"
    )

    val hasVideoShowcase = banner.gift.videoRes != null && !reduceEffects
    val cinemaOffsetX = when {
        reduceEffects || hasVideoShowcase -> 0
        banner.gift.animationType == GiftAnimationType.CAR_DRIVE_IN ->
            ((1f - entranceProgress.value) * 320f).roundToInt()
        banner.gift.animationType == GiftAnimationType.LAMBO_NITRO_DRIFT ->
            (-((1f - entranceProgress.value) * 340f)).roundToInt()
        banner.gift.animationType == GiftAnimationType.JET_FLYOVER ->
            (-((1f - entranceProgress.value) * 260f)).roundToInt()
        else -> 0
    }

    val cinemaOffsetY = when {
        reduceEffects || hasVideoShowcase -> 0
        banner.gift.animationType == GiftAnimationType.ROCKET_CINEMA ->
            ((1f - entranceProgress.value) * 140f).roundToInt()
        banner.gift.animationType == GiftAnimationType.JET_FLYOVER ->
            ((1f - entranceProgress.value) * 180f).roundToInt()
        banner.gift.animationType == GiftAnimationType.PALACE_ROYAL_REVEAL ->
            ((1f - entranceProgress.value) * 110f).roundToInt()
        else -> 0
    }

    val lionScaleBoost = if (!reduceEffects && banner.gift.animationType == GiftAnimationType.LION_ROAR_STAGE) {
        0.82f + (entranceProgress.value * 0.24f)
    } else 1f

    val heroArtworkRes = banner.gift.artworkRes ?: R.drawable.img_gift_box_1796838343140
    val hasCustomArtwork = banner.gift.artworkRes != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                // Translucent vertical gradient: lightest over the top mics stage so mics stay clearly visible behind!
                Brush.verticalGradient(
                    listOf(
                        Color(0x2609031A),
                        accent.copy(alpha = if (reduceEffects) 0.14f else 0.24f),
                        Color(0x4D09031A)
                    )
                )
            )
            .testTag("vip_gift_overlay")
    ) {
        // 1. Full-screen cosmic spotlight rays, shockwave rings, and celebration particles
        if (!reduceEffects) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height * 0.48f)
                val maxRadius = maxOf(size.width, size.height) * 0.85f

                // Expanding shockwave rings across the full screen
                val waveRadius = maxRadius * (0.2f + particlePhase * 0.75f)
                drawCircle(
                    color = accent.copy(alpha = (1f - particlePhase) * 0.34f),
                    radius = waveRadius,
                    center = center,
                    style = Stroke(width = 6f)
                )
                drawCircle(
                    color = BrightGold.copy(alpha = (1f - particlePhase) * 0.26f),
                    radius = waveRadius * 0.72f,
                    center = center,
                    style = Stroke(width = 4f)
                )

                // Full-screen rotating spotlight rays
                rotate(degrees = rayRotation, pivot = center) {
                    val rayCount = 16
                    for (i in 0 until rayCount) {
                        val angleRad = (i * (360.0 / rayCount)) * Math.PI / 180.0
                        val endX = center.x + (cos(angleRad) * maxRadius).toFloat()
                        val endY = center.y + (sin(angleRad) * maxRadius).toFloat()
                        drawLine(
                            brush = Brush.radialGradient(
                                listOf(accent.copy(alpha = 0.28f), Color.Transparent),
                                center = center,
                                radius = maxRadius
                            ),
                            start = center,
                            end = Offset(endX, endY),
                            strokeWidth = 22f
                        )
                    }
                }

                // Full-screen floating sparkles & celebration particles
                val particleCount = 28
                for (i in 0 until particleCount) {
                    val xFrac = ((i * 37) % 100) / 100f
                    val baseY = ((i * 53) % 100) / 100f
                    val yFrac = (baseY - particlePhase * (0.35f + (i % 4) * 0.12f) + 1f) % 1f
                    val px = size.width * xFrac
                    val py = size.height * yFrac
                    drawCircle(
                        color = when (i % 3) {
                            0 -> BrightGold.copy(alpha = 0.72f)
                            1 -> accent.copy(alpha = 0.65f)
                            else -> TextPrimaryWhite.copy(alpha = 0.55f)
                        },
                        radius = (4f + (i % 4) * 2.5f),
                        center = Offset(px, py)
                    )
                }
            }
        }

        // 2. Subtle translucent stage-mic silhouettes glowing behind the gift centerpiece
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .alpha(if (reduceEffects) 0.14f else 0.24f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(5) { idx ->
                val isCenter = idx == 2
                Box(
                    modifier = Modifier
                        .size(if (isCenter) 64.dp else 46.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f))
                        .border(1.2.dp, BrightGold.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = null,
                        tint = if (isCenter) BrightGold else TextPrimaryWhite,
                        modifier = Modifier.size(if (isCenter) 32.dp else 22.dp)
                    )
                }
            }
        }

        // 3. Full-screen layout: keeps top mic stage open & transparent, hero centerpiece, and translucent info card
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top VIP Header Pill (compact at very top so room mics right below show through cleanly)
            Surface(
                color = Color(0x99190B3D),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .border(1.2.dp, BrightGold.copy(alpha = 0.85f), RoundedCornerShape(20.dp))
            ) {
                Text(
                    text = when {
                        hasVideoShowcase -> "🎬 عرض خاص VIP: ${banner.gift.name} ${banner.gift.emoji}"
                        hasCustomArtwork -> "✨ دخول أسطوري VIP يملأ الغرفة ✨"
                        else -> "✨ هدية VIP كبرى تملأ الغرفة ✨"
                    },
                    color = BrightGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            // Centerpiece Hero Gift Visual (video showcase when available, else glowing artwork centerpiece)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset { IntOffset(cinemaOffsetX, cinemaOffsetY) }
                    .scale(lionScaleBoost)
                    .padding(top = if (hasVideoShowcase) 20.dp else 40.dp)
            ) {
                val videoResId = banner.gift.videoRes
                if (hasVideoShowcase && videoResId != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .scale(1.06f)
                                .clip(RoundedCornerShape(28.dp))
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            accent.copy(alpha = 0.42f),
                                            BrightGold.copy(alpha = 0.24f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(DeepSpaceVoid.copy(alpha = 0.85f))
                                .border(
                                    width = 2.4.dp,
                                    brush = Brush.linearGradient(listOf(BrightGold, accent, NeonViolet)),
                                    shape = RoundedCornerShape(24.dp)
                                )
                        ) {
                            Image(
                                painter = painterResource(id = heroArtworkRes),
                                contentDescription = banner.gift.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            GiftVideoShowcasePlayer(
                                videoRes = videoResId,
                                playbackId = banner.playbackId,
                                muted = muteSfx,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                color = DeepSpaceVoid.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .border(1.dp, BrightGold.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                            ) {
                                Text(
                                    text = "عرض خاص VIP ✨",
                                    color = BrightGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(if (hasCustomArtwork) 244.dp else 196.dp)
                                .scale(if (reduceEffects) 1f else pulse)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            accent.copy(alpha = 0.45f),
                                            BrightGold.copy(alpha = 0.20f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Image(
                            painter = painterResource(id = heroArtworkRes),
                            contentDescription = banner.gift.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(if (hasCustomArtwork) 204.dp else 146.dp)
                                .scale(if (reduceEffects) 1f else pulse)
                                .alpha(if (hasCustomArtwork) 0.90f else 0.92f)
                                .clip(RoundedCornerShape(if (hasCustomArtwork) 36.dp else 32.dp))
                                .border(2.2.dp, Brush.linearGradient(listOf(BrightGold, accent)), RoundedCornerShape(if (hasCustomArtwork) 36.dp else 32.dp))
                        )
                        Text(
                            text = banner.gift.emoji,
                            fontSize = if (hasCustomArtwork) 44.sp else 58.sp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 12.dp, y = 10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = banner.gift.name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = BrightGold,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("vip_gift_name")
                )
            }

            // Bottom Translucent VIP Card (Sender -> Recipient + Gift Name + Queue Count)
            Surface(
                color = Color(0xA6190B3D),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(bottom = 16.dp)
                    .border(
                        width = 1.8.dp,
                        brush = Brush.linearGradient(listOf(BrightGold, accent, NeonViolet)),
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "المرسل",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondaryLavender
                            )
                            Text(
                                text = banner.senderName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimaryWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("vip_gift_sender")
                            )
                        }

                        Text(
                            text = "🎁 ⬅",
                            color = BrightGold,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "المستلم",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondaryLavender
                            )
                            Text(
                                text = banner.recipientName,
                                style = MaterialTheme.typography.titleMedium,
                                color = BrightGold,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("vip_gift_recipient")
                            )
                        }
                    }

                    if (queuedCount > 0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "الهدايا التالية في الطابور: $queuedCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondaryLavender
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingHeartsMiniBurst(
    accent: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "miniHearts")
    val rise by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "riseFactor"
    )
    Canvas(modifier = modifier.alpha(1f - rise * 0.75f)) {
        val spots = listOf(0.2f, 0.45f, 0.72f, 0.88f)
        spots.forEachIndexed { idx, xFrac ->
            val y = size.height * (0.85f - rise * (0.65f + idx * 0.1f))
            drawCircle(
                color = if (idx % 2 == 0) accent else BrightGold,
                radius = 5f + (idx % 2) * 3f,
                center = Offset(size.width * xFrac, y)
            )
        }
    }
}
