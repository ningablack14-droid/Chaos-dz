package com.example.games

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.audio.ChaosAudioEngine
import com.example.model.GameId
import com.example.model.Language
import com.example.model.PlayerSetup
import com.example.ui.theme.DzCrimson
import com.example.ui.theme.DzGold
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class ChickenChaosEngine(
    private val setups: List<PlayerSetup>,
    private val lang: Language
) : MiniGameEngine {
    override val gameId = GameId.CHICKEN_CHAOS
    override var timeRemaining = gameId.durationSec.toFloat()
    override var isFinished = false
    override var bannerMessage: String? = null

    private data class Chicken(
        var x: Float,
        var y: Float,
        var vx: Float = 0f,
        var vy: Float = 0f,
        var flapTimer: Float = 0f,
        var flapCooldown: Float = 0f,
        var stunTimer: Float = 0f,
        var score: Int = 0
    )

    private data class Egg(var x: Float, var y: Float, val isGolden: Boolean)
    private data class HayBale(var x: Float, var y: Float, var vy: Float)

    private val chickens = List(4) { i ->
        Chicken(x = 0.12f, y = 0.22f + i * 0.19f)
    }
    private val eggs = mutableListOf<Egg>()
    private val hayBales = listOf(
        HayBale(0.40f, 0.20f, 0.28f),
        HayBale(0.65f, 0.80f, -0.32f)
    )
    private var animTime = 0f

    init {
        repeat(8) { spawnEgg() }
    }

    private fun spawnEgg() {
        eggs.add(
            Egg(
                x = Random.nextFloat() * 0.65f + 0.18f,
                y = Random.nextFloat() * 0.76f + 0.12f,
                isGolden = Random.nextFloat() < 0.35f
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

        while (eggs.size < 8) spawnEgg()

        hayBales.forEach { hb ->
            hb.y += hb.vy * dt
            if (hb.y < 0.10f || hb.y > 0.90f) hb.vy = -hb.vy
        }

        for (i in 0..3) {
            val c = chickens[i]
            if (c.flapCooldown > 0f) c.flapCooldown -= dt
            if (c.flapTimer > 0f) c.flapTimer -= dt
            if (c.stunTimer > 0f) { c.stunTimer -= dt; continue }

            val input = if (setups[i].isHuman) inputs[i] else botInput(i)
            if (input.actionJustPressed && c.flapCooldown <= 0f) {
                c.flapTimer = 0.28f
                c.flapCooldown = 0.85f
                audio.playBeep(true)
                // Bump nearby rival chickens
                for (j in 0..3) {
                    if (i == j) continue
                    val o = chickens[j]
                    val dx = o.x - c.x
                    val dy = o.y - c.y
                    val d = hypot(dx, dy)
                    if (d < 0.13f && d > 0.001f) {
                        o.vx = (dx / d) * 0.55f
                        o.vy = (dy / d) * 0.55f
                        audio.playHit()
                    }
                }
            }

            val speed = if (c.flapTimer > 0f) 0.58f else 0.33f
            val mag = hypot(input.moveX, input.moveY)
            if (mag > 0.08f) {
                val nx = input.moveX / mag.coerceAtLeast(1f)
                val ny = input.moveY / mag.coerceAtLeast(1f)
                c.vx = nx * speed
                c.vy = ny * speed
            } else {
                c.vx *= 0.85f; c.vy *= 0.85f
            }

            c.x = (c.x + c.vx * dt).coerceIn(0.06f, 0.94f)
            c.y = (c.y + c.vy * dt).coerceIn(0.09f, 0.91f)

            // Collect eggs
            val iter = eggs.iterator()
            while (iter.hasNext()) {
                val e = iter.next()
                if (hypot(c.x - e.x, c.y - e.y) < 0.06f) {
                    c.score += if (e.isGolden) 35 else 15
                    iter.remove()
                    audio.playCoin()
                    break
                }
            }

            // Hay bale collision
            hayBales.forEach { hb ->
                if (hypot(c.x - hb.x, c.y - hb.y) < 0.06f) {
                    c.stunTimer = 0.65f
                    c.x = (c.x - 0.08f).coerceAtLeast(0.08f)
                    audio.playFall()
                }
            }

            // Reach Barn finish zone on right!
            if (c.x > 0.88f) {
                c.score += 50
                c.x = 0.10f
                audio.playGoal()
                bannerMessage = if (lang == Language.AR) "${setups[i].name} +50 بيض!" else "${setups[i].name} BARN BONUS +50!"
            }
        }
    }

    private fun botInput(i: Int): PlayerInput {
        val c = chickens[i]
        val targetEgg = eggs.filter { it.x > c.x - 0.08f }.minByOrNull { hypot(it.x - c.x, it.y - c.y) }
        val tx = targetEgg?.x ?: 0.92f
        val ty = targetEgg?.y ?: c.y
        val dx = tx - c.x
        val dy = ty - c.y
        val d = hypot(dx, dy).coerceAtLeast(0.001f)
        return PlayerInput(dx / d, dy / d, actionJustPressed = c.flapCooldown <= 0f && d > 0.18f)
    }

    override fun draw(scope: DrawScope, setups: List<PlayerSetup>, lang: Language) = with(scope) {
        val w = size.width
        val h = size.height

        // Rural Algerian green pasture
        drawRect(Color(0xFF4D9E3A))
        drawRect(Color(0xFF3E842E), topLeft = Offset(0f, h * 0.5f), size = Size(w, h * 0.5f), alpha = 0.35f)

        // Barn finish zone on right
        drawRect(Color(0xFFA4161A).copy(alpha = 0.6f), topLeft = Offset(w * 0.88f, 0f), size = Size(w * 0.12f, h))
        drawLine(Color.White, Offset(w * 0.88f, 0f), Offset(w * 0.88f, h), strokeWidth = 5f)

        // Hay bales
        hayBales.forEach { hb ->
            val pos = Offset(hb.x * w, hb.y * h)
            drawCircle(Color(0xFFD4A373), radius = h * 0.055f, center = pos)
            drawCircle(Color(0xFF99582A), radius = h * 0.055f, center = pos, style = Stroke(4f))
        }

        // Eggs
        eggs.forEach { e ->
            val pos = Offset(e.x * w, e.y * h)
            drawOval(
                color = if (e.isGolden) DzGold else Color(0xFFFFF8E7),
                topLeft = Offset(pos.x - h * 0.022f, pos.y - h * 0.028f),
                size = Size(h * 0.044f, h * 0.056f)
            )
        }

        // Cartoon Chickens
        chickens.forEachIndexed { idx, c ->
            val pos = Offset(c.x * w, c.y * h)
            val r = h * 0.052f
            val wingFlap = sin(animTime * (if (c.flapTimer > 0f) 26f else 10f)) * r * 0.35f
            // Player ring
            drawCircle(setups[idx].color, radius = r * 1.15f, center = pos, style = Stroke(4f))
            // Plump chicken body
            drawCircle(Color.White, radius = r, center = pos)
            // Wing in player color
            drawOval(
                color = setups[idx].color,
                topLeft = Offset(pos.x - r * 0.65f, pos.y - r * 0.1f + wingFlap * 0.5f),
                size = Size(r * 0.7f, r * 0.55f)
            )
            // Red comb on head
            drawCircle(DzCrimson, radius = r * 0.25f, center = Offset(pos.x + r * 0.1f, pos.y - r * 0.92f))
            // Beak
            drawCircle(DzGold, radius = r * 0.24f, center = Offset(pos.x + r * 0.95f, pos.y - r * 0.1f))
            // Eye
            drawCircle(Color.Black, radius = r * 0.14f, center = Offset(pos.x + r * 0.45f, pos.y - r * 0.35f))
        }
    }

    override fun getScores(): List<Int> = chickens.map { it.score }
}
