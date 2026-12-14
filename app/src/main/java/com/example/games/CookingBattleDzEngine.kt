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
import com.example.ui.components.drawAlgerianFood
import com.example.ui.components.drawCartoonCharacter
import com.example.ui.theme.DzCrimson
import com.example.ui.theme.DzEmeraldBright
import com.example.ui.theme.DzGold
import com.example.ui.theme.DzPurple
import com.example.ui.theme.DzSky
import kotlin.random.Random

class CookingBattleDzEngine(
    private val setups: List<PlayerSetup>,
    private val lang: Language
) : MiniGameEngine {
    override val gameId = GameId.COOKING_BATTLE_DZ
    override var timeRemaining = gameId.durationSec.toFloat()
    override var isFinished = false
    override var bannerMessage: String? = null

    private data class ChefStation(
        var dishType: Int = Random.nextInt(5),
        var recipeSteps: List<Int> = listOf(0, 1, 2, 4), // 0=LEFT(Dough),1=UP(Sauce),2=RIGHT(Spices),3=DOWN(Meat),4=ACTION(Serve)
        var stepIdx: Int = 0,
        var dishesDone: Int = 0,
        var stunTimer: Float = 0f,
        var botThinkTimer: Float = 0.6f,
        var score: Int = 0
    )

    private val stations = List(4) { newStation() }
    private var animTime = 0f

    private fun newStation(): ChefStation {
        val dish = Random.nextInt(5)
        val steps = listOf(
            Random.nextInt(4),
            Random.nextInt(4),
            Random.nextInt(4),
            4 // Finish with ACTION (Serve / Grill!)
        )
        return ChefStation(dishType = dish, recipeSteps = steps)
    }

    private fun nextOrder(st: ChefStation) {
        st.dishType = Random.nextInt(5)
        st.recipeSteps = listOf(
            Random.nextInt(4),
            Random.nextInt(4),
            Random.nextInt(4),
            4
        )
        st.stepIdx = 0
    }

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

        for (i in 0..3) {
            val st = stations[i]
            if (st.stunTimer > 0f) {
                st.stunTimer -= dt
                continue
            }

            val expected = st.recipeSteps[st.stepIdx]
            val tapped = if (setups[i].isHuman) {
                val inp = inputs[i]
                when {
                    inp.actionJustPressed -> 4
                    inp.dirTap in 0..3 -> inp.dirTap
                    else -> -1
                }
            } else {
                st.botThinkTimer -= dt
                if (st.botThinkTimer <= 0f) {
                    st.botThinkTimer = 0.42f + Random.nextFloat() * 0.35f
                    if (Random.nextFloat() < 0.88f) expected else (expected + 1) % 4
                } else -1
            }

            if (tapped != -1) {
                if (tapped == expected) {
                    st.stepIdx++
                    st.score += 15
                    audio.playCoin()
                    if (st.stepIdx >= st.recipeSteps.size) {
                        st.dishesDone++
                        st.score += 60
                        audio.playGoal()
                        bannerMessage = if (lang == Language.AR) "${setups[i].name} صحا الطبق! +60" else "${setups[i].name} DISH SERVED! +60"
                        nextOrder(st)
                    }
                } else {
                    st.stunTimer = 0.55f
                    audio.playFall()
                }
            }
        }
    }

    override fun draw(scope: DrawScope, setups: List<PlayerSetup>, lang: Language) = with(scope) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFF3E2723), Color(0xFF1F140E))))

        val colW = w / 4f
        for (i in 0..3) {
            val st = stations[i]
            val left = colW * i + 6f
            val cx = colW * i + colW / 2f

            // Kitchen station card
            drawRoundRect(
                color = Color(0xFF2B1C16),
                topLeft = Offset(left, h * 0.08f),
                size = Size(colW - 12f, h * 0.84f),
                cornerRadius = CornerRadius(20f, 20f)
            )
            drawRoundRect(
                color = setups[i].color.copy(alpha = 0.65f),
                topLeft = Offset(left, h * 0.08f),
                size = Size(colW - 12f, h * 0.84f),
                cornerRadius = CornerRadius(20f, 20f),
                style = Stroke(3f)
            )

            // Chef avatar
            drawCartoonCharacter(
                center = Offset(cx, h * 0.23f),
                radius = h * 0.068f,
                setup = setups[i],
                animTime = animTime,
                isDancing = st.stunTimer <= 0f,
                isFalling = st.stunTimer > 0f
            )

            // Dish target illustration
            drawAlgerianFood(st.dishType, Offset(cx, h * 0.45f), h * 0.065f)

            // 4-step recipe ingredient direction icons
            val stepY = h * 0.72f
            val spacing = (colW - 28f) / 4f
            st.recipeSteps.forEachIndexed { idx, code ->
                val sx = left + 14f + spacing * idx + spacing / 2f
                val done = idx < st.stepIdx
                val isCurrent = idx == st.stepIdx
                val col = stepColor(code)
                val rad = if (isCurrent) h * 0.050f else h * 0.036f
                drawCircle(
                    color = if (done) Color(0xFF334155) else col,
                    radius = rad,
                    center = Offset(sx, stepY)
                )
                if (isCurrent) {
                    drawCircle(Color.White, radius = rad + 4f, center = Offset(sx, stepY), style = Stroke(3f))
                }
                if (!done) {
                    drawDirectionGlyph(code, Offset(sx, stepY), rad * 0.52f)
                }
            }
        }
    }

    private fun stepColor(code: Int): Color = when (code) {
        0 -> DzSky
        1 -> DzEmeraldBright
        2 -> DzGold
        3 -> DzPurple
        else -> DzCrimson
    }

    private fun DrawScope.drawDirectionGlyph(code: Int, c: Offset, r: Float) {
        when (code) {
            0 -> drawLine(Color.White, Offset(c.x + r, c.y), Offset(c.x - r, c.y), strokeWidth = 4f)
            1 -> drawLine(Color.White, Offset(c.x, c.y + r), Offset(c.x, c.y - r), strokeWidth = 4f)
            2 -> drawLine(Color.White, Offset(c.x - r, c.y), Offset(c.x + r, c.y), strokeWidth = 4f)
            3 -> drawLine(Color.White, Offset(c.x, c.y - r), Offset(c.x, c.y + r), strokeWidth = 4f)
            else -> drawCircle(Color.White, radius = r * 0.55f, center = c)
        }
        val tip = when (code) {
            0 -> Offset(c.x - r, c.y)
            1 -> Offset(c.x, c.y - r)
            2 -> Offset(c.x + r, c.y)
            3 -> Offset(c.x, c.y + r)
            else -> c
        }
        drawCircle(Color.White, radius = 3.5f, center = tip)
    }

    override fun getScores(): List<Int> = stations.map { it.score }
}
