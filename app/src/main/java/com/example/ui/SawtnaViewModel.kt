package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DirectMessage
import com.example.data.FriendEntry
import com.example.data.GameRecord
import com.example.data.RoomMessage
import com.example.data.SawtnaRepository
import com.example.data.UserProfile
import com.example.data.VoiceRoom
import com.example.gifts.ActiveGiftBanner
import com.example.gifts.GiftDefinition
import com.example.gifts.GiftQueueManager
import com.example.gifts.GiftSettingsRepository
import com.example.gifts.GiftSoundEngine
import com.example.gifts.GiftUserSettings
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class SawtnaViewModel(
    private val repository: SawtnaRepository,
    private val giftSettingsRepository: GiftSettingsRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _selectedRoomId = MutableStateFlow("room_friends_main")
    val selectedRoomId: StateFlow<String> = _selectedRoomId.asStateFlow()

    private val _selectedFriendId = MutableStateFlow<String?>(null)
    val selectedFriendId: StateFlow<String?> = _selectedFriendId.asStateFlow()

    private val _localMicMuted = MutableStateFlow(false)
    val localMicMuted: StateFlow<Boolean> = _localMicMuted.asStateFlow()

    private val _stageEffectActive = MutableStateFlow(false)
    val stageEffectActive: StateFlow<Boolean> = _stageEffectActive.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    val giftSettings: StateFlow<GiftUserSettings> =
        giftSettingsRepository.settingsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = GiftUserSettings()
        )

    private val giftSoundEngine = GiftSoundEngine()
    private val giftQueueManager = GiftQueueManager(
        scope = viewModelScope,
        soundEngine = giftSoundEngine,
        settingsProvider = { giftSettings.value }
    )

    val activeGiftBanner: StateFlow<ActiveGiftBanner?> = giftQueueManager.activeGift
    val queuedGiftCount: StateFlow<Int> = giftQueueManager.queuedCount

    init {
        viewModelScope.launch {
            Firebase.auth.currentUser?.let { user ->
                repository.ensureInitialUserData(user)
            }
        }
    }

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId)
            .toUiState("تعذر تحميل الملف الشخصي")

    val friendsState: StateFlow<UiState<List<FriendEntry>>> =
        repository.observeFriends(currentUserId)
            .toUiState("تعذر تحميل قائمة الأصدقاء")

    val roomsState: StateFlow<UiState<List<VoiceRoom>>> =
        repository.observePublicRooms()
            .toUiState("تعذر تحميل الغرف الصوتية")

    val activeRoomMessagesState: StateFlow<UiState<List<RoomMessage>>> =
        _selectedRoomId.flatMapLatest { roomId ->
            if (roomId.isBlank()) flowOf(emptyList())
            else repository.observeRoomMessages(roomId)
        }.toUiState("تعذر تحميل رسائل الغرفة")

    val activeDirectMessagesState: StateFlow<UiState<List<DirectMessage>>> =
        _selectedFriendId.flatMapLatest { friendId ->
            if (friendId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeDirectMessages(currentUserId, friendId)
        }.toUiState("تعذر تحميل المحادثة")

    val gameRecordsState: StateFlow<UiState<List<GameRecord>>> =
        repository.observeGameRecords(currentUserId)
            .toUiState("تعذر تحميل سجل الألعاب")

    init {
        viewModelScope.launch {
            activeRoomMessagesState.collect { state ->
                val messages = (state as? UiState.Success)?.data ?: return@collect
                giftQueueManager.onRoomMessagesUpdated(_selectedRoomId.value, messages)
            }
        }
    }

    fun selectRoom(roomId: String) {
        if (_selectedRoomId.value != roomId) {
            giftQueueManager.clearRoom()
            _selectedRoomId.value = roomId
        }
    }

    fun selectFriendForChat(friendId: String?) {
        _selectedFriendId.value = friendId
    }

    fun toggleLocalMic() {
        _localMicMuted.value = !_localMicMuted.value
    }

    fun triggerStageEffects() {
        _stageEffectActive.value = !_stageEffectActive.value
        _statusBanner.value = if (_stageEffectActive.value) "تم تفعيل مؤثرات المسرح المتوهجة ✨" else null
    }

    fun dismissStatusBanner() {
        _statusBanner.value = null
    }

    fun setMuteGiftSfx(muted: Boolean) {
        viewModelScope.launch {
            giftSettingsRepository.setMuteSfx(muted)
        }
    }

    fun setReduceGiftEffects(reduced: Boolean) {
        viewModelScope.launch {
            giftSettingsRepository.setReduceEffects(reduced)
        }
    }

    fun sendRoomChat(roomId: String, text: String) {
        val profile = (profileState.value as? UiState.Success)?.data
        val senderName = profile?.displayName ?: "أنت"
        val avatar = profile?.avatarKey ?: "crown_mic"
        viewModelScope.launch {
            repository.sendRoomChatMessage(roomId, senderName, avatar, text)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "تعذر إرسال الرسالة" }
        }
    }

    fun sendGiftInRoom(room: VoiceRoom, gift: GiftDefinition, recipientName: String) {
        val profile = (profileState.value as? UiState.Success)?.data
        val senderName = profile?.displayName ?: "أنت"
        val avatar = profile?.avatarKey ?: "crown_mic"
        val currentCoins = profile?.coins ?: 5000L
        if (!room.giftsEnabled && room.hostId != currentUserId) {
            _statusBanner.value = "إرسال الهدايا مغلق مؤقتاً من إعدادات مالك الروم"
            return
        }
        if (currentCoins < gift.coinsPrice) {
            _statusBanner.value = "رصيد العملات غير كافٍ — اضغط (+) لإضافة عملات"
            return
        }
        giftQueueManager.onLocalGiftSent(
            gift = gift,
            senderName = senderName,
            senderAvatar = avatar,
            recipientName = recipientName
        )
        viewModelScope.launch {
            repository.sendRoomGift(room, senderName, avatar, gift, recipientName, currentCoins)
                .onSuccess { split ->
                    _statusBanner.value =
                        "تم إرسال ${gift.name} • مدير التطبيق ${split.adminCoins} | المستلم ${split.recipientCoins} | صاحب الروم ${split.ownerCoins} 🪙"
                }
                .onFailure {
                    _statusBanner.value = it.localizedMessage ?: "تعذر إرسال الهدية"
                }
        }
    }

    fun previewGiftInRoom(gift: GiftDefinition, recipientName: String) {
        val profile = (profileState.value as? UiState.Success)?.data
        val senderName = profile?.displayName ?: "معاينة"
        val avatar = profile?.avatarKey ?: "crown_mic"
        giftQueueManager.onLocalGiftSent(
            gift = gift,
            senderName = senderName,
            senderAvatar = avatar,
            recipientName = recipientName
        )
    }

    fun createRoom(title: String, subtitle: String, onCreated: (String) -> Unit) {
        val profile = (profileState.value as? UiState.Success)?.data
        val hostName = profile?.displayName ?: "مستخدم مميز"
        viewModelScope.launch {
            repository.createVoiceRoom(title, subtitle, hostName)
                .onSuccess { newRoomId ->
                    _selectedRoomId.value = newRoomId
                    onCreated(newRoomId)
                    _statusBanner.value = "تم فتح غرفتك الصوتية بنجاح!"
                }
                .onFailure {
                    _statusBanner.value = it.localizedMessage ?: "تعذر إنشاء الغرفة"
                }
        }
    }

    fun toggleSeat(room: VoiceRoom, seatIndex: Int) {
        val profile = (profileState.value as? UiState.Success)?.data
        val displayName = profile?.displayName ?: "أنت"
        viewModelScope.launch {
            repository.toggleSeatOccupancy(room, seatIndex, displayName)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "تعذر تعديل المايك" }
        }
    }

    fun toggleHostMic(room: VoiceRoom) {
        viewModelScope.launch {
            repository.toggleHostMic(room)
        }
    }

    fun toggleRoomMuteAll(room: VoiceRoom) {
        if (room.hostId == currentUserId) {
            viewModelScope.launch {
                repository.toggleRoomMuteAll(room)
                    .onSuccess {
                        _localMicMuted.value = !room.muteAll
                        _statusBanner.value = if (!room.muteAll) "تم كتم جميع المايكات 🔇" else "تم فتح المايكات 🎙️"
                    }
                    .onFailure { _statusBanner.value = it.localizedMessage ?: "تعذر تطبيق كتم الكل" }
            }
        } else {
            toggleLocalMic()
        }
    }

    fun toggleSeatLock(room: VoiceRoom, seatIndex: Int) {
        viewModelScope.launch {
            repository.toggleSeatLock(room, seatIndex)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "تعذر قفل المايك" }
        }
    }

    fun clearSeat(room: VoiceRoom, seatIndex: Int) {
        viewModelScope.launch {
            repository.clearSeat(room, seatIndex)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "تعذر إخلاء المايك" }
        }
    }

    fun updateRoomOwnerSettings(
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
        ownerSharePercent: Long,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.updateRoomOwnerSettings(
                room = room,
                title = title,
                subtitle = subtitle,
                announcement = announcement,
                visibility = visibility,
                muteAll = muteAll,
                seatsLocked = seatsLocked,
                activeMicCount = activeMicCount,
                chatEnabled = chatEnabled,
                giftsEnabled = giftsEnabled,
                showJoinLeaveAlerts = showJoinLeaveAlerts,
                moderatorNames = moderatorNames,
                adminSharePercent = adminSharePercent,
                recipientSharePercent = recipientSharePercent,
                ownerSharePercent = ownerSharePercent
            ).onSuccess {
                _localMicMuted.value = muteAll
                _statusBanner.value = "تم حفظ إعدادات الغرفة وتوزيع الهدايا بنجاح ✨"
                onSaved()
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "تعذر حفظ الإعدادات"
            }
        }
    }

    fun claimRoomOwnerEarnings(room: VoiceRoom) {
        viewModelScope.launch {
            repository.claimRoomOwnerEarnings(room)
                .onSuccess { claimed ->
                    _statusBanner.value = "تم تحصيل $claimed 🪙 من أرباح صاحب الروم إلى رصيدك!"
                }
                .onFailure {
                    _statusBanner.value = it.localizedMessage ?: "تعذر تحصيل الأرباح"
                }
        }
    }

    fun addFriend(name: String) {
        viewModelScope.launch {
            repository.addFriend(name)
                .onSuccess { _statusBanner.value = "تمت إضافة $name إلى قائمة أصدقائك" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "تعذر إضافة الصديق" }
        }
    }

    fun acceptFriend(friendId: String) {
        viewModelScope.launch {
            repository.acceptFriendRequest(friendId)
                .onSuccess { _statusBanner.value = "تم قبول طلب الصداقة 🎉" }
        }
    }

    fun declineFriend(friendId: String) {
        viewModelScope.launch {
            repository.declineFriendRequest(friendId)
        }
    }

    fun sendDirectMessage(friendId: String, text: String, gift: GiftDefinition? = null) {
        val profile = (profileState.value as? UiState.Success)?.data
        val senderName = profile?.displayName ?: "أنت"
        viewModelScope.launch {
            repository.sendDirectMessage(friendId, senderName, text, gift)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "تعذر إرسال الرسالة" }
        }
    }

    fun recordGameMatch(gameType: String, result: String, pointsEarned: Long, opponentName: String) {
        viewModelScope.launch {
            repository.recordGameResult(gameType, result, pointsEarned, opponentName)
                .onSuccess {
                    _statusBanner.value = when (result) {
                        "win" -> "مبروك الفوز! +$pointsEarned نقطة 🏆"
                        "draw" -> "تعادل ممتع! +$pointsEarned نقطة"
                        else -> "حظ أوفر في الجولة القادمة (+$pointsEarned نقطة)"
                    }
                }
        }
    }

    fun updateDisplayName(newName: String) {
        viewModelScope.launch {
            repository.updateProfileName(newName)
                .onSuccess { _statusBanner.value = "تم تحديث اسم الملف الشخصي" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "تعذر التحديث" }
        }
    }

    fun claimDailyCoins() {
        viewModelScope.launch {
            repository.claimDailyCoins(500L)
                .onSuccess { _statusBanner.value = "تمت إضافة 500 عملة ذهبية مجانية! 🪙" }
        }
    }

    private fun <T> Flow<T>.toUiState(fallbackError: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackError, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    override fun onCleared() {
        super.onCleared()
        giftSoundEngine.release()
    }

    private companion object {
        const val TAG = "SawtnaVM"
    }
}
