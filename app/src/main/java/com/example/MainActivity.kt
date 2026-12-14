package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.GameId
import com.example.model.Language
import com.example.ui.screens.AllGamesScreen
import com.example.ui.screens.CharacterCustomizerScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.HomeHubScreen
import com.example.ui.screens.MatchSetupScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SoundboardScreen
import com.example.ui.screens.TournamentScreen
import com.example.ui.theme.ChaosDzTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ChaosViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: ChaosViewModel = viewModel()
            val userState by vm.userState.collectAsStateWithLifecycle()
            val currentScreen by vm.screen.collectAsStateWithLifecycle()
            val tournament by vm.tournament.collectAsStateWithLifecycle()
            val memeToast by vm.memeToast.collectAsStateWithLifecycle()

            val dir = if (userState.language == Language.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

            ChaosDzTheme(darkTheme = true) {
                CompositionLocalProvider(LocalLayoutDirection provides dir) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        when (val scr = currentScreen) {
                            AppScreen.Home -> HomeHubScreen(
                                state = userState,
                                onNavigate = vm::navigateTo,
                                onQuickGame = vm::launchQuickRandomGame,
                                onStartTournament = { vm.navigateTo(AppScreen.Tournament) },
                                onPlayNow = { vm.navigateTo(AppScreen.MatchSetup(GameId.CHAOS_FOOTBALL)) }
                            )

                            AppScreen.AllGames -> AllGamesScreen(
                                state = userState,
                                onSelectGame = { vm.navigateTo(AppScreen.MatchSetup(it)) },
                                onBack = vm::navigateBack
                            )

                            AppScreen.Characters -> CharacterCustomizerScreen(
                                state = userState,
                                onUpdatePlayer = vm::savePlayerSetup,
                                onUnlockCharacter = vm::buyOrUnlockCharacter,
                                onBack = vm::navigateBack
                            )

                            AppScreen.Shop -> ShopScreen(
                                state = userState,
                                onUpdatePlayer = vm::savePlayerSetup,
                                onBuyItem = vm::buyOrUnlockItem,
                                onBack = vm::navigateBack
                            )

                            AppScreen.Soundboard -> SoundboardScreen(
                                state = userState,
                                onPlayMeme = vm::triggerMeme,
                                onBack = vm::navigateBack
                            )

                            AppScreen.Tournament -> TournamentScreen(
                                state = userState,
                                tournament = tournament,
                                onStartCup = { rounds -> vm.startTournament(rounds) },
                                onBack = vm::navigateBack
                            )

                            AppScreen.Settings -> SettingsScreen(
                                state = userState,
                                onLanguageChange = vm::setLanguage,
                                onAudioChange = vm::setAudio,
                                onResetProgress = vm::resetAllProgress,
                                onBack = vm::navigateBack
                            )

                            is AppScreen.MatchSetup -> MatchSetupScreen(
                                gameId = scr.gameId,
                                isTournament = scr.isTournament,
                                state = userState,
                                onHumanCountChange = vm::setHumanCount,
                                onUpdatePlayer = vm::savePlayerSetup,
                                onStartMatch = {
                                    if (scr.isTournament) vm.startTournamentRoundGameplay()
                                    else vm.startGameplay(scr.gameId)
                                },
                                onBack = vm::navigateBack
                            )

                            is AppScreen.Gameplay -> GamePlayScreen(
                                gameId = scr.gameId,
                                matchNumber = scr.matchNumber,
                                state = userState,
                                tournament = tournament,
                                audio = vm.audio,
                                onMatchFinished = { scores ->
                                    vm.recordMatchCompleted(scr.gameId, scores)
                                    vm.triggerRandomDarijaCallout(isVictory = true)
                                },
                                onTournamentAdvance = vm::advanceTournamentAfterMatch,
                                onRematch = { vm.startGameplay(scr.gameId) },
                                onExitToMenu = vm::navigateBack
                            )
                        }

                        // Floating Darija Meme Popup Overlay
                        AnimatedVisibility(
                            visible = memeToast != null,
                            enter = fadeIn() + slideInVertically { -it },
                            exit = fadeOut() + slideOutVertically { -it },
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                                .padding(top = 12.dp)
                        ) {
                            memeToast?.let { toast ->
                                Surface(
                                    color = Color(toast.colorHex.toULong()),
                                    shape = RoundedCornerShape(18.dp),
                                    shadowElevation = 8.dp
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = toast.phrase,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp
                                        )
                                        Text(
                                            text = toast.sub,
                                            color = Color.White.copy(alpha = 0.88f),
                                            fontSize = 12.sp
                                        )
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
