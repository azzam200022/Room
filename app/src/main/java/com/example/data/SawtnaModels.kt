package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "مستخدم مميز",
    val shortId: String = "10248",
    val avatarKey: String = "crown_mic",
    val verified: Boolean = true,
    val points: Long = 8500L,
    val trophies: Long = 12L,
    val giftsReceived: Long = 125L,
    val giftsSent: Long = 18L,
    val coins: Long = 5000L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val friendUid: String = "",
    val displayName: String = "",
    val avatarKey: String = "avatar_man_1",
    val status: String = "friend",
    val presence: String = "online",
    val lastSeenLabel: String = "متصل الآن",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DirectMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val fromSelf: Boolean = true,
    val text: String = "",
    val giftKey: String? = null,
    val giftLabel: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VoiceRoom(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "أبو علي",
    val title: String = "غرفة صوتنا",
    val subtitle: String = "أهلاً وسهلاً بكم",
    val announcement: String = "مرحباً بكم في غرفة صوتنا، استمتعوا بالجلسة مع أصدقائكم",
    val visibility: String = "public",
    val verified: Boolean = true,
    val level: Long = 5L,
    val listenersCount: Long = 12L,
    val viewsCount: Long = 1200L,
    val hostMicMuted: Boolean = false,
    val muteAll: Boolean = false,
    val seatsLocked: Boolean = false,
    val lockedSeats: List<Int> = emptyList(),
    val activeMicCount: Long = 7L,
    val chatEnabled: Boolean = true,
    val giftsEnabled: Boolean = true,
    val showJoinLeaveAlerts: Boolean = true,
    val moderatorNames: List<String> = emptyList(),
    val adminSharePercent: Long = 20L,
    val recipientSharePercent: Long = 50L,
    val ownerSharePercent: Long = 30L,
    val totalGiftCoins: Long = 0L,
    val adminEarnedCoins: Long = 0L,
    val recipientEarnedCoins: Long = 0L,
    val ownerEarnedCoins: Long = 0L,
    val claimableOwnerCoins: Long = 0L,
    val memberUids: List<String> = emptyList(),
    val seatNames: List<String> = emptyList(),
    val lastGiftSender: String? = null,
    val lastGiftName: String? = null,
    val lastGiftReceiver: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomMessage(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val roomVisibility: String = "public",
    val senderId: String = "",
    val senderName: String = "",
    val senderAvatar: String = "avatar_man_1",
    val senderCrown: Boolean = false,
    val messageType: String = "chat",
    val text: String = "",
    val giftKey: String? = null,
    val giftTitle: String? = null,
    val giftRecipient: String? = null,
    val giftCoins: Long? = null,
    val adminShareCoins: Long? = null,
    val recipientShareCoins: Long? = null,
    val ownerShareCoins: Long? = null,
    val adminPercent: Long? = null,
    val recipientPercent: Long? = null,
    val ownerPercent: Long? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gameType: String = "ludo",
    val result: String = "win",
    val pointsEarned: Long = 0L,
    val opponentName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class GiftSplitBreakdown(
    val totalCoins: Long,
    val adminCoins: Long,
    val recipientCoins: Long,
    val ownerCoins: Long,
    val adminPercent: Long,
    val recipientPercent: Long,
    val ownerPercent: Long
)

fun calculateGiftSplit(
    totalCoins: Long,
    adminSharePercent: Long,
    recipientSharePercent: Long,
    ownerSharePercent: Long
): GiftSplitBreakdown {
    val safeTotal = totalCoins.coerceAtLeast(0L)
    val rawAdmin = adminSharePercent.coerceIn(0L, 100L)
    val rawRecipient = recipientSharePercent.coerceIn(0L, 100L)
    val rawOwner = ownerSharePercent.coerceIn(0L, 100L)
    val sum = rawAdmin + rawRecipient + rawOwner

    val (normAdmin, normRecipient, normOwner) = if (sum == 100L) {
        Triple(rawAdmin, rawRecipient, rawOwner)
    } else if (sum <= 0L) {
        Triple(20L, 50L, 30L)
    } else {
        val a = (rawAdmin * 100L) / sum
        val o = (rawOwner * 100L) / sum
        val r = (100L - a - o).coerceAtLeast(0L)
        Triple(a, r, o)
    }

    val adminCoins = (safeTotal * normAdmin) / 100L
    val ownerCoins = (safeTotal * normOwner) / 100L
    val recipientCoins = (safeTotal - adminCoins - ownerCoins).coerceAtLeast(0L)

    return GiftSplitBreakdown(
        totalCoins = safeTotal,
        adminCoins = adminCoins,
        recipientCoins = recipientCoins,
        ownerCoins = ownerCoins,
        adminPercent = normAdmin,
        recipientPercent = normRecipient,
        ownerPercent = normOwner
    )
}

