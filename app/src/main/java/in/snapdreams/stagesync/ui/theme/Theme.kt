package `in`.snapdreams.stagesync.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary          = Gold,
    onPrimary        = White,
    primaryContainer = GoldLight,
    onPrimaryContainer = GoldDark,
    secondary        = Sapphire,
    onSecondary      = White,
    secondaryContainer = SapphireLight,
    tertiary         = Emerald,
    tertiaryContainer = EmeraldLight,
    background       = Canvas,
    onBackground     = Ink,
    surface          = White,
    onSurface        = Ink,
    surfaceVariant   = Rule2,
    onSurfaceVariant = Ink3,
    outline          = Rule,
    error            = Ruby,
    errorContainer   = RubyLight,
)

private val DarkColors = darkColorScheme(
    primary          = GoldDarkMode,
    onPrimary        = CanvasDark,
    primaryContainer = Color(0xFF1F1A0E),
    onPrimaryContainer = GoldDarkMode,
    secondary        = Color(0xFF4F8EF7),
    onSecondary      = CanvasDark,
    tertiary         = Color(0xFF10B981),
    background       = CanvasDark,
    onBackground     = InkDark,
    surface          = SurfaceDark,
    onSurface        = InkDark,
    surfaceVariant   = Rule2Dark,
    onSurfaceVariant = Ink2Dark,
    outline          = RuleDark,
    error            = Color(0xFFF87171),
    errorContainer   = Color(0xFF1F0808),
)

@Composable
fun StageSyncTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = StageSyncTypography,
        content = content
    )
}
