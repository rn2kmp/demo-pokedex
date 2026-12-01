package me.nathanfallet.pokedex.data.mapper

import co.pokeapi.pokekotlin.model.Handle
import co.pokeapi.pokekotlin.model.PaginatedList
import co.pokeapi.pokekotlin.model.PokemonVariety
import me.nathanfallet.pokedex.domain.model.PokemonDetail
import me.nathanfallet.pokedex.domain.model.PokemonPage
import me.nathanfallet.pokedex.domain.model.PokemonStat
import me.nathanfallet.pokedex.domain.model.PokemonSummary

private fun imageUrl(id: Int) =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"

fun PaginatedList.Named<PokemonVariety>.toDomain() = PokemonPage(
    count = count,
    hasMore = next != null,
    // A list entry only holds a name and a URL: the id is parsed from the URL by the handle.
    items = results.map { it.toSummary() },
)

private fun Handle.Named<PokemonVariety>.toSummary() = PokemonSummary(id = id, name = name, imageUrl = imageUrl(id))

fun PokemonVariety.toDomain() = PokemonDetail(
    id = id,
    name = name,
    imageUrl = imageUrl(id),
    height = height,
    weight = weight,
    types = types.sortedBy { it.slot }.map { it.type.name },
    abilities = abilities.sortedBy { it.slot }.mapNotNull { it.ability?.name },
    stats = stats.map { PokemonStat(name = it.stat.name, value = it.baseStat) },
)
