package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.ChaosCatalog
import com.example.model.PlayerSetup
import com.example.ui.theme.DzCrimson
import com.example.ui.theme.DzEmerald
import com.example.ui.theme.DzGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws an expressive, 3D-shaded cartoon Algerian character on any Compose Canvas!
 * Supports outfits (National Jersey, Burnous, Kachabia, Karakou, Kabyle, Blouza, Trap Jacket),
 * hats (Chachia, Cap, Turban, Fez, Crown, Chef, Beanie), glasses, and dance/action poses.
 */
fun DrawScope.drawCartoonCharacter(
    center: Offset,
    radius: Float,
    setup: PlayerSetup,
    animTime: Float = 0f,
    isMoving: Boolean = false,
    isDancing: Boolean = false,
    isFalling: Boolean = false,
    facingAngleRad: Float = 0f,
    highlightRingColor: Color? = setup.color
) {
    val charDef = ChaosCatalog.characters.firstOrNull { it.id == setup.characterId }
        ?: ChaosCatalog.characters.first()
    val outfit = ChaosCatalog.shopItems.firstOrNull { it.id == setup.outfitId }
    val hat = ChaosCatalog.shopItems.firstOrNull { it.id == setup.hatId }
    val glasses = ChaosCatalog.shopItems.firstOrNull { it.id == setup.glassesId }

    val bob = when {
        isDancing -> sin(animTime * 9f) * radius * 0.14f
        isMoving -> kotlin.math.abs(sin(animTime * 11f)) * radius * 0.10f
        else -> sin(animTime * 3.5f + setup.index) * radius * 0.05f
    }
    val tilt = when {
        isFalling -> animTime * 380f
        isDancing -> when (setup.danceId) {
            "dance_rai" -> sin(animTime * 7f) * 18f
            "dance_trap" -> sin(animTime * 12f) * 12f
            else -> sin(animTime * 8f) * 10f
        }
        isMoving -> sin(animTime * 11f) * 6f
        else -> 0f
    }
    val scale = if (isFalling) 0.65f else 1f
    val r = radius * scale
    val c = Offset(center.x, center.y - bob)

    // Ground shadow
    if (!isFalling) {
        drawOval(
            color = Color.Black.copy(alpha = 0.25f),
            topLeft = Offset(center.x - r * 0.78f, center.y + r * 0.68f),
            size = Size(r * 1.56f, r * 0.42f)
        )
    }

    // Player color ring
    if (highlightRingColor != null && !isFalling) {
        drawCircle(
            color = highlightRingColor.copy(alpha = 0.85f),
            radius = r * 0.96f,
            center = Offset(center.x, center.y + r * 0.48f),
            style = Stroke(width = r * 0.12f)
        )
    }

    rotate(degrees = tilt, pivot = c) {
        val outfitPrimary = outfit?.primaryColor ?: DzEmerald
        val outfitSecondary = outfit?.secondaryColor ?: Color.White
        val outfitStyle = outfit?.styleCode ?: 0

        // Legs
        val legSwing = if (isMoving || isDancing) sin(animTime * 11f) * r * 0.18f else 0f
        drawLine(
            color = Color(0xFF1F2937),
            start = Offset(c.x - r * 0.22f, c.y + r * 0.42f),
            end = Offset(c.x - r * 0.24f, c.y + r * 0.78f + legSwing),
            strokeWidth = r * 0.18f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF1F2937),
            start = Offset(c.x + r * 0.22f, c.y + r * 0.42f),
            end = Offset(c.x + r * 0.24f, c.y + r * 0.78f - legSwing),
            strokeWidth = r * 0.18f,
            cap = StrokeCap.Round
        )

        // Torso / Algerian Outfit
        val torsoTop = c.y - r * 0.02f
        val torsoW = if (outfitStyle == 3 || outfitStyle == 4) r * 1.08f else r * 0.86f
        val torsoH = r * 0.62f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(outfitPrimary, outfitPrimary.copy(alpha = 0.82f))),
            topLeft = Offset(c.x - torsoW / 2f, torsoTop),
            size = Size(torsoW, torsoH),
            cornerRadius = CornerRadius(r * 0.28f, r * 0.28f)
        )
        // Outfit trim / emblem
        when (outfitStyle) {
            0 -> { // DZ National Jersey stripe + crescent hint
                drawRect(
                    color = outfitSecondary,
                    topLeft = Offset(c.x - torsoW * 0.16f, torsoTop),
                    size = Size(torsoW * 0.32f, torsoH)
                )
                drawCircle(color = DzCrimson, radius = r * 0.08f, center = Offset(c.x, torsoTop + torsoH * 0.45f))
            }
            3, 4, 5, 6, 7 -> { // Traditional gold embroidery lines
                drawLine(
                    color = outfitSecondary,
                    start = Offset(c.x, torsoTop + r * 0.05f),
                    end = Offset(c.x, torsoTop + torsoH - r * 0.06f),
                    strokeWidth = r * 0.08f,
                    cap = StrokeCap.Round
                )
            }
            else -> {
                drawRoundRect(
                    color = outfitSecondary.copy(alpha = 0.85f),
                    topLeft = Offset(c.x - torsoW * 0.28f, torsoTop + torsoH * 0.28f),
                    size = Size(torsoW * 0.56f, torsoH * 0.16f),
                    cornerRadius = CornerRadius(r * 0.05f, r * 0.05f)
                )
            }
        }
        // Outline
        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(c.x - torsoW / 2f, torsoTop),
            size = Size(torsoW, torsoH),
            cornerRadius = CornerRadius(r * 0.28f, r * 0.28f),
            style = Stroke(width = r * 0.06f)
        )

        // Arms
        val armRaise = if (isDancing) sin(animTime * 10f) * r * 0.35f else 0f
        drawLine(
            color = charDef.skinColor,
            start = Offset(c.x - torsoW * 0.46f, torsoTop + r * 0.14f),
            end = Offset(c.x - torsoW * 0.68f, torsoTop + r * 0.36f - armRaise),
            strokeWidth = r * 0.15f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = charDef.skinColor,
            start = Offset(c.x + torsoW * 0.46f, torsoTop + r * 0.14f),
            end = Offset(c.x + torsoW * 0.68f, torsoTop + r * 0.36f + armRaise),
            strokeWidth = r * 0.15f,
            cap = StrokeCap.Round
        )

        // Head
        val headCenter = Offset(c.x, c.y - r * 0.36f)
        val headR = r * 0.44f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(charDef.skinColor, charDef.skinColor.copy(alpha = 0.86f)),
                center = Offset(headCenter.x - headR * 0.2f, headCenter.y - headR * 0.2f),
                radius = headR * 1.4f
            ),
            radius = headR,
            center = headCenter
        )
        drawCircle(
            color = Color(0xFF0F172A),
            radius = headR,
            center = headCenter,
            style = Stroke(width = r * 0.055f)
        )

        // Hair
        if (charDef.hairStyle > 0) {
            val hairPath = Path().apply {
                moveTo(headCenter.x - headR * 0.92f, headCenter.y - headR * 0.15f)
                cubicTo(
                    headCenter.x - headR * 0.8f, headCenter.y - headR * 1.28f,
                    headCenter.x + headR * 0.8f, headCenter.y - headR * 1.28f,
                    headCenter.x + headR * 0.92f, headCenter.y - headR * 0.15f
                )
                close()
            }
            drawPath(hairPath, color = charDef.hairColor)
        }

        // Eyes looking slightly toward facingAngleRad
        val lookX = cos(facingAngleRad.toDouble()).toFloat() * headR * 0.10f
        val eyeY = headCenter.y - headR * 0.04f
        drawCircle(Color.White, radius = headR * 0.19f, center = Offset(headCenter.x - headR * 0.32f + lookX, eyeY))
        drawCircle(Color.White, radius = headR * 0.19f, center = Offset(headCenter.x + headR * 0.32f + lookX, eyeY))
        drawCircle(Color(0xFF0F172A), radius = headR * 0.10f, center = Offset(headCenter.x - headR * 0.30f + lookX * 1.4f, eyeY))
        drawCircle(Color(0xFF0F172A), radius = headR * 0.10f, center = Offset(headCenter.x + headR * 0.34f + lookX * 1.4f, eyeY))

        // Big cartoon smile
        drawArc(
            color = Color(0xFF0F172A),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(headCenter.x - headR * 0.32f, headCenter.y + headR * 0.12f),
            size = Size(headR * 0.64f, headR * 0.36f),
            style = Stroke(width = r * 0.05f, cap = StrokeCap.Round)
        )

        // Glasses
        val glassStyle = glasses?.styleCode ?: 0
        if (glassStyle > 0) {
            val gCol = glasses?.primaryColor ?: DzCrimson
            drawRoundRect(
                color = gCol,
                topLeft = Offset(headCenter.x - headR * 0.65f, eyeY - headR * 0.18f),
                size = Size(headR * 0.52f, headR * 0.34f),
                cornerRadius = CornerRadius(headR * 0.12f, headR * 0.12f)
            )
            drawRoundRect(
                color = gCol,
                topLeft = Offset(headCenter.x + headR * 0.13f, eyeY - headR * 0.18f),
                size = Size(headR * 0.52f, headR * 0.34f),
                cornerRadius = CornerRadius(headR * 0.12f, headR * 0.12f)
            )
            drawLine(
                color = Color.Black,
                start = Offset(headCenter.x - headR * 0.13f, eyeY),
                end = Offset(headCenter.x + headR * 0.13f, eyeY),
                strokeWidth = r * 0.05f
            )
        }

        // Hat
        val hatStyle = hat?.styleCode ?: 0
        val hatColor = hat?.primaryColor ?: DzCrimson
        val hatTrim = hat?.secondaryColor ?: DzGold
        when (hatStyle) {
            1, 4 -> { // Chachia / Fez
                drawRoundRect(
                    color = hatColor,
                    topLeft = Offset(headCenter.x - headR * 0.62f, headCenter.y - headR * 1.15f),
                    size = Size(headR * 1.24f, headR * 0.52f),
                    cornerRadius = CornerRadius(headR * 0.2f, headR * 0.2f)
                )
                drawLine(
                    color = hatTrim,
                    start = Offset(headCenter.x + headR * 0.25f, headCenter.y - headR * 1.10f),
                    end = Offset(headCenter.x + headR * 0.45f, headCenter.y - headR * 0.72f),
                    strokeWidth = r * 0.06f,
                    cap = StrokeCap.Round
                )
            }
            2 -> { // Street Cap DZ
                drawArc(
                    color = hatColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(headCenter.x - headR * 0.85f, headCenter.y - headR * 1.2f),
                    size = Size(headR * 1.7f, headR * 0.9f)
                )
                drawRoundRect(
                    color = hatTrim,
                    topLeft = Offset(headCenter.x - headR * 0.2f, headCenter.y - headR * 0.78f),
                    size = Size(headR * 1.18f, headR * 0.18f),
                    cornerRadius = CornerRadius(headR * 0.09f, headR * 0.09f)
                )
            }
            3 -> { // Sahara Turban
                drawRoundRect(
                    color = hatColor,
                    topLeft = Offset(headCenter.x - headR * 0.96f, headCenter.y - headR * 1.18f),
                    size = Size(headR * 1.92f, headR * 0.68f),
                    cornerRadius = CornerRadius(headR * 0.34f, headR * 0.34f)
                )
                drawCircle(color = hatTrim, radius = headR * 0.14f, center = Offset(headCenter.x, headCenter.y - headR * 0.86f))
            }
            9 -> { // Champion Crown
                val crown = Path().apply {
                    moveTo(headCenter.x - headR * 0.6f, headCenter.y - headR * 0.72f)
                    lineTo(headCenter.x - headR * 0.7f, headCenter.y - headR * 1.32f)
                    lineTo(headCenter.x - headR * 0.25f, headCenter.y - headR * 1.0f)
                    lineTo(headCenter.x, headCenter.y - headR * 1.42f)
                    lineTo(headCenter.x + headR * 0.25f, headCenter.y - headR * 1.0f)
                    lineTo(headCenter.x + headR * 0.7f, headCenter.y - headR * 1.32f)
                    lineTo(headCenter.x + headR * 0.6f, headCenter.y - headR * 0.72f)
                    close()
                }
                drawPath(crown, color = DzGold)
                drawPath(crown, color = Color(0xFF0F172A), style = Stroke(width = r * 0.04f))
            }
            in 5..8 -> { // Beanie / Chef / Headband / Scarf
                drawRoundRect(
                    color = hatColor,
                    topLeft = Offset(headCenter.x - headR * 0.78f, headCenter.y - headR * 1.15f),
                    size = Size(headR * 1.56f, headR * 0.45f),
                    cornerRadius = CornerRadius(headR * 0.24f, headR * 0.24f)
                )
            }
        }
    }
}

