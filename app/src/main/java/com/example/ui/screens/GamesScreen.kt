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
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameRecord
import com.example.ui.UiState
import com.example.ui.components.GameCardArtwork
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
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesScreen(
    gameRecordsState: UiState<List<GameRecord>>,
    activeGameType: String?,
    onSelectGame: (String?) -> Unit,
    onRecordMatch: (gameType: String, result: String, points: Long, opponent: String) -> Unit,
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

    // Playable Mini-Game Dialog
    if (activeGameType != null) {
        PlayableMiniGameDialog(
            gameType = activeGameType,
            onDismiss = { onSelectGame(null) },
            onMatchFinished = { result, pts, opponent ->
                onRecordMatch(activeGameType, result, pts, opponent)
            }
        )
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

@Composable
private fun PlayableMiniGameDialog(
    gameType: String,
    onDismiss: () -> Unit,
    onMatchFinished: (result: String, points: Long, opponent: String) -> Unit
) {
    val gameTitle = when (gameType) {
        "dice" -> "تحدي الزهر 🎲"
        "ludo" -> "سباق لودو السريع 🏁"
        "tarneeb" -> "جولة طرنيب 🃏"
        else -> "مناورة الشطرنج ♟️"
    }
    val opponent = remember(gameType) {
        listOf("أحمد كريم", "سارة محمد", "أسد العرب", "نور الهدى").random()
    }

    var myScore by remember { mutableIntStateOf(0) }
    var opponentScore by remember { mutableIntStateOf(0) }
    var round by remember { mutableIntStateOf(1) }
    var statusText by remember { mutableStateOf("دورك الآن! ابدأ الجولة") }
    var matchFinished by remember { mutableStateOf(false) }

    // For Ludo track
    var myLudoSteps by remember { mutableIntStateOf(0) }
    var oppLudoSteps by remember { mutableIntStateOf(0) }

    // For Chess capture board (4x4 quick tactical duel)
    val boardPieces = remember {
        mutableStateListOf(
            "♚", "♛", "♜", "♞",
            "", "", "", "",
            "", "", "", "",
            "♔", "♕", "♖", "♘"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepVioletSurface,
        title = {
            Column {
                Text(gameTitle, color = BrightGold, fontWeight = FontWeight.ExtraBold)
                Text("الخصم: $opponent", style = MaterialTheme.typography.bodyMedium, color = TextSecondaryLavender)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardVioletSurface)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("أنت", color = BrightGold, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (gameType == "ludo") "$myLudoSteps / 20" else "$myScore",
                            color = TextPrimaryWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text("VS", color = NeonViolet, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterVertically))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(opponent, color = TextSecondaryLavender, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (gameType == "ludo") "$oppLudoSteps / 20" else "$opponentScore",
                            color = TextPrimaryWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                when (gameType) {
                    "ludo" -> {
                        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("تقدمك نحو القلعة:", color = TextPrimaryWhite, fontSize = 12.sp)
                            LinearProgressIndicator(
                                progress = { (myLudoSteps / 20f).coerceIn(0f, 1f) },
                                color = EmeraldOnline,
                                trackColor = CardVioletSurface,
                                modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape)
                            )
                            Text("تقدم $opponent:", color = TextSecondaryLavender, fontSize = 12.sp)
                            LinearProgressIndicator(
                                progress = { (oppLudoSteps / 20f).coerceIn(0f, 1f) },
                                color = CrimsonDanger,
                                trackColor = CardVioletSurface,
                                modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape)
                            )
                        }
                    }
                    "chess" -> {
                        Text("اختر قطعة خصم لاقتناصها في كل جولة:", color = TextSecondaryLavender, fontSize = 12.sp)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (r in 0 until 4) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (c in 0 until 4) {
                                        val idx = r * 4 + c
                                        val piece = boardPieces[idx]
                                        val isDark = (r + c) % 2 == 1
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isDark) Color(0xFF311B69) else Color(0xFF4F3494))
                                                .clickable(enabled = !matchFinished && r == 0 && piece.isNotEmpty()) {
                                                    val gain = when (piece) {
                                                        "♛" -> 9
                                                        "♜" -> 5
                                                        "♞" -> 3
                                                        else -> 10
                                                    }
                                                    boardPieces[idx] = "♔"
                                                    myScore += gain
                                                    val oppGain = Random.nextInt(2, 7)
                                                    opponentScore += oppGain
                                                    if (round >= 3 || myScore >= 15) {
                                                        matchFinished = true
                                                        val res = if (myScore >= opponentScore) "win" else "loss"
                                                        val pts = if (res == "win") 180L else 50L
                                                        statusText = if (res == "win") "كش ملك! فزت بالمباراة 🏆" else "انتهت الجولة!"
                                                        onMatchFinished(res, pts, opponent)
                                                    } else {
                                                        round++
                                                        statusText = "حركة ذكية (+$gain)! اختر القطعة التالية"
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(piece, fontSize = 22.sp, color = TextPrimaryWhite)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        // Dice or Tarneeb
                        Text(
                            text = if (gameType == "tarneeb") "🃏 اختر بطاقتك للأكلة ($round / 3)" else "🎲 ارمِ النرد ($round / 3)",
                            color = TextSecondaryLavender
                        )
                    }
                }

                Text(
                    text = statusText,
                    color = TextPrimaryWhite,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (!matchFinished && gameType != "chess") {
                    Button(
                        onClick = {
                            if (gameType == "ludo") {
                                val myRoll = Random.nextInt(1, 7)
                                val oppRoll = Random.nextInt(1, 7)
                                myLudoSteps = (myLudoSteps + myRoll).coerceAtMost(20)
                                oppLudoSteps = (oppLudoSteps + oppRoll).coerceAtMost(20)
                                statusText = "رميت $myRoll • خصمك رمى $oppRoll"
                                if (myLudoSteps >= 20 || oppLudoSteps >= 20) {
                                    matchFinished = true
                                    val res = if (myLudoSteps >= oppLudoSteps) "win" else "loss"
                                    val pts = if (res == "win") 200L else 60L
                                    statusText = if (res == "win") "وصلت للقلعة أولاً! فوز 🏆" else "سبقك الخصم للقلعة!"
                                    onMatchFinished(res, pts, opponent)
                                }
                            } else {
                                val myVal = Random.nextInt(2, 13)
                                val oppVal = Random.nextInt(2, 13)
                                myScore += myVal
                                opponentScore += oppVal
                                statusText = if (gameType == "tarneeb") "ورقتك: $myVal • ورقة الخصم: $oppVal" else "مجموع نردك: $myVal • الخصم: $oppVal"
                                if (round >= 3) {
                                    matchFinished = true
                                    val res = when {
                                        myScore > opponentScore -> "win"
                                        myScore == opponentScore -> "draw"
                                        else -> "loss"
                                    }
                                    val pts = when (res) {
                                        "win" -> 150L
                                        "draw" -> 80L
                                        else -> 40L
                                    }
                                    statusText = when (res) {
                                        "win" -> "انتهت الجولات — مبروك الفوز 🏆"
                                        "draw" -> "تعادل متقارب!"
                                        else -> "انتهت الجولات — حظاً أوفر"
                                    }
                                    onMatchFinished(res, pts, opponent)
                                } else {
                                    round++
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = DeepSpaceVoid),
                        modifier = Modifier.fillMaxWidth().testTag("play_round_button")
                    ) {
                        Icon(Icons.Filled.Casino, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (gameType) {
                                "ludo" -> "ارمِ النرد وتقدّم"
                                "tarneeb" -> "العب الورقة الأقوى"
                                else -> "ارمِ النرد الآن"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (matchFinished) "تم" else "إغلاق", color = BrightGold, fontWeight = FontWeight.Bold)
            }
        }
    )
}
