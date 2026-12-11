package com.example.gifts

import com.example.data.RoomMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

data class ActiveGiftBanner(
    val playbackId: Long,
    val gift: GiftDefinition,
    val senderName: String,
    val senderAvatar: String,
    val recipientName: String,
    val comboCount: Int = 1,
    val comboVersion: Int = 1
)

private data class QueuedGiftItem(
    val enqueueSeq: Long,
    val gift: GiftDefinition,
    val senderName: String,
    val senderAvatar: String,
    val recipientName: String,
    val comboCount: Int = 1
)

/**
 * Priority-aware sequential gift queue.
 * - Deduplicates local sends vs incoming Firestore snapshot confirmations.
 * - Stacks repeated LIGHT gifts from the same sender->recipient into x2, x3, x10 combos.
 * - Prioritizes VIP/major gifts over waiting normal gifts without overlapping active animations.
 */
class GiftQueueManager(
    private val scope: CoroutineScope,
    private val soundEngine: GiftSoundPlayer,
    private val settingsProvider: () -> GiftUserSettings
) {
    private val seqGen = AtomicLong(1L)
    private val pendingQueue = mutableListOf<QueuedGiftItem>()

    private var hydratedRoomId: String? = null
    private val seenFirestoreIds = mutableSetOf<String>()
    private val pendingLocalFingerprints = ArrayDeque<Pair<String, Long>>()

    private var activeTimerJob: Job? = null
    private var activeSoundJob: Job? = null

    private val _activeGift = MutableStateFlow<ActiveGiftBanner?>(null)
    val activeGift: StateFlow<ActiveGiftBanner?> = _activeGift.asStateFlow()

    private val _queuedCount = MutableStateFlow(0)
    val queuedCount: StateFlow<Int> = _queuedCount.asStateFlow()

    fun onLocalGiftSent(
        gift: GiftDefinition,
        senderName: String,
        senderAvatar: String,
        recipientName: String
    ) {
        val fingerprint = "${gift.key}|$senderName|$recipientName"
        pendingLocalFingerprints.addLast(fingerprint to System.currentTimeMillis())
        if (pendingLocalFingerprints.size > 30) {
            pendingLocalFingerprints.removeFirst()
        }
        enqueueGift(
            gift = gift,
            senderName = senderName,
            senderAvatar = senderAvatar,
            recipientName = recipientName
        )
    }

    fun onRoomMessagesUpdated(roomId: String, messages: List<RoomMessage>) {
        if (hydratedRoomId != roomId) {
            hydratedRoomId = roomId
            seenFirestoreIds.clear()
            messages.forEach { seenFirestoreIds.add(it.id) }
            return
        }

        val now = System.currentTimeMillis()
        while (pendingLocalFingerprints.isNotEmpty() && now - pendingLocalFingerprints.first().second > 12_000L) {
            pendingLocalFingerprints.removeFirst()
        }

        for (msg in messages) {
            if (!seenFirestoreIds.add(msg.id)) continue
            if (msg.messageType != "gift") continue

            val giftDef = GiftCatalog.findByKey(msg.giftKey)
            val recipient = msg.giftRecipient ?: "الغرفة"
            val fingerprint = "${giftDef.key}|${msg.senderName}|$recipient"

            val localIdx = pendingLocalFingerprints.indexOfFirst { it.first == fingerprint }
            if (localIdx >= 0) {
                pendingLocalFingerprints.removeAt(localIdx)
                continue
            }

            enqueueGift(
                gift = giftDef,
                senderName = msg.senderName,
                senderAvatar = msg.senderAvatar,
                recipientName = recipient
            )
        }
    }

    fun clearRoom() {
        hydratedRoomId = null
        seenFirestoreIds.clear()
        pendingQueue.clear()
        _queuedCount.value = 0
        activeTimerJob?.cancel()
        activeSoundJob?.cancel()
        _activeGift.value = null
    }

    private fun enqueueGift(
        gift: GiftDefinition,
        senderName: String,
        senderAvatar: String,
        recipientName: String
    ) {
        val current = _activeGift.value
        // 1. Combo-stack onto currently displayed LIGHT gift if sender + gift + recipient match
        if (
            current != null &&
            gift.tier == GiftTier.LIGHT &&
            current.gift.key == gift.key &&
            current.senderName == senderName &&
            current.recipientName == recipientName
        ) {
            val updated = current.copy(
                comboCount = current.comboCount + 1,
                comboVersion = current.comboVersion + 1
            )
            _activeGift.value = updated
            soundEngine.playComboTick(updated.comboCount, settingsProvider().muteSfx)
            scheduleActiveFinish(updated)
            return
        }

        // 2. Combo-stack onto a waiting LIGHT gift in the queue
        if (gift.tier == GiftTier.LIGHT) {
            val waitingIdx = pendingQueue.indexOfFirst {
                it.gift.key == gift.key &&
                    it.senderName == senderName &&
                    it.recipientName == recipientName
            }
            if (waitingIdx >= 0) {
                val existing = pendingQueue[waitingIdx]
                pendingQueue[waitingIdx] = existing.copy(comboCount = existing.comboCount + 1)
                return
            }
        }

        // 3. Add to priority queue (VIP gifts jump ahead of lower-priority items)
        val item = QueuedGiftItem(
            enqueueSeq = seqGen.getAndIncrement(),
            gift = gift,
            senderName = senderName,
            senderAvatar = senderAvatar,
            recipientName = recipientName
        )
        pendingQueue.add(item)
        pendingQueue.sortWith(
            compareByDescending<QueuedGiftItem> { it.gift.priority }
                .thenBy { it.enqueueSeq }
        )
        _queuedCount.value = pendingQueue.size

        if (_activeGift.value == null) {
            playNextFromQueue()
        }
    }

    private fun playNextFromQueue() {
        if (pendingQueue.isEmpty()) {
            _activeGift.value = null
            _queuedCount.value = 0
            return
        }
        val next = pendingQueue.removeAt(0)
        _queuedCount.value = pendingQueue.size

        val banner = ActiveGiftBanner(
            playbackId = seqGen.getAndIncrement(),
            gift = next.gift,
            senderName = next.senderName,
            senderAvatar = next.senderAvatar,
            recipientName = next.recipientName,
            comboCount = next.comboCount,
            comboVersion = 1
        )
        _activeGift.value = banner

        // Synchronize synthesized SFX with animation peak (video gifts carry their own soundtrack)
        activeSoundJob?.cancel()
        val settings = settingsProvider()
        val usesVideoAudio = next.gift.videoRes != null && !settings.reduceEffects
        if (!usesVideoAudio) {
            activeSoundJob = scope.launch {
                val peakDelay = if (settings.reduceEffects) 50L else next.gift.soundPeakDelayMs
                delay(peakDelay)
                soundEngine.playGiftSound(
                    soundType = next.gift.soundType,
                    muted = settings.muteSfx,
                    reduced = settings.reduceEffects
                )
            }
        }

        scheduleActiveFinish(banner)
    }

    private fun scheduleActiveFinish(banner: ActiveGiftBanner) {
        activeTimerJob?.cancel()
        activeTimerJob = scope.launch {
            val settings = settingsProvider()
            val duration = if (settings.reduceEffects) {
                (banner.gift.durationMs * 0.65).toLong().coerceAtLeast(1500L)
            } else {
                banner.gift.durationMs
            }
            delay(duration)
            playNextFromQueue()
        }
    }
}
