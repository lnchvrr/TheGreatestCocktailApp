package fr.isen.chevrier.thegreatestcocktailapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AccentPink,
    secondary = AccentYellow,
    background = Background,
    surface = Surface,
    surfaceVariant = SurfaceVariant,
    onPrimary = TextDark,
    onSecondary = TextDark,
    onBackground = TextLight,
    onSurface = TextDark,
    onSurfaceVariant = TextSecondary
)

private val LightColorScheme = lightColorScheme(
    primary = AccentPink,
    secondary = AccentYellow,
    background = Background,
    surface = Surface,
    surfaceVariant = SurfaceVariant,
    onPrimary = TextDark,
    onSecondary = TextDark,
    onBackground = TextLight,
    onSurface = TextDark,
    onSurfaceVariant = TextSecondary
)

@Composable
fun TheGreatestCocktailAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}