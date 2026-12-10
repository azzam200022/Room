package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserProfile
import com.example.gifts.GiftUserSettings
import com.example.ui.UiState
import com.example.ui.components.SawtnaCrownMicEmblem
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardBorderViolet
import com.example.ui.theme.CardVioletSurface
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.DeepVioletSurface
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.TextSecondaryLavender
import java.util.Locale

@Composable
fun ProfileScreen(
    profileState: UiState<UserProfile?>,
    giftSettings: GiftUserSettings,
    onToggleMuteSfx: (Boolean) -> Unit,
    onToggleReduceEffects: (Boolean) -> Unit,
    onUpdateDisplayName: (String) -> Unit,
    onClaimDailyCoins: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    var showEditDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { showEditDialog = true },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("profile_settings_icon")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.settings_label),
                        tint = TextPrimaryWhite
                    )
                }
                Text(
                    text = stringResource(R.string.nav_profile),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimaryWhite
                )
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = TextPrimaryWhite
                    )
                }
            }
        }

        // Center Avatar + Name + ID
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SawtnaCrownMicEmblem(size = 122.dp, glowRing = true)
                Spacer(modifier = Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = profile?.displayName ?: "مستخدم مميز",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimaryWhite,
                        fontWeight = FontWeight.Bold
                    )
                    if (profile?.verified != false) {
                        Spacer(modifier = Modifier.width(6.dp))
                        VerifiedBadgeIcon()
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ID : ${profile?.shortId ?: "10248"}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondaryLavender
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = RoyalGold.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .border(1.dp, RoyalGold.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onClaimDailyCoins() }
                        .testTag("claim_daily_coins_button")
                ) {
                    Text(
                        text = "🪙 ${profile?.coins ?: 5000} عملة • اضغط للمكافأة اليومية (+2500)",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrightGold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // 3 Stat Cards: هدايا | بطولات | نقاط
        item {
            val pts = profile?.points ?: 8500L
            val ptsFormatted = if (pts >= 1000L) String.format(Locale.US, "%.1fk", pts / 1000.0) else pts.toString()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatCard(
                    value = "${profile?.giftsReceived ?: 125}",
                    label = "هدايا",
                    icon = Icons.Filled.CardGiftcard,
                    iconTint = NeonViolet,
                    modifier = Modifier.weight(1f)
                )
                ProfileStatCard(
                    value = "${profile?.trophies ?: 12}",
                    label = "بطولات",
                    icon = Icons.Filled.EmojiEvents,
                    iconTint = BrightGold,
                    modifier = Modifier.weight(1f)
                )
                ProfileStatCard(
                    value = ptsFormatted,
                    label = "نقاط",
                    icon = Icons.Filled.Star,
                    iconTint = BrightGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Menu List Card
        item {
            Surface(
                color = CardVioletSurface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .border(1.dp, CardBorderViolet.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
            ) {
                Column {
                    ProfileMenuRow(
                        label = stringResource(R.string.settings_label),
                        icon = Icons.Filled.Settings,
                        tint = TextPrimaryWhite,
                        onClick = { showEditDialog = true },
                        modifier = Modifier.testTag("menu_settings")
                    )
                    HorizontalDivider(color = CardBorderViolet.copy(alpha = 0.35f))
                    ProfileMenuRow(
                        label = stringResource(R.string.help_support_label),
                        icon = Icons.Filled.HeadsetMic,
                        tint = TextPrimaryWhite,
                        onClick = { showSupportDialog = true },
                        modifier = Modifier.testTag("menu_support")
                    )
                    HorizontalDivider(color = CardBorderViolet.copy(alpha = 0.35f))
                    ProfileMenuRow(
                        label = stringResource(R.string.about_app_label),
                        icon = Icons.Filled.Info,
                        tint = TextPrimaryWhite,
                        onClick = { showAboutDialog = true },
                        modifier = Modifier.testTag("menu_about")
                    )
                    HorizontalDivider(color = CardBorderViolet.copy(alpha = 0.35f))
                    ProfileMenuRow(
                        label = stringResource(R.string.logout_label),
                        icon = Icons.AutoMirrored.Filled.Logout,
                        tint = CrimsonDanger,
                        onClick = onSignOut,
                        modifier = Modifier.testTag("menu_logout")
                    )
                }
            }
        }
    }

    if (showEditDialog) {
        var newName by remember { mutableStateOf(profile?.displayName ?: "") }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = DeepVioletSurface,
            title = { Text("الإعدادات والحساب", color = TextPrimaryWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("الاسم الظاهر") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    HorizontalDivider(color = CardBorderViolet.copy(alpha = 0.45f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "كتم صوت الهدايا",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimaryWhite
                            )
                            Text(
                                text = "إيقاف المؤثرات الصوتية عند عرض الهدايا",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondaryLavender
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = giftSettings.muteSfx,
                            onCheckedChange = onToggleMuteSfx,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DeepSpaceVoid,
                                checkedTrackColor = RoyalGold
                            ),
                            modifier = Modifier.testTag("profile_mute_sfx_switch")
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تقليل مؤثرات الهدايا",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimaryWhite
                            )
                            Text(
                                text = "تخفيف الإضاءة والحركات السينمائية داخل الغرفة",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondaryLavender
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = giftSettings.reduceEffects,
                            onCheckedChange = onToggleReduceEffects,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DeepSpaceVoid,
                                checkedTrackColor = RoyalGold
                            ),
                            modifier = Modifier.testTag("profile_reduce_effects_switch")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank() && newName != profile?.displayName) {
                            onUpdateDisplayName(newName)
                        }
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = DeepSpaceVoid)
                ) {
                    Text("حفظ", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("إغلاق", color = TextSecondaryLavender)
                }
            }
        )
    }

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            containerColor = DeepVioletSurface,
            title = { Text("الدعم والمساعدة", color = BrightGold) },
            text = {
                Text(
                    text = "يمكنك دعوة أصدقائك للغرف الصوتية وإرسال الهدايا داخل الغرف أو التنافس في الألعاب الشعبية لرفع مستواك وكسب العملات الذهبية.",
                    color = TextPrimaryWhite
                )
            },
            confirmButton = {
                TextButton(onClick = { showSupportDialog = false }) {
                    Text("حسناً", color = BrightGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = DeepVioletSurface,
            title = { Text("عن تطبيق صوتنا", color = BrightGold) },
            text = {
                Text(
                    text = "صوتنا — منصة عربية تجمع الغرف الصوتية المباشرة، دردشة الأصدقاء، الهدايا التفاعلية، والألعاب الشعبية في مكان واحد.",
                    color = TextPrimaryWhite
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("إغلاق", color = BrightGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun ProfileStatCard(
    value: String,
    label: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CardVioletSurface.copy(alpha = 0.88f),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.border(1.dp, CardBorderViolet.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimaryWhite,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryLavender
            )
        }
    }
}

@Composable
private fun ProfileMenuRow(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = tint
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = TextSecondaryLavender
        )
    }
}
