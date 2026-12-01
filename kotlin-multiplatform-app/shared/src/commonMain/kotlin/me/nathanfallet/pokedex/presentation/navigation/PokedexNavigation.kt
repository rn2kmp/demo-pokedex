package me.nathanfallet.pokedex.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import me.nathanfallet.pokedex.presentation.detail.PokemonDetailScreen
import me.nathanfallet.pokedex.presentation.list.PokemonListScreen
import me.nathanfallet.pokedex.presentation.theme.PokedexTheme
import me.nathanfallet.pokedex.presentation.theme.Spacing
import me.nathanfallet.pokedex.presentation.theme.TextSizes

sealed interface PokedexRoute : NavKey {
    @Serializable
    data object List : PokedexRoute

    @Serializable
    data class Detail(val pokemonId: Int) : PokedexRoute
}

// Needed on non-Android targets, where route types cannot be found by reflection.
private val navConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(PokedexRoute.List::class)
            subclass(PokedexRoute.Detail::class)
        }
    }
}

/**
 * The whole app, navigated with Navigation 3: used when running KMP on its own, with no React Native shell.
 * Each back stack entry gets its own ViewModel store, so ViewModels live and die with their screen.
 */
@Composable
fun PokedexNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(navConfiguration, PokedexRoute.List)
    val goBack: () -> Unit = { backStack.removeLastOrNull() }

    PokedexTheme {
        Column(modifier.fillMaxSize().background(PokedexTheme.colors.background).safeDrawingPadding()) {
            val current = backStack.lastOrNull()
            TopBar(
                title = if (current is PokedexRoute.Detail) "#${current.pokemonId}" else "Pokédex",
                onBack = if (backStack.size > 1) goBack else null,
            )
            NavDisplay(
                backStack = backStack,
                onBack = goBack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    entry<PokedexRoute.List> {
                        PokemonListScreen(onPokemonClick = { backStack.add(PokedexRoute.Detail(it)) })
                    }
                    entry<PokedexRoute.Detail> { PokemonDetailScreen(pokemonId = it.pokemonId) }
                },
            )
        }
    }
}

@Composable
private fun TopBar(title: String, onBack: (() -> Unit)?) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = Spacing.screen, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Text(
                "‹ Back",
                Modifier.clickable(onClick = onBack).padding(end = Spacing.screen),
                style = PokedexTheme.text(TextSizes.subtitle, color = PokedexTheme.colors.accent),
            )
        }
        Text(title, style = PokedexTheme.text(TextSizes.subtitle, FontWeight.SemiBold))
    }
}
