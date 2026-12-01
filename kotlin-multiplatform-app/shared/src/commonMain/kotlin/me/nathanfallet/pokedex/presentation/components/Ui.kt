package me.nathanfallet.pokedex.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import me.nathanfallet.pokedex.presentation.theme.PokedexTheme
import me.nathanfallet.pokedex.presentation.theme.Spacing

@Composable
fun PrimaryButton(title: String, onClick: () -> Unit) {
    val colors = PokedexTheme.colors
    Box(
        Modifier.clip(RoundedCornerShape(Spacing.buttonRadius)).background(colors.accent).clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(title, style = PokedexTheme.text(weight = FontWeight.SemiBold, color = colors.onAccent))
    }
}

@Composable
fun Loading() {
    CircularProgressIndicator(color = PokedexTheme.colors.accent)
}

@Composable
fun Centered(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
}

/** Horizontal bar filled up to [fraction] (0..1). */
@Composable
fun StatBar(fraction: Float, modifier: Modifier = Modifier) {
    val colors = PokedexTheme.colors
    Box(modifier.height(6.dp).clip(RoundedCornerShape(3.dp)).background(colors.track)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(fraction.coerceIn(0f, 1f)).clip(RoundedCornerShape(3.dp)).background(colors.accent))
    }
}
