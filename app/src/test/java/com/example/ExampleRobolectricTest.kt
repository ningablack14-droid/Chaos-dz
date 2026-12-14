package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.audio.ChaosAudioEngine
import com.example.data.defaultPlayerSetups
import com.example.games.PlayerInput
import com.example.games.createMiniGameEngine
import com.example.model.ChaosCatalog
import com.example.model.GameId
import com.example.model.Language
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name and catalog are valid`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Chaos DZ", appName)
        assertTrue(ChaosCatalog.characters.size >= 20)
        assertEquals(10, GameId.entries.size)
        assertEquals(12, ChaosCatalog.soundMemes.size)
    }

    @Test
    fun `all 10 mini-games run 4-player updates without error`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val audio = ChaosAudioEngine(context)
        audio.setSettings(music = false, sfx = false)
        val setups = defaultPlayerSetups().map { it.copy(isHuman = true) }
        val inputs = listOf(
            PlayerInput(1f, 0f, actionHeld = true, actionJustPressed = true, dirTap = 0),
            PlayerInput(0f, 1f, actionHeld = false, actionJustPressed = true, dirTap = 1),
            PlayerInput(-1f, 0f, actionHeld = true, actionJustPressed = false, dirTap = 2),
            PlayerInput(0f, -1f, actionHeld = false, actionJustPressed = true, dirTap = 3)
        )
        for (gameId in GameId.entries) {
            val engine = createMiniGameEngine(gameId, setups, Language.AR)
            repeat(15) {
                engine.update(0.016f, inputs, audio)
            }
            assertEquals(4, engine.getScores().size)
        }
        audio.release()
    }
}
