package com.example.games

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.audio.ChaosAudioEngine
import com.example.model.GameId
import com.example.model.Language
import com.example.model.PlayerSetup
import com.example.ui.components.drawCartoonCharacter
import com.example.ui.theme.DzCrimson
import com.example.ui.theme.DzEmeraldBright
import com.example.ui.theme.DzGold
import com.example.ui.theme.DzPurple
import com.example.ui.theme.DzSky
import kotlin.math.abs
import kotlin.random.Random

class ChaabiDanceBattleEngine(
    private val setups: List<PlayerSetup>,
    private val lang: Language
) : MiniGameEngine {
    override val gameId = GameId.CHAABI_DANCE_BATTLE
    override var timeRemaining = gameId.durationSec.toFloat()
    override var isFinished = false
    override var bannerMessage: String? = null

    // Beat type: 0=LEFT, 1=UP, 2=RIGHT, 3=DOWN, 4=CLAP(Action)
    private data class BeatNote(val type: Int, var progress: Float, var handled: Boolean = false)

    private val notes = mutableListOf<BeatNote>()
    private val playerHandledNoteIndices = Array(4) { mutableSetOf<Int>() }
    private val scores = IntArray(4)
    private val combos = IntArray(4)
    private val danceBurstTimers = FloatArray(4)
    private var spawnTimer = 0f
    private var noteCounter = 0
    private var animTime = 0f

    private data class TrackedNote(val id: Int, val type: Int, var progress: Float)
    private val activeNotes = mutableListOf<TrackedNote>()

    override fun update(dt: Float, inputs: List<PlayerInput>, audio: ChaosAudioEngine) {
        if (isFinished) return
        animTime += dt
        timeRemaining -= dt
        if (timeRemaining <= 0f) {
            timeRemaining = 0f
            isFinished = true
            audio.playVictory()
            return
        }

        spawnTimer -= dt
        if (spawnTimer <= 0f) {
            spawnTimer = 0.72f
            activeNotes.add(TrackedNote(noteCounter++, Random.nextInt(5), 0f))
        }

        val speed = 0.55f
        val iter = activeNotes.iterator()
        while (iter.hasNext()) {
            val n = iter.next()
            n.progress += speed * dt
            if (n.progress > 1.15f) {
                iter.remove()
            }
        }

        // Check input for each player against notes near target zone (progress in 0.70..0.95)
        for (i in 0..3) {
            if (danceBurstTimers[i] > 0f) danceBurstTimers[i] -= dt
            val hitType = if (setups[i].isHuman) {
                val inp = inputs[i]
                when {
                    inp.actionJustPressed -> 4
                    inp.dirTap in 0..3 -> inp.dirTap
                    else -> -1
                }
            } else {
                // Bot hits on beat ~80% of the time
                val candidate = activeNotes.firstOrNull {
                    it.id !in playerHandledNoteIndices[i] && it.progress in 0.79f..0.88f
                }
                if (candidate != null && Random.nextFloat() < 0.82f) candidate.type else -1
            }

            if (hitType != -1) {
                val match = activeNotes.firstOrNull {
                    it.id !in playerHandledNoteIndices[i] && abs(it.progress - 0.83f) < 0.14f
                }
                if (match != null && match.type == hitType) {
                    playerHandledNoteIndices[i].add(match.id)
                    combos[i]++
                    val pts = 25 + (combos[i].coerceAtMost(5) * 5)
                    scores[i] += pts
                    danceBurstTimers[i] = 0.45f
                    audio.playCoin()
                    if (combos[i] >= 4) {
                        bannerMessage = if (lang == Language.AR) "صحا! كومبو x${combos[i]}!" else "SAHA! COMBO x${combos[i]}!"
                    }
                } else if (setups[i].isHuman) {
                    combos[i] = 0
                    audio.playBeep(false)
                }
            }
        }
    }

    override fun draw(scope: DrawScope, setups: List<PlayerSetup>, lang: Language) = with(scope) {
        val w = size.width
        val h = size.height

        // Algiers Festival Stage backdrop
        drawRect(Brush.verticalGradient(listOf(Color(0xFF240046), Color(0xFF5A189A), Color(0xFF10002B))))

        // Spotlight beams
        val colW = w / 4f
        for (i in 0..3) {
            val cx = colW * i + colW / 2f
            drawRect(
                color = setups[i].color.copy(alpha = 0.14f),
                topLeft = Offset(colW * i + 4f, 0f),
                size = Size(colW - 8f, h)
            )
            // Dancing character in upper-mid stage
            drawCartoonCharacter(
                center = Offset(cx, h * 0.30f),
                radius = h * 0.085f,
                setup = setups[i],
                animTime = animTime * (if (danceBurstTimers[i] > 0f) 2.2f else 1.1f),
                isDancing = true
            )

            // Rhythm lane at bottom half of each player's column
            val trackTop = h * 0.52f
            val trackBottom = h * 0.90f
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.45f),
                topLeft = Offset(cx - colW * 0.32f, trackTop),
                size = Size(colW * 0.64f, trackBottom - trackTop),
                cornerRadius = CornerRadius(14f, 14f)
            )

            // Target Hit Circle at 0.83 progress
            val targetY = trackTop + (trackBottom - trackTop) * 0.83f
            drawCircle(
                color = if (danceBurstTimers[i] > 0f) DzGold else Color.White.copy(alpha = 0.7f),
                radius = h * 0.048f,
                center = Offset(cx, targetY),
                style = Stroke(width = 4f)
            )

            // Scrolling notes
            activeNotes.forEach { n ->
                if (n.id in playerHandledNoteIndices[i]) return@forEach
                val ny = trackTop + (trackBottom - trackTop) * n.progress
                val noteColor = beatColor(n.type)
                drawCircle(noteColor, radius = h * 0.038f, center = Offset(cx, ny))
                drawBeatSymbol(n.type, Offset(cx, ny), h * 0.022f)
            }
        }
    }

    private fun beatColor(type: Int): Color = when (type) {
        0 -> DzSky       // LEFT
        1 -> DzEmeraldBright // UP
        2 -> DzGold      // RIGHT
        3 -> DzPurple    // DOWN
        else -> DzCrimson // ACTION/CLAP
    }

    private fun DrawScope.drawBeatSymbol(type: Int, c: Offset, r: Float) {
        when (type) {
            0 -> drawLine(Color.White, Offset(c.x + r, c.y), Offset(c.x - r, c.y), strokeWidth = 5f)
            1 -> drawLine(Color.White, Offset(c.x, c.y + r), Offset(c.x, c.y - r), strokeWidth = 5f)
            2 -> drawLine(Color.White, Offset(c.x - r, c.y), Offset(c.x + r, c.y), strokeWidth = 5f)
            3 -> drawLine(Color.White, Offset(c.x, c.y - r), Offset(c.x, c.y + r), strokeWidth = 5f)
            else -> drawCircle(Color.White, radius = r * 0.55f, center = c)
        }
        // Directional tip dot
        val tip = when (type) {
            0 -> Offset(c.x - r, c.y)
            1 -> Offset(c.x, c.y - r)
            2 -> Offset(c.x + r, c.y)
            3 -> Offset(c.x, c.y + r)
            else -> c
        }
        drawCircle(Color.White, radius = 4f, center = tip)
    }

    override fun getScores(): List<Int> = scores.toList()
}
