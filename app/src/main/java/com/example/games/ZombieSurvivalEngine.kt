package com.example.games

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
import com.example.ui.theme.DzEmeraldBright
import com.example.ui.theme.DzGold
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class ZombieSurvivalEngine(
    private val setups: List<PlayerSetup>,
    private val lang: Language
) : MiniGameEngine {
    override val gameId = GameId.ZOMBIE_SURVIVAL
    override var timeRemaining = gameId.durationSec.toFloat()
    override var isFinished = false
    override var bannerMessage: String? = null

    private data class Survivor(
        var x: Float,
        var y: Float,
        var facing: Float = 0f,
        var dashTimer: Float = 0f,
        var dashCooldown: Float = 0f,
        var invulnTimer: Float = 1.0f,
        var moving: Boolean = false,
        var score: Int = 0
    )

    private data class GoofyZombie(var x: Float, var y: Float, var stunTimer: Float = 0f, var speed: Float)
    private data class LanternPickup(var x: Float, var y: Float, val isLantern: Boolean)

    private val survivors = listOf(
        Survivor(0.32f, 0.35f),
        Survivor(0.68f, 0.35f),
        Survivor(0.32f, 0.65f),
        Survivor(0.68f, 0.65f)
    )
    private val zombies = mutableListOf(
        GoofyZombie(0.10f, 0.12f, speed = 0.16f),
        GoofyZombie(0.90f, 0.12f, speed = 0.17f),
        GoofyZombie(0.10f, 0.88f, speed = 0.15f),
        GoofyZombie(0.90f, 0.88f, speed = 0.18f)
    )
    private val pickups = mutableListOf<LanternPickup>()
    private var animTime = 0f
    private var spawnTick = 0f

    init {
        repeat(6) { spawnPickup() }
    }

    private fun spawnPickup() {
        pickups.add(
            LanternPickup(
                x = Random.nextFloat() * 0.78f + 0.11f,
                y = Random.nextFloat() * 0.74f + 0.13f,
                isLantern = Random.nextFloat() < 0.30f
            )
        )
    }

    override fun update(dt: Float, inputs: List<PlayerInput>, audio: ChaosAudioEngine) {
        if (isFinished) return
        animTime += dt
        spawnTick += dt
        timeRemaining -= dt
        if (timeRemaining <= 0f) {
            timeRemaining = 0f
            isFinished = true
            audio.playVictory()
            return
        }

        while (pickups.size < 7) spawnPickup()
        if (spawnTick > 10f && zombies.size < 7) {
            spawnTick = 0f
            zombies.add(GoofyZombie(if (Random.nextBoolean()) 0.06f else 0.94f, Random.nextFloat() * 0.8f + 0.1f, speed = 0.18f))
        }

        for (i in 0..3) {
            val s = survivors[i]
            if (s.invulnTimer > 0f) s.invulnTimer -= dt
            if (s.dashCooldown > 0f) s.dashCooldown -= dt
            if (s.dashTimer > 0f) s.dashTimer -= dt

            val input = if (setups[i].isHuman) inputs[i] else botInput(i)
            if (input.actionJustPressed && s.dashCooldown <= 0f) {
                s.dashTimer = 0.25f
                s.dashCooldown = 1.0f
                audio.playBeep(true)
                // Stun nearby zombies with cartoon zap
                zombies.forEach { z ->
                    if (hypot(z.x - s.x, z.y - s.y) < 0.16f && z.stunTimer <= 0f) {
                        z.stunTimer = 2.0f
                        s.score += 20
                    }
                }
            }

            val mag = hypot(input.moveX, input.moveY)
            if (mag > 0.08f) {
                val nx = input.moveX / mag.coerceAtLeast(1f)
                val ny = input.moveY / mag.coerceAtLeast(1f)
                val spd = if (s.dashTimer > 0f) 0.56f else 0.34f
                s.x = (s.x + nx * spd * dt).coerceIn(0.06f, 0.94f)
                s.y = (s.y + ny * spd * dt).coerceIn(0.09f, 0.91f)
                s.facing = atan2(ny, nx)
                s.moving = true
            } else {
                s.moving = false
            }

            // Pickups
            val pIter = pickups.iterator()
            while (pIter.hasNext()) {
                val p = pIter.next()
                if (hypot(s.x - p.x, s.y - p.y) < 0.06f) {
                    if (p.isLantern) {
                        s.score += 35
                        zombies.forEach { if (hypot(it.x - s.x, it.y - s.y) < 0.28f) it.stunTimer = 2.5f }
                        bannerMessage = if (lang == Language.AR) "فانوس القصبة! +35" else "LANTERN FLASH! +35"
                    } else {
                        s.score += 15
                    }
                    pIter.remove()
                    audio.playCoin()
                    break
                }
            }
        }

        // Update goofy zombies chasing nearest survivor
        zombies.forEach { z ->
            if (z.stunTimer > 0f) {
                z.stunTimer -= dt
                return@forEach
            }
            val target = survivors.minByOrNull { hypot(it.x - z.x, it.y - z.y) } ?: return@forEach
            val dx = target.x - z.x
            val dy = target.y - z.y
            val d = hypot(dx, dy).coerceAtLeast(0.001f)
            z.x += (dx / d) * z.speed * dt
            z.y += (dy / d) * z.speed * dt

            survivors.forEach { s ->
                if (s.invulnTimer <= 0f && hypot(s.x - z.x, s.y - z.y) < 0.06f) {
                    s.invulnTimer = 1.6f
                    s.score = (s.score - 15).coerceAtLeast(0)
                    audio.playFall()
                }
            }
        }
    }

    private fun botInput(i: Int): PlayerInput {
        val s = survivors[i]
        val danger = zombies.filter { it.stunTimer <= 0f }.minByOrNull { hypot(it.x - s.x, it.y - s.y) }
        if (danger != null && hypot(danger.x - s.x, danger.y - s.y) < 0.16f) {
            val dx = s.x - danger.x; val dy = s.y - danger.y
            val d = hypot(dx, dy).coerceAtLeast(0.001f)
            return PlayerInput(dx / d, dy / d, actionJustPressed = s.dashCooldown <= 0f)
        }
        val pick = pickups.minByOrNull { hypot(it.x - s.x, it.y - s.y) } ?: return PlayerInput()
        val dx = pick.x - s.x; val dy = pick.y - s.y
        val d = hypot(dx, dy).coerceAtLeast(0.001f)
        return PlayerInput(dx / d, dy / d)
    }

    override fun draw(scope: DrawScope, setups: List<PlayerSetup>, lang: Language) = with(scope) {
        val w = size.width
        val h = size.height
        // Spooky cartoon Bab El Oued night street
        drawRect(Brush.verticalGradient(listOf(Color(0xFF0D1B2A), Color(0xFF1B263B))))

        // Pickups
        pickups.forEach { p ->
            val pos = Offset(p.x * w, p.y * h)
            if (p.isLantern) {
                drawCircle(DzGold.copy(alpha = 0.25f), radius = h * 0.07f, center = pos)
                drawCircle(Color(0xFFFF9F1C), radius = h * 0.032f, center = pos)
            } else {
                drawCircle(DzGold, radius = h * 0.025f, center = pos)
                drawCircle(Color.White, radius = h * 0.01f, center = pos)
            }
        }

        // Goofy Cartoon Zombies (family-friendly!)
        zombies.forEach { z ->
            val pos = Offset(z.x * w, z.y * h)
            val r = h * 0.048f
            val alpha = if (z.stunTimer > 0f) 0.45f else 1f
            drawCircle(Color(0xFF52B788).copy(alpha = alpha), radius = r, center = pos)
            drawCircle(Color(0xFF1B4332), radius = r, center = pos, style = Stroke(3f))
            // Goofy big eyes
            drawCircle(Color.White, radius = r * 0.26f, center = Offset(pos.x - r * 0.3f, pos.y - r * 0.15f))
            drawCircle(Color.White, radius = r * 0.20f, center = Offset(pos.x + r * 0.3f, pos.y - r * 0.1f))
            drawCircle(Color.Black, radius = r * 0.11f, center = Offset(pos.x - r * 0.28f, pos.y - r * 0.15f))
            drawCircle(Color.Black, radius = r * 0.09f, center = Offset(pos.x + r * 0.32f, pos.y - r * 0.1f))
            if (z.stunTimer > 0f) {
                drawCircle(DzGold, radius = 5f, center = Offset(pos.x + sin(animTime * 10f) * r, pos.y - r * 1.1f))
            }
        }

        // Survivors
        survivors.forEachIndexed { idx, s ->
            drawCartoonCharacter(
                center = Offset(s.x * w, s.y * h),
                radius = h * 0.058f,
                setup = setups[idx],
                animTime = animTime,
                isMoving = s.moving,
                facingAngleRad = s.facing,
                highlightRingColor = if (s.invulnTimer > 0f) DzEmeraldBright else setups[idx].color
            )
        }
    }

    override fun getScores(): List<Int> = survivors.map { it.score }
}
