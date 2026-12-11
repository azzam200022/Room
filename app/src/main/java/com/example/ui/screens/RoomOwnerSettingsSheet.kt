package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VoiceRoom
import com.example.data.calculateGiftSplit
import com.example.gifts.GiftUserSettings
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardBorderViolet
import com.example.ui.theme.CardVioletSurface
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.DeepVioletSurface
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.TextSecondaryLavender

private enum class OwnerSettingsSection(val label: String) {
    GENERAL("عام والترحيب"),
    MICS_MODS("المايكات والمشرفين"),
    GIFT_SPLIT("تقسيم الهدايا (3)")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomOwnerSettingsSheet(
    room: VoiceRoom,
    isOwner: Boolean,
    giftSettings: GiftUserSettings,
    onToggleMuteSfx: (Boolean) -> Unit,
    onToggleReduceEffects: (Boolean) -> Unit,
    onToggleSeatLock: (Int) -> Unit,
    onClearSeat: (Int) -> Unit,
    onClaimOwnerEarnings: () -> Unit,
    onSaveSettings: (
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
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeSection by remember { mutableStateOf(OwnerSettingsSection.GENERAL) }

    var title by remember(room.id) { mutableStateOf(room.title) }
    var subtitle by remember(room.id) { mutableStateOf(room.subtitle) }
    var announcement by remember(room.id) { mutableStateOf(room.announcement) }
    var visibility by remember(room.id) { mutableStateOf(room.visibility) }
    var muteAll by remember(room.id) { mutableStateOf(room.muteAll) }
    var seatsLocked by remember(room.id) { mutableStateOf(room.seatsLocked) }
    var activeMicCount by remember(room.id) { mutableLongStateOf(room.activeMicCount.coerceIn(4L, 7L)) }
    var chatEnabled by remember(room.id) { mutableStateOf(room.chatEnabled) }
    var giftsEnabled by remember(room.id) { mutableStateOf(room.giftsEnabled) }
    var showJoinLeaveAlerts by remember(room.id) { mutableStateOf(room.showJoinLeaveAlerts) }
    var moderators by remember(room.id) { mutableStateOf(room.moderatorNames) }
    var newModeratorName by remember { mutableStateOf("") }

    var adminPercent by remember(room.id) { mutableLongStateOf(room.adminSharePercent) }
    var recipientPercent by remember(room.id) { mutableLongStateOf(room.recipientSharePercent) }
    var ownerPercent by remember(room.id) { mutableLongStateOf(room.ownerSharePercent) }

    val totalPercent = adminPercent + recipientPercent + ownerPercent
    val isSplitValid = totalPercent == 100L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeepVioletSurface,
        contentColor = TextPrimaryWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("room_owner_settings_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(BrightGold, AmberGlow))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👑", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "إعدادات مالك الروم الكاملة",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrightGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (isOwner) "تحكم كامل بالروم والمايكات وتقسيم الهدايا" else "وضع العرض — التعديل متاح لمالك الروم فقط",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondaryLavender
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = TextSecondaryLavender)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Section Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OwnerSettingsSection.entries.forEach { section ->
                    val selected = section == activeSection
                    Surface(
                        color = if (selected) NeonViolet else CardVioletSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                1.dp,
                                if (selected) BrightGold else CardBorderViolet,
                                RoundedCornerShape(14.dp)
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { activeSection = section }
                            .testTag("owner_tab_${section.name.lowercase()}")
                    ) {
                        Text(
                            text = section.label,
                            color = if (selected) TextPrimaryWhite else TextSecondaryLavender,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Scrollable Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (activeSection) {
                    OwnerSettingsSection.GENERAL -> {
                        OwnerTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = "اسم الغرفة",
                            enabled = isOwner
                        )
                        OwnerTextField(
                            value = subtitle,
                            onValueChange = { subtitle = it },
                            label = "رسالة الترحيب الفرعية",
                            enabled = isOwner
                        )
                        OwnerTextField(
                            value = announcement,
                            onValueChange = { announcement = it },
                            label = "إعلان الغرفة المثبت 📢",
                            enabled = isOwner,
                            singleLine = false
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("public" to "غرفة عامة 🌐", "private" to "غرفة خاصة 🔒").forEach { (key, label) ->
                                val active = visibility == key
                                Surface(
                                    color = if (active) NeonViolet.copy(alpha = 0.85f) else CardVioletSurface,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(
                                            1.dp,
                                            if (active) BrightGold else CardBorderViolet,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(enabled = isOwner) { visibility = key }
                                ) {
                                    Text(
                                        text = label,
                                        color = TextPrimaryWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }

                        OwnerSwitchRow("تفعيل الدردشة النصية", chatEnabled, isOwner) { chatEnabled = it }
                        OwnerSwitchRow("السماح بإرسال الهدايا", giftsEnabled, isOwner) { giftsEnabled = it }
                        OwnerSwitchRow("إشعارات الدخول والمغادرة", showJoinLeaveAlerts, isOwner) { showJoinLeaveAlerts = it }

                        HorizontalDivider(color = CardBorderViolet.copy(alpha = 0.4f))
                        OwnerSwitchRow("كتم صوت الهدايا والفيديو", giftSettings.muteSfx, true, onToggleMuteSfx)
                        OwnerSwitchRow("تقليل المؤثرات البصرية", giftSettings.reduceEffects, true, onToggleReduceEffects)
                    }

                    OwnerSettingsSection.MICS_MODS -> {
                        // Active mic count
                        Surface(
                            color = CardVioletSurface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CardBorderViolet, RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("عدد المايكات المتاحة", color = TextPrimaryWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(5L, 7L).forEach { count ->
                                        val selected = activeMicCount == count
                                        Surface(
                                            color = if (selected) RoyalGold else DeepVioletSurface,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable(enabled = isOwner) { activeMicCount = count }
                                        ) {
                                            Text(
                                                text = "$count مايك",
                                                color = if (selected) DeepSpaceVoid else TextPrimaryWhite,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        OwnerSwitchRow("كتم جميع المايكات (كتم الكل)", muteAll, isOwner) { muteAll = it }
                        OwnerSwitchRow("قفل جميع المقاعد الفارغة", seatsLocked, isOwner) { seatsLocked = it }

                        Text("التحكم الفردي بالمقاعد:", color = BrightGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        val seatList = (0 until activeMicCount.toInt()).map { idx ->
                            idx to room.seatNames.getOrNull(idx).orEmpty()
                        }
                        seatList.drop(1).forEach { (idx, occupant) ->
                            val isLocked = idx in room.lockedSeats
                            Surface(
                                color = CardVioletSurface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (occupant.isNotBlank()) "مقعد ${idx + 1}: $occupant" else "مفتاح ${idx + 1} (شاغر)",
                                        color = TextPrimaryWhite,
                                        fontSize = 13.sp
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (occupant.isNotBlank() && isOwner) {
                                            IconButton(onClick = { onClearSeat(idx) }, modifier = Modifier.size(34.dp)) {
                                                Icon(Icons.Filled.PersonRemove, contentDescription = "إخلاء المقعد", tint = CrimsonDanger, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        IconButton(
                                            onClick = { if (isOwner) onToggleSeatLock(idx) },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                                contentDescription = if (isLocked) "فتح المايك" else "قفل المايك",
                                                tint = if (isLocked) RoyalGold else EmeraldOnline,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = CardBorderViolet.copy(alpha = 0.4f))
                        Text("المشرفون (${moderators.size})", color = BrightGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        if (isOwner) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = newModeratorName,
                                    onValueChange = { newModeratorName = it },
                                    placeholder = { Text("اسم المشرف الجديد") },
                                    singleLine = true,
                                    colors = ownerFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        val clean = newModeratorName.trim()
                                        if (clean.isNotEmpty() && clean !in moderators) {
                                            moderators = moderators + clean
                                            newModeratorName = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = DeepSpaceVoid)
                                ) {
                                    Text("إضافة", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            moderators.forEach { mod ->
                                Surface(
                                    color = NeonViolet.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.border(1.dp, BrightGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = BrightGold, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(mod, color = TextPrimaryWhite, fontSize = 12.sp)
                                        if (isOwner) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "إزالة",
                                                tint = TextSecondaryLavender,
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clickable { moderators = moderators - mod }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    OwnerSettingsSection.GIFT_SPLIT -> {
                        // Quick Split Presets
                        Text(
                            text = "توزيع كل هدية على 3 أطراف (المجموع الحالي: $totalPercent%)",
                            color = if (isSplitValid) BrightGold else CrimsonDanger,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                Triple(20L, 50L, 30L) to "20 / 50 / 30",
                                Triple(15L, 60L, 25L) to "15 / 60 / 25",
                                Triple(10L, 70L, 20L) to "10 / 70 / 20",
                                Triple(34L, 33L, 33L) to "34 / 33 / 33"
                            ).forEach { (preset, label) ->
                                val active = adminPercent == preset.first &&
                                    recipientPercent == preset.second &&
                                    ownerPercent == preset.third
                                Surface(
                                    color = if (active) NeonViolet else CardVioletSurface,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(1.dp, if (active) BrightGold else CardBorderViolet, RoundedCornerShape(12.dp))
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = isOwner) {
                                            adminPercent = preset.first
                                            recipientPercent = preset.second
                                            ownerPercent = preset.third
                                        }
                                ) {
                                    Text(
                                        text = label,
                                        color = TextPrimaryWhite,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                    )
                                }
                            }
                        }

                        // Stepper rows for all 3 parties
                        SplitPercentControlRow(
                            title = "1. مدير التطبيق",
                            subtitle = "حصة إدارة وتشغيل التطبيق",
                            percent = adminPercent,
                            accent = Color(0xFF38BDF8),
                            enabled = isOwner,
                            onChange = { next -> adminPercent = next.coerceIn(0L, 100L) },
                            testTagPrefix = "split_admin"
                        )
                        SplitPercentControlRow(
                            title = "2. المستلم",
                            subtitle = "حصة المتحدث المستلم للهدية",
                            percent = recipientPercent,
                            accent = EmeraldOnline,
                            enabled = isOwner,
                            onChange = { next -> recipientPercent = next.coerceIn(0L, 100L) },
                            testTagPrefix = "split_recipient"
                        )
                        SplitPercentControlRow(
                            title = "3. صاحب الروم",
                            subtitle = "حصة مالك الغرفة (${room.hostName})",
                            percent = ownerPercent,
                            accent = BrightGold,
                            enabled = isOwner,
                            onChange = { next -> ownerPercent = next.coerceIn(0L, 100L) },
                            testTagPrefix = "split_owner"
                        )

                        // Live Split Simulation (Car 150 coins)
                        val sampleCarSplit = calculateGiftSplit(150L, adminPercent, recipientPercent, ownerPercent)
                        Surface(
                            color = Color(0xFF190A38),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BrightGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "معاينة التوزيع لهدية سيارة فاخرة (150 🪙):",
                                    color = BrightGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "مدير التطبيق: ${sampleCarSplit.adminCoins} 🪙  •  المستلم: ${sampleCarSplit.recipientCoins} 🪙  •  صاحب الروم: ${sampleCarSplit.ownerCoins} 🪙",
                                    color = TextPrimaryWhite,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // Live Room Gift Ledger (3 parties)
                        Surface(
                            color = CardVioletSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CardBorderViolet, RoundedCornerShape(16.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "سجل أرباح الهدايا في الغرفة (الإجمالي: ${room.totalGiftCoins} 🪙)",
                                    color = BrightGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("مدير التطبيق: ${room.adminEarnedCoins} 🪙", color = Color(0xFF7DD3FC), fontSize = 11.sp)
                                    Text("المستلم: ${room.recipientEarnedCoins} 🪙", color = EmeraldOnline, fontSize = 11.sp)
                                    Text("صاحب الروم: ${room.ownerEarnedCoins} 🪙", color = BrightGold, fontSize = 11.sp)
                                }
                                if (isOwner) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = onClaimOwnerEarnings,
                                        enabled = room.claimableOwnerCoins > 0L,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = RoyalGold,
                                            contentColor = DeepSpaceVoid,
                                            disabledContainerColor = CardBorderViolet.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("claim_owner_earnings_button")
                                    ) {
                                        Text(
                                            text = if (room.claimableOwnerCoins > 0L) {
                                                "تحصيل أرباح صاحب الروم (${room.claimableOwnerCoins} 🪙)"
                                            } else {
                                                "لا توجد أرباح معلقة للتحصيل"
                                            },
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isOwner) {
                Button(
                    onClick = {
                        onSaveSettings(
                            title,
                            subtitle,
                            announcement,
                            visibility,
                            muteAll,
                            seatsLocked,
                            activeMicCount,
                            chatEnabled,
                            giftsEnabled,
                            showJoinLeaveAlerts,
                            moderators,
                            adminPercent,
                            recipientPercent,
                            ownerPercent
                        )
                    },
                    enabled = isSplitValid && title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalGold,
                        contentColor = DeepSpaceVoid,
                        disabledContainerColor = CrimsonDanger.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_owner_settings_button")
                ) {
                    Text(
                        text = if (isSplitValid) "حفظ جميع إعدادات مالك الروم" else "اضبط مجموع النسب إلى 100% أولاً ($totalPercent%)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun OwnerTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        enabled = enabled,
        singleLine = singleLine,
        colors = ownerFieldColors(),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ownerFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = BrightGold,
    unfocusedBorderColor = CardBorderViolet,
    focusedTextColor = TextPrimaryWhite,
    unfocusedTextColor = TextPrimaryWhite,
    focusedContainerColor = CardVioletSurface,
    unfocusedContainerColor = CardVioletSurface,
    focusedLabelColor = BrightGold,
    unfocusedLabelColor = TextSecondaryLavender
)

@Composable
private fun OwnerSwitchRow(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        color = CardVioletSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = TextPrimaryWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Switch(
                checked = checked,
                onCheckedChange = { if (enabled) onCheckedChange(it) },
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = DeepSpaceVoid,
                    checkedTrackColor = RoyalGold
                )
            )
        }
    }
}

@Composable
private fun SplitPercentControlRow(
    title: String,
    subtitle: String,
    percent: Long,
    accent: Color,
    enabled: Boolean,
    onChange: (Long) -> Unit,
    testTagPrefix: String
) {
    Surface(
        color = CardVioletSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                Text(subtitle, color = TextSecondaryLavender, fontSize = 11.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = DeepVioletSurface,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(enabled = enabled) { onChange(percent - 5L) }
                        .testTag("${testTagPrefix}_minus")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Remove, contentDescription = "إنقاص", tint = TextPrimaryWhite, modifier = Modifier.size(16.dp))
                    }
                }
                Text(
                    text = "$percent%",
                    color = TextPrimaryWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    modifier = Modifier.testTag("${testTagPrefix}_value")
                )
                Surface(
                    color = DeepVioletSurface,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(enabled = enabled) { onChange(percent + 5L) }
                        .testTag("${testTagPrefix}_plus")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Add, contentDescription = "زيادة", tint = BrightGold, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
