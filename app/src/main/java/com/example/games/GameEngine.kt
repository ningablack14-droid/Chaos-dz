package com.example.games

import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.audio.ChaosAudioEngine
import com.example.model.GameId
import com.example.model.Language
import com.example.model.PlayerMatchScore
import com.example.model.PlayerSetup

/**
 * Real-time input snapshot for one player (from Multi-touch pad or AI bot).
 */
data class PlayerInput(
    val moveX: Float = 0f,       // -1f..1f
    val moveY: Float = 0f,       // -1f..1f
    val actionHeld: Boolean = false,
    val actionJustPressed: Boolean = false,
    val dirTap: Int = -1         // -1=none, 0=LEFT, 1=UP, 2=RIGHT, 3=DOWN
)

interface MiniGameEngine {
    val gameId: GameId
    val timeRemaining: Float
    val isFinished: Boolean
    val bannerMessage: String?

    fun update(dt: Float, inputs: List<PlayerInput>, audio: ChaosAudioEngine)
    fun draw(scope: DrawScope, setups: List<PlayerSetup>, lang: Language)
    fun getScores(): List<Int>

    fun computeFinalResults(setups: List<PlayerSetup>): List<PlayerMatchScore> {
        val scores = getScores()
        val sortedIndices = (0..3).sortedByDescending { scores[it] }
        return (0..3).map { idx ->
            val rank = sortedIndices.indexOf(idx) + 1
            val coins = when (rank) {
                1 -> 80
                2 -> 45
                3 -> 25
                else -> 15
            }
            PlayerMatchScore(
                playerIndex = idx,
                score = scores[idx],
                rank = rank,
                coinsEarned = coins
            )
        }
    }
}

fun createMiniGameEngine(
    gameId: GameId,
    setups: List<PlayerSetup>,
    lang: Language
): MiniGameEngine = when (gameId) {
    GameId.CHAOS_FOOTBALL -> ChaosFootballEngine(setups, lang)
    GameId.STICKMAN_CHAOS -> StickmanChaosEngine(setups, lang)
    GameId.DZ_CRAZY_RACE -> DzCrazyRaceEngine(setups, lang)
    GameId.TANK_BATTLE_DZ -> TankBattleDzEngine(setups, lang)
    GameId.MAHJAB_WARS -> MahjabWarsEngine(setups, lang)
    GameId.CHICKEN_CHAOS -> ChickenChaosEngine(setups, lang)
    GameId.PUSH_ALL -> PushAllEngine(setups, lang)
    GameId.ZOMBIE_SURVIVAL -> ZombieSurvivalEngine(setups, lang)
    GameId.CHAABI_DANCE_BATTLE -> ChaabiDanceBattleEngine(setups, lang)
    GameId.COOKING_BATTLE_DZ -> CookingBattleDzEngine(setups, lang)
}
