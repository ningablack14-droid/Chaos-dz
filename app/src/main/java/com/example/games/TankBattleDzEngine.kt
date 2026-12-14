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
import com.example.ui.theme.DzGold
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class TankBattleDzEngine(
    private val setups: List<PlayerSetup>,
    private val lang: Language
) : MiniGameEngine {
    override val gameId = GameId.TANK_BATTLE_DZ
    override var timeRemaining = gameId.durationSec.toFloat()
    override var isFinished = false
    override var bannerMessage: String? = null

    private data class Tank(
        var x: Float,
        var y: Float,
        var angle: Float = 0f,
        var reloadTimer: Float = 0f,
        var shieldTimer: Float = 0f,
        var score: Int = 0
    )

    private data class Shell(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        val owner: Int,
        var bouncesLeft: Int = 1,
        var life: Float = 2.6f
    )

    private data class Wall(val x: Float, val y: Float, val w: Float, val h: Float)

    private val tanks = listOf(
        Tank(0.14f, 0.20f, 0f),
        Tank(0.86f, 0.20f, Math.PI.toFloat()),
        Tank(0.14f, 0.80f, 0f),
        Tank(0.86f, 0.80f, Math.PI.toFloat())
    )
    private val walls = listOf(
        Wall(0.32f, 0.28f, 0.07f, 0.16f),
        Wall(0.61f, 0.28f, 0.07f, 0.16f),
        Wall(0.32f, 0.56f, 0.07f, 0.16f),
        Wall(0.61f, 0.56f, 0.07f, 0.16f),
        Wall(0.47f, 0.44f, 0.06f, 0.12f)
    )
    private val shells = mutableListOf<Shell>()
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
            val t = tanks[i]
            if (t.reloadTimer > 0f) t.reloadTimer -= dt
            if (t.shieldTimer > 0f) t.shieldTimer -= dt

            val input = if (setups[i].isHuman) inputs[i] else botInput(i)
            val mag = hypot(input.moveX, input.moveY)
            if (mag > 0.1f) {
                val nx = input.moveX / mag.coerceAtLeast(1f)
                val ny = input.moveY / mag.coerceAtLeast(1f)
                t.angle = atan2(ny, nx)
                val nextX = (t.x + nx * 0.28f * dt).coerceIn(0.06f, 0.94f)
                val nextY = (t.y + ny * 0.28f * dt).coerceIn(0.08f, 0.92f)
                if (!hitsWall(nextX, t.y, 0.04f)) t.x = nextX
                if (!hitsWall(t.x, nextY, 0.04f)) t.y = nextY
            }

            if (input.actionJustPressed && t.reloadTimer <= 0f) {
                t.reloadTimer = 0.65f
                shells.add(
                    Shell(
                        x = t.x + cos(t.angle) * 0.055f,
                        y = t.y + sin(t.angle) * 0.055f,
                        vx = cos(t.angle) * 0.68f,
                        vy = sin(t.angle) * 0.68f,
                        owner = i
                    )
                )
                audio.playHit()
            }
        }

        val iter = shells.iterator()
        while (iter.hasNext()) {
            val s = iter.next()
            s.life -= dt
            if (s.life <= 0f) {
                iter.remove()
                continue
            }
            s.x += s.vx * dt
            s.y += s.vy * dt

            // Arena edge bounce
            if (s.x < 0.03f || s.x > 0.97f) {
                if (s.bouncesLeft > 0) { s.vx = -s.vx; s.bouncesLeft--; s.x = s.x.coerceIn(0.03f, 0.97f) }
                else { iter.remove(); continue }
            }
            if (s.y < 0.04f || s.y > 0.96f) {
                if (s.bouncesLeft > 0) { s.vy = -s.vy; s.bouncesLeft--; s.y = s.y.coerceIn(0.04f, 0.96f) }
                else { iter.remove(); continue }
            }
            if (hitsWall(s.x, s.y, 0.012f)) {
                iter.remove()
                continue
            }

            // Tank hit check
            var hit = false
            for (j in 0..3) {
                if (j == s.owner) continue
                val t = tanks[j]
                if (t.shieldTimer > 0f) continue
                if (hypot(s.x - t.x, s.y - t.y) < 0.055f) {
                    tanks[s.owner].score += 100
                    t.shieldTimer = 1.4f
                    audio.playGoal()
                    bannerMessage = "${setups[s.owner].name} BOOM! +100"
                    hit = true
                    break
                }
            }
            if (hit) iter.remove()
        }
    }

    private fun hitsWall(x: Float, y: Float, pad: Float): Boolean {
        return walls.any { w ->
            x > w.x - pad && x < w.x + w.w + pad && y > w.y - pad && y < w.y + w.h + pad
        }
    }

    private fun botInput(i: Int): PlayerInput {
        val me = tanks[i]
        val target = tanks.withIndex()
            .filter { it.index != i }
            .minByOrNull { hypot(it.value.x - me.x, it.value.y - me.y) }?.value ?: return PlayerInput()
        val dx = target.x - me.x
        val dy = target.y - me.y
        val d = hypot(dx, dy).coerceAtLeast(0.001f)
        val wantShoot = d < 0.55f && me.reloadTimer <= 0f
        return PlayerInput(
            moveX = (dx / d) * 0.8f,
            moveY = (dy / d) * 0.8f,
            actionJustPressed = wantShoot
        )
    }

    override fun draw(scope: DrawScope, setups: List<PlayerSetup>, lang: Language) = with(scope) {
        val w = size.width
        val h = size.height
        drawRect(Color(0xFF2B2118))
        drawRect(Color(0xFF3E3024), topLeft = Offset(w * 0.03f, h * 0.04f), size = Size(w * 0.94f, h * 0.92f))

        // Stone Constantine walls
        walls.forEach { wall ->
            drawRoundRect(
                color = Color(0xFFB5835A),
                topLeft = Offset(wall.x * w, wall.y * h),
                size = Size(wall.w * w, wall.h * h),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawRoundRect(
                color = Color(0xFF5C3D2E),
                topLeft = Offset(wall.x * w, wall.y * h),
                size = Size(wall.w * w, wall.h * h),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 4f)
            )
        }

        // Shells
        shells.forEach { s ->
            drawCircle(DzGold, radius = 8f, center = Offset(s.x * w, s.y * h))
            drawCircle(Color.White, radius = 4f, center = Offset(s.x * w, s.y * h))
        }

        // Tanks
        tanks.forEachIndexed { idx, t ->
            val pos = Offset(t.x * w, t.y * h)
            val deg = Math.toDegrees(t.angle.toDouble()).toFloat()
            if (t.shieldTimer > 0f) {
                drawCircle(Color.Cyan.copy(alpha = 0.45f), radius = h * 0.085f, center = pos, style = Stroke(4f))
            }
            rotate(degrees = deg, pivot = pos) {
                val r = h * 0.056f
                drawRoundRect(
                    color = setups[idx].color,
                    topLeft = Offset(pos.x - r, pos.y - r * 0.8f),
                    size = Size(r * 2f, r * 1.6f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRect(Color(0xFF0F172A), topLeft = Offset(pos.x, pos.y - 5f), size = Size(r * 1.45f, 10f))
                drawCircle(Color.White.copy(alpha = 0.85f), radius = r * 0.45f, center = pos)
            }
        }
    }

    override fun getScores(): List<Int> = tanks.map { it.score }
}
