package me.nathanfallet.pokedex

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform