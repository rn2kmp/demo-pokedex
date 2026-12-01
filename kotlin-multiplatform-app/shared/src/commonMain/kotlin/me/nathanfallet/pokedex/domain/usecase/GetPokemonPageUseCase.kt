package me.nathanfallet.pokedex.domain.usecase

import me.nathanfallet.pokedex.domain.model.PokemonPage
import me.nathanfallet.pokedex.domain.repository.PokemonRepository

class GetPokemonPageUseCase(private val repository: PokemonRepository) {
    suspend operator fun invoke(offset: Int, limit: Int): PokemonPage = repository.getPage(offset, limit)
}
