package com.example.ui.components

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VoiceRoom
import com.example.gifts.GiftCatalog
import com.example.gifts.GiftDefinition
import com.example.gifts.GiftTabCategory
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardBorderViolet
import com.example.ui.theme.CardVioletSurface
import com.example.ui.theme.DeepSpaceVoid
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.TextSecondaryLavender

/**
 * Exact luxury dark-violet & gold bottom gift drawer matching the room design mockup.
 * Includes category tabs, coin top-up pill, recipient selector, 3-way split summary,
 * 5-column glossy gift grid, and Close / Send Gift / Preview controls.
 */
@Composable
fun VoiceRoomGiftDrawer(
    room: VoiceRoom,
    coinsBalance: Long,
    selectedTab: GiftTabCategory,
    selectedGift: GiftDefinition,
    selectedRecipient: String,
    recipients: List<String>,
    onSelectTab: (GiftTabCategory) -> Unit,
    onSelectGift: (GiftDefinition) -> Unit,
    onSelectRecipient: (String) -> Unit,
    onTopUpCoins: () -> Unit,
    onPreviewGift: () -> Unit,
    onSendGift: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val giftsForTab = GiftCatalog.forTab(selectedTab)

    Box(modifier = modifier.fillMaxWidth()) {
        Surface(
            color = Color(0xF514082C),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp)
                .border(
                    width = 1.4.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            NeonViolet.copy(alpha = 0.85f),
                            CardBorderViolet.copy(alpha = 0.45f),
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                // 1. Category Tabs (RTL: هداياي | مميزة | تفاعلية) + Coin Balance Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        GiftTabButton(
                            label = "هداياي",
                            icon = Icons.Filled.CardGiftcard,
                            selected = selectedTab == GiftTabCategory.MY_GIFTS,
                            onClick = { onSelectTab(GiftTabCategory.MY_GIFTS) },
                            testTag = "gift_tab_my"
                        )
                        GiftTabButton(
                            label = "مميزة",
                            icon = Icons.Filled.Star,
                            selected = selectedTab == GiftTabCategory.FEATURED,
                            onClick = { onSelectTab(GiftTabCategory.FEATURED) },
                            testTag = "gift_tab_featured"
                        )
                        GiftTabButton(
                            label = "تفاعلية",
                            icon = Icons.Filled.SentimentSatisfied,
                            selected = selectedTab == GiftTabCategory.INTERACTIVE,
                            onClick = { onSelectTab(GiftTabCategory.INTERACTIVE) },
                            testTag = "gift_tab_interactive"
                        )
                    }

                    // Coin pill: (🪙 1250 +)
                    Surface(
                        color = Color(0xFF1F0E42),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .border(1.1.dp, RoyalGold.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onTopUpCoins() }
                            .testTag("gift_coins_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Brush.radialGradient(listOf(BrightGold, AmberGlow))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "S",
                                    color = DeepSpaceVoid,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$coinsBalance",
                                color = TextPrimaryWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2D195E))
                                    .border(1.dp, TextSecondaryLavender.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "شحن عملات",
                                    tint = TextPrimaryWhite,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 2. Compact Recipient Selector + Live 3-Way Split Info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(recipients) { name ->
                            val active = name == selectedRecipient
                            Surface(
                                color = if (active) NeonViolet else Color(0xFF231145),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .border(
                                        1.dp,
                                        if (active) BrightGold.copy(alpha = 0.85f) else CardBorderViolet.copy(alpha = 0.55f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectRecipient(name) }
                            ) {
                                Text(
                                    text = name,
                                    color = if (active) TextPrimaryWhite else TextSecondaryLavender,
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "مدير ${room.adminSharePercent}% • مستلم ${room.recipientSharePercent}% • مالك ${room.ownerSharePercent}%",
                        color = BrightGold.copy(alpha = 0.88f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3. 5-Column Gift Grid (2 rows visible immediately, scrollable if tab has >10 gifts)
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 228.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    giftsForTab.chunked(5).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowItems.forEach { gift ->
                                val isSelected = gift.key == selectedGift.key
                                Surface(
                                    color = if (isSelected) Color(0xFF2F175E) else Color(0xFF1B0C38),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(
                                            width = if (isSelected) 1.6.dp else 1.dp,
                                            color = if (isSelected) BrightGold else CardBorderViolet.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onSelectGift(gift) }
                                        .testTag("gift_option_${gift.key}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        GiftArtworkBadge(
                                            gift = gift,
                                            modifier = Modifier.size(48.dp)
                                        )
                                        Spacer(modifier = Modifier.height(5.dp))
                                        Text(
                                            text = gift.name,
                                            color = TextPrimaryWhite,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(Brush.radialGradient(listOf(BrightGold, AmberGlow))),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "S",
                                                    color = DeepSpaceVoid,
                                                    fontSize = 7.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = "${gift.coinsPrice}",
                                                color = BrightGold,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            repeat(5 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 4. Bottom Action Row (إغلاق | إرسال الهدية | معاينة)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Close Pill (RTL Start = Right)
                    Surface(
                        color = Color(0xFF210F44),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .height(46.dp)
                            .border(1.dp, CardBorderViolet, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { onClose() }
                            .testTag("gift_drawer_close")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "إغلاق",
                                tint = TextPrimaryWhite,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "إغلاق",
                                color = TextPrimaryWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    // Primary Golden Send Pill (Center)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(AmberGlow, BrightGold, RoyalGold)
                                )
                            )
                            .clickable { onSendGift() }
                            .testTag("gift_drawer_send_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                tint = DeepSpaceVoid,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "إرسال الهدية",
                                color = DeepSpaceVoid,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    // Preview Pill (RTL End = Left)
                    Surface(
                        color = Color(0xFF210F44),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .height(46.dp)
                            .border(1.dp, CardBorderViolet, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { onPreviewGift() }
                            .testTag("gift_drawer_preview_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SentimentSatisfied,
                                contentDescription = "معاينة",
                                tint = TextPrimaryWhite,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "معاينة",
                                color = TextPrimaryWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Top Center Curved Handle Notch
        Surface(
            color = Color(0xFF27144D),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 2.dp)
                .size(width = 56.dp, height = 24.dp)
                .border(1.2.dp, NeonViolet.copy(alpha = 0.85f), CircleShape)
                .clip(CircleShape)
                .clickable { onClose() }
                .testTag("gift_drawer_handle")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "طي الهدايا",
                    tint = TextPrimaryWhite,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun GiftTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) BrightGold else TextSecondaryLavender,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) BrightGold else TextSecondaryLavender,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                fontSize = 13.sp
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(if (selected) 56.dp else 0.dp)
                .height(2.5.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (selected) BrightGold else Color.Transparent)
        )
    }
}
