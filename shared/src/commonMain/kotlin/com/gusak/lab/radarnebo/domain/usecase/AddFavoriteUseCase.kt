package com.gusak.lab.radarnebo.domain.usecase

import com.gusak.lab.radarnebo.data.FavoriteLocation
import com.gusak.lab.radarnebo.data.FavoritesRepository
import com.gusak.lab.radarnebo.geo.GeoPoint
import kotlin.math.roundToInt
import kotlin.time.Clock

/**
 * Adds a favorite; a blank name falls back to the coordinates, in English. The app names a place in the device's
 * language before it gets here.
 */
class AddFavoriteUseCase(
    private val favorites: FavoritesRepository,
    private val clock: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) {
    operator fun invoke(name: String, point: GeoPoint): FavoriteLocation {
        val trimmed = name.trim().ifBlank { "Point ${shortCoordinate(point.lat)}, ${shortCoordinate(point.lon)}" }
        val favorite = FavoriteLocation(
            id = "${clock()}-${trimmed.hashCode()}",
            name = trimmed,
            lat = point.lat,
            lon = point.lon,
        )
        favorites.add(favorite)
        return favorite
    }
}

/** [value] rounded to two decimals, as a favorite's default name shows it: `50.45`. */
internal fun shortCoordinate(value: Double): String = ((value * 100).roundToInt() / 100.0).toString()
