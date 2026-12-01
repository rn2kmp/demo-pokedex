package me.nathanfallet.pokedex

import androidx.compose.runtime.Composable
import me.nathanfallet.pokedex.presentation.navigation.PokedexNavigation

/** Entry point of the standalone KMP app (Android `MainActivity`, iOS `MainViewController`). */
@Composable
fun App() = PokedexNavigation()
