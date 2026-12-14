package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Games
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PersistentUserState
import com.example.i18n.AppStrings
import com.example.model.ChaosCatalog
import com.example.model.GameId
import com.example.ui.components.AlgerianFlagBadge
import com.example.ui.components.CharacterAvatarCanvas
import com.example.ui.theme.DzCrimson
import com.example.ui.theme.DzEmerald
import com.example.ui.theme.DzEmeraldBright
import com.example.ui.theme.DzGold
import com.example.ui.theme.DzOrange
import com.example.ui.theme.DzPurple
import com.example.ui.theme.DzSky
import com.example.ui.theme.NightAlgiers
import com.example.viewmodel.AppScreen

@Composable
fun HomeHubScreen(
    state: PersistentUserState,
    onNavigate: (AppScreen) -> Unit,
    onQuickGame: () -> Unit,
    onStartTournament: () -> Unit,
    onPlayNow: () -> Unit
) {
    val lang = state.language
    val infinite = rememberInfiniteTransition(label = "hub_dance")
    val animTime by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 62.83f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Restart),
        label = "dance_time"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightAlgiers)
    ) {
        // Hero Algerian Skyline Illustration Backdrop
        Image(
            painter = painterResource(id = R.drawable.img_hero_algiers),
            contentDescription = "Algiers cartoon skyline",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to NightAlgiers.copy(alpha = 0.35f),
                        0.32f to NightAlgiers.copy(alpha = 0.88f),
                        0.6f to NightAlgiers
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: Flag + Title + Coins + Settings
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AlgerianFlagBadge(width = 42.dp, height = 28.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = AppStrings.appTitle(),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                        )
                        Text(
                            text = AppStrings.slogan(lang),
                            style = MaterialTheme.typography.bodyMedium.copy(color = DzGold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = Color(0xFF1E293B).copy(alpha = 0.9f),
                        shape = CircleShape,
                        modifier = Modifier.border(1.5.dp, DzGold, CircleShape)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = "Coins", tint = DzGold, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${state.coins}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = { onNavigate(AppScreen.Settings) },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B).copy(alpha = 0.9f))
                            .testTag("settings_button")
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = AppStrings.settings(lang), tint = Color.White)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Animated 4-Player Party Stage (Centerpiece)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF152238).copy(alpha = 0.88f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        state.playerSetups.forEach { player ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onNavigate(AppScreen.Characters) }
                                    .padding(6.dp)
                            ) {
                                CharacterAvatarCanvas(
                                    setup = player,
                                    size = 70.dp,
                                    animTime = animTime + player.index * 1.3f,
                                    isDancing = true
                                )
                                Surface(
                                    color = player.color.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.border(1.dp, player.color, RoundedCornerShape(8.dp))
                                ) {
                                    Text(
                                        text = player.name.take(9),
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, color = Color.White),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = if (player.isHuman) "P${player.index + 1}" else AppStrings.botLabel(lang),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp, color = Color(0xFF94A3B8))
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Primary PLAY NOW CTA
                    Button(
                        onClick = onPlayNow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("play_now_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DzEmeraldBright)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = AppStrings.playNow(lang),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, color = Color.White)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Main Action Grid (2 columns, touch-friendly big cards)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    PartyMenuCard(
                        title = AppStrings.quickGame(lang),
                        icon = Icons.Rounded.Bolt,
                        bgGradient = listOf(DzOrange, Color(0xFFD93800)),
                        modifier = Modifier.weight(1f).testTag("quick_game_button"),
                        onClick = onQuickGame
                    )
                    PartyMenuCard(
                        title = AppStrings.tournament(lang),
                        icon = Icons.Rounded.EmojiEvents,
                        bgGradient = listOf(DzGold, Color(0xFFD97706)),
                        textColor = Color(0xFF1F1600),
                        modifier = Modifier.weight(1f).testTag("tournament_button"),
                        onClick = onStartTournament
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    PartyMenuCard(
                        title = AppStrings.allGames(lang),
                        icon = Icons.Rounded.Games,
                        bgGradient = listOf(DzSky, Color(0xFF005F8A)),
                        modifier = Modifier.weight(1f).testTag("all_games_button"),
                        onClick = { onNavigate(AppScreen.AllGames) }
                    )
                    PartyMenuCard(
                        title = AppStrings.characters(lang),
                        icon = Icons.Rounded.Face,
                        bgGradient = listOf(DzPurple, Color(0xFF4C1D95)),
                        modifier = Modifier.weight(1f).testTag("characters_button"),
                        onClick = { onNavigate(AppScreen.Characters) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    PartyMenuCard(
                        title = AppStrings.shop(lang),
                        icon = Icons.Rounded.Storefront,
                        bgGradient = listOf(DzEmerald, Color(0xFF064E3B)),
                        modifier = Modifier.weight(1f).testTag("shop_button"),
                        onClick = { onNavigate(AppScreen.Shop) }
                    )
                    PartyMenuCard(
                        title = AppStrings.soundMemes(lang),
                        icon = Icons.Rounded.Campaign,
                        bgGradient = listOf(DzCrimson, Color(0xFF991B1B)),
                        modifier = Modifier.weight(1f).testTag("soundboard_button"),
                        onClick = { onNavigate(AppScreen.Soundboard) }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Daily Challenge Strip
            val nextChallenge = ChaosCatalog.dailyChallenges.firstOrNull { it.id !in state.completedDailyIds }
                ?: ChaosCatalog.dailyChallenges.first()
            val doneCount = state.completedDailyIds.size
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .clickable {
                        val target = nextChallenge.targetGameId ?: GameId.CHAOS_FOOTBALL
                        onNavigate(AppScreen.MatchSetup(target))
                    },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A2842))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DzGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Checkroom, contentDescription = null, tint = DzGold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${AppStrings.dailyChallengesTitle(lang)} ($doneCount/${ChaosCatalog.dailyChallenges.size})",
                            style = MaterialTheme.typography.labelLarge.copy(color = DzGold)
                        )
                        val title = when (lang) {
                            com.example.model.Language.AR -> nextChallenge.titleAr
                            com.example.model.Language.FR -> nextChallenge.titleFr
                            com.example.model.Language.EN -> nextChallenge.titleEn
                        }
                        Text(
                            text = "$title (+${nextChallenge.rewardCoins} DZ)",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PartyMenuCard(
    title: String,
    icon: ImageVector,
    bgGradient: List<Color>,
    textColor: Color = Color.White,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(bgGradient))
            .border(1.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = textColor, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor,
                    fontSize = 15.sp
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Start
            )
        }
    }
}
