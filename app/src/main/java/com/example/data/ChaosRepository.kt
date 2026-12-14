package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ChaosCatalog
import com.example.model.Language
import com.example.model.PlayerSetup
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "chaos_dz_prefs")

data class PersistentUserState(
    val coins: Int = 250,
    val language: Language = Language.AR,
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val unlockedItemIds: Set<String> = emptySet(),
    val unlockedCharIds: Set<String> = emptySet(),
    val playerSetups: List<PlayerSetup> = defaultPlayerSetups(),
    val totalGamesPlayed: Int = 0,
    val tournamentWins: Int = 0,
    val playerWinCounts: List<Int> = listOf(0, 0, 0, 0),
    val completedDailyIds: Set<String> = emptySet(),
    val matchesPlayedToday: Int = 0
)

fun defaultPlayerSetups(): List<PlayerSetup> = listOf(
    PlayerSetup(0, "Amine DZ", true, "khadra_fan", "outfit_dz_jersey", "hat_chachia", "glass_none", "dance_chaabi", 0),
    PlayerSetup(1, "Yasmine", true, "casbah_kid", "outfit_street_hoodie", "hat_cap_dz", "glass_red_shades", "dance_chaabi", 1),
    PlayerSetup(2, "Sofiane", false, "oran_cool", "outfit_sport_pro", "hat_none", "glass_none", "dance_chaabi", 0),
    PlayerSetup(3, "Karim", false, "sahara_nomad", "outfit_dz_jersey", "hat_chachia", "glass_none", "dance_chaabi", 1)
)

class ChaosRepository(private val context: Context) {

    private object Keys {
        val COINS = intPreferencesKey("coins")
        val LANGUAGE = stringPreferencesKey("language")
        val MUSIC = booleanPreferencesKey("music_enabled")
        val SFX = booleanPreferencesKey("sfx_enabled")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val UNLOCKED_ITEMS = stringSetPreferencesKey("unlocked_items")
        val UNLOCKED_CHARS = stringSetPreferencesKey("unlocked_chars")
        val TOTAL_GAMES = intPreferencesKey("total_games")
        val TOURNAMENT_WINS = intPreferencesKey("tournament_wins")
        val P_WINS = stringPreferencesKey("player_wins")
        val COMPLETED_DAILY = stringSetPreferencesKey("completed_daily")
        val MATCHES_TODAY = intPreferencesKey("matches_today")
        fun playerKey(idx: Int) = stringPreferencesKey("player_setup_$idx")
    }

    private val defaultUnlockedItems = ChaosCatalog.shopItems.filter { it.price == 0 }.map { it.id }.toSet()
    private val defaultUnlockedChars = ChaosCatalog.characters.filter { it.unlockPrice == 0 }.map { it.id }.toSet()

    val stateFlow: Flow<PersistentUserState> = context.dataStore.data.map { prefs ->
        val langCode = prefs[Keys.LANGUAGE] ?: Language.AR.code
        val lang = Language.entries.firstOrNull { it.code == langCode } ?: Language.AR
        val defaults = defaultPlayerSetups()
        val setups = (0..3).map { idx ->
            val raw = prefs[Keys.playerKey(idx)]
            if (raw.isNullOrBlank()) defaults[idx] else decodeSetup(idx, raw, defaults[idx])
        }
        val winsRaw = prefs[Keys.P_WINS] ?: "0,0,0,0"
        val winsList = winsRaw.split(",").mapNotNull { it.toIntOrNull() }.let {
            if (it.size == 4) it else listOf(0, 0, 0, 0)
        }
        PersistentUserState(
            coins = prefs[Keys.COINS] ?: 250,
            language = lang,
            musicEnabled = prefs[Keys.MUSIC] ?: true,
            sfxEnabled = prefs[Keys.SFX] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            unlockedItemIds = (prefs[Keys.UNLOCKED_ITEMS] ?: emptySet()) + defaultUnlockedItems,
            unlockedCharIds = (prefs[Keys.UNLOCKED_CHARS] ?: emptySet()) + defaultUnlockedChars,
            playerSetups = setups,
            totalGamesPlayed = prefs[Keys.TOTAL_GAMES] ?: 0,
            tournamentWins = prefs[Keys.TOURNAMENT_WINS] ?: 0,
            playerWinCounts = winsList,
            completedDailyIds = prefs[Keys.COMPLETED_DAILY] ?: emptySet(),
            matchesPlayedToday = prefs[Keys.MATCHES_TODAY] ?: 0
        )
    }

    suspend fun setLanguage(lang: Language) {
        context.dataStore.edit { it[Keys.LANGUAGE] = lang.code }
    }

    suspend fun setAudioSettings(music: Boolean, sfx: Boolean, haptics: Boolean) {
        context.dataStore.edit {
            it[Keys.MUSIC] = music
            it[Keys.SFX] = sfx
            it[Keys.HAPTICS] = haptics
        }
    }

