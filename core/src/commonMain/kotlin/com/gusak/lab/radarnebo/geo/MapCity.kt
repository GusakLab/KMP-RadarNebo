package com.gusak.lab.radarnebo.geo

/**
 * A settlement with city status, as [UkraineCities] lists it: [name] in English, [ukrainian] as OpenStreetMap has
 * it, and [dutch] where Dutch has a name of its own.
 */
class MapCity(
    val name: String,
    val lat: Float,
    val lon: Float,
    val population: Int,
    ukrainian: String,
    dutch: String? = null,
) {
    val names: PlaceName = PlaceName(name, ukrainian, dutch ?: name)
}
