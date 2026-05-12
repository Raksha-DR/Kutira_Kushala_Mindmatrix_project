package com.example.kutira_kushala.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = Forest90,
    onPrimary = Cream10,
    primaryContainer = Forest30,
    onPrimaryContainer = Forest90,
    secondary = Slate90,
    tertiary = Copper90,
    surface = AppSurfaceDark,
    surfaceVariant = AppSurfaceVariantDark,
    background = AppBackgroundDark,
    outline = AppOutlineDark,
)

private val LightColorScheme = lightColorScheme(
    primary = Forest40,
    onPrimary = AppSurfaceLight,
    primaryContainer = Forest90,
    onPrimaryContainer = Forest30,
    secondary = Slate40,
    tertiary = Copper40,
    surface = AppSurfaceLight,
    surfaceVariant = AppSurfaceVariantLight,
    background = AppBackgroundLight,
    outline = AppOutlineLight,
)

private val KutiraShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun Kutira_KushalaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = KutiraShapes,
        content = content,
    )
}
