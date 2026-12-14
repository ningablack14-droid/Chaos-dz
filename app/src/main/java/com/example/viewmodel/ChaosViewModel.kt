package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ChaosAudioEngine
import com.example.data.ChaosRepository
import com.example.data.PersistentUserState
import com.example.model.ChaosCatalog
import com.example.model.GameId
import com.example.model.Language
import com.example.model.PlayerMatchScore
import com.example.model.PlayerSetup
import com.example.model.SoundMemeDef
import com.example.model.TournamentState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class AppScreen {
    data object Home : AppScreen()
    data object AllGames : AppScreen()
    data object Characters : AppScreen()
    data object Shop : AppScreen()
    data object Soundboard : AppScreen()
    data object Tournament : AppScreen()
    data object Settings : AppScreen()
    data class MatchSetup(val gameId: GameId, val isTournament: Boolean = false) : AppScreen()
    data class Gameplay(val gameId: GameId, val matchNumber: Int = 1) : AppScreen()
}

data class ActiveMemeToast(
    val phrase: String,
    val sub: String,
    val colorHex: Long
)

class ChaosViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ChaosRepository(application)
    val audio = ChaosAudioEngine(application)

    val userState: StateFlow<PersistentUserState> = repository.stateFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PersistentUserState())

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _tournament = MutableStateFlow(TournamentState())
    val tournament: StateFlow<TournamentState> = _tournament.asStateFlow()

    private val _memeToast = MutableStateFlow<ActiveMemeToast?>(null)
    val memeToast: StateFlow<ActiveMemeToast?> = _memeToast.asStateFlow()

    private var matchCounter = 1

    init {
        viewModelScope.launch {
            userState.collect { st ->
                audio.setSettings(st.musicEnabled, st.sfxEnabled)
            }
        }
        audio.startMusic("menu")
    }

    fun navigateTo(target: AppScreen) {
        _screen.value = target
        when (target) {
            is AppScreen.Gameplay -> audio.startMusic("game")
            else -> audio.startMusic("menu")
        }
    }

    fun navigateBack() {
        when (_screen.value) {
            AppScreen.Home -> Unit
            is AppScreen.Gameplay -> {
                _tournament.value = TournamentState()
                navigateTo(AppScreen.Home)
            }
            is AppScreen.MatchSetup -> navigateTo(AppScreen.AllGames)
            else -> navigateTo(AppScreen.Home)
        }
    }

    fun launchQuickRandomGame() {
        val randomGame = GameId.entries.random()
        navigateTo(AppScreen.MatchSetup(randomGame, isTournament = false))
    }

    fun startGameplay(gameId: GameId) {
        matchCounter++
        navigateTo(AppScreen.Gameplay(gameId, matchCounter))
    }

    fun startTournament(roundCount: Int = 3) {
        val games = GameId.entries.shuffled().take(roundCount)
        _tournament.value = TournamentState(
            roundIndex = 0,
            totalRounds = games.size,
            games = games,
            cumulativePoints = listOf(0, 0, 0, 0),
            isFinished = false
        )
        navigateTo(AppScreen.MatchSetup(games.first(), isTournament = true))
    }

    fun startTournamentRoundGameplay() {
        val t = _tournament.value
        val currentGame = t.games.getOrNull(t.roundIndex) ?: GameId.CHAOS_FOOTBALL
        matchCounter++
        navigateTo(AppScreen.Gameplay(currentGame, matchCounter))
    }

    fun advanceTournamentAfterMatch(scores: List<PlayerMatchScore>) {
        val t = _tournament.value
        if (t.games.isEmpty()) return
        val updatedPoints = t.cumulativePoints.toMutableList()
        scores.forEach { ps ->
            val pts = when (ps.rank) {
                1 -> 5
                2 -> 3
                3 -> 2
                else -> 1
            }
            if (ps.playerIndex in 0..3) {
                updatedPoints[ps.playerIndex] += pts
            }
        }
        val nextIdx = t.roundIndex + 1
        if (nextIdx >= t.totalRounds) {
            val champIdx = updatedPoints.indices.maxByOrNull { updatedPoints[it] } ?: 0
            viewModelScope.launch {
                repository.recordMatchResult(
                    winnerPlayerIndex = champIdx,
                    coinsReward = 150,
                    gameIdString = "tournament",
                    isTournamentWin = true
                )
            }
            _tournament.value = t.copy(
                roundIndex = nextIdx,
                cumulativePoints = updatedPoints,
                isFinished = true
            )
            navigateTo(AppScreen.Tournament)
        } else {
            _tournament.value = t.copy(
                roundIndex = nextIdx,
                cumulativePoints = updatedPoints,
                isFinished = false
            )
            val nextGame = t.games[nextIdx]
            matchCounter++
            navigateTo(AppScreen.Gameplay(nextGame, matchCounter))
        }
    }

    fun setHumanCount(count: Int) {
        viewModelScope.launch { repository.setHumanPlayerCount(count) }
    }

    fun savePlayerSetup(setup: PlayerSetup) {
        viewModelScope.launch { repository.savePlayerSetup(setup) }
    }

    fun setLanguage(lang: Language) {
        viewModelScope.launch { repository.setLanguage(lang) }
    }

    fun setAudio(music: Boolean, sfx: Boolean, haptics: Boolean) {
        viewModelScope.launch { repository.setAudioSettings(music, sfx, haptics) }
    }

    fun buyOrUnlockItem(itemId: String, cost: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = repository.unlockItem(itemId, cost)
            if (ok) audio.playCoin() else audio.playFall()
            onResult(ok)
        }
    }

    fun buyOrUnlockCharacter(charId: String, cost: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = repository.unlockCharacter(charId, cost)
            if (ok) audio.playCoin() else audio.playFall()
            onResult(ok)
        }
    }

    fun recordMatchCompleted(gameId: GameId, scores: List<PlayerMatchScore>) {
        val winner = scores.minByOrNull { it.rank } ?: return
        viewModelScope.launch {
            repository.recordMatchResult(
                winnerPlayerIndex = winner.playerIndex,
                coinsReward = winner.coinsEarned,
                gameIdString = gameId.id,
                isTournamentWin = false
            )
        }
    }

    fun triggerMeme(meme: SoundMemeDef) {
        audio.playMeme(meme.pitchHz, meme.patternType, meme.phraseDarija)
        viewModelScope.launch {
            _memeToast.value = ActiveMemeToast(
                phrase = meme.phraseDarija,
                sub = meme.phraseLatin,
                colorHex = meme.accentColor.value.toLong()
            )
            delay(1800)
            _memeToast.value = null
        }
    }

    fun triggerRandomDarijaCallout(isVictory: Boolean = false) {
        val pool = if (isVictory) {
            ChaosCatalog.soundMemes.filter { it.id in setOf("meme_rbeht", "meme_saha", "meme_khouya") }
        } else {
            ChaosCatalog.soundMemes
        }
        val pick = pool.random()
        triggerMeme(pick)
    }

    fun resetAllProgress() {
        viewModelScope.launch { repository.resetProgress() }
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}
