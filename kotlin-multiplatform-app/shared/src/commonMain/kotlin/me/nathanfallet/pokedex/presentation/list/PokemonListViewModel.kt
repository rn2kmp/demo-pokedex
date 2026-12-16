package me.nathanfallet.pokedex.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    private val mutableState = MutableStateFlow(PokemonListUiState())
    val state = mutableState.asStateFlow()

    init {
        loadMore()
    }

    fun loadMore() {
        viewModelScope.launch {
            val current = mutableState.value
            if (current.loading || !current.hasMore) return@launch
            mutableState.value = current.copy(loading = true, error = null)
            mutableState.value = try {
                val page = getPokemonPage(offset = current.items.size, limit = PAGE_SIZE)
                current.copy(items = current.items + page.items, hasMore = page.hasMore, error = null)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                current.copy(error = e.message ?: "Unknown error")
            }
        }
    }

    private companion object {
        const val PAGE_SIZE = 30
    }
}
