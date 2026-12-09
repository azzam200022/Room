package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val SawtnaColorScheme = darkColorScheme(
    primary = NeonViolet,
    onPrimary = TextPrimaryWhite,
    primaryContainer = ElectricPurple,
    onPrimaryContainer = TextPrimaryWhite,
    secondary = RoyalGold,
    onSecondary = DeepSpaceVoid,
    secondaryContainer = AmberGlow,
    onSecondaryContainer = DeepSpaceVoid,
    tertiary = GlowingMagenta,
    onTertiary = TextPrimaryWhite,
    background = DeepSpaceVoid,
    onBackground = TextPrimaryWhite,
    surface = DeepVioletSurface,
    onSurface = TextPrimaryWhite,
    surfaceVariant = CardVioletSurface,
    onSurfaceVariant = TextSecondaryLavender,
    outline = CardBorderViolet,
    error = CrimsonDanger,
    onError = TextPrimaryWhite
)

private val SawtnaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun SawtnaTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = SawtnaColorScheme,
            typography = SawtnaTypography,
            shapes = SawtnaShapes,
            content = content
        )
    }
}
