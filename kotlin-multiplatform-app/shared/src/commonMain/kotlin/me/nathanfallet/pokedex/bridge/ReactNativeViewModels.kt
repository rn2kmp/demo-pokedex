package me.nathanfallet.pokedex.bridge

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.rn2kmp.annotations.ReactNativeClass
import dev.rn2kmp.annotations.ReactNativeFlow
import dev.rn2kmp.annotations.ReactNativeFunction
import kotlinx.coroutines.flow.StateFlow
import me.nathanfallet.pokedex.di.PokedexGraph
import me.nathanfallet.pokedex.presentation.detail.PokemonDetailUiState
import me.nathanfallet.pokedex.presentation.detail.PokemonDetailViewModel
import me.nathanfallet.pokedex.presentation.list.PokemonListUiState
import me.nathanfallet.pokedex.presentation.list.PokemonListViewModel

/** Each React Native screen owns a ViewModelStore, like a Compose navigation entry. */
@ReactNativeClass
class PokemonListPresenter internal constructor() {
    private val store = ViewModelStore()
    private val viewModel = ViewModelProvider.create(
        store,
        viewModelFactory { initializer { PokemonListViewModel(PokedexGraph.getPokemonPage) } },
    )[PokemonListViewModel::class]

    @ReactNativeFlow(name = "pokemonListState")
    val state: StateFlow<PokemonListUiState> get() = viewModel.state

    @ReactNativeFunction
    fun loadMore() = viewModel.loadMore()

    @ReactNativeFunction
    fun close() = store.clear()
}

@ReactNativeClass
class PokemonDetailPresenter internal constructor(id: Int) {
    private val store = ViewModelStore()
    private val viewModel = ViewModelProvider.create(
        store,
        viewModelFactory { initializer { PokemonDetailViewModel(id, PokedexGraph.getPokemonDetail) } },
    )[PokemonDetailViewModel::class]

    @ReactNativeFlow(name = "pokemonDetailState")
    val state: StateFlow<PokemonDetailUiState> get() = viewModel.state

    @ReactNativeFunction
    fun retry() = viewModel.load()

    @ReactNativeFunction
    fun close() = store.clear()
}

@ReactNativeFunction
fun openPokemonList(): PokemonListPresenter = PokemonListPresenter()

@ReactNativeFunction
fun openPokemonDetail(id: Int): PokemonDetailPresenter = PokemonDetailPresenter(id)
