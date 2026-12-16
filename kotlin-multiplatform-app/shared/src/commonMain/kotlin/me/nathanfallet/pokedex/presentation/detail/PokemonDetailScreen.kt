package me.nathanfallet.pokedex.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import me.nathanfallet.pokedex.di.PokedexGraph
import me.nathanfallet.pokedex.domain.model.PokemonDetail
import me.nathanfallet.pokedex.presentation.components.Centered
import me.nathanfallet.pokedex.presentation.components.Loading
import me.nathanfallet.pokedex.presentation.components.PrimaryButton
import me.nathanfallet.pokedex.presentation.components.StatBar
import me.nathanfallet.pokedex.presentation.format.capitalized
import me.nathanfallet.pokedex.presentation.format.tenths
import me.nathanfallet.pokedex.presentation.theme.PokedexTheme
import me.nathanfallet.pokedex.presentation.theme.Spacing
import me.nathanfallet.pokedex.presentation.theme.TextSizes

private const val MAX_BASE_STAT = 200f

@Composable
fun PokemonDetailScreen(
    pokemonId: Int,
    modifier: Modifier = Modifier,
    // Keyed by id: the store may be shared (e.g. the host activity), one instance per Pokémon.
    viewModel: PokemonDetailViewModel = viewModel(key = "pokemon-$pokemonId") {
        PokemonDetailViewModel(pokemonId, PokedexGraph.getPokemonDetail)
    },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PokedexTheme {
        Box(modifier.fillMaxSize().background(PokedexTheme.colors.background)) {
            val current = state
            when {
                current.error != null -> Centered { PrimaryButton("Retry: ${current.error}", viewModel::load) }
                current.pokemon != null -> PokemonDetailContent(current.pokemon)
                else -> Centered { Loading() }
            }
        }
    }
}

@Composable
private fun PokemonDetailContent(pokemon: PokemonDetail) {
    val body = PokedexTheme.text()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Spacing.screen),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.gap),
    ) {
        AsyncImage(model = pokemon.imageUrl, contentDescription = pokemon.name, modifier = Modifier.size(220.dp))
        Text("#${pokemon.id} ${pokemon.name.capitalized()}", style = PokedexTheme.text(TextSizes.title, FontWeight.Bold))
        Text(pokemon.types.joinToString(" / "), style = PokedexTheme.text(TextSizes.subtitle, FontWeight.Medium))
        Text("Height: ${pokemon.height.tenths()} m · Weight: ${pokemon.weight.tenths()} kg", style = body)
        Text("Abilities: ${pokemon.abilities.joinToString(", ")}", style = body)
        Column(Modifier.fillMaxWidth().padding(top = Spacing.gap), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            pokemon.stats.forEach { stat ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stat.name, Modifier.width(130.dp), style = body)
                    Text(stat.value.toString(), Modifier.width(36.dp), style = body)
                    StatBar(stat.value / MAX_BASE_STAT, Modifier.weight(1f))
                }
            }
        }
    }
}
