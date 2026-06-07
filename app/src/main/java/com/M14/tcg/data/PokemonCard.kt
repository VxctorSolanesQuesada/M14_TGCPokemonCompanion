package com.M14.tcg.data

data class PokemonCard(
    val id: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val marketPrice: Double = 0.0,
    val rarity: String = "",
    val supertype: String = "Pokémon",
    val quantity: Int = 1
)