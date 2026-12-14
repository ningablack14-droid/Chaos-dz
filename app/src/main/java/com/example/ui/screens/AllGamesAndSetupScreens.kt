package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PersistentUserState
import com.example.i18n.AppStrings
import com.example.model.FootballTeam
import com.example.model.GameId
import com.example.model.PlayerSetup
import com.example.ui.components.CharacterAvatarCanvas
import com.example.ui.theme.BlancosGold
import com.example.ui.theme.BlaugranaBlue
import com.example.ui.theme.BlaugranaRed
import com.example.ui.theme.DzEmeraldBright
import com.example.ui.theme.DzGold
import com.example.ui.theme.NightAlgiers
import com.example.ui.theme.NightCard

@Composable
fun AllGamesScreen(
    state: PersistentUserState,
    onSelectGame: (GameId) -> Unit,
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
        TopScreenBar(title = AppStrings.allGames(lang), onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(GameId.entries) { game ->
                val accent = Color(game.accentHex)
                val bgRes = when (game) {
                    GameId.CHAOS_FOOTBALL -> R.drawable.img_stadium_dz
                    GameId.MAHJAB_WARS, GameId.COOKING_BATTLE_DZ -> R.drawable.img_algerian_kitchen
                    GameId.STICKMAN_CHAOS, GameId.DZ_CRAZY_RACE, GameId.ZOMBIE_SURVIVAL -> R.drawable.img_casbah_alley
                    else -> R.drawable.img_hero_algiers
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectGame(game) }
                        .testTag("game_card_${game.id}"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = NightCard)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = bgRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = 0.25f,
                            modifier = Modifier.matchParentSize()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(accent.copy(alpha = 0.24f))
                                    .border(2.dp, accent, RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${game.ordinal + 1}",
                                    style = MaterialTheme.typography.headlineMedium.copy(color = accent, fontWeight = FontWeight.ExtraBold)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppStrings.gameTitle(game, lang),
                                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${game.arenaTheme} • ${game.durationSec}s",
                                    style = MaterialTheme.typography.labelLarge.copy(color = DzGold, fontSize = 12.sp)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = AppStrings.gameDesc(game, lang),
                                    style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFCBD5E1)),
                                    maxLines = 2
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = DzEmeraldBright,
                                shape = CircleShape,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MatchSetupScreen(
    gameId: GameId,
    isTournament: Boolean,
    state: PersistentUserState,
    onHumanCountChange: (Int) -> Unit,
    onUpdatePlayer: (PlayerSetup) -> Unit,
    onStartMatch: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.language
    val humanCount = state.playerSetups.count { it.isHuman }.coerceIn(1, 4)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAlgiers)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopScreenBar(
            title = if (isTournament) AppStrings.tournament(lang) else AppStrings.gameTitle(gameId, lang),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NightCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = AppStrings.gameDesc(gameId, lang),
                        style = MaterialTheme.typography.bodyLarge.copy(color = Color.White)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = AppStrings.gameControlsHint(gameId, lang),
                        style = MaterialTheme.typography.labelLarge.copy(color = DzGold)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // 1 / 2 / 3 / 4 Players selector
            Text(
                text = AppStrings.playersCount(lang),
                style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
            )
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)
            ) {
                (1..4).forEach { count ->
                    val selected = humanCount == count
                    FilterChip(
                        selected = selected,
                        onClick = { onHumanCountChange(count) },
                        label = {
                            Text(
                                text = "$count P",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("player_count_$count"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DzEmeraldBright,
                            selectedLabelColor = Color.White,
                            containerColor = NightCard,
                            labelColor = Color(0xFFCBD5E1)
                        )
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Player Cards (Names, Human/Bot toggle, Football Team)
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.playerSetups.forEach { p ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = NightCard),
                        modifier = Modifier.border(1.5.dp, p.color.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CharacterAvatarCanvas(setup = p, size = 58.dp, isDancing = true)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                OutlinedTextField(
                                    value = p.name,
                                    onValueChange = { onUpdatePlayer(p.copy(name = it.take(14))) },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White, fontWeight = FontWeight.Bold),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = p.color,
                                        unfocusedBorderColor = Color(0xFF334155)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (gameId == GameId.CHAOS_FOOTBALL) {
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        val isBlaugrana = p.footballTeam == 0
                                        Surface(
                                            color = if (isBlaugrana) BlaugranaBlue else Color(0xFF1E293B),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .border(1.dp, if (isBlaugrana) BlaugranaRed else Color.Transparent, RoundedCornerShape(10.dp))
                                                .clickable { onUpdatePlayer(p.copy(footballTeam = 0)) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(FootballTeam.BLAUGRANA.shortCode, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        Surface(
                                            color = if (!isBlaugrana) Color(0xFFE2E8F0) else Color(0xFF1E293B),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .border(1.dp, if (!isBlaugrana) BlancosGold else Color.Transparent, RoundedCornerShape(10.dp))
                                                .clickable { onUpdatePlayer(p.copy(footballTeam = 1)) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = if (!isBlaugrana) Color.Black else Color.White, modifier = Modifier.size(14.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(FootballTeam.BLANCOS.shortCode, color = if (!isBlaugrana) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Switch(
                                    checked = p.isHuman,
                                    onCheckedChange = { checked ->
                                        onUpdatePlayer(p.copy(isHuman = checked))
                                    }
                                )
                                Text(
                                    text = if (p.isHuman) AppStrings.humanLabel(lang) else AppStrings.botLabel(lang),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 11.sp,
                                        color = if (p.isHuman) p.color else Color(0xFF94A3B8)
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Button(
                onClick = onStartMatch,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .height(58.dp)
                    .testTag("start_match_button"),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DzEmeraldBright)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = AppStrings.startMatch(lang),
                    style = MaterialTheme.typography.headlineMedium.copy(color = Color.White, fontWeight = FontWeight.ExtraBold)
                )
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun TopScreenBar(title: String, onBack: () -> Unit, trailing: @Composable (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(Color(0xFF132238), Color(0xFF1A2D4A))))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("back_button")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(color = Color.White, fontWeight = FontWeight.Bold),
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
}