    suspend fun savePlayerSetup(setup: PlayerSetup) {
        context.dataStore.edit {
            it[Keys.playerKey(setup.index)] = encodeSetup(setup)
        }
    }

    suspend fun setHumanPlayerCount(count: Int) {
        val clamped = count.coerceIn(1, 4)
        context.dataStore.edit { prefs ->
            val defaults = defaultPlayerSetups()
            for (idx in 0..3) {
                val raw = prefs[Keys.playerKey(idx)]
                val existing = if (raw.isNullOrBlank()) defaults[idx] else decodeSetup(idx, raw, defaults[idx])
                val updated = existing.copy(isHuman = idx < clamped)
                prefs[Keys.playerKey(idx)] = encodeSetup(updated)
            }
        }
    }

    suspend fun unlockItem(itemId: String, cost: Int): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 250
            val unlocked = (prefs[Keys.UNLOCKED_ITEMS] ?: emptySet()) + defaultUnlockedItems
            if (itemId in unlocked) {
                success = true
            } else if (currentCoins >= cost) {
                prefs[Keys.COINS] = currentCoins - cost
                prefs[Keys.UNLOCKED_ITEMS] = unlocked + itemId
                success = true
            }
        }
        return success
    }

    suspend fun unlockCharacter(charId: String, cost: Int): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 250
            val unlocked = (prefs[Keys.UNLOCKED_CHARS] ?: emptySet()) + defaultUnlockedChars
            if (charId in unlocked) {
                success = true
            } else if (currentCoins >= cost) {
                prefs[Keys.COINS] = currentCoins - cost
                prefs[Keys.UNLOCKED_CHARS] = unlocked + charId
                success = true
            }
        }
        return success
    }

    suspend fun recordMatchResult(
        winnerPlayerIndex: Int,
        coinsReward: Int,
        gameIdString: String,
        isTournamentWin: Boolean = false
    ) {
        context.dataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 250
            val total = (prefs[Keys.TOTAL_GAMES] ?: 0) + 1
            val today = (prefs[Keys.MATCHES_TODAY] ?: 0) + 1
            val winsRaw = prefs[Keys.P_WINS] ?: "0,0,0,0"
            val wins = winsRaw.split(",").mapNotNull { it.toIntOrNull() }.toMutableList().let {
                if (it.size == 4) it else mutableListOf(0, 0, 0, 0)
            }
            if (winnerPlayerIndex in 0..3) {
                wins[winnerPlayerIndex] = wins[winnerPlayerIndex] + 1
            }

            var bonusCoins = coinsReward
            val completedDaily = (prefs[Keys.COMPLETED_DAILY] ?: emptySet()).toMutableSet()
            if (gameIdString == "chaos_football" && "dc_football" !in completedDaily) {
                completedDaily.add("dc_football")
                bonusCoins += 150
            }
            if (gameIdString == "mahjab_wars" && "dc_mahjab" !in completedDaily) {
                completedDaily.add("dc_mahjab")
                bonusCoins += 120
            }
            if (today >= 3 && "dc_play3" !in completedDaily) {
                completedDaily.add("dc_play3")
                bonusCoins += 200
            }

            prefs[Keys.COINS] = currentCoins + bonusCoins
            prefs[Keys.TOTAL_GAMES] = total
            prefs[Keys.MATCHES_TODAY] = today
            prefs[Keys.P_WINS] = wins.joinToString(",")
            prefs[Keys.COMPLETED_DAILY] = completedDaily
            if (isTournamentWin) {
                prefs[Keys.TOURNAMENT_WINS] = (prefs[Keys.TOURNAMENT_WINS] ?: 0) + 1
            }
        }
    }

    suspend fun resetProgress() {
        context.dataStore.edit { it.clear() }
    }

    private fun encodeSetup(s: PlayerSetup): String {
        val safeName = s.name.replace("|", " ").take(16)
        return listOf(
            safeName,
            s.isHuman.toString(),
            s.characterId,
            s.outfitId,
            s.hatId,
            s.glassesId,
            s.danceId,
            s.footballTeam.toString()
        ).joinToString("|")
    }

    private fun decodeSetup(idx: Int, raw: String, fallback: PlayerSetup): PlayerSetup {
        val parts = raw.split("|")
        if (parts.size < 8) return fallback
        return PlayerSetup(
            index = idx,
            name = parts[0].ifBlank { fallback.name },
            isHuman = parts[1].toBooleanStrictOrNull() ?: fallback.isHuman,
            characterId = parts[2],
            outfitId = parts[3],
            hatId = parts[4],
            glassesId = parts[5],
            danceId = parts[6],
            footballTeam = parts[7].toIntOrNull() ?: fallback.footballTeam
        )
    }
}
