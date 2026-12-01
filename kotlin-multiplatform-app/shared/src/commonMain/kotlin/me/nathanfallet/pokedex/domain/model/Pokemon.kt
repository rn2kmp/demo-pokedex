package me.nathanfallet.pokedex.domain.model

data class PokemonSummary(
    val id: Int,
    val name: String,
    val imageUrl: String,
)

data class PokemonPage(
    val count: Int,
    val hasMore: Boolean,
    val items: List<PokemonSummary>,
)

data class PokemonStat(
    val name: String,
    val value: Int,
)

data class PokemonDetail(
    val id: Int,
    val name: String,
    val imageUrl: String,
    /** In decimetres, as returned by PokeAPI. */
    val height: Int,
    /** In hectograms, as returned by PokeAPI. */
    val weight: Int,
    val types: List<String>,
    val abilities: List<String>,
    val stats: List<PokemonStat>,
)
