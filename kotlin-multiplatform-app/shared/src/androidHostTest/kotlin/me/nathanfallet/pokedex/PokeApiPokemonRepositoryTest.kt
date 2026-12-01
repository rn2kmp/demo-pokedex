package me.nathanfallet.pokedex

import kotlinx.coroutines.runBlocking
import me.nathanfallet.pokedex.data.repository.PokeApiPokemonRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Calls the real PokeAPI: guards the PokeKotlin workaround in `PokeApiClient.kt`. */
class PokeApiPokemonRepositoryTest {
    private val repository = PokeApiPokemonRepository()

    @Test
    fun readsAPage() = runBlocking {
        val page = repository.getPage(offset = 0, limit = 5)
        assertEquals(listOf("bulbasaur", "ivysaur", "venusaur"), page.items.take(3).map { it.name })
        assertTrue(page.hasMore)
    }

    @Test
    fun readsADetail() = runBlocking {
        val pikachu = repository.getDetail(25)
        assertEquals("pikachu", pikachu.name)
        assertEquals(listOf("electric"), pikachu.types)
        assertEquals(6, pikachu.stats.size)
    }
}
