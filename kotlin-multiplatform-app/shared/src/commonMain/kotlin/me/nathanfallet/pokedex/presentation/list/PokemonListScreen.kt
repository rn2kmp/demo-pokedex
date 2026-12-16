package me.nathanfallet.pokedex.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import me.nathanfallet.pokedex.di.PokedexGraph
import me.nathanfallet.pokedex.domain.model.PokemonSummary
import me.nathanfallet.pokedex.presentation.components.Loading
import me.nathanfallet.pokedex.presentation.components.PrimaryButton
import me.nathanfallet.pokedex.presentation.format.capitalized
import me.nathanfallet.pokedex.presentation.theme.PokedexTheme
import me.nathanfallet.pokedex.presentation.theme.Spacing
import me.nathanfallet.pokedex.presentation.theme.TextSizes

private const val PREFETCH_DISTANCE = 5

@Composable
fun PokemonListScreen(
    onPokemonClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PokemonListViewModel = viewModel { PokemonListViewModel(PokedexGraph.getPokemonPage) },
) {
    PokedexTheme {
        val state by viewModel.state.collectAsStateWithLifecycle()
        val listState = rememberLazyListState()
        val nearEnd by remember {
            derivedStateOf {
                val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                last >= state.items.size - PREFETCH_DISTANCE
            }
        }
        LaunchedEffect(nearEnd, state.items.size) { if (nearEnd) viewModel.loadMore() }

        LazyColumn(
            state = listState,
            modifier = modifier.fillMaxSize().background(PokedexTheme.colors.background),
            contentPadding = PaddingValues(Spacing.screen),
            verticalArrangement = Arrangement.spacedBy(Spacing.gap),
        ) {
            items(state.items, key = { it.id }) { PokemonRow(it, onClick = { onPokemonClick(it.id) }) }
            item {
                Box(Modifier.fillMaxWidth().padding(Spacing.screen), contentAlignment = Alignment.Center) {
                    when {
                        state.error != null -> PrimaryButton("Retry: ${state.error}", viewModel::loadMore)
                        state.loading -> Loading()
                    }
                }
            }
        }
    }
}

@Composable
private fun PokemonRow(pokemon: PokemonSummary, onClick: () -> Unit) {
    val colors = PokedexTheme.colors
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(Spacing.radius)).background(colors.card).clickable(onClick = onClick)
            .padding(Spacing.cardPadding),
        horizontalArrangement = Arrangement.spacedBy(Spacing.cardGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(model = pokemon.imageUrl, contentDescription = pokemon.name, modifier = Modifier.size(64.dp))
        Column {
            Text("#${pokemon.id}", style = PokedexTheme.text(TextSizes.small, color = colors.secondary))
            Text(pokemon.name.capitalized(), style = PokedexTheme.text(TextSizes.name, FontWeight.SemiBold))
        }
    }
}
