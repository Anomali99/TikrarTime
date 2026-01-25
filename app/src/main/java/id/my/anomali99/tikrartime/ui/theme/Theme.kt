package id.my.anomali99.tikrartime.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val GreenPrimary = Color(0xFF00695C)
val GreenSecondary = Color(0xFF004D40)
val GoldAccent = Color(0xFFFFD700)
val BackgroundLight = Color(0xFFF5F5F5)

val LegendaryPrimary = Color(0xFF1A237E)
val LegendarySecondary = Color(0xFF0D47A1)
val LegendaryBackground = Color(0xFF050510)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF80CBC4),
    secondary = Color(0xFF4DB6AC),
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onPrimary = Color(0xFF00332C),
    onSurface = Color(0xFFE0E0E0)
)

private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    secondary = GreenSecondary,
    background = BackgroundLight,
    surface = Color.White,
    onPrimary = Color.White,
    onSurface = Color(0xFF1C1B1F)
)

private val LegendaryColorScheme = darkColorScheme(
    primary = LegendaryPrimary,
    secondary = LegendarySecondary,
    tertiary = GoldAccent,
    background = LegendaryBackground,
    surface = Color(0xFF121225),
    onPrimary = Color.White,
    onSurface = GoldAccent
)

@Composable
fun TikrarTimeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useLegendaryTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        useLegendaryTheme -> LegendaryColorScheme
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme && !useLegendaryTheme
        }
    }

    MaterialTheme(colorScheme = colorScheme, content = content)
}