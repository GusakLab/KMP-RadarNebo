package com.gusak.lab.radarnebo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gusak.lab.radarnebo.data.FavoriteLocation
import com.gusak.lab.radarnebo.data.ThemeMode
import com.gusak.lab.radarnebo.domain.ProximityHit
import com.gusak.lab.radarnebo.geo.City
import com.gusak.lab.radarnebo.geo.GeoPoint
import com.gusak.lab.radarnebo.geo.Regions
import com.gusak.lab.radarnebo.ui.preview.PreviewData
import org.jetbrains.compose.resources.stringResource
import radarnebo.shared.generated.resources.Res
import radarnebo.shared.generated.resources.common_add
import radarnebo.shared.generated.resources.common_cancel
import radarnebo.shared.generated.resources.common_name
import radarnebo.shared.generated.resources.common_remove
import radarnebo.shared.generated.resources.favorites_add_by_coordinates
import radarnebo.shared.generated.resources.favorites_empty_description
import radarnebo.shared.generated.resources.favorites_empty_title
import radarnebo.shared.generated.resources.favorites_latitude
import radarnebo.shared.generated.resources.favorites_longitude
import radarnebo.shared.generated.resources.favorites_quick_add
import radarnebo.shared.generated.resources.favorites_saved_places
import radarnebo.shared.generated.resources.favorites_search_city
import radarnebo.shared.generated.resources.favorites_search_placeholder
import radarnebo.shared.generated.resources.favorites_status_clear
import radarnebo.shared.generated.resources.favorites_status_distance
import radarnebo.shared.generated.resources.favorites_status_region_wide
import radarnebo.shared.generated.resources.favorites_tip

/**
 * Favorite places: search to add one, and each saved place with its current threat status. Shown in a
 * [GlassDialog].
 */
@Composable
internal fun FavoritesScreen(
    state: UiState,
    onAdd: (String, GeoPoint) -> Unit,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var showCustom by remember { mutableStateOf(false) }
    val hits = remember(state.proximity) { state.proximity.associateBy { it.favorite.id } }
    val savedNames = state.favorites.map { it.name }.toSet()
    val language = placeLanguage()
    // A city matches by any of its names, whatever the device's language.
    val suggestions = Regions.cities.filter { city ->
        val names = with(city.names) { listOf(english, ukrainian, dutch) }
        names.none { it in savedNames } && query.isNotBlank() &&
            names.any { it.contains(query.trim(), ignoreCase = true) }
    }

    LazyColumn(
        modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(stringResource(Res.string.favorites_search_city)) },
                placeholder = { Text(stringResource(Res.string.favorites_search_placeholder)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        items(suggestions, key = { "s:" + it.name }) { city ->
            CitySuggestion(city) {
                onAdd(city.names.of(language), city.point)
                query = ""
            }
        }
        item { CoordinatesTip(onAddByCoordinates = { showCustom = true }) }
        savedPlaces(state.favorites, hits, onAdd, onRemove)
    }

    if (showCustom) {
        CoordinatesDialog(
            onDismiss = { showCustom = false },
            onConfirm = { name, point ->
                onAdd(name, point)
                showCustom = false
            },
        )
    }
}

/** The saved places with their status, or a card for adding the first ones. */
private fun LazyListScope.savedPlaces(
    favorites: List<FavoriteLocation>,
    hits: Map<String, ProximityHit>,
    onAdd: (String, GeoPoint) -> Unit,
    onRemove: (String) -> Unit,
) {
    item {
        Text(
            stringResource(Res.string.favorites_saved_places),
            Modifier.padding(start = 4.dp, top = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp,
        )
    }
    if (favorites.isEmpty()) {
        item { NoFavoritesCard(onAdd) }
    }
    items(favorites, key = { it.id }) { favorite ->
        FavoriteRow(favorite, hits[favorite.id], onRemove = { onRemove(favorite.id) })
    }
}

/** A city matching the search, added with a tap. */
@Composable
private fun CitySuggestion(city: City, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("+", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(city.names.local(), style = MaterialTheme.typography.bodyMedium)
            Regions.oblast(city.oblastUid)?.nameEn?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun CoordinatesTip(onAddByCoordinates: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(Res.string.favorites_tip),
            Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(onClick = onAddByCoordinates) { Text(stringResource(Res.string.favorites_add_by_coordinates)) }
    }
}

/** What to do with no favorites yet, with the first few cities to add in a tap. */
@Composable
private fun NoFavoritesCard(onAdd: (String, GeoPoint) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f))
            .padding(16.dp),
    ) {
        Text(stringResource(Res.string.favorites_empty_title), style = MaterialTheme.typography.titleSmall)
        Text(
            stringResource(Res.string.favorites_empty_description),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Text(stringResource(Res.string.favorites_quick_add), style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Regions.cities.take(4).forEach { city ->
                val name = city.names.local()
                TextButton(onClick = { onAdd(name, city.point) }) { Text(name) }
            }
        }
    }
}

/** A saved place, red while a threat is near ([hit]), with a button to remove it. */
@Composable
private fun FavoriteRow(favorite: FavoriteLocation, hit: ProximityHit?, onRemove: () -> Unit) {
    val statusColor = if (hit == null) radarColors.okText else radarColors.dangerText
    val idle = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(if (hit != null) radarColors.danger.copy(alpha = STATUS_TINT) else idle)
            .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(statusColor))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(favorite.name, style = MaterialTheme.typography.titleSmall)
            Text(
                "${formatCoord(favorite.lat)}, ${formatCoord(favorite.lon)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                when {
                    hit == null -> stringResource(Res.string.favorites_status_clear)
                    hit.insideRegion -> stringResource(
                        Res.string.favorites_status_region_wide,
                        hit.threat.type.title(),
                        hit.threat.oblastName,
                    )
                    else -> stringResource(
                        Res.string.favorites_status_distance,
                        hit.threat.type.title(),
                        hit.distanceKm.toInt(),
                        hit.threat.title,
                    )
                },
                color = statusColor,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        TextButton(onClick = onRemove) { Text(stringResource(Res.string.common_remove)) }
    }
}

