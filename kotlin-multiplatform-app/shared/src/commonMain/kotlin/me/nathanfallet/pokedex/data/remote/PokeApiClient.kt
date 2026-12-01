package me.nathanfallet.pokedex.data.remote

import co.pokeapi.pokekotlin.PokeApi
import io.ktor.client.call.replaceResponse
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.statement.HttpReceivePipeline
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.utils.io.ByteReadChannel
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

/**
 * Sprites of each game generation, as PokeKotlin 3.0.0-pre4 expects them: every entry is required, but
 * each one can be empty. PokeAPI has since renamed, removed and added entries, so the library can no
 * longer read the real data (e.g. "Field 'icons' is required ... but it was missing").
 */
private val EmptyGameSprites = Json.parseToJsonElement(
    """{
      "generation-i": {"red-blue": {}, "yellow": {}},
      "generation-ii": {"crystal": {}, "gold": {}, "silver": {}},
      "generation-iii": {"emerald": {}, "firered-leafgreen": {}, "ruby-sapphire": {}},
      "generation-iv": {"diamond-pearl": {}, "heartgold-soulsilver": {}, "platinum": {}},
      "generation-v": {"black-white": {"animated": {}}},
      "generation-vi": {"omegaruby-alphasapphire": {}, "x-y": {}},
      "generation-vii": {"icons": {}, "ultra-sun-ultra-moon": {}},
      "generation-viii": {"icons": {}}
    }""",
)

private val PokemonSpritesFix = createClientPlugin("PokemonSpritesFix") {
    client.receivePipeline.intercept(HttpReceivePipeline.Before) { response ->
        if (!response.call.request.url.encodedPath.startsWith("/api/v2/pokemon/")) return@intercept
        val pokemon = Json.parseToJsonElement(response.bodyAsText()).jsonObject
        val sprites = pokemon["sprites"]?.jsonObject ?: return@intercept
        val fixed = JsonObject(pokemon + ("sprites" to JsonObject(sprites + ("versions" to EmptyGameSprites))))
        val body = fixed.toString().encodeToByteArray()
        val headers = Headers.build {
            appendAll(response.headers)
            remove(HttpHeaders.ContentLength)
        }
        proceedWith(response.call.replaceResponse(headers) { ByteReadChannel(body) }.response)
    }
}

/**
 * The PokeKotlin client used by the app.
 *
 * Workaround for PokeKotlin 3.0.0-pre4, whose model of `sprites.versions` no longer matches PokeAPI, so every
 * `/pokemon/{id}` call fails to decode. The app does not use those sprites: they are replaced by empty ones
 * before PokeKotlin reads the response. Remove once PokeKotlin is fixed upstream.
 */
internal val pokeApi: PokeApi = PokeApi.Custom(configure = { install(PokemonSpritesFix) })
