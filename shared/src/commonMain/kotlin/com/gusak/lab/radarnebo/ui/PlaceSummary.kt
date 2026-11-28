package com.gusak.lab.radarnebo.ui

import androidx.compose.runtime.Composable
import com.gusak.lab.radarnebo.geo.GeoMath
import com.gusak.lab.radarnebo.geo.GeoPoint
import com.gusak.lab.radarnebo.geo.PlaceName
import com.gusak.lab.radarnebo.geo.Regions
import org.jetbrains.compose.resources.stringResource
import radarnebo.shared.generated.resources.Res
import radarnebo.shared.generated.resources.place_in_city
import radarnebo.shared.generated.resources.place_near_city
import radarnebo.shared.generated.resources.place_offset_from_city
import kotlin.math.roundToInt

/**
 * Where a long-pressed spot is, the way a person would say it: "12 km NE of Uman · Cherkasy Oblast".
 * [localizedName] and [localizedWhere] word it in the device's language for the UI; [suggestedName] and [where]
 * word it in English.
 */
data class PlaceSummary(
    /** The nearest city. */
    val city: String,
    /** How far the spot is from [city], or null when it is in the city. */
    val offsetKm: Int?,
    /** The bearing from [city] to the spot, in degrees. */
    val bearingDeg: Double,
    /** The oblast the spot is in, or null outside Ukraine. */
    val oblast: String?,
    /** [city] in each language. */
    val cityNames: PlaceName = PlaceName(city, city),
) {
    val inUkraine: Boolean get() = oblast != null

    /** A name for a favorite at the spot, in English: "Kyiv", or "Near Uman" outside the city. */
    val suggestedName: String get() = if (offsetKm == null) city else "Near $city"

    /** "In Kyiv · Kyiv City", or "12 km NE of Uman · Cherkasy Oblast", in English. */
    val where: String
        get() {
            val near = if (offsetKm == null) "In $city" else "$offsetKm km ${compass(bearingDeg)} of $city"
            return listOfNotNull(near, oblast).joinToString(" · ")
        }
}

fun describePlace(point: GeoPoint): PlaceSummary {
    val (city, km) = Regions.nearestCity(point)
    val cityPoint = GeoPoint(city.lat.toDouble(), city.lon.toDouble())
    return PlaceSummary(
        city = city.name,
        offsetKm = if (km < NEAR_CITY_KM) null else km.roundToInt(),
        bearingDeg = GeoMath.bearingDeg(cityPoint, point),
        oblast = Regions.oblastAt(point)?.let(Regions::oblast)?.nameEn,
        cityNames = city.names,
    )
}

/** [PlaceSummary.suggestedName] in the device's language. */
@Composable
fun PlaceSummary.localizedName(): String {
    val city = cityNames.local()
    return if (offsetKm == null) city else stringResource(Res.string.place_near_city, city)
}

/** [PlaceSummary.where] in the device's language. */
@Composable
fun PlaceSummary.localizedWhere(): String {
    val city = cityNames.local()
    val near = if (offsetKm == null) {
        stringResource(Res.string.place_in_city, city)
    } else {
        stringResource(Res.string.place_offset_from_city, offsetKm, compassTitle(bearingDeg), city)
    }
    return listOfNotNull(near, oblast).joinToString(" · ")
}

/** Within this distance of a city's centre a spot counts as "in" the city. */
private const val NEAR_CITY_KM = 3.0
