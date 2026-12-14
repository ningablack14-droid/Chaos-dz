package com.example.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.ChaosAudioEngine
import com.example.data.PersistentUserState
import com.example.games.createMiniGameEngine
import com.example.i18n.AppStrings
import com.example.model.GameId
import com.example.model.Language
import com.example.model.PlayerMatchScore
import com.example.model.TournamentState
import com.example.ui.components.CharacterAvatarCanvas
import com.example.ui.components.CornerPlayerPad
import com.example.ui.components.MultiTouchBridge
import com.example.ui.theme.DzCrimson
import com.example.ui.theme.DzEmeraldBright
import com.example.ui.theme.DzGold
import com.example.ui.theme.NightAlgiers
import com.example.ui.theme.NightCard
import kotlin.math.ceil

@Composable
fun GamePlayScreen(
    gameId: GameId,
    matchNumber: Int,
    state: PersistentUserState,
    tournament: TournamentState,
    audio: ChaosAudioEngine,
    onMatchFinished: (List<PlayerMatchScore>) -> Unit,
    onTournamentAdvance: (List<PlayerMatchScore>) -> Unit,
    onRematch: () -> Unit,
    onExitToMenu: () -> Unit
) {
    BackHandler(onBack = onExitToMenu)
    val context = LocalContext.current
    val lang = state.language
    val setups = state.playerSetups
    val isTournament = tournament.games.isNotEmpty() && !tournament.isFinished

    // Force comfortable Landscape mode during 1-4 player arena gameplay
    DisposableEffect(Unit) {
        val activity = context as? Activity
        val prev = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = prev
        }
    }

    val engine = remember(gameId, matchNumber) { createMiniGameEngine(gameId, setups, lang) }
    val bridge = remember(gameId, matchNumber) { MultiTouchBridge() }
    var frameTick by remember(gameId, matchNumber) { mutableLongStateOf(0L) }
    var secondsLeft by remember(gameId, matchNumber) { mutableIntStateOf(gameId.durationSec) }
    var scoresState by remember(gameId, matchNumber) { mutableStateOf(listOf(0, 0, 0, 0)) }
    var finishedResults by remember(gameId, matchNumber) { mutableStateOf<List<PlayerMatchScore>?>(null) }
    var recordedWin by remember(gameId, matchNumber) { mutableStateOf(false) }

    // 60fps Game Loop
    LaunchedEffect(gameId, matchNumber) {
        var lastNanos = 0L
        while (!engine.isFinished) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) lastNanos = nanos
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = nanos
                val inputs = bridge.consumeFrameInputs()
                engine.update(dt, inputs, audio)
                secondsLeft = ceil(engine.timeRemaining).toInt().coerceAtLeast(0)
                scoresState = engine.getScores()
                frameTick++
            }
        }
        val finalScores = engine.computeFinalResults(setups)
        finishedResults = finalScores
        if (!recordedWin) {
            recordedWin = true
            onMatchFinished(finalScores)
        }
    }

    val actionLabel = when (gameId) {
        GameId.CHAOS_FOOTBALL -> "KICK"
        GameId.STICKMAN_CHAOS, GameId.PUSH_ALL -> "PUSH"
        GameId.DZ_CRAZY_RACE -> "TURBO"
        GameId.TANK_BATTLE_DZ -> "FIRE"
        GameId.CHAABI_DANCE_BATTLE -> "CLAP"
        GameId.COOKING_BATTLE_DZ -> "SERVE"
        else -> "DASH"
    }

    // Lock spatial Ltr for 4-corner multi-touch ergonomics even when Arabic UI is active
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NightAlgiers)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // LEFT RAIL: P3 (Top-Left) + P1 (Bottom-Left)
                Column(
                    modifier = Modifier
                        .width(140.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    CornerPlayerPad(
                        setup = setups[2],
                        score = scoresState[2],
                        actionLabel = actionLabel,
                        isTopCorner = true,
                        bridge = bridge,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    )
                    Spacer(Modifier.height(6.dp))
                    CornerPlayerPad(
                        setup = setups[0],
                        score = scoresState[0],
                        actionLabel = actionLabel,
                        isTopCorner = false,
                        bridge = bridge,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    )
                }

                // CENTER GAMEPLAY ARENA
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .border(2.dp, Color(0xFF334155), RoundedCornerShape(20.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Read frameTick so Canvas invalidates at 60fps
                        if (frameTick >= 0L) {
                            engine.draw(this, setups, lang)
                        }
                    }

                    // Top Arena HUD (Back, Timer, Title)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onExitToMenu,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f))
                                .testTag("exit_game_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Exit", tint = Color.White, modifier = Modifier.size(20.dp))
                        }

                        Surface(
                            color = Color(0xFF0F172A).copy(alpha = 0.85f),
                            shape = CircleShape,
                            modifier = Modifier.border(1.5.dp, DzGold, CircleShape)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isTournament) {
                                    Text(
                                        text = "R${tournament.roundIndex + 1}/${tournament.totalRounds} • ",
                                        color = DzGold,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                Text(
                                    text = "${secondsLeft}s",
                                    color = if (secondsLeft <= 8) DzCrimson else Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                        }

                        Spacer(Modifier.width(38.dp))
                    }

                    // Dynamic Darija Meme / Event Banner inside arena
                    val banner = engine.bannerMessage
                    if (!banner.isNullOrBlank() && finishedResults == null) {
                        Surface(
                            color = DzGold,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                        ) {
                            Text(
                                text = banner,
                                color = Color(0xFF1F1600),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // RIGHT RAIL: P4 (Top-Right) + P2 (Bottom-Right)
                Column(
                    modifier = Modifier
                        .width(140.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    CornerPlayerPad(
                        setup = setups[3],
                        score = scoresState[3],
                        actionLabel = actionLabel,
                        isTopCorner = true,
                        bridge = bridge,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    )
                    Spacer(Modifier.height(6.dp))
                    CornerPlayerPad(
                        setup = setups[1],
                        score = scoresState[1],
                        actionLabel = actionLabel,
                        isTopCorner = false,
                        bridge = bridge,
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    )
                }
            }

            // VICTORY PODIUM OVERLAY
            AnimatedVisibility(
                visible = finishedResults != null,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut()
            ) {
                val results = finishedResults ?: emptyList()
                val sorted = results.sortedBy { it.rank }
                val winner = sorted.firstOrNull()
                val winnerSetup = winner?.let { setups[it.playerIndex] }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.78f)),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .border(2.dp, DzGold, RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = NightCard)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = DzGold, modifier = Modifier.size(30.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = AppStrings.winnerBanner(lang),
                                    style = MaterialTheme.typography.headlineMedium.copy(color = DzGold, fontWeight = FontWeight.ExtraBold)
                                )
                            }

                            if (winnerSetup != null) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                                    CharacterAvatarCanvas(setup = winnerSetup, size = 62.dp, isDancing = true)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = winnerSetup.name,
                                            style = MaterialTheme.typography.titleLarge.copy(color = winnerSetup.color, fontWeight = FontWeight.ExtraBold)
                                        )
                                        Text(
                                            text = AppStrings.coinsEarnedLabel(lang, winner.coinsEarned),
                                            color = DzGold,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }

                            // 4-Player Rank Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                sorted.forEach { res ->
                                    val p = setups[res.playerIndex]
                                    Surface(
                                        color = Color(0xFF152238),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).border(1.dp, p.color.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("#${res.rank}", color = DzGold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                            Text(p.name.take(7), color = p.color, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                                            Text("${res.score} pts", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = onExitToMenu,
                                    modifier = Modifier.weight(1f).height(46.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(AppStrings.backHome(lang), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }

                                if (isTournament) {
                                    Button(
                                        onClick = { onTournamentAdvance(results) },
                                        modifier = Modifier.weight(1.2f).height(46.dp).testTag("next_round_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = DzEmeraldBright),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(AppStrings.nextRound(lang), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                    }
                                } else {
                                    Button(
                                        onClick = onRematch,
                                        modifier = Modifier.weight(1.2f).height(46.dp).testTag("rematch_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = DzEmeraldBright),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(AppStrings.rematch(lang), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
