package com.example

import com.example.data.RoomMessage
import com.example.gifts.GiftCatalog
import com.example.gifts.GiftQueueManager
import com.example.gifts.GiftSoundPlayer
import com.example.gifts.GiftSoundType
import com.example.gifts.GiftUserSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GiftQueueManagerTest {

    private class FakeSoundPlayer : GiftSoundPlayer {
        val playedSounds = mutableListOf<Triple<GiftSoundType, Boolean, Boolean>>()
        val playedCombos = mutableListOf<Pair<Int, Boolean>>()

        override fun playGiftSound(soundType: GiftSoundType, muted: Boolean, reduced: Boolean) {
            playedSounds.add(Triple(soundType, muted, reduced))
        }

        override fun playComboTick(comboCount: Int, muted: Boolean) {
            playedCombos.add(comboCount to muted)
        }

        override fun release() {}
    }

    @Test
    fun repeatedLightGifts_stackComboAndTriggerSynchronizedSfx() = runTest {
        val soundPlayer = FakeSoundPlayer()
        val settings = GiftUserSettings(muteSfx = false, reduceEffects = false)
        val manager = GiftQueueManager(
            scope = backgroundScope,
            soundEngine = soundPlayer,
            settingsProvider = { settings }
        )

        val rose = GiftCatalog.findByKey("rose")
        manager.onLocalGiftSent(rose, "أحمد", "avatar_man_1", "أسد العرب")
        runCurrent()

        assertEquals("rose", manager.activeGift.value?.gift?.key)
        assertEquals(1, manager.activeGift.value?.comboCount)
        assertEquals(0, soundPlayer.playedSounds.size)

        // Synchronized SFX fires after soundPeakDelayMs (120ms)
        advanceTimeBy(150L)
        runCurrent()
        assertEquals(1, soundPlayer.playedSounds.size)
        assertEquals(GiftSoundType.CHIME_SOFT, soundPlayer.playedSounds.first().first)

        // Rapid combo sends stack x2, x3
        manager.onLocalGiftSent(rose, "أحمد", "avatar_man_1", "أسد العرب")
        manager.onLocalGiftSent(rose, "أحمد", "avatar_man_1", "أسد العرب")
        runCurrent()

        assertEquals(3, manager.activeGift.value?.comboCount)
        assertEquals(listOf(2 to false, 3 to false), soundPlayer.playedCombos)

        // After gift duration expires, banner clears cleanly
        advanceTimeBy(rose.durationMs + 50L)
        runCurrent()
        assertNull(manager.activeGift.value)
    }

    @Test
    fun vipGift_prioritizesAheadOfWaitingLightGift() = runTest {
        val soundPlayer = FakeSoundPlayer()
        var settings = GiftUserSettings(muteSfx = false, reduceEffects = false)
        val manager = GiftQueueManager(
            scope = backgroundScope,
            soundEngine = soundPlayer,
            settingsProvider = { settings }
        )

        val rose = GiftCatalog.findByKey("rose")
        val coffee = GiftCatalog.findByKey("coffee")
        val rocket = GiftCatalog.findByKey("rocket")

        // Play rose immediately
        manager.onLocalGiftSent(rose, "سارة", "avatar_woman_1", "أسد العرب")
        runCurrent()
        assertEquals("rose", manager.activeGift.value?.gift?.key)

        // Enqueue light gift first, then major VIP rocket
        manager.onLocalGiftSent(coffee, "علي", "avatar_man_1", "سارة")
        manager.onLocalGiftSent(rocket, "خالد", "avatar_lion", "أسد العرب")
        runCurrent()
        assertEquals(2, manager.queuedCount.value)

        // Advance past rose duration: VIP rocket must jump ahead of coffee!
        advanceTimeBy(rose.durationMs + 10L)
        runCurrent()
        val vipActive = manager.activeGift.value
        assertNotNull(vipActive)
        assertEquals("rocket", vipActive?.gift?.key)
        assertEquals("خالد", vipActive?.senderName)
        assertEquals("أسد العرب", vipActive?.recipientName)
        assertEquals(1, manager.queuedCount.value)

        // Mute SFX before coffee plays next
        settings = GiftUserSettings(muteSfx = true, reduceEffects = true)
        advanceTimeBy(rocket.durationMs + 10L)
        runCurrent()
        assertEquals("coffee", manager.activeGift.value?.gift?.key)
        advanceTimeBy(100L)
        runCurrent()
        assertEquals(true, soundPlayer.playedSounds.last().second)
    }

    @Test
    fun firestoreHydration_skipsHistoricalGifts_deduplicatesLocalSend() = runTest {
        val soundPlayer = FakeSoundPlayer()
        val manager = GiftQueueManager(
            scope = backgroundScope,
            soundEngine = soundPlayer,
            settingsProvider = { GiftUserSettings() }
        )

        val historical = RoomMessage(
            id = "seed_msg_0",
            roomId = "room_friends_main",
            senderName = "أحمد",
            messageType = "gift",
            giftKey = "rose",
            giftRecipient = "أسد العرب"
        )
        // Initial room hydration must NOT replay historical gift messages
        manager.onRoomMessagesUpdated("room_friends_main", listOf(historical))
        runCurrent()
        assertNull(manager.activeGift.value)

        // Local send plays immediately, and matching Firestore confirmation does not duplicate it
        val crown = GiftCatalog.findByKey("crown")
        manager.onLocalGiftSent(crown, "أنت", "crown_mic", "أسد العرب")
        runCurrent()
        assertEquals("crown", manager.activeGift.value?.gift?.key)
        assertEquals(0, manager.queuedCount.value)

        val localEchoFromServer = RoomMessage(
            id = "server_msg_1",
            roomId = "room_friends_main",
            senderName = "أنت",
            messageType = "gift",
            giftKey = "crown",
            giftRecipient = "أسد العرب"
        )
        manager.onRoomMessagesUpdated("room_friends_main", listOf(historical, localEchoFromServer))
        runCurrent()
        assertEquals(0, manager.queuedCount.value)

        // New gift from another remote user enters the queue
        val remoteVip = RoomMessage(
            id = "server_msg_2",
            roomId = "room_friends_main",
            senderName = "نور",
            messageType = "gift",
            giftKey = "diamond",
            giftRecipient = "أسد العرب"
        )
        manager.onRoomMessagesUpdated(
            "room_friends_main",
            listOf(historical, localEchoFromServer, remoteVip)
        )
        runCurrent()
        assertEquals(1, manager.queuedCount.value)
    }
}
