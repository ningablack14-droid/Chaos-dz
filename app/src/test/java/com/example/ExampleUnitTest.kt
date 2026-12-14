package com.example

import com.example.data.defaultPlayerSetups
import com.example.i18n.AppStrings
import com.example.model.ChaosCatalog
import com.example.model.GameId
import com.example.model.Language
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun catalog_hasAllRequiredAlgerianContent() {
        assertEquals(10, GameId.entries.size)
        assertTrue(ChaosCatalog.characters.size >= 20)
        assertTrue(ChaosCatalog.shopItems.size >= 25)
        assertEquals(12, ChaosCatalog.soundMemes.size)
        assertEquals(3, ChaosCatalog.dailyChallenges.size)
    }

    @Test
    fun localization_coversArabicFrenchEnglishForAllGames() {
        for (game in GameId.entries) {
            for (lang in Language.entries) {
                assertTrue(AppStrings.gameTitle(game, lang).isNotBlank())
                assertTrue(AppStrings.gameDesc(game, lang).isNotBlank())
                assertTrue(AppStrings.gameControlsHint(game, lang).isNotBlank())
            }
        }
    }

    @Test
    fun defaultPlayers_haveFourDistinctSetups() {
        val setups = defaultPlayerSetups()
        assertEquals(4, setups.size)
        assertEquals(4, setups.map { it.color }.toSet().size)
    }
}
