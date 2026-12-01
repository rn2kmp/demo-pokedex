package me.nathanfallet.pokedex.domain.usecase

import me.nathanfallet.pokedex.domain.model.PokemonDetail
import me.nathanfallet.pokedex.domain.repository.PokemonRepository

class GetPokemonDetailUseCase(private val repository: PokemonRepository) {
    suspend operator fun invoke(id: Int): PokemonDetail = repository.getDetail(id)
}
