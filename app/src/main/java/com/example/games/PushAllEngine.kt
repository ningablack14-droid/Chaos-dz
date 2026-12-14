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
import com.example.ui.theme.DzGold
import com.example.ui.theme.DzPurple
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class PushAllEngine(
    private val setups: List<PlayerSetup>,
    private val lang: Language
) : MiniGameEngine {
    override val gameId = GameId.PUSH_ALL
    override var timeRemaining = gameId.durationSec.toFloat()
    override var isFinished = false
    override var bannerMessage: String? = null

    private data class Sumo(
        var x: Float,
        var y: Float,
        var vx: Float = 0f,
        var vy: Float = 0f,
        var facing: Float = 0f,
        var shoveCooldown: Float = 0f,
        var shoveFlash: Float = 0f,
        var fallingTimer: Float = 0f,
        var shieldTimer: Float = 0.8f,
        var lastPusher: Int = -1,
        var score: Int = 0
    )

    private val sumos = listOf(
        Sumo(0.38f, 0.36f),
        Sumo(0.62f, 0.36f),
        Sumo(0.38f, 0.64f),
        Sumo(0.62f, 0.64f)
    )
    private var animTime = 0f
    private var platformShiftX = 0f
    private var platformRadius = 0.38f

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

        // Floating platform gently sways and shrinks slightly
        platformShiftX = sin(animTime * 0.9f) * 0.05f
        val elapsed = gameId.durationSec - timeRemaining
        platformRadius = (0.39f - (elapsed / 45f) * 0.09f).coerceAtLeast(0.28f)
        val platCenterX = 0.5f + platformShiftX
        val platCenterY = 0.5f

        for (i in 0..3) {
            val s = sumos[i]
            if (s.fallingTimer > 0f) {
                s.fallingTimer -= dt
                if (s.fallingTimer <= 0f) {
                    s.x = platCenterX + (i - 1.5f) * 0.05f
                    s.y = platCenterY
                    s.vx = 0f; s.vy = 0f
                    s.shieldTimer = 1.4f
                    s.lastPusher = -1
                }
                continue
            }

            if (s.shieldTimer > 0f) s.shieldTimer -= dt
            if (s.shoveCooldown > 0f) s.shoveCooldown -= dt
            if (s.shoveFlash > 0f) s.shoveFlash -= dt

            val input = if (setups[i].isHuman) inputs[i] else botInput(i, platCenterX, platCenterY)
            if (input.actionJustPressed && s.shoveCooldown <= 0f) {
                s.shoveCooldown = 0.75f
                s.shoveFlash = 0.25f
                s.vx += cos(s.facing) * 0.52f
                s.vy += sin(s.facing) * 0.52f
                audio.playHit()

                for (j in 0..3) {
                    if (i == j) continue
                    val o = sumos[j]
                    if (o.fallingTimer > 0f || o.shieldTimer > 0f) continue
                    val dx = o.x - s.x
                    val dy = o.y - s.y
                    val d = hypot(dx, dy)
                    if (d < 0.16f && d > 0.0001f) {
                        o.vx += (dx / d) * 0.92f
                        o.vy += (dy / d) * 0.92f
                        o.lastPusher = i
                        s.score += 12
                    }
                }
            }

            val mag = hypot(input.moveX, input.moveY)
            if (mag > 0.08f) {
                val nx = input.moveX / mag.coerceAtLeast(1f)
                val ny = input.moveY / mag.coerceAtLeast(1f)
                s.vx += nx * 1.35f * dt
                s.vy += ny * 1.35f * dt
                s.facing = atan2(ny, nx)
            }
            s.vx *= (1f - 3.2f * dt).coerceAtLeast(0f)
            s.vy *= (1f - 3.2f * dt).coerceAtLeast(0f)
            s.x += s.vx * dt
            s.y += s.vy * dt

            // Body bump collision
            for (j in i + 1..3) {
                val o = sumos[j]
                if (o.fallingTimer > 0f) continue
                val dx = o.x - s.x
                val dy = o.y - s.y
                val d = hypot(dx, dy)
                if (d < 0.085f && d > 0.0001f) {
                    val nx = dx / d; val ny = dy / d
                    s.vx -= nx * 0.15f; s.vy -= ny * 0.15f
                    o.vx += nx * 0.15f; o.vy += ny * 0.15f
                }
            }

            // Elliptical sky platform check
            val distFromPlat = hypot((s.x - platCenterX) / platformRadius, (s.y - platCenterY) / (platformRadius * 1.15f))
            if (distFromPlat > 1.0f) {
                s.fallingTimer = 1.25f
                if (s.lastPusher in 0..3 && s.lastPusher != i) {
                    sumos[s.lastPusher].score += 45
                    bannerMessage = "${setups[s.lastPusher].name} PUSH KO! +45"
                }
                audio.playFall()
            }
        }
    }

    private fun botInput(i: Int, cx: Float, cy: Float): PlayerInput {
        val s = sumos[i]
        val distCenter = hypot(s.x - cx, s.y - cy)
        if (distCenter > platformRadius * 0.65f) {
            val dx = cx - s.x; val dy = cy - s.y
            val d = hypot(dx, dy).coerceAtLeast(0.001f)
            return PlayerInput(dx / d, dy / d)
        }
        val target = sumos.withIndex()
            .filter { it.index != i && it.value.fallingTimer <= 0f }
            .minByOrNull { hypot(it.value.x - s.x, it.value.y - s.y) }?.value ?: return PlayerInput()
        val dx = target.x - s.x; val dy = target.y - s.y
        val d = hypot(dx, dy).coerceAtLeast(0.001f)
        return PlayerInput(dx / d, dy / d, actionJustPressed = d < 0.14f && s.shoveCooldown <= 0f)
    }

    override fun draw(scope: DrawScope, setups: List<PlayerSetup>, lang: Language) = with(scope) {
        val w = size.width
        val h = size.height
        // Algiers golden sky gradient
        drawRect(Brush.verticalGradient(listOf(Color(0xFF1D1147), Color(0xFF5A189A), Color(0xFFFF9E00))))

        val cx = (0.5f + platformShiftX) * w
        val cy = 0.5f * h
        val rx = platformRadius * w
        val ry = platformRadius * 1.15f * h

        // Floating platform shadow & deck
        drawOval(Color.Black.copy(alpha = 0.35f), topLeft = Offset(cx - rx, cy - ry + 20f), size = Size(rx * 2f, ry * 2f))
        drawOval(
            brush = Brush.radialGradient(listOf(Color(0xFFFDF0D5), Color(0xFFE09F3E)), center = Offset(cx, cy), radius = rx),
            topLeft = Offset(cx - rx, cy - ry),
            size = Size(rx * 2f, ry * 2f)
        )
        drawOval(DzPurple, topLeft = Offset(cx - rx, cy - ry), size = Size(rx * 2f, ry * 2f), style = Stroke(width = 8f))
        drawCircle(DzGold.copy(alpha = 0.45f), radius = h * 0.14f, center = Offset(cx, cy), style = Stroke(width = 4f))

        sumos.forEachIndexed { idx, s ->
            val pos = Offset(s.x * w, s.y * h)
            if (s.shoveFlash > 0f) {
                drawCircle(setups[idx].color.copy(alpha = 0.45f), radius = h * 0.14f, center = pos, style = Stroke(6f))
            }
            drawCartoonCharacter(
                center = pos,
                radius = h * 0.068f,
                setup = setups[idx],
                animTime = animTime,
                isMoving = hypot(s.vx, s.vy) > 0.05f,
                isFalling = s.fallingTimer > 0f,
                facingAngleRad = s.facing
            )
        }
    }

    override fun getScores(): List<Int> = sumos.map { it.score }
}
