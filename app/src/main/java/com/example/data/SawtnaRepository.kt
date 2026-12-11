package com.example.data

import android.content.Context
import com.example.R
import com.example.gifts.GiftDefinition
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SawtnaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("يجب تسجيل الدخول عبر Google قبل الوصول للبيانات.")
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    logStreamError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeFriends(userId: String): Flow<List<FriendEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/friends"
        emitAll(
            db.collection("users").document(uid).collection("friends")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FriendEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.presence == "online" }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeDirectMessages(userId: String, friendId: String): Flow<List<DirectMessage>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/friends/$friendId/messages"
        emitAll(
            db.collection("users").document(uid).collection("friends")
                .document(friendId).collection("messages")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DirectMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observePublicRooms(): Flow<List<VoiceRoom>> = flow {
        val uid = requireUserId()
        val path = "rooms"
        emitAll(
            db.collection("rooms")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        VoiceRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.listenersCount }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeRoomMessages(roomId: String): Flow<List<RoomMessage>> = flow {
        val uid = requireUserId()
        val path = "rooms/$roomId/messages"
        emitAll(
            db.collection("rooms").document(roomId).collection("messages")
                .whereEqualTo("roomVisibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RoomMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeGameRecords(userId: String): Flow<List<GameRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/gameRecords"
        emitAll(
            db.collection("users").document(uid).collection("gameRecords")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GameRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun ensureInitialUserData(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        return try {
            val userDocRef = db.collection("users").document(uid)
            val userSnap = userDocRef.get().await()
            val cleanName = user.displayName
                ?.trim()
                ?.take(36)
                ?.takeIf { it.isNotBlank() }
                ?: "مستخدم مميز"

            if (!userSnap.exists()) {
                val shortCode = (10000 + (uid.hashCode().let { kotlin.math.abs(it) } % 89999)).toString()
                val profilePayload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "shortId" to shortCode,
                    "avatarKey" to "crown_mic",
                    "verified" to true,
                    "points" to 8500L,
                    "trophies" to 12L,
                    "giftsReceived" to 125L,
                    "giftsSent" to 18L,
                    "coins" to 5000L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userDocRef.set(profilePayload).await()
            }

            // Seed starter friends if empty
            val friendsCol = userDocRef.collection("friends")
            val friendsSnap = friendsCol.limit(1).get().await()
            if (friendsSnap.isEmpty) {
                val starterFriends = listOf(
                    Triple("friend_ahmed", "أحمد كريم", Triple("avatar_man_1", "friend", "online" to "متصل الآن")),
                    Triple("friend_sara", "سارة محمد", Triple("avatar_woman_1", "friend", "online" to "متصل الآن")),
                    Triple("friend_ali", "علي حسين", Triple("avatar_man_2", "friend", "recent" to "قبل ساعة")),
                    Triple("friend_noor", "نور الهدى", Triple("avatar_woman_2", "friend", "recent" to "قبل ساعتين")),
                    Triple("req_khaled", "خالد المنصور", Triple("avatar_lion", "request_incoming", "online" to "متصل الآن")),
                    Triple("req_layla", "ليلى العتيبي", Triple("avatar_rose", "request_incoming", "recent" to "منذ ٥ دقائق"))
                )
                for ((fId, name, meta) in starterFriends) {
                    val (avatar, status, presencePair) = meta
                    friendsCol.document(fId).set(
                        mapOf(
                            "userId" to uid,
                            "friendUid" to fId,
                            "displayName" to name,
                            "avatarKey" to avatar,
                            "status" to status,
                            "presence" to presencePair.first,
                            "lastSeenLabel" to presencePair.second,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                friendsCol.document("friend_ahmed").collection("messages").document("welcome_1").set(
                    mapOf(
                        "senderId" to "friend_ahmed",
                        "senderName" to "أحمد كريم",
                        "fromSelf" to false,
                        "text" to "أهلاً بك في صوتنا! هل أنت جاهز لجولة لودو أو دردشة في الغرفة؟",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Seed starter public voice rooms if none exist
            val roomsSnap = db.collection("rooms")
                .whereEqualTo("visibility", "public")
                .limit(1)
                .get()
                .await()
            if (roomsSnap.isEmpty) {
                val mainRoomId = "room_friends_main"
                db.collection("rooms").document(mainRoomId).set(
                    mapOf(
                        "hostId" to uid,
                        "hostName" to "أبو علي",
                        "title" to "غرفة صوتنا",
                        "subtitle" to "أهلاً وسهلاً بكم",
                        "announcement" to "مرحباً بكم في غرفة صوتنا، استمتعوا بالجلسة مع أصدقائكم",
                        "visibility" to "public",
                        "verified" to true,
                        "level" to 5L,
                        "listenersCount" to 12L,
                        "viewsCount" to 1200L,
                        "hostMicMuted" to false,
                        "muteAll" to false,
                        "seatsLocked" to false,
                        "lockedSeats" to emptyList<Int>(),
                        "activeMicCount" to 7L,
                        "chatEnabled" to true,
                        "giftsEnabled" to true,
                        "showJoinLeaveAlerts" to true,
                        "moderatorNames" to listOf("سارة"),
                        "adminSharePercent" to 20L,
                        "recipientSharePercent" to 50L,
                        "ownerSharePercent" to 30L,
                        "totalGiftCoins" to 0L,
                        "adminEarnedCoins" to 0L,
                        "recipientEarnedCoins" to 0L,
                        "ownerEarnedCoins" to 0L,
                        "claimableOwnerCoins" to 0L,
                        "memberUids" to listOf(uid),
                        "seatNames" to listOf("أبو علي", "سارة", "محمد", "", "", "", ""),
                        "lastGiftSender" to "أحمد",
                        "lastGiftName" to "وردة جميلة",
                        "lastGiftReceiver" to "أبو علي",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

                val starterMessages = listOf(
                    mapOf(
                        "roomId" to mainRoomId,
                        "roomVisibility" to "public",
                        "senderId" to uid,
                        "senderName" to "سارة",
                        "senderAvatar" to "avatar_woman_1",
                        "senderCrown" to true,
                        "messageType" to "system",
                        "text" to "تم إلقاء وضعك بواسطة سارة",
                        "createdAt" to FieldValue.serverTimestamp()
                    ),
                    mapOf(
                        "roomId" to mainRoomId,
                        "roomVisibility" to "public",
                        "senderId" to uid,
                        "senderName" to "خالد",
                        "senderAvatar" to "avatar_lion",
                        "senderCrown" to false,
                        "messageType" to "system",
                        "text" to "انضم خالد إلى الغرفة",
                        "createdAt" to FieldValue.serverTimestamp()
                    ),
                    mapOf(
                        "roomId" to mainRoomId,
                        "roomVisibility" to "public",
                        "senderId" to uid,
                        "senderName" to "أحمد",
                        "senderAvatar" to "avatar_man_1",
                        "senderCrown" to false,
                        "messageType" to "system",
                        "text" to "غادر أحمد من الغرفة",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                starterMessages.forEachIndexed { idx, payload ->
                    db.collection("rooms").document(mainRoomId)
                        .collection("messages").document("seed_msg_$idx")
                        .set(payload)
                        .await()
                }

                val secondRoomId = "room_jalsa_friends"
                db.collection("rooms").document(secondRoomId).set(
                    mapOf(
                        "hostId" to uid,
                        "hostName" to cleanName,
                        "title" to "جلسة أصدقاء",
                        "subtitle" to "سوالف وتحديات وموسيقى",
                        "visibility" to "public",
                        "verified" to true,
                        "level" to 4L,
                        "listenersCount" to 234L,
                        "viewsCount" to 1200L,
                        "hostMicMuted" to false,
                        "memberUids" to listOf(uid),
                        "seatNames" to listOf("مشرف", "سعد", cleanName, "نور", "علي"),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun sendRoomChatMessage(
        roomId: String,
        senderName: String,
        senderAvatar: String,
        text: String
    ): Result<Unit> {
        val cleanText = text.trim().take(290)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("الرسالة فارغة"))
        val path = "rooms/$roomId/messages"
        return try {
            val uid = requireUserId()
            val msgRef = db.collection("rooms").document(roomId).collection("messages").document()
            val payload = mapOf(
                "roomId" to roomId,
                "roomVisibility" to "public",
                "senderId" to uid,
                "senderName" to senderName.take(36).ifBlank { "مستخدم" },
                "senderAvatar" to senderAvatar,
                "senderCrown" to true,
                "messageType" to "chat",
                "text" to cleanText,
                "createdAt" to FieldValue.serverTimestamp()
            )
            msgRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendRoomGift(
        room: VoiceRoom,
        senderName: String,
        senderAvatar: String,
        gift: GiftDefinition,
        recipientName: String,
        currentCoins: Long
    ): Result<GiftSplitBreakdown> {
        val path = "rooms/${room.id}/messages"
        return try {
            val uid = requireUserId()
            if (!room.giftsEnabled && room.hostId != uid) {
                return Result.failure(IllegalStateException("أغلق مالك الروم إرسال الهدايا مؤقتاً"))
            }
            val split = calculateGiftSplit(
                totalCoins = gift.coinsPrice,
                adminSharePercent = room.adminSharePercent,
                recipientSharePercent = room.recipientSharePercent,
                ownerSharePercent = room.ownerSharePercent
            )
            val msgRef = db.collection("rooms").document(room.id).collection("messages").document()
            val giftPayload = mapOf(
                "roomId" to room.id,
                "roomVisibility" to room.visibility,
                "senderId" to uid,
                "senderName" to senderName.take(36).ifBlank { "مستخدم" },
                "senderAvatar" to senderAvatar,
                "senderCrown" to true,
                "messageType" to "gift",
                "text" to "أرسل ${gift.name} لـ $recipientName (المدير ${split.adminCoins} • المستلم ${split.recipientCoins} • المالك ${split.ownerCoins})",
                "giftKey" to gift.key,
                "giftTitle" to gift.name,
                "giftRecipient" to recipientName.take(36),
                "giftCoins" to gift.coinsPrice,
                "adminShareCoins" to split.adminCoins,
                "recipientShareCoins" to split.recipientCoins,
                "ownerShareCoins" to split.ownerCoins,
                "adminPercent" to split.adminPercent,
                "recipientPercent" to split.recipientPercent,
                "ownerPercent" to split.ownerPercent,
                "createdAt" to FieldValue.serverTimestamp()
            )
            msgRef.set(giftPayload).await()

            // Update room banner metadata and 3-way gift split ledger
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "lastGiftSender" to senderName.take(36),
                    "lastGiftName" to gift.name,
                    "lastGiftReceiver" to recipientName.take(36),
                    "totalGiftCoins" to FieldValue.increment(split.totalCoins),
                    "adminEarnedCoins" to FieldValue.increment(split.adminCoins),
                    "recipientEarnedCoins" to FieldValue.increment(split.recipientCoins),
                    "ownerEarnedCoins" to FieldValue.increment(split.ownerCoins),
                    "claimableOwnerCoins" to FieldValue.increment(split.ownerCoins),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Update user stats (coins, giftsSent, gift pointsValue)
            val newCoins = (currentCoins - gift.coinsPrice).coerceAtLeast(0L)
            db.collection("users").document(uid).update(
                mapOf(
                    "coins" to newCoins,
                    "giftsSent" to FieldValue.increment(1L),
                    "points" to FieldValue.increment(gift.pointsValue),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(split)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createVoiceRoom(
        title: String,
        subtitle: String,
        hostName: String
    ): Result<String> {
        val cleanTitle = title.trim().take(55)
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("يرجى إدخال اسم الغرفة"))
        val cleanSubtitle = subtitle.trim().take(90).ifBlank { "أهلاً وسهلاً بكم" }
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("rooms").document()
            val payload = mapOf(
                "hostId" to uid,
                "hostName" to hostName.take(36).ifBlank { "مضيف" },
                "title" to cleanTitle,
                "subtitle" to cleanSubtitle,
                "announcement" to "مرحباً بكم في $cleanTitle، استمتعوا بالجلسة مع أصدقائكم",
                "visibility" to "public",
                "verified" to true,
                "level" to 1L,
                "listenersCount" to 1L,
                "viewsCount" to 1L,
                "hostMicMuted" to false,
                "muteAll" to false,
                "seatsLocked" to false,
                "lockedSeats" to emptyList<Int>(),
                "activeMicCount" to 7L,
                "chatEnabled" to true,
                "giftsEnabled" to true,
                "showJoinLeaveAlerts" to true,
                "moderatorNames" to emptyList<String>(),
                "adminSharePercent" to 20L,
                "recipientSharePercent" to 50L,
                "ownerSharePercent" to 30L,
                "totalGiftCoins" to 0L,
                "adminEarnedCoins" to 0L,
                "recipientEarnedCoins" to 0L,
                "ownerEarnedCoins" to 0L,
                "claimableOwnerCoins" to 0L,
                "memberUids" to listOf(uid),
                "seatNames" to listOf(hostName.take(20), "", "", "", "", "", ""),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            roomRef.set(payload).await()
            Result.success(roomRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "rooms")
            Result.failure(e)
        }
    }

    suspend fun toggleSeatOccupancy(
        room: VoiceRoom,
        seatIndex: Int,
        displayName: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val isOwner = room.hostId == uid
            if (seatIndex !in 0 until 7) return Result.success(Unit)
            val currentSeats = room.seatNames.toMutableList()
            while (currentSeats.size < 7) currentSeats.add("")
            val isCurrentlySittingHere = currentSeats[seatIndex] == displayName
            if (!isOwner && !isCurrentlySittingHere && (room.seatsLocked || seatIndex in room.lockedSeats)) {
                return Result.failure(IllegalStateException("هذا المايك مقفل بواسطة مالك الروم 🔒"))
            }
            currentSeats[seatIndex] = if (isCurrentlySittingHere) "" else displayName.take(20)
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "seatNames" to currentSeats,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun toggleHostMic(room: VoiceRoom): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (room.hostId != uid) return Result.success(Unit)
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "hostMicMuted" to !room.hostMicMuted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun toggleRoomMuteAll(room: VoiceRoom): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (room.hostId != uid) {
                return Result.failure(IllegalStateException("كتم جميع المايكات متاح لمالك الروم فقط"))
            }
            val nextMute = !room.muteAll
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "muteAll" to nextMute,
                    "hostMicMuted" to nextMute,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun toggleSeatLock(room: VoiceRoom, seatIndex: Int): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (room.hostId != uid) {
                return Result.failure(IllegalStateException("قفل المقاعد متاح لمالك الروم فقط"))
            }
            val nextLocked = room.lockedSeats.toMutableList()
            if (seatIndex in nextLocked) {
                nextLocked.removeAll { it == seatIndex }
            } else if (seatIndex in 1 until 7) {
                nextLocked.add(seatIndex)
            }
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "lockedSeats" to nextLocked.sorted(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun clearSeat(room: VoiceRoom, seatIndex: Int): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (room.hostId != uid) {
                return Result.failure(IllegalStateException("إخلاء المقاعد متاح لمالك الروم فقط"))
            }
            if (seatIndex !in 1 until 7) return Result.success(Unit)
            val updatedSeats = room.seatNames.toMutableList()
            while (updatedSeats.size < 7) updatedSeats.add("")
            updatedSeats[seatIndex] = ""
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "seatNames" to updatedSeats,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun updateRoomOwnerSettings(
        room: VoiceRoom,
        title: String,
        subtitle: String,
        announcement: String,
        visibility: String,
        muteAll: Boolean,
        seatsLocked: Boolean,
        activeMicCount: Long,
        chatEnabled: Boolean,
        giftsEnabled: Boolean,
        showJoinLeaveAlerts: Boolean,
        moderatorNames: List<String>,
        adminSharePercent: Long,
        recipientSharePercent: Long,
        ownerSharePercent: Long
    ): Result<Unit> {
        val cleanTitle = title.trim().take(55)
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("اسم الغرفة مطلوب"))
        if (adminSharePercent + recipientSharePercent + ownerSharePercent != 100L) {
            return Result.failure(IllegalArgumentException("يجب أن يكون مجموع نسب تقسيم الهدايا 100%"))
        }
        return try {
            val uid = requireUserId()
            if (room.hostId != uid) {
                return Result.failure(IllegalStateException("تعديل هذه الإعدادات متاح لمالك الروم فقط"))
            }
            val cleanSubtitle = subtitle.trim().take(90).ifBlank { "أهلاً وسهلاً بكم" }
            val cleanAnnouncement = announcement.trim().take(160).ifBlank {
                "مرحباً بكم في $cleanTitle، استمتعوا بالجلسة مع أصدقائكم"
            }
            val cleanVis = if (visibility == "private") "private" else "public"
            val cleanMods = moderatorNames.map { it.trim().take(36) }.filter { it.isNotEmpty() }.distinct().take(12)

            db.collection("rooms").document(room.id).update(
                mapOf(
                    "title" to cleanTitle,
                    "subtitle" to cleanSubtitle,
                    "announcement" to cleanAnnouncement,
                    "visibility" to cleanVis,
                    "muteAll" to muteAll,
                    "hostMicMuted" to muteAll,
                    "seatsLocked" to seatsLocked,
                    "activeMicCount" to activeMicCount.coerceIn(4L, 7L),
                    "chatEnabled" to chatEnabled,
                    "giftsEnabled" to giftsEnabled,
                    "showJoinLeaveAlerts" to showJoinLeaveAlerts,
                    "moderatorNames" to cleanMods,
                    "adminSharePercent" to adminSharePercent.coerceIn(0L, 100L),
                    "recipientSharePercent" to recipientSharePercent.coerceIn(0L, 100L),
                    "ownerSharePercent" to ownerSharePercent.coerceIn(0L, 100L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun claimRoomOwnerEarnings(room: VoiceRoom): Result<Long> {
        return try {
            val uid = requireUserId()
            if (room.hostId != uid) {
                return Result.failure(IllegalStateException("تحصيل أرباح الروم متاح لمالك الروم فقط"))
            }
            val claimable = room.claimableOwnerCoins
            if (claimable <= 0L) {
                return Result.failure(IllegalStateException("لا توجد أرباح متاحة للتحصيل حالياً"))
            }
            db.collection("rooms").document(room.id).update(
                mapOf(
                    "claimableOwnerCoins" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("users").document(uid).update(
                mapOf(
                    "coins" to FieldValue.increment(claimable),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(claimable)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/${room.id}")
            Result.failure(e)
        }
    }

    suspend fun addFriend(displayName: String): Result<Unit> {
        val cleanName = displayName.trim().take(36)
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("يرجى كتابة اسم الصديق"))
        return try {
            val uid = requireUserId()
            val friendRef = db.collection("users").document(uid).collection("friends").document()
            val payload = mapOf(
                "userId" to uid,
                "friendUid" to friendRef.id,
                "displayName" to cleanName,
                "avatarKey" to "avatar_man_1",
                "status" to "friend",
                "presence" to "online",
                "lastSeenLabel" to "متصل الآن",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            friendRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/friends")
            Result.failure(e)
        }
    }

    suspend fun acceptFriendRequest(friendId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).collection("friends").document(friendId).update(
                mapOf(
                    "status" to "friend",
                    "presence" to "online",
                    "lastSeenLabel" to "متصل الآن",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/friends/$friendId")
            Result.failure(e)
        }
    }

    suspend fun declineFriendRequest(friendId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).collection("friends").document(friendId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/friends/$friendId")
            Result.failure(e)
        }
    }

    suspend fun sendDirectMessage(
        friendId: String,
        senderName: String,
        text: String,
        gift: GiftDefinition? = null
    ): Result<Unit> {
        val cleanText = text.trim().take(480)
        if (cleanText.isEmpty() && gift == null) {
            return Result.failure(IllegalArgumentException("الرسالة فارغة"))
        }
        return try {
            val uid = requireUserId()
            val msgRef = db.collection("users").document(uid).collection("friends")
                .document(friendId).collection("messages").document()
            val payload = mapOf(
                "senderId" to uid,
                "senderName" to senderName.take(36).ifBlank { "أنت" },
                "fromSelf" to true,
                "text" to (cleanText.ifBlank { "أرسل لك هدية ${gift?.name ?: ""}" }),
                "giftKey" to gift?.key,
                "giftLabel" to gift?.name,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            msgRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/friends/$friendId/messages")
            Result.failure(e)
        }
    }

    suspend fun recordGameResult(
        gameType: String,
        result: String,
        pointsEarned: Long,
        opponentName: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val recRef = db.collection("users").document(uid).collection("gameRecords").document()
            recRef.set(
                mapOf(
                    "userId" to uid,
                    "gameType" to gameType,
                    "result" to result,
                    "pointsEarned" to pointsEarned.coerceIn(0L, 10000L),
                    "opponentName" to opponentName.take(36).ifBlank { "تحدي سريع" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val userUpdates = mutableMapOf<String, Any>(
                "points" to FieldValue.increment(pointsEarned),
                "coins" to FieldValue.increment(pointsEarned / 2),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (result == "win") {
                userUpdates["trophies"] = FieldValue.increment(1L)
            }
            db.collection("users").document(uid).update(userUpdates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/gameRecords")
            Result.failure(e)
        }
    }

    suspend fun updateProfileName(newName: String): Result<Unit> {
        val clean = newName.trim().take(36)
        if (clean.isEmpty()) return Result.failure(IllegalArgumentException("الاسم مطلوب"))
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to clean,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid ?: "unauthenticated"}")
            Result.failure(e)
        }
    }

    suspend fun claimDailyCoins(bonusCoins: Long = 2500L): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "coins" to FieldValue.increment(bonusCoins),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid ?: "unauthenticated"}")
            Result.failure(e)
        }
    }

    private fun logStreamError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val toLog = firestoreError ?: (error as? Exception)
        if (toLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(toLog, operationType, path)
        }
    }
}
