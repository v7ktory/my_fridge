package com.example.testing.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = SeedGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDF4E5),
    onPrimaryContainer = Color(0xFF0E2819),
    secondary = SeedBlue,
    secondaryContainer = Color(0xFFE0EEF6),
    tertiary = SeedAmber,
    tertiaryContainer = Color(0xFFFFECB8),
    errorContainer = Color(0xFFFFDAD6),
    background = Color(0xFFF4F8F6),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE8EFEC),
    outlineVariant = Color(0xFFC9D8D1)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9FD7B3),
    primaryContainer = Color(0xFF1F5238),
    secondary = Color(0xFFA7CEE2),
    secondaryContainer = Color(0xFF244E67),
    tertiary = Color(0xFFE1C36F),
    tertiaryContainer = Color(0xFF604B16),
    errorContainer = Color(0xFF8C1D18),
    background = DarkBackground,
    surface = Color(0xFF171D19),
    surfaceVariant = Color(0xFF25312B),
    outlineVariant = Color(0xFF45544D)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun FridgeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colors,
        typography = androidx.compose.material3.Typography(),
        shapes = AppShapes,
        content = content
    )
}