@Composable
private fun CoordinatesDialog(onDismiss: () -> Unit, onConfirm: (String, GeoPoint) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var lat by rememberSaveable { mutableStateOf("") }
    var lon by rememberSaveable { mutableStateOf("") }
    val point = lat.replace(',', '.').toDoubleOrNull()?.let { la ->
        lon.replace(',', '.').toDoubleOrNull()?.let { lo -> GeoPoint(la, lo) }
    }?.takeIf { it.lat in 44.0..53.0 && it.lon in 22.0..41.0 }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.favorites_add_by_coordinates)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    name,
                    { name = it },
                    label = { Text(stringResource(Res.string.common_name)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    lat,
                    { lat = it },
                    label = { Text(stringResource(Res.string.favorites_latitude)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    lon,
                    { lon = it },
                    label = { Text(stringResource(Res.string.favorites_longitude)) },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(onClick = { point?.let { onConfirm(name, it) } }, enabled = point != null) {
                Text(stringResource(Res.string.common_add))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_cancel)) } },
    )
}

@Preview(name = "Favorites · dark", widthDp = 420, heightDp = 860)
@Composable
private fun FavoritesScreenDarkPreview() {
    RadarTheme(ThemeMode.Dark) { Surface { FavoritesScreen(PreviewData.state(), onAdd = { _, _ -> }, onRemove = {}) } }
}

@Preview(name = "Favorites · light", widthDp = 420, heightDp = 860)
@Composable
private fun FavoritesScreenLightPreview() {
    RadarTheme(ThemeMode.Light) {
        Surface { FavoritesScreen(PreviewData.state(ThemeMode.Light), onAdd = { _, _ -> }, onRemove = {}) }
    }
}

@Preview(name = "Favorites · empty", widthDp = 420, heightDp = 860)
@Composable
private fun FavoritesScreenEmptyPreview() {
    RadarTheme(ThemeMode.Light) { Surface { FavoritesScreen(UiState(), onAdd = { _, _ -> }, onRemove = {}) } }
}
