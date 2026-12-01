package me.nathanfallet.pokedex.presentation.format

/** Decimetres / hectograms to "1" or "0.7", same output as the React Native screen. */
fun Int.tenths(): String = if (this % 10 == 0) "${this / 10}" else "${this / 10}.${this % 10}"

fun String.capitalized(): String = replaceFirstChar { it.uppercase() }
