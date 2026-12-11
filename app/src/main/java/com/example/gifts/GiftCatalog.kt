package com.example.gifts

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import com.example.R

enum class GiftTier {
    LIGHT,
    VIP
}

enum class GiftAnimationType {
    QUICK_SLIDE_COMBO,
    FLOATING_HEARTS,
    CROWN_STAGE_ENTRANCE,
    DIAMOND_SHOWER,
    TROPHY_FANFARE,
    ROCKET_CINEMA,
    CAR_DRIVE_IN,
    LION_ROAR_STAGE,
    LAMBO_NITRO_DRIFT,
    JET_FLYOVER,
    PALACE_ROYAL_REVEAL
}

enum class GiftSoundType {
    CHIME_SOFT,
    HEART_BELL,
    ROYAL_SPARKLE,
    DIAMOND_GLINT,
    TROPHY_FANFARE,
    ROCKET_BOOM,
    ENGINE_REV,
    LION_ROAR,
    JET_FLYBY,
    PALACE_CHORD
}

enum class GiftTabCategory {
    MY_GIFTS,
    FEATURED,
    INTERACTIVE
}

/**
 * Extensible schema for adding any new gift in one place.
 * Controls pricing, points, visual tier, animation style, duration, synchronized SFX peak, and queue priority.
 */
data class GiftDefinition(
    val key: String,
    val name: String,
    val emoji: String,
    val coinsPrice: Long,
    val pointsValue: Long,
    val tier: GiftTier,
    val animationType: GiftAnimationType,
    val durationMs: Long,
    val soundPeakDelayMs: Long,
    val soundType: GiftSoundType,
    val priority: Int,
    val accentColorHex: Long,
    @DrawableRes val artworkRes: Int? = null,
    @RawRes val videoRes: Int? = null,
    val inMainGrid: Boolean = true,
    val isInteractive: Boolean = false
)

