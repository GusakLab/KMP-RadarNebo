package com.gusak.lab.radarnebo.geo

data class City(val name: String, val oblastUid: Int, val point: GeoPoint, val keywords: List<String>) {
    /** The city's name in each language, from the [UkraineCities] entry of that English name nearest [point]. */
    val names: PlaceName by lazy {
        UkraineCities.all.filter { it.name == name }
            .minByOrNull { GeoMath.distanceKm(point, GeoPoint(it.lat.toDouble(), it.lon.toDouble())) }
            ?.names ?: PlaceName(name, name)
    }
}
