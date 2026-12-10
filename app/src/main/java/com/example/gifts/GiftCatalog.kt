package com.example.gifts

import androidx.annotation.DrawableRes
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
    @DrawableRes val artworkRes: Int? = null
)

object GiftCatalog {
    /**
     * Add any new gift entry here and it will immediately work across
     * the gift picker, Firestore persistence, priority queue, overlay animations, and SFX engine.
     */
    val definitions: List<GiftDefinition> = listOf(
        GiftDefinition(
            key = "rose",
            name = "وردة",
            emoji = "🌹",
            coinsPrice = 25L,
            pointsValue = 15L,
            tier = GiftTier.LIGHT,
            animationType = GiftAnimationType.QUICK_SLIDE_COMBO,
            durationMs = 2400L,
            soundPeakDelayMs = 120L,
            soundType = GiftSoundType.CHIME_SOFT,
            priority = 10,
            accentColorHex = 0xFFEA3577
        ),
        GiftDefinition(
            key = "heart",
            name = "قلب متوهج",
            emoji = "💜",
            coinsPrice = 50L,
            pointsValue = 30L,
            tier = GiftTier.LIGHT,
            animationType = GiftAnimationType.FLOATING_HEARTS,
            durationMs = 2600L,
            soundPeakDelayMs = 150L,
            soundType = GiftSoundType.HEART_BELL,
            priority = 20,
            accentColorHex = 0xFFC93BFF
        ),
        GiftDefinition(
            key = "coffee",
            name = "قهوة الضيافة",
            emoji = "☕",
            coinsPrice = 75L,
            pointsValue = 45L,
            tier = GiftTier.LIGHT,
            animationType = GiftAnimationType.QUICK_SLIDE_COMBO,
            durationMs = 2500L,
            soundPeakDelayMs = 140L,
            soundType = GiftSoundType.CHIME_SOFT,
            priority = 25,
            accentColorHex = 0xFFF6B92B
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
            accentColorHex = 0xFF1ED18E
        ),
        GiftDefinition(
            key = "crown",
            name = "تاج ملكي",
            emoji = "👑",
            coinsPrice = 150L,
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
            key = "diamond",
            name = "ألماسة",
            emoji = "💎",
            coinsPrice = 300L,
            pointsValue = 200L,
            tier = GiftTier.VIP,
            animationType = GiftAnimationType.DIAMOND_SHOWER,
            durationMs = 4500L,
            soundPeakDelayMs = 380L,
            soundType = GiftSoundType.DIAMOND_GLINT,
            priority = 120,
            accentColorHex = 0xFF38BDF8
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
            priority = 140,
            accentColorHex = 0xFFF6B92B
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
            priority = 200,
            accentColorHex = 0xFF8D3DFF
        ),
        GiftDefinition(
            key = "car",
            name = "سيارة فاخرة",
            emoji = "🚗",
            coinsPrice = 1200L,
            pointsValue = 1000L,
            tier = GiftTier.VIP,
            animationType = GiftAnimationType.CAR_DRIVE_IN,
            durationMs = 5400L,
            soundPeakDelayMs = 300L,
            soundType = GiftSoundType.ENGINE_REV,
            priority = 240,
            accentColorHex = 0xFF38E8FF,
            artworkRes = R.drawable.img_gift_car_1796850477606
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
            artworkRes = R.drawable.img_gift_lion_1796850478336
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
            artworkRes = R.drawable.img_gift_lambo_1796850477930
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
            artworkRes = R.drawable.img_gift_plane_1796850478577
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
            artworkRes = R.drawable.img_gift_palace_1796850478550
        )
    )

    private val byKey: Map<String, GiftDefinition> = definitions.associateBy { it.key }

    fun findByKey(key: String?): GiftDefinition =
        byKey[key] ?: definitions.first()
}
