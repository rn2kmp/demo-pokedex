package me.nathanfallet.pokedex.presentation.list

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import me.nathanfallet.pokedex.domain.model.PokemonSummary
import me.nathanfallet.pokedex.domain.usecase.GetPokemonPageUseCase

data class PokemonListUiState(
    val items: List<PokemonSummary> = emptyList(),
    val hasMore: Boolean = true,
    val loading: Boolean = false,
    val error: String? = null,
)

class PokemonListViewModel(private val getPokemonPage: GetPokemonPageUseCase) : ViewModel() {
    var state by mutableStateOf(PokemonListUiState())
        private set

    init {
        loadMore()
    }

    fun loadMore() {
        val current = state
        if (current.loading || !current.hasMore) return
        state = current.copy(loading = true, error = null)
        viewModelScope.launch {
            state = try {
                val page = getPokemonPage(offset = current.items.size, limit = PAGE_SIZE)
                state.copy(items = state.items + page.items, hasMore = page.hasMore, loading = false)
            } catch (e: Exception) {
                state.copy(loading = false, error = e.message ?: "Unknown error")
            }
        }
    }

    private companion object {
        const val PAGE_SIZE = 30
    }
}
