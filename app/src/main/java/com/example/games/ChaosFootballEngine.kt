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
import com.example.ui.components.drawCartoonCharacter
import com.example.ui.theme.BlancosGold
import com.example.ui.theme.BlancosWhite
import com.example.ui.theme.BlaugranaBlue
import com.example.ui.theme.BlaugranaRed
import com.example.ui.theme.DzCrimson
import com.example.ui.theme.DzEmerald
import com.example.ui.theme.DzGold
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class ChaosFootballEngine(
    private val setups: List<PlayerSetup>,
    private val lang: Language
) : MiniGameEngine {
    override val gameId = GameId.CHAOS_FOOTBALL
    override var timeRemaining = gameId.durationSec.toFloat()
    override var isFinished = false
    override var bannerMessage: String? = null

    private data class Body(
        var x: Float,
        var y: Float,
        var vx: Float = 0f,
        var vy: Float = 0f,
        var facing: Float = 0f,
        var dashTimer: Float = 0f,
        var dashCooldown: Float = 0f,
        var personalGoals: Int = 0
    )

    private val players = List(4) { i ->
        val team = setups[i].footballTeam
        val startX = if (team == 0) 0.28f else 0.72f
        val startY = if (i < 2) 0.36f else 0.64f
        Body(startX, startY, facing = if (team == 0) 0f else Math.PI.toFloat())
    }

    private var ballX = 0.5f
    private var ballY = 0.5f
    private var ballVx = 0f
    private var ballVy = 0f
    private var team0Score = 0
    private var team1Score = 0
    private var goalPauseTimer = 0f
    private var animTime = 0f
    private var keeperLeftY = 0.5f
    private var keeperRightY = 0.5f

    override fun update(dt: Float, inputs: List<PlayerInput>, audio: ChaosAudioEngine) {
        if (isFinished) return
        animTime += dt
        if (goalPauseTimer > 0f) {
            goalPauseTimer -= dt
            if (goalPauseTimer <= 0f) {
                bannerMessage = null
                resetPositions()
            }
            return
        }

        timeRemaining -= dt
        if (timeRemaining <= 0f) {
            timeRemaining = 0f
            isFinished = true
            audio.playVictory()
            return
        }

        // Goalkeepers track ball Y inside goal box
        keeperLeftY += ((ballY.coerceIn(0.36f, 0.64f)) - keeperLeftY) * (dt * 3.5f)
        keeperRightY += ((ballY.coerceIn(0.36f, 0.64f)) - keeperRightY) * (dt * 3.5f)

        // Update 4 players
        for (i in 0..3) {
            val p = players[i]
            val team = setups[i].footballTeam
            val input = if (setups[i].isHuman) inputs[i] else computeBotInput(i, team)

            if (p.dashCooldown > 0f) p.dashCooldown -= dt
            if (p.dashTimer > 0f) p.dashTimer -= dt

            if (input.actionJustPressed && p.dashCooldown <= 0f) {
                p.dashTimer = 0.22f
                p.dashCooldown = 0.9f
                // Kick ball if close
                val dxB = ballX - p.x
                val dyB = ballY - p.y
                val distB = hypot(dxB, dyB)
                if (distB < 0.11f && distB > 0.001f) {
                    ballVx = (dxB / distB) * 0.95f
                    ballVy = (dyB / distB) * 0.95f
                    audio.playHit()
                }
            }

            val speed = if (p.dashTimer > 0f) 0.58f else 0.34f
            val mag = hypot(input.moveX, input.moveY)
            if (mag > 0.08f) {
                val nx = input.moveX / mag.coerceAtLeast(1f)
                val ny = input.moveY / mag.coerceAtLeast(1f)
                p.vx = nx * speed
                p.vy = ny * speed
                p.facing = atan2(ny, nx)
            } else {
                p.vx *= 0.8f
                p.vy *= 0.8f
            }

            p.x = (p.x + p.vx * dt).coerceIn(0.06f, 0.94f)
            p.y = (p.y + p.vy * dt).coerceIn(0.10f, 0.90f)

            // Player-Ball dribble collision
            val dx = ballX - p.x
            val dy = ballY - p.y
            val dist = hypot(dx, dy)
            val minD = 0.055f
            if (dist < minD && dist > 0.0001f) {
                val nx = dx / dist
                val ny = dy / dist
                ballX = p.x + nx * minD
                ballY = p.y + ny * minD
                val kickPow = if (p.dashTimer > 0f) 0.85f else 0.45f
                ballVx = nx * kickPow + p.vx * 0.6f
                ballVy = ny * kickPow + p.vy * 0.6f
                audio.playBeep(false)
            }
        }

        // Player-player soft separation
        for (i in 0..3) {
            for (j in i + 1..3) {
                val a = players[i]
                val b = players[j]
                val dx = b.x - a.x
                val dy = b.y - a.y
                val d = hypot(dx, dy)
                if (d < 0.06f && d > 0.0001f) {
                    val push = (0.06f - d) * 0.5f
                    val nx = dx / d
                    val ny = dy / d
                    a.x -= nx * push
                    a.y -= ny * push
                    b.x += nx * push
                    b.y += ny * push
                }
            }
        }

        // Move ball + friction
        ballX += ballVx * dt
        ballY += ballVy * dt
        ballVx *= (1f - 1.6f * dt).coerceAtLeast(0f)
        ballVy *= (1f - 1.6f * dt).coerceAtLeast(0f)

        // Keeper collisions
        checkKeeperBounce(0.06f, keeperLeftY)
        checkKeeperBounce(0.94f, keeperRightY)

        // Top/bottom pitch boundaries
        if (ballY < 0.09f) { ballY = 0.09f; ballVy = kotlin.math.abs(ballVy) * 0.85f }
        if (ballY > 0.91f) { ballY = 0.91f; ballVy = -kotlin.math.abs(ballVy) * 0.85f }

        // Goal check (Y between 0.34 and 0.66)
        val inGoalMouth = ballY in 0.34f..0.66f
        if (ballX < 0.04f) {
            if (inGoalMouth) {
                team1Score++
                setups.forEachIndexed { idx, s -> if (s.footballTeam == 1) players[idx].personalGoals++ }
                bannerMessage = if (lang == Language.AR) "هدف! يا خويا GOOOAL!" else "GOOOAL! BLANCOS!"
                goalPauseTimer = 1.6f
                audio.playGoal()
            } else {
                ballX = 0.04f
                ballVx = kotlin.math.abs(ballVx) * 0.85f
            }
        } else if (ballX > 0.96f) {
            if (inGoalMouth) {
                team0Score++
                setups.forEachIndexed { idx, s -> if (s.footballTeam == 0) players[idx].personalGoals++ }
                bannerMessage = if (lang == Language.AR) "هدف عالمي! GOOOAL!" else "GOOOAL! BLAUGRANA!"
                goalPauseTimer = 1.6f
                audio.playGoal()
            } else {
                ballX = 0.96f
                ballVx = -kotlin.math.abs(ballVx) * 0.85f
            }
        }
    }

    private fun checkKeeperBounce(kx: Float, ky: Float) {
        val dx = ballX - kx
        val dy = ballY - ky
        val d = hypot(dx, dy)
        if (d < 0.055f && d > 0.0001f) {
            val nx = dx / d
            val ny = dy / d
            ballX = kx + nx * 0.06f
            ballY = ky + ny * 0.06f
            ballVx = nx * 0.65f
            ballVy = ny * 0.65f
        }
    }

    private fun computeBotInput(idx: Int, team: Int): PlayerInput {
        val p = players[idx]
        val targetGoalX = if (team == 0) 0.98f else 0.02f
        val attackOffsetX = if (team == 0) -0.04f else 0.04f
        val tx = ballX + attackOffsetX
        val ty = ballY
        val dx = tx - p.x
        val dy = ty - p.y
        val d = hypot(dx, dy).coerceAtLeast(0.001f)
        val closeToBall = hypot(ballX - p.x, ballY - p.y) < 0.10f
        val facingGoal = (team == 0 && ballX > p.x) || (team == 1 && ballX < p.x)
        return PlayerInput(
            moveX = (dx / d).coerceIn(-1f, 1f),
            moveY = (dy / d).coerceIn(-1f, 1f),
            actionJustPressed = closeToBall && facingGoal && p.dashCooldown <= 0f
        )
    }

    private fun resetPositions() {
        ballX = 0.5f; ballY = 0.5f; ballVx = 0f; ballVy = 0f
        players.forEachIndexed { i, p ->
            val team = setups[i].footballTeam
            p.x = if (team == 0) 0.28f else 0.72f
            p.y = if (i < 2) 0.36f else 0.64f
            p.vx = 0f; p.vy = 0f
        }
    }

    override fun draw(scope: DrawScope, setups: List<PlayerSetup>, lang: Language) = with(scope) {
        val w = size.width
        val h = size.height

        // Stadium turf stripes
        val stripeCount = 8
        val sw = w / stripeCount
        for (s in 0 until stripeCount) {
            drawRect(
                color = if (s % 2 == 0) Color(0xFF147A3D) else Color(0xFF1B8F48),
                topLeft = Offset(s * sw, 0f),
                size = Size(sw + 1f, h)
            )
        }

        // Pitch lines
        val padX = w * 0.04f
        val padY = h * 0.08f
        drawRect(
            color = Color.White.copy(alpha = 0.75f),
            topLeft = Offset(padX, padY),
            size = Size(w - padX * 2, h - padY * 2),
            style = Stroke(width = 3f)
        )
        drawLine(Color.White.copy(alpha = 0.75f), Offset(w / 2f, padY), Offset(w / 2f, h - padY), strokeWidth = 3f)
        drawCircle(Color.White.copy(alpha = 0.75f), radius = h * 0.16f, center = Offset(w / 2f, h / 2f), style = Stroke(width = 3f))

        // Cheering Algerian stands top & bottom
        for (k in 0..15) {
            val cx = w * (0.06f + k * 0.06f)
            val bob = sin(animTime * 6f + k) * 3f
            val col = when (k % 3) {
                0 -> DzEmerald
                1 -> Color.White
                else -> DzCrimson
            }
            drawCircle(col, radius = 6f, center = Offset(cx, h * 0.04f + bob))
            drawCircle(col, radius = 6f, center = Offset(cx, h * 0.96f - bob))
        }

        // Goals (Left defended by Blaugrana, Right defended by Blancos)
        val goalTop = h * 0.34f
        val goalH = h * 0.32f
        drawRoundRect(
            color = BlaugranaBlue.copy(alpha = 0.45f),
            topLeft = Offset(0f, goalTop),
            size = Size(padX, goalH),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = BlaugranaRed,
            topLeft = Offset(0f, goalTop),
            size = Size(padX, goalH),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 4f)
        )

        drawRoundRect(
            color = BlancosWhite.copy(alpha = 0.45f),
            topLeft = Offset(w - padX, goalTop),
            size = Size(padX, goalH),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = BlancosGold,
            topLeft = Offset(w - padX, goalTop),
            size = Size(padX, goalH),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 4f)
        )

        // Goalkeepers
        drawCircle(BlaugranaRed, radius = h * 0.042f, center = Offset(w * 0.06f, keeperLeftY * h))
        drawCircle(Color.White, radius = h * 0.042f, center = Offset(w * 0.06f, keeperLeftY * h), style = Stroke(3f))
        drawCircle(BlancosGold, radius = h * 0.042f, center = Offset(w * 0.94f, keeperRightY * h))
        drawCircle(Color.Black, radius = h * 0.042f, center = Offset(w * 0.94f, keeperRightY * h), style = Stroke(3f))

        // Scoreboard overlay top-center
        drawRoundRect(
            color = Color(0xFF0F172A).copy(alpha = 0.85f),
            topLeft = Offset(w * 0.38f, h * 0.02f),
            size = Size(w * 0.24f, h * 0.09f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        drawCircle(BlaugranaBlue, radius = 9f, center = Offset(w * 0.42f, h * 0.065f))
        drawCircle(BlancosWhite, radius = 9f, center = Offset(w * 0.58f, h * 0.065f))

        // Players with team jersey ring
        players.forEachIndexed { idx, body ->
            val teamCol = if (setups[idx].footballTeam == 0) BlaugranaRed else BlancosGold
            drawCartoonCharacter(
                center = Offset(body.x * w, body.y * h),
                radius = h * 0.062f,
                setup = setups[idx],
                animTime = animTime,
                isMoving = hypot(body.vx, body.vy) > 0.05f,
                facingAngleRad = body.facing,
                highlightRingColor = setups[idx].color
            )
            // Team badge dot above head
            drawCircle(teamCol, radius = 5f, center = Offset(body.x * w, body.y * h - h * 0.085f))
        }

        // Football
        val bx = ballX * w
        val by = ballY * h
        val br = h * 0.036f
        drawCircle(Color.Black.copy(alpha = 0.25f), radius = br, center = Offset(bx + 3f, by + 5f))
        drawCircle(Color.White, radius = br, center = Offset(bx, by))
        drawCircle(Color(0xFF111827), radius = br * 0.42f, center = Offset(bx, by))
        drawCircle(Color.Black, radius = br, center = Offset(bx, by), style = Stroke(width = 2.5f))
    }

    override fun getScores(): List<Int> {
        return setups.mapIndexed { idx, s ->
            val teamScore = if (s.footballTeam == 0) team0Score else team1Score
            teamScore * 10 + players[idx].personalGoals
        }
    }
}
