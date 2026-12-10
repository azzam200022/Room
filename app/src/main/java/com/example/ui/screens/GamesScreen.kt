package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameRecord
import com.example.ui.UiState
import com.example.ui.components.GameCardArtwork
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardBorderViolet
import com.example.ui.theme.CardVioletSurface
import com.example.ui.theme.DeepVioletSurface
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.TextSecondaryLavender

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesScreen(
    gameRecordsState: UiState<List<GameRecord>>,
    onSelectGame: (String) -> Unit,
    onBack: () -> Unit
) {
    val records = (gameRecordsState as? UiState.Success)?.data.orEmpty()
    var showTournamentsSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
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
                Text(
                    text = stringResource(R.string.popular_games),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimaryWhite
                )
                Icon(
                    imageVector = Icons.Filled.SportsEsports,
                    contentDescription = null,
                    tint = NeonViolet,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Top Games Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .height(142.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, CardBorderViolet.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_games_banner_1796838342265),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xDD1A1142),
                                    Color(0x661A1142),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Text(
                    text = stringResource(R.string.games_banner_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimaryWhite,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = 20.dp)
                )
            }
        }

        // 2x2 Games Grid matching mockup
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PopularGameGridCard(
                        title = "زهر",
                        subtitle = "تحدي النرد السريع",
                        gameType = "dice",
                        onClick = { onSelectGame("dice") },
                        modifier = Modifier.weight(1f)
                    )
                    PopularGameGridCard(
                        title = "طرنيب",
                        subtitle = "تحدي الورق الكلاسيكي",
                        gameType = "tarneeb",
                        onClick = { onSelectGame("tarneeb") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PopularGameGridCard(
                        title = "لودو",
                        subtitle = "سباق القلعة مع الأصدقاء",
                        gameType = "ludo",
                        onClick = { onSelectGame("ludo") },
                        modifier = Modifier.weight(1f)
                    )
                    PopularGameGridCard(
                        title = "شطرنج",
                        subtitle = "مناورة الذكاء والملوك",
                        gameType = "chess",
                        onClick = { onSelectGame("chess") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Bottom Tournaments & Challenges CTA
        item {
            Button(
                onClick = { showTournamentsSheet = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonViolet,
                    contentColor = TextPrimaryWhite
                ),
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .height(52.dp)
                    .testTag("tournaments_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = BrightGold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.tournaments_challenges),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // Tournaments & Match History Modal
    if (showTournamentsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTournamentsSheet = false },
            containerColor = DeepVioletSurface,
            contentColor = TextPrimaryWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "بطولات وتحديات صوتنا 🏆",
                    style = MaterialTheme.typography.titleLarge,
                    color = BrightGold
                )
                Text(
                    text = "سجل مبارياتك الأخيرة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryLavender
                )
                if (records.isEmpty()) {
                    Surface(
                        color = CardVioletSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "لم تلعب أي جولة بعد — اختر لعبة من القائمة وابدأ التحدي لكسب الكؤوس والنقاط!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondaryLavender,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(records, key = { it.id }) { rec ->
                            Surface(
                                color = CardVioletSurface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        val title = when (rec.gameType) {
                                            "dice" -> "زهر"
                                            "tarneeb" -> "طرنيب"
                                            "ludo" -> "لودو"
                                            else -> "شطرنج"
                                        }
                                        Text("$title • ضد ${rec.opponentName}", color = TextPrimaryWhite, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = when (rec.result) {
                                                "win" -> "فوز مستحق 🏆"
                                                "draw" -> "تعادل"
                                                else -> "خسارة"
                                            },
                                            color = if (rec.result == "win") EmeraldOnline else TextSecondaryLavender,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    Text(
                                        text = "+${rec.pointsEarned} نقطة",
                                        color = BrightGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PopularGameGridCard(
    title: String,
    subtitle: String,
    gameType: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(0.92f)
            .clip(RoundedCornerShape(22.dp))
            .border(1.2.dp, CardBorderViolet, RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .testTag("game_card_$gameType")
    ) {
        GameCardArtwork(gameType = gameType, modifier = Modifier.fillMaxSize())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Color(0xCC0D0522)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimaryWhite,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondaryLavender
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = NeonViolet,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(0.86f)
            ) {
                Text(
                    text = stringResource(R.string.start_playing),
                    color = TextPrimaryWhite,
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
        }
    }
}
