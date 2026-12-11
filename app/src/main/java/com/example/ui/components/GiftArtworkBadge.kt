package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gifts.GiftDefinition
import com.example.ui.theme.BrightGold
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.TextPrimaryWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders rich glossy 3D-inspired gift visuals matching the dark-cosmic purple cards.
 * Uses bundled high-res artwork when present and custom multi-layered Canvas art otherwise.
 */
@Composable
fun GiftArtworkBadge(
    gift: GiftDefinition,
    modifier: Modifier = Modifier
) {
    val accent = Color(gift.accentColorHex)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.radialGradient(
                    listOf(
                        accent.copy(alpha = 0.28f),
                        Color(0xFF1A0B38),
                        Color(0xFF110627)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (gift.artworkRes != null) {
            Image(
                painter = painterResource(id = gift.artworkRes),
                contentDescription = gift.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            when (gift.key) {
                "rose" -> RoseBouquetArt(Modifier.fillMaxSize().padding(4.dp))
                "heart" -> GlowingHeartArt(Modifier.fillMaxSize().padding(4.dp))
                "crown" -> KingCrownArt(Modifier.fillMaxSize().padding(4.dp))
                "star_vip" -> NeonStarArt(Modifier.fillMaxSize().padding(4.dp))
                "teddy" -> CuteTeddyArt(Modifier.fillMaxSize().padding(4.dp))
                "coffee" -> LatteCoffeeArt(Modifier.fillMaxSize().padding(4.dp))
                "fireworks" -> FireworksBurstArt(Modifier.fillMaxSize().padding(3.dp))
                "diamond" -> FacetedDiamondArt(Modifier.fillMaxSize().padding(4.dp))
                else -> Text(text = gift.emoji, fontSize = 24.sp)
            }
        }
    }
}

@Composable
private fun RoseBouquetArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h * 0.45f

        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0x66FF2E7E), Color.Transparent), center = Offset(cx, cy), radius = w * 0.55f),
            radius = w * 0.55f,
            center = Offset(cx, cy)
        )
        // Stems & leaves
        drawLine(Color(0xFF1B8A5A), Offset(cx - w * 0.14f, cy), Offset(cx, h * 0.90f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        drawLine(Color(0xFF22B073), Offset(cx + w * 0.14f, cy), Offset(cx, h * 0.90f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        drawLine(Color(0xFF1EA068), Offset(cx, cy - h * 0.05f), Offset(cx, h * 0.92f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)

        // Buds
        val roseSpots = listOf(
            Offset(cx - w * 0.18f, cy + h * 0.02f),
            Offset(cx + w * 0.18f, cy + h * 0.02f),
            Offset(cx, cy - h * 0.14f),
            Offset(cx, cy + h * 0.08f)
        )
        roseSpots.forEachIndexed { idx, pos ->
            val r = if (idx == 2) w * 0.17f else w * 0.15f
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFF6B9D), Color(0xFFD90429), Color(0xFF7B001C)), center = Offset(pos.x - r * 0.25f, pos.y - r * 0.25f), radius = r * 1.3f),
                radius = r,
                center = pos
            )
            drawCircle(Color(0xFFFFB3C6), radius = r * 0.28f, center = Offset(pos.x - r * 0.2f, pos.y - r * 0.2f))
        }
    }
}

@Composable
private fun GlowingHeartArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h * 0.52f
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0x88D946EF), Color.Transparent), center = Offset(cx, cy), radius = w * 0.52f),
            radius = w * 0.52f,
            center = Offset(cx, cy)
        )
        val path = Path().apply {
            moveTo(cx, h * 0.84f)
            cubicTo(w * 0.08f, h * 0.56f, w * 0.06f, h * 0.20f, cx, h * 0.34f)
            cubicTo(w * 0.94f, h * 0.20f, w * 0.92f, h * 0.56f, cx, h * 0.84f)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.linearGradient(listOf(Color(0xFFF0ABFC), Color(0xFFC026D3), Color(0xFF7E22CE)))
        )
        drawPath(path = path, color = Color(0xFFFDF4FF).copy(alpha = 0.7f), style = Stroke(width = 2.2f))
        drawCircle(Color.White.copy(alpha = 0.75f), radius = w * 0.07f, center = Offset(w * 0.33f, h * 0.35f))
    }
}

@Composable
private fun KingCrownArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.14f, h * 0.74f)
            lineTo(w * 0.10f, h * 0.32f)
            lineTo(w * 0.32f, h * 0.52f)
            lineTo(w * 0.50f, h * 0.20f)
            lineTo(w * 0.68f, h * 0.52f)
            lineTo(w * 0.90f, h * 0.32f)
            lineTo(w * 0.86f, h * 0.74f)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(listOf(BrightGold, RoyalGold, Color(0xFFB45309)))
        )
        drawPath(path = path, color = Color(0xFFFFFBEB), style = Stroke(width = 1.8f))
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFB45309), BrightGold, Color(0xFFB45309))),
            topLeft = Offset(w * 0.13f, h * 0.72f),
            size = Size(w * 0.74f, h * 0.12f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawCircle(Color(0xFFEF4444), radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.56f))
        drawCircle(BrightGold, radius = w * 0.05f, center = Offset(w * 0.50f, h * 0.19f))
        drawCircle(BrightGold, radius = w * 0.045f, center = Offset(w * 0.11f, h * 0.31f))
        drawCircle(BrightGold, radius = w * 0.045f, center = Offset(w * 0.89f, h * 0.31f))
    }
}

