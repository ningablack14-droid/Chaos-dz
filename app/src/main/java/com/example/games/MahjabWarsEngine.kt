package com.example.games

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.audio.ChaosAudioEngine
import com.example.model.GameId
import com.example.model.Language
import com.example.model.PlayerSetup
import com.example.ui.components.drawAlgerianFood
import com.example.ui.components.drawCartoonCharacter
import com.example.ui.theme.DzCrimson
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.random.Random

class MahjabWarsEngine(
    private val setups: List<PlayerSetup>,
    private val lang: Language
) : MiniGameEngine {
    override val gameId = GameId.MAHJAB_WARS
    override var timeRemaining = gameId.durationSec.toFloat()
    override var isFinished = false
    override var bannerMessage: String? = null

    private data class Diner(
        var x: Float,
        var y: Float,
        var facing: Float = 0f,
        var dashTimer: Float = 0f,
        var dashCooldown: Float = 0f,
        var stunTimer: Float = 0f,
        var moving: Boolean = false,
        var score: Int = 0
    )

    private data class FoodDrop(var x: Float, var y: Float, val type: Int, val points: Int)
    private data class ChiliHazard(var x: Float, var y: Float, var vx: Float, var vy: Float)

    private val diners = listOf(
        Diner(0.25f, 0.30f),
        Diner(0.75f, 0.30f),
        Diner(0.25f, 0.70f),
        Diner(0.75f, 0.70f)
    )
    private val foods = mutableListOf<FoodDrop>()
    private val hazards = listOf(
        ChiliHazard(0.5f, 0.25f, 0.22f, 0.18f),
        ChiliHazard(0.5f, 0.75f, -0.24f, -0.17f)
    )
    private var animTime = 0f

    init {
        repeat(7) { spawnFood() }
    }

    private fun spawnFood() {
        val type = Random.nextInt(5)
        val pts = when (type) {
            0 -> 30 // Mahajeb
            4 -> 35 // Chakhchoukha
            1 -> 25 // Couscous
            else -> 20 // Bourek / Garantita
        }
        foods.add(
            FoodDrop(
                x = Random.nextFloat() * 0.80f + 0.10f,
                y = Random.nextFloat() * 0.76f + 0.12f,
                type = type,
                points = pts
            )
        )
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

        while (foods.size < 8) spawnFood()

        // Move flying hot chili pans
        hazards.forEach { hz ->
            hz.x += hz.vx * dt
            hz.y += hz.vy * dt
            if (hz.x < 0.06f || hz.x > 0.94f) hz.vx = -hz.vx
            if (hz.y < 0.08f || hz.y > 0.92f) hz.vy = -hz.vy
        }

        for (i in 0..3) {
            val d = diners[i]
            if (d.dashCooldown > 0f) d.dashCooldown -= dt
            if (d.dashTimer > 0f) d.dashTimer -= dt
            if (d.stunTimer > 0f) {
                d.stunTimer -= dt
                d.moving = false
                continue
            }

            val input = if (setups[i].isHuman) inputs[i] else botInput(i)
            if (input.actionJustPressed && d.dashCooldown <= 0f) {
                d.dashTimer = 0.28f
                d.dashCooldown = 1.0f
                audio.playBeep(true)
            }

            val mag = hypot(input.moveX, input.moveY)
            if (mag > 0.08f) {
                val nx = input.moveX / mag.coerceAtLeast(1f)
                val ny = input.moveY / mag.coerceAtLeast(1f)
                val speed = if (d.dashTimer > 0f) 0.62f else 0.36f
                d.x = (d.x + nx * speed * dt).coerceIn(0.06f, 0.94f)
                d.y = (d.y + ny * speed * dt).coerceIn(0.09f, 0.91f)
                d.facing = atan2(ny, nx)
                d.moving = true
            } else {
                d.moving = false
            }

            // Collect food
            val fIter = foods.iterator()
            while (fIter.hasNext()) {
                val f = fIter.next()
                if (hypot(d.x - f.x, d.y - f.y) < 0.065f) {
                    d.score += f.points
                    fIter.remove()
                    audio.playCoin()
                    if (f.type == 0) {
                        bannerMessage = if (lang == Language.AR) "محاجب سخونين! +30" else "HOT MAHAJEB! +30"
                    }
                    break
                }
            }

            // Chili hazard collision
            hazards.forEach { hz ->
                if (hypot(d.x - hz.x, d.y - hz.y) < 0.055f) {
                    d.stunTimer = 0.8f
                    d.score = (d.score - 15).coerceAtLeast(0)
                    audio.playFall()
                }
            }
        }
    }

    private fun botInput(i: Int): PlayerInput {
        val d = diners[i]
        val nearest = foods.minByOrNull { hypot(it.x - d.x, it.y - d.y) } ?: return PlayerInput()
        val dx = nearest.x - d.x
        val dy = nearest.y - d.y
        val dist = hypot(dx, dy).coerceAtLeast(0.001f)
        return PlayerInput(dx / dist, dy / dist, actionJustPressed = dist > 0.25f && d.dashCooldown <= 0f)
    }

    override fun draw(scope: DrawScope, setups: List<PlayerSetup>, lang: Language) = with(scope) {
        val w = size.width
        val h = size.height

        // Warm Algerian Zellige Kitchen Tiles
        drawRect(Brush.verticalGradient(listOf(Color(0xFF4A2511), Color(0xFF2D160B))))
        val cols = 10
        val rows = 6
        val cw = w / cols
        val ch = h / rows
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val tileCol = if ((r + c) % 2 == 0) Color(0xFFFFF3E0) else Color(0xFFE0F2FE)
                drawRect(
                    color = tileCol.copy(alpha = 0.22f),
                    topLeft = Offset(c * cw + 2f, r * ch + 2f),
                    size = Size(cw - 4f, ch - 4f)
                )
            }
        }

        // Dishes
        foods.forEach { f ->
            drawAlgerianFood(f.type, Offset(f.x * w, f.y * h), h * 0.042f)
        }

        // Hot Chili hazards
        hazards.forEach { hz ->
            val pos = Offset(hz.x * w, hz.y * h)
            drawCircle(DzCrimson.copy(alpha = 0.3f), radius = h * 0.06f, center = pos)
            drawCircle(DzCrimson, radius = h * 0.036f, center = pos)
            drawCircle(Color(0xFF06D6A0), radius = h * 0.014f, center = Offset(pos.x, pos.y - h * 0.035f))
        }

        // Players
        diners.forEachIndexed { idx, d ->
            drawCartoonCharacter(
                center = Offset(d.x * w, d.y * h),
                radius = h * 0.062f,
                setup = setups[idx],
                animTime = animTime,
                isMoving = d.moving,
                isFalling = d.stunTimer > 0f,
                facingAngleRad = d.facing
            )
        }
    }

    override fun getScores(): List<Int> = diners.map { it.score }
}
