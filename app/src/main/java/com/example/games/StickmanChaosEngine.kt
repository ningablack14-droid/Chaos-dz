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
import com.example.ui.theme.DzEmerald
import com.example.ui.theme.DzGold
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class StickmanChaosEngine(
    private val setups: List<PlayerSetup>,
    private val lang: Language
) : MiniGameEngine {
    override val gameId = GameId.STICKMAN_CHAOS
    override var timeRemaining = gameId.durationSec.toFloat()
    override var isFinished = false
    override var bannerMessage: String? = null

    private data class Fighter(
        var x: Float,
        var y: Float,
        var vx: Float = 0f,
        var vy: Float = 0f,
        var facing: Float = 0f,
        var attackTimer: Float = 0f,
        var cooldown: Float = 0f,
        var fallingTimer: Float = 0f,
        var shieldTimer: Float = 1.0f,
        var lastHitBy: Int = -1,
        var score: Int = 0
    )

    private val fighters = listOf(
        Fighter(0.32f, 0.35f),
        Fighter(0.68f, 0.35f),
        Fighter(0.32f, 0.65f),
        Fighter(0.68f, 0.65f)
    )
    private var animTime = 0f
    private var ringShrink = 0f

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

        // Rooftop battle zone slowly shrinks near the end
        val elapsed = gameId.durationSec - timeRemaining
        ringShrink = ((elapsed - 12f) / 33f).coerceIn(0f, 0.14f)
        val minX = 0.12f + ringShrink
        val maxX = 0.88f - ringShrink
        val minY = 0.14f + ringShrink * 0.8f
        val maxY = 0.86f - ringShrink * 0.8f

        for (i in 0..3) {
            val f = fighters[i]
            if (f.fallingTimer > 0f) {
                f.fallingTimer -= dt
                if (f.fallingTimer <= 0f) {
                    // Respawn in safe center
                    f.x = 0.5f + (i - 1.5f) * 0.06f
                    f.y = 0.5f
                    f.vx = 0f; f.vy = 0f
                    f.shieldTimer = 1.5f
                    f.lastHitBy = -1
                }
                continue
            }

            if (f.shieldTimer > 0f) f.shieldTimer -= dt
            if (f.attackTimer > 0f) f.attackTimer -= dt
            if (f.cooldown > 0f) f.cooldown -= dt

            val input = if (setups[i].isHuman) inputs[i] else botInput(i, minX, maxX, minY, maxY)

            if (input.actionJustPressed && f.cooldown <= 0f) {
                f.attackTimer = 0.25f
                f.cooldown = 0.65f
                f.vx += cos(f.facing) * 0.42f
                f.vy += sin(f.facing) * 0.42f
                audio.playHit()

                // Shove nearby fighters
                for (j in 0..3) {
                    if (i == j) continue
                    val o = fighters[j]
                    if (o.fallingTimer > 0f || o.shieldTimer > 0f) continue
                    val dx = o.x - f.x
                    val dy = o.y - f.y
                    val d = hypot(dx, dy)
                    if (d < 0.15f && d > 0.0001f) {
                        o.vx = (dx / d) * 0.78f
                        o.vy = (dy / d) * 0.78f
                        o.lastHitBy = i
                        f.score += 10
                        bannerMessage = if (lang == Language.AR) "ياو ضربتو! +10" else "POW! +10"
                    }
                }
            }

            val mag = hypot(input.moveX, input.moveY)
            if (mag > 0.08f) {
                val nx = input.moveX / mag.coerceAtLeast(1f)
                val ny = input.moveY / mag.coerceAtLeast(1f)
                f.vx += nx * 1.4f * dt
                f.vy += ny * 1.4f * dt
                f.facing = atan2(ny, nx)
            }
            // Damping
            f.vx *= (1f - 3.6f * dt).coerceAtLeast(0f)
            f.vy *= (1f - 3.6f * dt).coerceAtLeast(0f)

            f.x += f.vx * dt
            f.y += f.vy * dt

            // Check ledge fall
            if (f.x < minX || f.x > maxX || f.y < minY || f.y > maxY) {
                f.fallingTimer = 1.3f
                if (f.lastHitBy in 0..3 && f.lastHitBy != i) {
                    fighters[f.lastHitBy].score += 35
                }
                audio.playFall()
                bannerMessage = if (lang == Language.AR) "الله غالب! طاح!" else "KO! OUT OF ROOFTOP!"
            } else {
                // Alive bonus every second
                if (((animTime * 10).toInt() % 10) == 0) {
                    // handled smoothly via score integer increment on tick? Let's keep KO + survival clean
                }
            }
        }
    }

    private fun botInput(i: Int, minX: Float, maxX: Float, minY: Float, maxY: Float): PlayerInput {
        val f = fighters[i]
        // Stay away from edge first
        val cx = 0.5f; val cy = 0.5f
        val nearEdge = f.x < minX + 0.08f || f.x > maxX - 0.08f || f.y < minY + 0.08f || f.y > maxY - 0.08f
        if (nearEdge) {
            val dx = cx - f.x; val dy = cy - f.y
            val d = hypot(dx, dy).coerceAtLeast(0.001f)
            return PlayerInput(dx / d, dy / d, actionJustPressed = false)
        }
        val target = fighters.withIndex()
            .filter { it.index != i && it.value.fallingTimer <= 0f }
            .minByOrNull { hypot(it.value.x - f.x, it.value.y - f.y) }?.value ?: return PlayerInput()
        val dx = target.x - f.x
        val dy = target.y - f.y
        val d = hypot(dx, dy).coerceAtLeast(0.001f)
        return PlayerInput(
            moveX = dx / d,
            moveY = dy / d,
            actionJustPressed = d < 0.13f && f.cooldown <= 0f
        )
    }

    override fun draw(scope: DrawScope, setups: List<PlayerSetup>, lang: Language) = with(scope) {
        val w = size.width
        val h = size.height
        // Night Casbah sky backdrop
        drawRect(Brush.verticalGradient(listOf(Color(0xFF0F2038), Color(0xFF1D3557))))

        val minX = (0.12f + ringShrink) * w
        val maxX = (0.88f - ringShrink) * w
        val minY = (0.14f + ringShrink * 0.8f) * h
        val maxY = (0.86f - ringShrink * 0.8f) * h

        // Rooftop drop shadow
        drawRoundRect(
            color = Color(0xFF09111E),
            topLeft = Offset(minX + 8f, minY + 14f),
            size = Size(maxX - minX, maxY - minY),
            cornerRadius = CornerRadius(24f, 24f)
        )
        // Whitewashed Casbah terrace floor
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFFF3ECE0), Color(0xFFE5D4B8))),
            topLeft = Offset(minX, minY),
            size = Size(maxX - minX, maxY - minY),
            cornerRadius = CornerRadius(24f, 24f)
        )
        // Zellige border trim
        drawRoundRect(
            color = DzEmerald,
            topLeft = Offset(minX, minY),
            size = Size(maxX - minX, maxY - minY),
            cornerRadius = CornerRadius(24f, 24f),
            style = Stroke(width = 8f)
        )
        drawCircle(DzGold.copy(alpha = 0.35f), radius = h * 0.18f, center = Offset(w / 2f, h / 2f), style = Stroke(width = 5f))

        fighters.forEachIndexed { idx, f ->
            val pos = Offset(f.x * w, f.y * h)
            if (f.attackTimer > 0f) {
                drawCircle(
                    color = setups[idx].color.copy(alpha = 0.45f),
                    radius = h * 0.14f * (1f - f.attackTimer * 2f),
                    center = pos,
                    style = Stroke(width = 6f)
                )
            }
            if (f.shieldTimer > 0f && f.fallingTimer <= 0f) {
                drawCircle(
                    color = Color.Cyan.copy(alpha = 0.45f),
                    radius = h * 0.09f,
                    center = pos,
                    style = Stroke(width = 4f)
                )
            }
            drawCartoonCharacter(
                center = pos,
                radius = h * 0.068f,
                setup = setups[idx],
                animTime = animTime,
                isMoving = hypot(f.vx, f.vy) > 0.06f,
                isFalling = f.fallingTimer > 0f,
                facingAngleRad = f.facing
            )
        }
    }

    override fun getScores(): List<Int> = fighters.map { it.score }
}
