package com.gusak.lab.radarnebo.tracking

import com.gusak.lab.radarnebo.geo.GeoPoint
import com.gusak.lab.radarnebo.geo.PlaceName

/**
 * A settlement or user favorite that a drone may be heading towards. A settlement carries its [names] in each
 * language; a favorite has only the [name] its user gave it.
 */
data class Place(
    val name: String,
    val point: GeoPoint,
    val isFavorite: Boolean = false,
    val names: PlaceName? = null,
)
