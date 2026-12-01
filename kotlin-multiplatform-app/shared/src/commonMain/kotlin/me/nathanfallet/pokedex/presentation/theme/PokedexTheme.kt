package me.nathanfallet.pokedex.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Design tokens, mirrored 1:1 by src/theme.ts on the React Native side so that
 * RN and Compose screens look identical. Keep both files in sync.
 */
data class PokedexColors(
    val background: Color,
    val text: Color,
    val secondary: Color,
    val card: Color,
    val track: Color,
    val accent: Color = Color(0xFF208AEF),
    val onAccent: Color = Color.White,
)

private val LightColors = PokedexColors(
    background = Color(0xFFFFFFFF), text = Color(0xFF111111), secondary = Color(0xFF6B7280),
    card = Color(0xFFF2F4F7), track = Color(0xFFE3E6EA),
)
private val DarkColors = PokedexColors(
    background = Color(0xFF000000), text = Color(0xFFF5F5F5), secondary = Color(0xFF9CA3AF),
    card = Color(0xFF1C1C1E), track = Color(0xFF2C2C2E),
)

object Spacing {
    val screen = 16.dp
    val gap = 8.dp
    val cardPadding = 12.dp
    val cardGap = 12.dp
    val radius = 12.dp
    val buttonRadius = 10.dp
}

object TextSizes {
    val body = 14.sp
    val small = 12.sp
    val subtitle = 16.sp
    val name = 16.sp
    val title = 24.sp
}

private val LocalColors = staticCompositionLocalOf { LightColors }

object PokedexTheme {
    val colors: PokedexColors
        @Composable get() = LocalColors.current

    /** Text with the app's defaults: no extra letter spacing, color from the theme. */
    @Composable
    fun text(size: TextUnit = TextSizes.body, weight: FontWeight? = null, color: Color = colors.text) =
        TextStyle(fontSize = size, fontWeight = weight, color = color, letterSpacing = 0.sp)
}

@Composable
fun PokedexTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    val scheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    MaterialTheme(colorScheme = scheme.copy(primary = colors.accent, background = colors.background, surface = colors.background)) {
        CompositionLocalProvider(LocalColors provides colors, content = content)
    }
}
