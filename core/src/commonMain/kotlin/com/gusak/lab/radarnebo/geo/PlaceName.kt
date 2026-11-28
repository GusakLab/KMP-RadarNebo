package com.gusak.lab.radarnebo.geo

/** The languages the apps name places in. */
enum class PlaceLanguage { English, Ukrainian, Dutch }

/** A place's name in each [PlaceLanguage]; [dutch] is the English one where Dutch has no name of its own. */
data class PlaceName(val english: String, val ukrainian: String, val dutch: String = english) {
    fun of(language: PlaceLanguage): String = when (language) {
        PlaceLanguage.English -> english
        PlaceLanguage.Ukrainian -> ukrainian
        PlaceLanguage.Dutch -> dutch
    }
}
