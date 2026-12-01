package me.nathanfallet.pokedex.bridge

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.rn2kmp.annotations.ReactNativeComponent
import dev.rn2kmp.annotations.ReactNativeFunction
import me.nathanfallet.pokedex.di.PokedexGraph
import me.nathanfallet.pokedex.domain.model.PokemonDetail
import me.nathanfallet.pokedex.domain.model.PokemonPage
import me.nathanfallet.pokedex.presentation.detail.PokemonDetailScreen
import me.nathanfallet.pokedex.presentation.list.PokemonListScreen

/*
 * Everything exported to React Native lives here, so the domain, data and presentation layers
 * know nothing about rn2kmp. Domain models cross the bridge as plain objects.
 */

/** Lets an RN screen use Ktor (PokeKotlin) instead of axios. */
@ReactNativeFunction
suspend fun fetchPokemonPage(offset: Int, limit: Int): PokemonPage = PokedexGraph.getPokemonPage(offset, limit)

@ReactNativeFunction
suspend fun fetchPokemonDetail(id: Int): PokemonDetail = PokedexGraph.getPokemonDetail(id)

@ReactNativeComponent(name = "PokemonListScreen")
@Composable
fun ExportedPokemonListScreen(onPokemonClick: (Int) -> Unit, modifier: Modifier = Modifier) =
    PokemonListScreen(onPokemonClick, modifier)

// "id" would clash with the React Native view's own id prop.
@ReactNativeComponent(name = "PokemonDetailScreen")
@Composable
fun ExportedPokemonDetailScreen(pokemonId: Int, modifier: Modifier = Modifier) =
    PokemonDetailScreen(pokemonId, modifier)
