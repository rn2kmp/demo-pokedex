package me.nathanfallet.pokedex.domain.repository

import me.nathanfallet.pokedex.domain.model.PokemonDetail
import me.nathanfallet.pokedex.domain.model.PokemonPage

interface PokemonRepository {
    suspend fun getPage(offset: Int, limit: Int): PokemonPage
    suspend fun getDetail(id: Int): PokemonDetail
}