@Composable
private fun NeonStarArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        drawCircle(
            brush = Brush.radialGradient(listOf(NeonViolet.copy(alpha = 0.6f), Color.Transparent), center = Offset(cx, cy), radius = w * 0.54f),
            radius = w * 0.54f,
            center = Offset(cx, cy)
        )
        val outerR = w * 0.40f
        val innerR = w * 0.18f
        val path = Path()
        for (i in 0 until 10) {
            val angle = (-90.0 + i * 36.0) * PI / 180.0
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + (cos(angle) * r).toFloat()
            val y = cy + (sin(angle) * r).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, brush = Brush.linearGradient(listOf(Color(0xFFF3E8FF), Color(0xFFC084FC), Color(0xFF7C3AED))))
        drawPath(path, color = Color.White.copy(alpha = 0.8f), style = Stroke(width = 2f))
    }
}

@Composable
private fun CuteTeddyArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val furLight = Color(0xFFE7B68A)
        val furDark = Color(0xFFB77B4A)
        // Ears
        drawCircle(furDark, radius = w * 0.13f, center = Offset(w * 0.28f, h * 0.25f))
        drawCircle(furDark, radius = w * 0.13f, center = Offset(w * 0.72f, h * 0.25f))
        // Body
        drawCircle(brush = Brush.radialGradient(listOf(furLight, furDark)), radius = w * 0.26f, center = Offset(cx, h * 0.68f))
        // Head
        drawCircle(brush = Brush.radialGradient(listOf(furLight, furDark)), radius = w * 0.24f, center = Offset(cx, h * 0.38f))
        // Muzzle
        drawCircle(Color(0xFFFDE6C8), radius = w * 0.10f, center = Offset(cx, h * 0.43f))
        // Eyes & nose
        drawCircle(Color(0xFF1F1209), radius = w * 0.03f, center = Offset(w * 0.41f, h * 0.35f))
        drawCircle(Color(0xFF1F1209), radius = w * 0.03f, center = Offset(w * 0.59f, h * 0.35f))
        drawCircle(Color(0xFF3E2414), radius = w * 0.035f, center = Offset(cx, h * 0.41f))
        // Red bow
        drawCircle(Color(0xFFEF4444), radius = w * 0.06f, center = Offset(cx, h * 0.57f))
    }
}

@Composable
private fun LatteCoffeeArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        // Saucer
        drawOval(
            color = Color(0xFFD6D3D1),
            topLeft = Offset(w * 0.14f, h * 0.66f),
            size = Size(w * 0.72f, h * 0.20f)
        )
        // Cup body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(TextPrimaryWhite, Color(0xFFE5E7EB))),
            topLeft = Offset(w * 0.23f, h * 0.34f),
            size = Size(w * 0.52f, h * 0.40f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        // Handle
        drawCircle(
            color = TextPrimaryWhite,
            radius = w * 0.10f,
            center = Offset(w * 0.77f, h * 0.50f),
            style = Stroke(width = w * 0.05f)
        )
        // Latte foam top
        drawOval(
            brush = Brush.radialGradient(listOf(Color(0xFF92400E), Color(0xFF451A03))),
            topLeft = Offset(w * 0.25f, h * 0.28f),
            size = Size(w * 0.48f, h * 0.18f)
        )
        drawCircle(Color(0xFFFEF3C7), radius = w * 0.05f, center = Offset(cx, h * 0.37f))
    }
}

@Composable
private fun FireworksBurstArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2f, h * 0.48f)
        val rays = 14
        for (i in 0 until rays) {
            val angle = (i * (360.0 / rays)) * PI / 180.0
            val len = if (i % 2 == 0) w * 0.40f else w * 0.28f
            val end = Offset(center.x + (cos(angle) * len).toFloat(), center.y + (sin(angle) * len).toFloat())
            val col = when (i % 3) {
                0 -> BrightGold
                1 -> Color(0xFFFF4D94)
                else -> Color(0xFF38BDF8)
            }
            drawLine(col, center, end, strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawCircle(col, radius = 3.2f, center = end)
        }
        drawCircle(Color.White, radius = w * 0.08f, center = center)
    }
}

@Composable
private fun FacetedDiamondArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val topLeft = Offset(w * 0.28f, h * 0.22f)
        val topRight = Offset(w * 0.72f, h * 0.22f)
        val midLeft = Offset(w * 0.14f, h * 0.44f)
        val midRight = Offset(w * 0.86f, h * 0.44f)
        val bottom = Offset(cx, h * 0.84f)

        val outer = Path().apply {
            moveTo(topLeft.x, topLeft.y)
            lineTo(topRight.x, topRight.y)
            lineTo(midRight.x, midRight.y)
            lineTo(bottom.x, bottom.y)
            lineTo(midLeft.x, midLeft.y)
            close()
        }
        drawPath(
            outer,
            brush = Brush.linearGradient(listOf(Color(0xFFE0F2FE), Color(0xFF38BDF8), Color(0xFF0284C7)))
        )
        drawLine(Color.White.copy(alpha = 0.8f), midLeft, midRight, strokeWidth = 2f)
        drawLine(Color.White.copy(alpha = 0.75f), topLeft, bottom, strokeWidth = 1.6f)
        drawLine(Color.White.copy(alpha = 0.75f), topRight, bottom, strokeWidth = 1.6f)
        drawPath(outer, color = Color(0xFFBAE6FD), style = Stroke(width = 2f))
    }
}