@Composable
fun CharacterAvatarCanvas(
    setup: PlayerSetup,
    size: Dp = 80.dp,
    animTime: Float = 0f,
    isDancing: Boolean = true,
    showRing: Boolean = true,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        drawCartoonCharacter(
            center = Offset(this.size.width / 2f, this.size.height * 0.56f),
            radius = this.size.minDimension * 0.40f,
            setup = setup,
            animTime = animTime,
            isDancing = isDancing,
            highlightRingColor = if (showRing) setup.color else null
        )
    }
}

@Composable
fun AlgerianFlagBadge(modifier: Modifier = Modifier, width: Dp = 44.dp, height: Dp = 28.dp) {
    Canvas(modifier = modifier.size(width, height)) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(
            color = Color.White,
            size = Size(w, h),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
        drawRoundRect(
            color = DzEmerald,
            size = Size(w / 2f, h),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
        drawRect(color = DzEmerald, topLeft = Offset(w / 4f, 0f), size = Size(w / 4f, h))

        // Crescent
        val cx = w * 0.5f
        val cy = h * 0.5f
        val cr = h * 0.28f
        drawCircle(color = DzCrimson, radius = cr, center = Offset(cx, cy))
        drawCircle(color = Color.White, radius = cr * 0.78f, center = Offset(cx + cr * 0.28f, cy))
        drawCircle(color = DzEmerald, radius = cr * 0.78f, center = Offset(cx + cr * 0.28f, cy), alpha = 0f)
        // Re-overlay left green half slightly if needed or place star
        val starCenter = Offset(cx + cr * 0.42f, cy)
        val starPath = Path()
        val outerR = cr * 0.42f
        val innerR = cr * 0.18f
        for (i in 0 until 10) {
            val angle = -PI / 2 + i * PI / 5
            val rad = if (i % 2 == 0) outerR else innerR
            val px = starCenter.x + cos(angle).toFloat() * rad
            val py = starCenter.y + sin(angle).toFloat() * rad
            if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
        }
        starPath.close()
        drawPath(starPath, color = DzCrimson)
        drawRoundRect(
            color = Color.White.copy(alpha = 0.5f),
            size = Size(w, h),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/**
 * Draws traditional Algerian food cartoons (Mahajeb, Couscous, Bourek, Garantita, Chakhchoukha)
 */
fun DrawScope.drawAlgerianFood(type: Int, center: Offset, radius: Float) {
    when (type % 5) {
        0 -> { // Mahajeb (golden folded square flatbread with red harissa/tomato shine)
            drawRoundRect(
                color = Color(0xFFF4A261),
                topLeft = Offset(center.x - radius, center.y - radius * 0.75f),
                size = Size(radius * 2f, radius * 1.5f),
                cornerRadius = CornerRadius(radius * 0.25f, radius * 0.25f)
            )
            drawRoundRect(
                color = Color(0xFF9E2A2B),
                topLeft = Offset(center.x - radius * 0.6f, center.y - radius * 0.35f),
                size = Size(radius * 1.2f, radius * 0.7f),
                cornerRadius = CornerRadius(radius * 0.15f, radius * 0.15f),
                alpha = 0.45f
            )
            drawCircle(Color(0xFF7F4F24), radius = radius * 0.15f, center = Offset(center.x - radius * 0.3f, center.y))
        }
        1 -> { // Couscous bowl
            drawArc(
                color = Color(0xFF0096C7),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(center.x - radius, center.y - radius * 0.4f),
                size = Size(radius * 2f, radius * 1.4f)
            )
            drawCircle(Color(0xFFFFD166), radius = radius * 0.78f, center = Offset(center.x, center.y - radius * 0.15f))
            drawCircle(Color(0xFFEF476F), radius = radius * 0.22f, center = Offset(center.x - radius * 0.2f, center.y - radius * 0.25f))
            drawCircle(Color(0xFF06D6A0), radius = radius * 0.20f, center = Offset(center.x + radius * 0.25f, center.y - radius * 0.2f))
        }
        2 -> { // Bourek crispy roll
            rotate(degrees = -20f, pivot = center) {
                drawRoundRect(
                    color = Color(0xFFE09F3E),
                    topLeft = Offset(center.x - radius, center.y - radius * 0.42f),
                    size = Size(radius * 2f, radius * 0.84f),
                    cornerRadius = CornerRadius(radius * 0.4f, radius * 0.4f)
                )
                drawLine(
                    color = Color(0xFFFFF3B0),
                    start = Offset(center.x - radius * 0.6f, center.y),
                    end = Offset(center.x + radius * 0.6f, center.y),
                    strokeWidth = radius * 0.18f,
                    cap = StrokeCap.Round
                )
            }
        }
        3 -> { // Garantita (warm chickpea slice)
            drawRoundRect(
                color = Color(0xFFFFCA3A),
                topLeft = Offset(center.x - radius * 0.9f, center.y - radius * 0.7f),
                size = Size(radius * 1.8f, radius * 1.4f),
                cornerRadius = CornerRadius(radius * 0.2f, radius * 0.2f)
            )
            drawCircle(Color(0xFFB5651D), radius = radius * 0.25f, center = Offset(center.x + radius * 0.2f, center.y - radius * 0.1f))
        }
        else -> { // Chakhchoukha platter
            drawCircle(Color(0xFF8D5524), radius = radius, center = center)
            drawCircle(Color(0xFFE63946), radius = radius * 0.72f, center = center)
            drawCircle(Color(0xFFFFD166), radius = radius * 0.25f, center = Offset(center.x - radius * 0.25f, center.y))
            drawCircle(Color.White, radius = radius * 0.22f, center = Offset(center.x + radius * 0.25f, center.y - radius * 0.15f))
        }
    }
}
