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
    val coins: Long = 2500L,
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
    val hostName: String = "أسد العرب",
    val title: String = "غرفة الأصدقاء",
    val subtitle: String = "أهلاً وسهلاً بكم",
    val visibility: String = "public",
    val verified: Boolean = true,
    val level: Long = 5L,
    val listenersCount: Long = 112L,
    val viewsCount: Long = 1200L,
    val hostMicMuted: Boolean = false,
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

data class GiftOption(
    val key: String,
    val title: String,
    val emoji: String,
    val coins: Long
)

object SawtnaCatalog {
    val gifts = listOf(
        GiftOption("rose", "وردة", "🌹", 25L),
        GiftOption("heart", "قلب متوهج", "💜", 50L),
        GiftOption("crown", "تاج ملكي", "👑", 150L),
        GiftOption("diamond", "ألماسة", "💎", 300L),
        GiftOption("trophy", "كأس البطولة", "🏆", 500L),
        GiftOption("rocket", "صاروخ الحماس", "🚀", 1000L)
    )
}
