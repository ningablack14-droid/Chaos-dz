package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PersistentUserState
import com.example.i18n.AppStrings
import com.example.model.ChaosCatalog
import com.example.model.Language
import com.example.model.SoundMemeDef
import com.example.model.TournamentState
import com.example.ui.components.CharacterAvatarCanvas
import com.example.ui.theme.DzCrimson
import com.example.ui.theme.DzEmeraldBright
import com.example.ui.theme.DzGold
import com.example.ui.theme.NightAlgiers
import com.example.ui.theme.NightCard

@Composable
fun SoundboardScreen(
    state: PersistentUserState,
    onPlayMeme: (SoundMemeDef) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.language

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAlgiers)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopScreenBar(title = AppStrings.soundMemes(lang), onBack = onBack)

        LazyVerticalGrid(
            columns = GridCells.Adaptive(156.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(ChaosCatalog.soundMemes) { meme ->
                Box(
                    modifier = Modifier
                        .height(104.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(meme.accentColor.copy(alpha = 0.9f), meme.accentColor.copy(alpha = 0.55f))
                            )
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .clickable { onPlayMeme(meme) }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = meme.phraseDarija,
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.ExtraBold),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = meme.phraseLatin,
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TournamentScreen(
    state: PersistentUserState,
    tournament: TournamentState,
    onStartCup: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.language

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAlgiers)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopScreenBar(title = AppStrings.tournament(lang), onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (tournament.isFinished) {
                val sorted = state.playerSetups.sortedByDescending { tournament.cumulativePoints.getOrElse(it.index) { 0 } }
                val champ = sorted.first()
                Card(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = NightCard)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = DzGold, modifier = Modifier.size(56.dp))
                        Text(
                            text = AppStrings.winnerBanner(lang),
                            style = MaterialTheme.typography.headlineMedium.copy(color = DzGold, fontWeight = FontWeight.ExtraBold)
                        )
                        Spacer(Modifier.height(10.dp))
                        CharacterAvatarCanvas(setup = champ, size = 96.dp, isDancing = true)
                        Text(
                            text = champ.name,
                            style = MaterialTheme.typography.headlineLarge.copy(color = champ.color, fontWeight = FontWeight.ExtraBold)
                        )
                        Text(
                            text = AppStrings.coinsEarnedLabel(lang, 150),
                            style = MaterialTheme.typography.titleMedium.copy(color = DzGold)
                        )
                        Spacer(Modifier.height(14.dp))
                        sorted.forEachIndexed { idx, p ->
                            val pts = tournament.cumulativePoints.getOrElse(p.index) { 0 }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF152238))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("#${idx + 1}", color = DzGold, fontWeight = FontWeight.Bold, modifier = Modifier.width(34.dp))
                                Text(p.name, color = p.color, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text("$pts pts", color = Color.White, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // Start 3-Game or 5-Game Algerian Cup
            Card(
                modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = NightCard)
            ) {
                Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when (lang) {
                            Language.AR -> "كأس الجزائر الجماعي (4 لاعبين)"
                            Language.FR -> "Coupe d'Algérie 4 Joueurs"
                            Language.EN -> "4-Player Algerian Cup"
                        },
                        style = MaterialTheme.typography.headlineMedium.copy(color = Color.White, fontWeight = FontWeight.ExtraBold)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = when (lang) {
                            Language.AR -> "مجموعات عشوائية من الألعاب بنظام النقاط والترتيب التراكمي!"
                            Language.FR -> "Enchaîne plusieurs mini-jeux aléatoires pour sacrer le champion !"
                            Language.EN -> "Battle across randomized mini-games for cumulative cup points!"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFCBD5E1)),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onStartCup(3) },
                            modifier = Modifier.weight(1f).height(54.dp).testTag("cup_3_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DzEmeraldBright)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(if (lang == Language.AR) "3 جولات" else "3 Rounds", fontWeight = FontWeight.ExtraBold)
                        }
                        Button(
                            onClick = { onStartCup(5) },
                            modifier = Modifier.weight(1f).height(54.dp).testTag("cup_5_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DzGold)
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFF1F1600))
                            Spacer(Modifier.width(4.dp))
                            Text(if (lang == Language.AR) "5 جولات" else "5 Rounds", color = Color(0xFF1F1600), fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Lifetime Win Leaderboard
            Card(
                modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NightCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = when (lang) {
                            Language.AR -> "سجل الانتصارات (${state.totalGamesPlayed} مباراة • ${state.tournamentWins} كأس)"
                            Language.FR -> "Palmarès (${state.totalGamesPlayed} matchs • ${state.tournamentWins} coupes)"
                            Language.EN -> "Hall of Fame (${state.totalGamesPlayed} matches • ${state.tournamentWins} cups)"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(color = DzGold, fontWeight = FontWeight.Bold)
                    )
                    Spacer(Modifier.height(8.dp))
                    state.playerSetups.forEach { p ->
                        val wins = state.playerWinCounts.getOrElse(p.index) { 0 }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(p.name, color = p.color, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("$wins 🏆", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    state: PersistentUserState,
    onLanguageChange: (Language) -> Unit,
    onAudioChange: (Boolean, Boolean, Boolean) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.language

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAlgiers)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopScreenBar(title = AppStrings.settings(lang), onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NightCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = AppStrings.languageLabel(lang),
                        style = MaterialTheme.typography.titleMedium.copy(color = DzGold, fontWeight = FontWeight.Bold)
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Language.entries.forEach { option ->
                            FilterChip(
                                selected = state.language == option,
                                onClick = { onLanguageChange(option) },
                                label = { Text(option.nativeLabel, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DzEmeraldBright,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color(0xFF152238),
                                    labelColor = Color(0xFFCBD5E1)
                                )
                            )
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NightCard)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(AppStrings.musicLabel(lang), color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Switch(
                            checked = state.musicEnabled,
                            onCheckedChange = { onAudioChange(it, state.sfxEnabled, state.hapticsEnabled) }
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(AppStrings.sfxLabel(lang), color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Switch(
                            checked = state.sfxEnabled,
                            onCheckedChange = { onAudioChange(state.musicEnabled, it, state.hapticsEnabled) }
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            if (lang == Language.AR) "الاهتزاز التفاعلي" else if (lang == Language.FR) "Vibrations" else "Haptics",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = state.hapticsEnabled,
                            onCheckedChange = { onAudioChange(state.musicEnabled, state.sfxEnabled, it) }
                        )
                    }
                }
            }

            // Daily challenges overview
            Card(
                modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NightCard)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(AppStrings.dailyChallengesTitle(lang), color = DzGold, fontWeight = FontWeight.Bold)
                    ChaosCatalog.dailyChallenges.forEach { dc ->
                        val done = dc.id in state.completedDailyIds
                        val txt = when (lang) {
                            Language.AR -> dc.titleAr
                            Language.FR -> dc.titleFr
                            Language.EN -> dc.titleEn
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(if (done) "✅" else "🎯", modifier = Modifier.width(28.dp))
                            Text(txt, color = Color.White, modifier = Modifier.weight(1f))
                            Text("+${dc.rewardCoins} DZ", color = DzGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Button(
                onClick = onResetProgress,
                colors = ButtonDefaults.buttonColors(containerColor = DzCrimson.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp).height(50.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (lang == Language.AR) "إعادة ضبط التقدم" else if (lang == Language.FR) "Réinitialiser" else "Reset Progress",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
