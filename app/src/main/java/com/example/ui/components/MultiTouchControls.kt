package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.games.PlayerInput
import com.example.model.PlayerSetup
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Mutable multi-touch state bridge read at 60fps by the game loop without triggering Compose recomposition.
 */
class MultiTouchBridge {
    val inputs = Array(4) { PlayerInput() }
    private val pendingActionPulse = BooleanArray(4)
    private val pendingDirTap = IntArray(4) { -1 }

    fun setJoystick(playerIdx: Int, x: Float, y: Float) {
        val cur = inputs[playerIdx]
        inputs[playerIdx] = cur.copy(moveX = x, moveY = y)
    }

    fun triggerDirTap(playerIdx: Int, dir: Int) {
        pendingDirTap[playerIdx] = dir
    }

    fun setActionHeld(playerIdx: Int, held: Boolean, justPressed: Boolean) {
        val cur = inputs[playerIdx]
        if (justPressed) pendingActionPulse[playerIdx] = true
        inputs[playerIdx] = cur.copy(actionHeld = held)
    }

    fun consumeFrameInputs(): List<PlayerInput> {
        val list = List(4) { idx ->
            val cur = inputs[idx]
            val pulse = pendingActionPulse[idx]
            val dir = pendingDirTap[idx]
            pendingActionPulse[idx] = false
            pendingDirTap[idx] = -1
            cur.copy(actionJustPressed = pulse, dirTap = dir)
        }
        return list
    }
}

/**
 * Ergonomic corner pad for a single player supporting simultaneous multi-touch across all 4 corners!
 * Tracks raw pointer positions inside its own bounds independently of other corners.
 */
@Composable
fun CornerPlayerPad(
    setup: PlayerSetup,
    score: Int,
    actionLabel: String,
    isTopCorner: Boolean,
    bridge: MultiTouchBridge,
    modifier: Modifier = Modifier
) {
    val pIdx = setup.index
    val pColor = setup.color

    if (!setup.isHuman) {
        // Compact AI Bot badge
        Surface(
            color = Color(0xFF152238).copy(alpha = 0.88f),
            shape = RoundedCornerShape(16.dp),
            modifier = modifier
                .border(1.5.dp, pColor.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                .padding(8.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "BOT • ${setup.name.take(7)}",
                    style = MaterialTheme.typography.labelLarge.copy(color = pColor, fontSize = 11.sp),
                    maxLines = 1
                )
                Text(
                    text = "$score",
                    style = MaterialTheme.typography.headlineMedium.copy(color = Color.White, fontWeight = FontWeight.ExtraBold)
                )
            }
        }
        return
    }

    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }
    var actionDown by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF0F1B2D).copy(alpha = 0.86f))
            .border(1.5.dp, pColor.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (isTopCorner) Arrangement.Top else Arrangement.Bottom
    ) {
        // Header strip: Name + Live Score
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "P${pIdx + 1} ${setup.name.take(5)}",
                color = pColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Surface(color = pColor, shape = CircleShape) {
                Text(
                    text = "$score",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Multi-touch analog joystick + directional tap detection
            var lastTapDir by remember { mutableIntStateOf(-1) }
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .pointerInput(pIdx) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val active = event.changes.firstOrNull { it.pressed }
                                if (active != null) {
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val maxR = size.width * 0.42f
                                    val dx = active.position.x - cx
                                    val dy = active.position.y - cy
                                    val dist = hypot(dx, dy).coerceAtLeast(1f)
                                    val clamped = (dist / maxR).coerceIn(0f, 1f)
                                    val nx = (dx / dist) * clamped
                                    val ny = (dy / dist) * clamped
                                    knobX = nx
                                    knobY = ny
                                    bridge.setJoystick(pIdx, nx, ny)

                                    if (event.type == PointerEventType.Press && dist > maxR * 0.25f) {
                                        val dir = if (abs(dx) > abs(dy)) {
                                            if (dx < 0f) 0 else 2
                                        } else {
                                            if (dy < 0f) 1 else 3
                                        }
                                        if (dir != lastTapDir) {
                                            lastTapDir = dir
                                            bridge.triggerDirTap(pIdx, dir)
                                        }
                                    }
                                    active.consume()
                                } else {
                                    knobX = 0f
                                    knobY = 0f
                                    lastTapDir = -1
                                    bridge.setJoystick(pIdx, 0f, 0f)
                                }
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val baseR = size.minDimension * 0.46f
                    drawCircle(color = pColor.copy(alpha = 0.16f), radius = baseR, center = c)
                    drawCircle(color = pColor.copy(alpha = 0.55f), radius = baseR, center = c, style = Stroke(width = 2.dp.toPx()))
                    // Crosshair arrows hint
                    drawCircle(color = Color.White.copy(alpha = 0.25f), radius = 3.dp.toPx(), center = Offset(c.x - baseR * 0.65f, c.y))
                    drawCircle(color = Color.White.copy(alpha = 0.25f), radius = 3.dp.toPx(), center = Offset(c.x + baseR * 0.65f, c.y))
                    drawCircle(color = Color.White.copy(alpha = 0.25f), radius = 3.dp.toPx(), center = Offset(c.x, c.y - baseR * 0.65f))
                    drawCircle(color = Color.White.copy(alpha = 0.25f), radius = 3.dp.toPx(), center = Offset(c.x, c.y + baseR * 0.65f))
                    // Thumb knob
                    val knobCenter = Offset(c.x + knobX * baseR * 0.62f, c.y + knobY * baseR * 0.62f)
                    drawCircle(color = pColor, radius = baseR * 0.42f, center = knobCenter)
                    drawCircle(color = Color.White.copy(alpha = 0.7f), radius = baseR * 0.18f, center = knobCenter)
                }
            }

            Spacer(Modifier.width(4.dp))

            // Multi-touch Action Button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (actionDown) Color.White else pColor)
                    .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                    .pointerInput(pIdx) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val pressed = event.changes.any { it.pressed }
                                val justDown = pressed && !actionDown
                                actionDown = pressed
                                bridge.setActionHeld(pIdx, pressed, justDown)
                                event.changes.forEach { it.consume() }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    color = if (actionDown) pColor else Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
