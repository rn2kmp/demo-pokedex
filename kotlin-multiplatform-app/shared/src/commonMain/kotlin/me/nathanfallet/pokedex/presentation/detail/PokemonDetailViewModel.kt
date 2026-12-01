package me.nathanfallet.pokedex.presentation.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import me.nathanfallet.pokedex.domain.model.PokemonDetail
import me.nathanfallet.pokedex.domain.usecase.GetPokemonDetailUseCase

sealed interface PokemonDetailUiState {
    data object Loading : PokemonDetailUiState
    data class Error(val message: String) : PokemonDetailUiState
    data class Content(val pokemon: PokemonDetail) : PokemonDetailUiState
}

class PokemonDetailViewModel(
    private val pokemonId: Int,
    private val getPokemonDetail: GetPokemonDetailUseCase,
) : ViewModel() {
    var state: PokemonDetailUiState by mutableStateOf(PokemonDetailUiState.Loading)
        private set

    init {
        load()
    }

    fun load() {
        state = PokemonDetailUiState.Loading
        viewModelScope.launch {
            state = try {
                PokemonDetailUiState.Content(getPokemonDetail(pokemonId))
            } catch (e: Exception) {
                PokemonDetailUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}
