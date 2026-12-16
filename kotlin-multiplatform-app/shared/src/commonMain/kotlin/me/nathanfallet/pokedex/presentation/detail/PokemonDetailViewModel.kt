package me.nathanfallet.pokedex.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import me.nathanfallet.pokedex.domain.model.PokemonDetail
import me.nathanfallet.pokedex.domain.usecase.GetPokemonDetailUseCase

data class PokemonDetailUiState(
    val pokemon: PokemonDetail? = null,
    val error: String? = null,
)

class PokemonDetailViewModel(
    private val pokemonId: Int,
    private val getPokemonDetail: GetPokemonDetailUseCase,
) : ViewModel() {
    private val mutableState = MutableStateFlow(PokemonDetailUiState())
    val state = mutableState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            mutableState.value = PokemonDetailUiState()
            mutableState.value = try {
                PokemonDetailUiState(pokemon = getPokemonDetail(pokemonId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                PokemonDetailUiState(error = e.message ?: "Unknown error")
            }
        }
    }
}