object GiftCatalog {
    /**
     * First 10 gifts mirror the exact 2x5 Voice Room gift drawer layout:
     * Row 1: وردة جميلة (5), قلب الحب (10), تاج الملك (20), نجمة مميزة (30), هدية مميزة (50)
     * Row 2: دب لطيف (75), قهوة فاخرة (100), سيارة فاخرة (150), ألعاب نارية (200), ألماس (300)
     * Additional VIP/interactive gifts appear under their respective category tabs.
     */
    val definitions: List<GiftDefinition> = listOf(
        GiftDefinition(
            key = "rose",
            name = "وردة جميلة",
            emoji = "🌹",
            coinsPrice = 5L,
            pointsValue = 15L,
            tier = GiftTier.LIGHT,
            animationType = GiftAnimationType.QUICK_SLIDE_COMBO,
            durationMs = 2400L,
            soundPeakDelayMs = 120L,
            soundType = GiftSoundType.CHIME_SOFT,
            priority = 10,
            accentColorHex = 0xFFEA3577,
            isInteractive = true
        ),
        GiftDefinition(
            key = "heart",
            name = "قلب الحب",
            emoji = "💜",
            coinsPrice = 10L,
            pointsValue = 30L,
            tier = GiftTier.LIGHT,
            animationType = GiftAnimationType.FLOATING_HEARTS,
            durationMs = 2600L,
            soundPeakDelayMs = 150L,
            soundType = GiftSoundType.HEART_BELL,
            priority = 20,
            accentColorHex = 0xFFC93BFF,
            isInteractive = true
        ),
        GiftDefinition(
            key = "crown",
            name = "تاج الملك",
            emoji = "👑",
            coinsPrice = 20L,
            pointsValue = 100L,
            tier = GiftTier.VIP,
            animationType = GiftAnimationType.CROWN_STAGE_ENTRANCE,
            durationMs = 4200L,
            soundPeakDelayMs = 360L,
            soundType = GiftSoundType.ROYAL_SPARKLE,
            priority = 100,
            accentColorHex = 0xFFFFD65A
        ),
        GiftDefinition(
            key = "star_vip",
            name = "نجمة مميزة",
            emoji = "🌟",
            coinsPrice = 30L,
            pointsValue = 60L,
            tier = GiftTier.LIGHT,
            animationType = GiftAnimationType.QUICK_SLIDE_COMBO,
            durationMs = 2500L,
            soundPeakDelayMs = 120L,
            soundType = GiftSoundType.ROYAL_SPARKLE,
            priority = 24,
            accentColorHex = 0xFFC084FC,
            isInteractive = true
        ),
        GiftDefinition(
            key = "gift_box",
            name = "هدية مميزة",
            emoji = "🎁",
            coinsPrice = 50L,
            pointsValue = 120L,
            tier = GiftTier.VIP,
            animationType = GiftAnimationType.CROWN_STAGE_ENTRANCE,
            durationMs = 4000L,
            soundPeakDelayMs = 320L,
            soundType = GiftSoundType.ROYAL_SPARKLE,
            priority = 110,
            accentColorHex = 0xFFD946EF,
            artworkRes = R.drawable.img_gift_box_1796838343140
        ),
        GiftDefinition(
            key = "teddy",
            name = "دب لطيف",
            emoji = "🧸",
            coinsPrice = 75L,
            pointsValue = 90L,
            tier = GiftTier.LIGHT,
            animationType = GiftAnimationType.FLOATING_HEARTS,
            durationMs = 2600L,
            soundPeakDelayMs = 140L,
            soundType = GiftSoundType.HEART_BELL,
            priority = 28,
            accentColorHex = 0xFFF59E0B,
            isInteractive = true
        ),
        GiftDefinition(
            key = "coffee",
            name = "قهوة فاخرة",
            emoji = "☕",
            coinsPrice = 100L,
            pointsValue = 120L,
            tier = GiftTier.LIGHT,
            animationType = GiftAnimationType.QUICK_SLIDE_COMBO,
            durationMs = 2500L,
            soundPeakDelayMs = 140L,
            soundType = GiftSoundType.CHIME_SOFT,
            priority = 32,
            accentColorHex = 0xFFF6B92B,
            isInteractive = true
        ),
        GiftDefinition(
            key = "car",
            name = "سيارة فاخرة",
            emoji = "🚗",
            coinsPrice = 150L,
            pointsValue = 1000L,
            tier = GiftTier.VIP,
            animationType = GiftAnimationType.CAR_DRIVE_IN,
            durationMs = 10200L,
            soundPeakDelayMs = 300L,
            soundType = GiftSoundType.ENGINE_REV,
            priority = 240,
            accentColorHex = 0xFF38E8FF,
            artworkRes = R.drawable.img_gift_car_1796850477606,
            videoRes = R.raw.gift_car_showcase
        ),
        GiftDefinition(
            key = "fireworks",
            name = "ألعاب نارية",
            emoji = "🎆",
            coinsPrice = 200L,
            pointsValue = 450L,
            tier = GiftTier.VIP,
            animationType = GiftAnimationType.TROPHY_FANFARE,
            durationMs = 4600L,
            soundPeakDelayMs = 350L,
            soundType = GiftSoundType.TROPHY_FANFARE,
            priority = 180,
            accentColorHex = 0xFFFF6B9D
        ),
        GiftDefinition(
            key = "diamond",
            name = "ألماس",
            emoji = "💎",
            coinsPrice = 300L,
            pointsValue = 500L,
            tier = GiftTier.VIP,
            animationType = GiftAnimationType.DIAMOND_SHOWER,
            durationMs = 4500L,
            soundPeakDelayMs = 380L,
            soundType = GiftSoundType.DIAMOND_GLINT,
            priority = 190,
            accentColorHex = 0xFF38BDF8
        ),
        GiftDefinition(
            key = "clap",
            name = "تصفيق حار",
            emoji = "👏",
            coinsPrice = 100L,
            pointsValue = 60L,
            tier = GiftTier.LIGHT,
            animationType = GiftAnimationType.QUICK_SLIDE_COMBO,
            durationMs = 2500L,
            soundPeakDelayMs = 120L,
            soundType = GiftSoundType.ROYAL_SPARKLE,
            priority = 30,
            accentColorHex = 0xFF1ED18E,
            inMainGrid = false,
            isInteractive = true
        ),
        GiftDefinition(
            key = "trophy",
            name = "كأس البطولة",
            emoji = "🏆",
            coinsPrice = 500L,
            pointsValue = 350L,
            tier = GiftTier.VIP,
            animationType = GiftAnimationType.TROPHY_FANFARE,
            durationMs = 4800L,
            soundPeakDelayMs = 420L,
            soundType = GiftSoundType.TROPHY_FANFARE,
            priority = 210,
            accentColorHex = 0xFFF6B92B,
            inMainGrid = false
        ),
        GiftDefinition(
            key = "rocket",
            name = "صاروخ الحماس",
            emoji = "🚀",
            coinsPrice = 1000L,
            pointsValue = 750L,
            tier = GiftTier.VIP,
            animationType = GiftAnimationType.ROCKET_CINEMA,
            durationMs = 5200L,
            soundPeakDelayMs = 460L,
            soundType = GiftSoundType.ROCKET_BOOM,
            priority = 220,
            accentColorHex = 0xFF8D3DFF,
            inMainGrid = false
        ),
        GiftDefinition(
            key = "lion",
            name = "أسد ملكي",
            emoji = "🦁",
            coinsPrice = 1500L,
            pointsValue = 1300L,
            tier = GiftTier.VIP,
            animationType = GiftAnimationType.LION_ROAR_STAGE,
            durationMs = 5800L,
            soundPeakDelayMs = 360L,
            soundType = GiftSoundType.LION_ROAR,
            priority = 280,
            accentColorHex = 0xFFFFB830,
            artworkRes = R.drawable.img_gift_lion_1796850478336,
            inMainGrid = false
        ),
        GiftDefinition(
            key = "lamborghini",
            name = "لمبرجيني",
            emoji = "🏎️",
            coinsPrice = 1800L,
            pointsValue = 1600L,
            tier = GiftTier.VIP,
            animationType = GiftAnimationType.LAMBO_NITRO_DRIFT,
            durationMs = 6200L,
            soundPeakDelayMs = 300L,
            soundType = GiftSoundType.ENGINE_REV,
            priority = 320,
            accentColorHex = 0xFFF59E0B,
            artworkRes = R.drawable.img_gift_lambo_1796850477930,
            inMainGrid = false
        ),
        GiftDefinition(
            key = "airplane",
            name = "طيارة خاصة",
            emoji = "✈️",
            coinsPrice = 2200L,
            pointsValue = 2000L,
            tier = GiftTier.VIP,
            animationType = GiftAnimationType.JET_FLYOVER,
            durationMs = 6500L,
            soundPeakDelayMs = 350L,
            soundType = GiftSoundType.JET_FLYBY,
            priority = 360,
            accentColorHex = 0xFF60A5FA,
            artworkRes = R.drawable.img_gift_plane_1796850478577,
            inMainGrid = false
        ),
        GiftDefinition(
            key = "palace",
            name = "قصر ملكي",
            emoji = "🏰",
            coinsPrice = 2500L,
            pointsValue = 2400L,
            tier = GiftTier.VIP,
            animationType = GiftAnimationType.PALACE_ROYAL_REVEAL,
            durationMs = 7000L,
            soundPeakDelayMs = 420L,
            soundType = GiftSoundType.PALACE_CHORD,
            priority = 400,
            accentColorHex = 0xFFFFD65A,
            artworkRes = R.drawable.img_gift_palace_1796850478550,
            inMainGrid = false
        )
    )

    private val byKey: Map<String, GiftDefinition> = definitions.associateBy { it.key }

    fun findByKey(key: String?): GiftDefinition =
        byKey[key] ?: definitions.first()

    fun forTab(tab: GiftTabCategory): List<GiftDefinition> = when (tab) {
        GiftTabCategory.MY_GIFTS -> definitions.filter { it.inMainGrid }
        GiftTabCategory.FEATURED -> definitions.filter { it.tier == GiftTier.VIP }
        GiftTabCategory.INTERACTIVE -> definitions.filter { it.isInteractive }
    }
}
