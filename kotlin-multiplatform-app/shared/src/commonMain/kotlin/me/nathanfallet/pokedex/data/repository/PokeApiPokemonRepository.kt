package me.nathanfallet.pokedex.data.repository

import me.nathanfallet.pokedex.data.mapper.toDomain
import me.nathanfallet.pokedex.data.remote.pokeApi
import me.nathanfallet.pokedex.domain.model.PokemonDetail
import me.nathanfallet.pokedex.domain.model.PokemonPage
import me.nathanfallet.pokedex.domain.repository.PokemonRepository

/** PokeAPI through PokeKotlin, which uses Ktor under the hood. */
class PokeApiPokemonRepository : PokemonRepository {
    override suspend fun getPage(offset: Int, limit: Int): PokemonPage =
        pokeApi.getPokemonVarietyList(offset, limit).toDomain()

    override suspend fun getDetail(id: Int): PokemonDetail =
        pokeApi.getPokemonVariety(id).toDomain()
}
