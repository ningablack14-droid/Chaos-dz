package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ChaosDarkColorScheme = darkColorScheme(
    primary = DzEmeraldBright,
    onPrimary = Color.White,
    primaryContainer = DzEmeraldDeep,
    onPrimaryContainer = Color(0xFFD5FFE4),
    secondary = DzGold,
    onSecondary = Color(0xFF211700),
    secondaryContainer = Color(0xFF4F3800),
    onSecondaryContainer = DzGoldBright,
    tertiary = DzCrimsonBright,
    onTertiary = Color.White,
    background = NightAlgiers,
    onBackground = Color(0xFFF5F7FA),
    surface = NightCard,
    onSurface = Color(0xFFF5F7FA),
    surfaceVariant = NightCardAlt,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF3E506B)
)

private val ChaosLightColorScheme = lightColorScheme(
    primary = DzEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8F7DC),
    onPrimaryContainer = DzEmeraldDeep,
    secondary = DzGold,
    onSecondary = Color(0xFF211700),
    secondaryContainer = Color(0xFFFFECB3),
    onSecondaryContainer = Color(0xFF332400),
    tertiary = DzCrimson,
    onTertiary = Color.White,
    background = CasbahCream,
    onBackground = NightAlgiers,
    surface = CasbahSurface,
    onSurface = NightAlgiers,
    surfaceVariant = CasbahSurfaceVariant,
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFD6CBB8)
)

val ChaosShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ChaosDzTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ChaosDarkColorScheme else ChaosLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = ChaosShapes,
        content = content
    )
}
