package com.example.pokedex.api

import com.google.gson.annotations.SerializedName

data class PokemonResponse(
    @SerializedName("results") val results: List<PokemonBrief>
)

data class PokemonBrief(
    @SerializedName("name") val name: String,
    @SerializedName("url") val url: String
) {
    fun getImageUrl(): String {
        val id = url.trimEnd('/').split('/').last()
        return "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"
    }
}

data class PokemonDetail(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("height") val height: Int,
    @SerializedName("weight") val weight: Int,
    @SerializedName("sprites") val sprites: PokemonSprites,
    @SerializedName("types") val types: List<PokemonTypeEntry>,
    @SerializedName("stats") val stats: List<PokemonStatEntry>
)

data class PokemonSprites(
    @SerializedName("other") val other: OtherSprites
)

data class OtherSprites(
    @SerializedName("official-artwork") val officialArtwork: OfficialArtwork
)

data class OfficialArtwork(
    @SerializedName("front_default") val frontDefault: String
)

data class PokemonTypeEntry(
    @SerializedName("type") val type: PokemonType
)

data class PokemonType(
    @SerializedName("name") val name: String
)

data class PokemonStatEntry(
    @SerializedName("base_stat") val baseStat: Int,
    @SerializedName("stat") val stat: PokemonStat
)

data class PokemonStat(
    @SerializedName("name") val name: String
)
