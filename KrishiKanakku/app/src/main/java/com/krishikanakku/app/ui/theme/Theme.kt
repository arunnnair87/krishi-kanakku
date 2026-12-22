package com.krishikanakku.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = SageContainer,
    onPrimaryContainer = OnSageContainer,
    secondary = Saffron,
    onSecondary = Color.White,
    secondaryContainer = SaffronSoft,
    onSecondaryContainer = OnSaffronSoft,
    tertiary = CoffeeColor,
    onTertiary = Color.White,
    background = WarmCream,
    onBackground = TextPrimaryLight,
    surface = CardCream,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFF0ECE1),
    onSurfaceVariant = TextSecondaryLight,
    outline = SoftBorder,
    error = ErrorRed,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF0A2E14),
    primaryContainer = Color(0xFF1E4427),
    onPrimaryContainer = Color(0xFFD0F0D8),
    secondary = DarkSecondary,
    onSecondary = Color(0xFF422104),
    secondaryContainer = Color(0xFF5A310B),
    onSecondaryContainer = Color(0xFFFFDFC2),
    tertiary = Color(0xFFC8A193),
    onTertiary = Color(0xFF311B13),
    background = DarkBackground,
    onBackground = TextPrimaryDark,
    surface = DarkSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = Color(0xFF3C4A3F),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

@Composable
fun KrishiKanakkuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = KrishiTypography,
        content = content
    )
}
