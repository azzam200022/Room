package com.example.gifts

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
    ROCKET_CINEMA
}

enum class GiftSoundType {
    CHIME_SOFT,
    HEART_BELL,
    ROYAL_SPARKLE,
    DIAMOND_GLINT,
    TROPHY_FANFARE,
    ROCKET_BOOM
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
    val accentColorHex: Long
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
        )
    )

    private val byKey: Map<String, GiftDefinition> = definitions.associateBy { it.key }

    fun findByKey(key: String?): GiftDefinition =
        byKey[key] ?: definitions.first()
}
