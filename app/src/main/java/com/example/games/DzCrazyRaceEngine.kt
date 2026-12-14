package com.example.games

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.audio.ChaosAudioEngine
import com.example.model.GameId
import com.example.model.Language
import com.example.model.PlayerSetup
import com.example.ui.theme.DzCrimson
import com.example.ui.theme.DzEmerald
import com.example.ui.theme.DzGold
import com.example.ui.theme.DzSky
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class DzCrazyRaceEngine(
    private val setups: List<PlayerSetup>,
    private val lang: Language
) : MiniGameEngine {
    override val gameId = GameId.DZ_CRAZY_RACE
    override var timeRemaining = gameId.durationSec.toFloat()
    override var isFinished = false
    override var bannerMessage: String? = null

    private data class Racer(
        var x: Float,
        var y: Float,
        var angle: Float = 0f,
        var speed: Float = 0f,
        var turboTimer: Float = 0f,
        var turboCooldown: Float = 0f,
        var stunTimer: Float = 0f,
        var laps: Int = 0,
        var checkpointMask: Int = 0,
        var progressScore: Int = 0
    )

    private val cars = List(4) { i ->
        Racer(x = 0.45f - i * 0.045f, y = 0.76f + (i % 2) * 0.07f, angle = 0f)
    }
    private val cones = listOf(
        Offset(0.76f, 0.78f),
        Offset(0.86f, 0.44f),
        Offset(0.45f, 0.16f),
        Offset(0.14f, 0.56f)
    )
    private val boostPads = listOf(
        Offset(0.60f, 0.80f),
        Offset(0.50f, 0.20f)
    )
    private var animTime = 0f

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
            val c = cars[i]
            if (c.turboCooldown > 0f) c.turboCooldown -= dt
            if (c.turboTimer > 0f) c.turboTimer -= dt
            if (c.stunTimer > 0f) c.stunTimer -= dt

            val input = if (setups[i].isHuman) inputs[i] else botInput(i)

            if (input.actionJustPressed && c.turboCooldown <= 0f) {
                c.turboTimer = 0.8f
                c.turboCooldown = 2.5f
                audio.playBeep(true)
            }

            val mag = hypot(input.moveX, input.moveY)
            val baseSpeed = when {
                c.stunTimer > 0f -> 0.12f
                c.turboTimer > 0f -> 0.44f
                else -> 0.27f
            }

            if (mag > 0.1f) {
                val targetAngle = atan2(input.moveY, input.moveX)
                c.angle = targetAngle
                c.speed = baseSpeed * mag.coerceAtLeast(0.75f)
            } else {
                // Keep rolling gently or idle
                c.speed *= (1f - 3f * dt).coerceAtLeast(0f)
            }

            val nx = (c.x + cos(c.angle) * c.speed * dt).coerceIn(0.07f, 0.93f)
            val ny = (c.y + sin(c.angle) * c.speed * dt).coerceIn(0.10f, 0.90f)
            c.x = nx
            c.y = ny

            // Keep out of center island (oval center 0.5, 0.5 radius 0.25x, 0.20y)
            val ix = (c.x - 0.5f) / 0.24f
            val iy = (c.y - 0.5f) / 0.19f
            val idist = hypot(ix, iy)
            if (idist < 1f && idist > 0.001f) {
                c.x = 0.5f + (ix / idist) * 0.24f
                c.y = 0.5f + (iy / idist) * 0.19f
            }

            // Cones hazard
            cones.forEach { cone ->
                if (hypot(c.x - cone.x, c.y - cone.y) < 0.045f && c.stunTimer <= 0f) {
                    c.stunTimer = 0.6f
                    audio.playFall()
                }
            }

            // Boost pads
            boostPads.forEach { pad ->
                if (hypot(c.x - pad.x, c.y - pad.y) < 0.06f && c.turboTimer <= 0.2f) {
                    c.turboTimer = 0.7f
                    audio.playCoin()
                }
            }

            // Lap checkpoints (counter-clockwise: right -> top -> left -> bottom)
            if (c.x > 0.76f && c.y in 0.35f..0.65f) c.checkpointMask = c.checkpointMask or 1
            if (c.y < 0.28f && c.x in 0.35f..0.65f && (c.checkpointMask and 1) != 0) c.checkpointMask = c.checkpointMask or 2
            if (c.x < 0.24f && c.y in 0.35f..0.65f && (c.checkpointMask and 2) != 0) c.checkpointMask = c.checkpointMask or 4
            if (c.x > 0.50f && c.y > 0.70f && c.checkpointMask == 7) {
                c.laps++
                c.checkpointMask = 0
                audio.playGoal()
                bannerMessage = "${setups[i].name} LAP ${c.laps}!"
            }
            val subBits = Integer.bitCount(c.checkpointMask)
            c.progressScore = c.laps * 100 + subBits * 20
        }
    }

    private fun botInput(i: Int): PlayerInput {
        val c = cars[i]
        // Follow counter-clockwise ellipse waypoints
        val target = when {
            c.x > 0.5f && c.y > 0.5f -> Offset(0.84f, 0.45f)
            c.x > 0.5f && c.y <= 0.5f -> Offset(0.45f, 0.18f)
            c.x <= 0.5f && c.y <= 0.5f -> Offset(0.15f, 0.55f)
            else -> Offset(0.55f, 0.82f)
        }
        val dx = target.x - c.x
        val dy = target.y - c.y
        val d = hypot(dx, dy).coerceAtLeast(0.001f)
        return PlayerInput(dx / d, dy / d, actionJustPressed = c.turboCooldown <= 0f)
    }

    override fun draw(scope: DrawScope, setups: List<PlayerSetup>, lang: Language) = with(scope) {
        val w = size.width
        val h = size.height

        // Oran coastal sea & asphalt track
        drawRect(color = Color(0xFF2B2D42))
        // Road track outer border
        drawRoundRect(
            color = DzCrimson,
            topLeft = Offset(w * 0.04f, h * 0.06f),
            size = Size(w * 0.92f, h * 0.88f),
            cornerRadius = CornerRadius(h * 0.25f, h * 0.25f),
            style = Stroke(width = 8f)
        )
        // Dashed lane
        drawRoundRect(
            color = Color.White.copy(alpha = 0.35f),
            topLeft = Offset(w * 0.14f, h * 0.18f),
            size = Size(w * 0.72f, h * 0.64f),
            cornerRadius = CornerRadius(h * 0.18f, h * 0.18f),
            style = Stroke(width = 3f)
        )
        // Center Mediterranean oasis island
        drawOval(
            color = DzSky,
            topLeft = Offset(w * 0.26f, h * 0.31f),
            size = Size(w * 0.48f, h * 0.38f)
        )
        drawOval(
            color = DzEmerald,
            topLeft = Offset(w * 0.29f, h * 0.34f),
            size = Size(w * 0.42f, h * 0.32f)
        )

        // Checkered Start/Finish line at bottom
        val fx = w * 0.50f
        for (row in 0..5) {
            drawRect(
                color = if (row % 2 == 0) Color.White else Color.Black,
                topLeft = Offset(fx - 8f, h * 0.69f + row * (h * 0.04f)),
                size = Size(16f, h * 0.04f)
            )
        }

        // Boost pads
        boostPads.forEach { pad ->
            drawRoundRect(
                color = DzGold,
                topLeft = Offset(pad.x * w - 20f, pad.y * h - 12f),
                size = Size(40f, 24f),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }
        // Cones
        cones.forEach { cone ->
            drawCircle(Color(0xFFFB5607), radius = 11f, center = Offset(cone.x * w, cone.y * h))
            drawCircle(Color.White, radius = 5f, center = Offset(cone.x * w, cone.y * h))
        }

        // Cars
        cars.forEachIndexed { idx, car ->
            val pos = Offset(car.x * w, car.y * h)
            val deg = Math.toDegrees(car.angle.toDouble()).toFloat()
            rotate(degrees = deg, pivot = pos) {
                val cw = h * 0.105f
                val ch = h * 0.064f
                if (car.turboTimer > 0f) {
                    drawCircle(DzGold, radius = ch * 0.45f, center = Offset(pos.x - cw * 0.55f, pos.y))
                }
                drawRoundRect(
                    color = setups[idx].color,
                    topLeft = Offset(pos.x - cw / 2f, pos.y - ch / 2f),
                    size = Size(cw, ch),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                // Windshield & racing stripe
                drawRect(Color.White.copy(alpha = 0.8f), topLeft = Offset(pos.x - cw * 0.4f, pos.y - 3f), size = Size(cw * 0.8f, 6f))
                drawRoundRect(Color(0xFF0F172A), topLeft = Offset(pos.x + cw * 0.05f, pos.y - ch * 0.34f), size = Size(cw * 0.26f, ch * 0.68f), cornerRadius = CornerRadius(4f, 4f))
            }
        }
    }

    override fun getScores(): List<Int> = cars.map { it.progressScore }
}
