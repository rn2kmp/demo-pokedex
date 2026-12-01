package me.nathanfallet.pokedex.di

import me.nathanfallet.pokedex.data.repository.PokeApiPokemonRepository
import me.nathanfallet.pokedex.domain.repository.PokemonRepository
import me.nathanfallet.pokedex.domain.usecase.GetPokemonDetailUseCase
import me.nathanfallet.pokedex.domain.usecase.GetPokemonPageUseCase

/** Manual dependency graph: small enough not to need a DI framework. */
object PokedexGraph {
    private val repository: PokemonRepository by lazy { PokeApiPokemonRepository() }

    val getPokemonPage by lazy { GetPokemonPageUseCase(repository) }
    val getPokemonDetail by lazy { GetPokemonDetailUseCase(repository) }
}
