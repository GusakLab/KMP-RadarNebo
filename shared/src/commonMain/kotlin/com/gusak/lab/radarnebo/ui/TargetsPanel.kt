package com.gusak.lab.radarnebo.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.gusak.lab.radarnebo.data.TargetFilter
import com.gusak.lab.radarnebo.data.ThemeMode
import com.gusak.lab.radarnebo.data.ThreatLevel
import com.gusak.lab.radarnebo.data.ThreatType
import com.gusak.lab.radarnebo.domain.ThreatMarker
import com.gusak.lab.radarnebo.geo.Regions
import com.gusak.lab.radarnebo.tracking.ArrivalPrediction
import com.gusak.lab.radarnebo.tracking.DroneTrack
import com.gusak.lab.radarnebo.tracking.InterpolatedPosition
import com.gusak.lab.radarnebo.tracking.Place
import com.gusak.lab.radarnebo.tracking.TargetClassifier
import com.gusak.lab.radarnebo.tracking.TargetKind
import com.gusak.lab.radarnebo.tracking.TargetProfile
import com.gusak.lab.radarnebo.tracking.TrackInterpolator
import com.gusak.lab.radarnebo.tracking.TrackMetrics
import com.gusak.lab.radarnebo.tracking.TrackPredictor
import com.gusak.lab.radarnebo.tracking.TrackSample
import com.gusak.lab.radarnebo.ui.map.TargetIcon
import com.gusak.lab.radarnebo.ui.preview.PreviewData
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import radarnebo.shared.generated.resources.Res
import radarnebo.shared.generated.resources.coordinates_lat_lon
import radarnebo.shared.generated.resources.targets_all_hidden
import radarnebo.shared.generated.resources.targets_altitude_approx
import radarnebo.shared.generated.resources.targets_at_time
import radarnebo.shared.generated.resources.targets_back_all
import radarnebo.shared.generated.resources.targets_badge_active
import radarnebo.shared.generated.resources.targets_badge_cleared
import radarnebo.shared.generated.resources.targets_badge_probable
import radarnebo.shared.generated.resources.targets_badge_reported
import radarnebo.shared.generated.resources.targets_cleared
import radarnebo.shared.generated.resources.targets_detail_title
import radarnebo.shared.generated.resources.targets_disclaimer
import radarnebo.shared.generated.resources.targets_empty
import radarnebo.shared.generated.resources.targets_filter
import radarnebo.shared.generated.resources.targets_filter_active
import radarnebo.shared.generated.resources.targets_filter_all
import radarnebo.shared.generated.resources.targets_filter_count
import radarnebo.shared.generated.resources.targets_filter_kind
import radarnebo.shared.generated.resources.targets_filter_probable
import radarnebo.shared.generated.resources.targets_km_ahead
import radarnebo.shared.generated.resources.targets_label_alerts
import radarnebo.shared.generated.resources.targets_label_class
import radarnebo.shared.generated.resources.targets_label_id
import radarnebo.shared.generated.resources.targets_label_make
import radarnebo.shared.generated.resources.targets_label_role
import radarnebo.shared.generated.resources.targets_label_typical_speed
import radarnebo.shared.generated.resources.targets_latest_report
import radarnebo.shared.generated.resources.targets_location
import radarnebo.shared.generated.resources.targets_message
import radarnebo.shared.generated.resources.targets_model_probable
import radarnebo.shared.generated.resources.targets_no_settlement
import radarnebo.shared.generated.resources.targets_not_tracked_yet
import radarnebo.shared.generated.resources.targets_now
import radarnebo.shared.generated.resources.targets_predicted_route
import radarnebo.shared.generated.resources.targets_prediction
import radarnebo.shared.generated.resources.targets_prediction_detail
import radarnebo.shared.generated.resources.targets_prediction_eta
import radarnebo.shared.generated.resources.targets_prediction_favorite
import radarnebo.shared.generated.resources.targets_probable_note
import radarnebo.shared.generated.resources.targets_region_wide_position
import radarnebo.shared.generated.resources.targets_reports
import radarnebo.shared.generated.resources.targets_row_prediction
import radarnebo.shared.generated.resources.targets_show_all
import radarnebo.shared.generated.resources.targets_stat_altitude
import radarnebo.shared.generated.resources.targets_stat_direction
import radarnebo.shared.generated.resources.targets_stat_distance_flown
import radarnebo.shared.generated.resources.targets_stat_reported
import radarnebo.shared.generated.resources.targets_stat_since
import radarnebo.shared.generated.resources.targets_stat_speed
import radarnebo.shared.generated.resources.targets_stat_tracked_for
import radarnebo.shared.generated.resources.targets_state_active
import radarnebo.shared.generated.resources.targets_state_cleared
import radarnebo.shared.generated.resources.targets_summary
import radarnebo.shared.generated.resources.targets_summary_hidden
import radarnebo.shared.generated.resources.targets_timeline
import radarnebo.shared.generated.resources.targets_title
import radarnebo.shared.generated.resources.targets_track_id
import radarnebo.shared.generated.resources.unit_heading
import radarnebo.shared.generated.resources.unit_km
import radarnebo.shared.generated.resources.unit_minutes
import radarnebo.shared.generated.resources.unit_minutes_approx
import radarnebo.shared.generated.resources.unit_motion
import radarnebo.shared.generated.resources.unit_speed_approx
import radarnebo.shared.generated.resources.unit_speed_range
import kotlin.time.Instant

/** Short, stable display name for a track id such as `trk-12`. */
internal fun targetName(trackId: String): String = "T-" + trackId.substringAfter("trk-")

/**
 * Tracked drone targets: a list of every target with its latest report and predicted arrival, and a
 * detail view with the timestamped history of reported positions. [tracks] includes targets [filter]
 * hides, so the list can count them and offer to show them again. [selectedThreat] shows a threat
 * picked on the map that has no track yet; [onSelect] with null leaves either detail view. [clock] is the
 * local time in epoch milliseconds; the server's is that plus [clockOffsetMs].
 */
@Composable
internal fun TargetsPanel(
    tracks: List<DroneTrack>,
    clockOffsetMs: Long,
    places: List<Place>,
    selectedTrackId: String?,
    onSelect: (String?) -> Unit,
    onClose: () -> Unit,
    clock: () -> Long,
    modifier: Modifier = Modifier,
    /** A list row gained (true) or lost (false) the mouse pointer. */
    onHover: (trackId: String, hovered: Boolean) -> Unit = { _, _ -> },
    filter: TargetFilter = TargetFilter(),
    onFilterChange: (TargetFilter) -> Unit = {},
    selectedThreat: ThreatMarker? = null,
) {
    // Positions and ETAs move continuously; refresh the panel once a second.
    val now by produceState(clock() + clockOffsetMs, clockOffsetMs) {
        while (true) {
            value = clock() + clockOffsetMs
            delay(1_000)
        }
    }
    val time = PanelTime(now, Instant.fromEpochMilliseconds(now - clockOffsetMs))
    val selected = tracks.firstOrNull { it.id == selectedTrackId }

    Surface(
        modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 12.dp,
    ) {
        when {
            selected != null -> TargetDetail(selected, time, places, onBack = { onSelect(null) }, onClose = onClose)
            selectedThreat != null -> ThreatDetail(selectedThreat, time, onBack = { onSelect(null) }, onClose = onClose)
            else -> TargetList(tracks, time, places, ListFilter(filter, onFilterChange), onSelect, onClose, onHover)
        }
    }
}

/** The panel's latest tick: [now] in server time, for positions and ETAs, and [local], the device's time then. */
private class PanelTime(val now: Long, val local: Instant)

/** The target filter and where its changes go. */
private class ListFilter(val filter: TargetFilter, val onChange: (TargetFilter) -> Unit)

@Composable
private fun PanelHeader(
    title: String,
    subtitle: String,
    onClose: () -> Unit,
    leading: (@Composable () -> Unit)? = null,
) {
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp)) {
        leading?.invoke()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onClose) { Text("✕", fontSize = 18.sp) }
        }
    }
}

/**
 * A [header] pinned above a scrolling list. The header sits flush with the panel until the list is scrolled,
 * then casts a shadow over the content passing beneath it.
 */
@Composable
private fun StickyHeaderList(
    header: @Composable () -> Unit,
    contentPadding: PaddingValues,
    content: LazyListScope.() -> Unit,
) {
    val listState = rememberLazyListState()
    val scrolled = listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
    val elevation by animateDpAsState(if (scrolled) 6.dp else 0.dp)
    Column {
        // Above the list, so the shadow falls on the rows rather than under them.
        Surface(
            Modifier.zIndex(1f),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = elevation,
        ) {
            Column(Modifier.fillMaxWidth()) { header() }
        }
        LazyColumn(Modifier.weight(1f), state = listState, contentPadding = contentPadding, content = content)
    }
}

@Composable
private fun TargetList(
    tracks: List<DroneTrack>,
    time: PanelTime,
    places: List<Place>,
    filter: ListFilter,
    onSelect: (String?) -> Unit,
    onClose: () -> Unit,
    onHover: (trackId: String, hovered: Boolean) -> Unit,
) {
    var activeOnly by remember { mutableStateOf(true) }
    val profiles = tracks.associate { it.id to TargetFilter.profileAt(it, time.now) }
    val allowed = tracks.filter { filter.filter.allows(profiles.getValue(it.id)) }
    val hidden = tracks.size - allowed.size
    val shown = allowed
        .filter { !activeOnly || it.active }
        .sortedWith(compareByDescending<DroneTrack> { it.active }.thenByDescending { it.samples.last().t })

    StickyHeaderList(
        header = {
            TargetListHeader(
                counts = ListCounts(active = allowed.count { it.active }, tracked = allowed.size, hidden = hidden),
                activeOnly = activeOnly,
                onActiveOnlyChange = { activeOnly = it },
                filter = filter,
                profiles = profiles.values.toList(),
                onClose = onClose,
            )
        },
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 12.dp),
    ) {
        if (shown.isEmpty()) {
            item { EmptyTargetList(everyTargetHidden = hidden > 0 && tracks.any { !activeOnly || it.active }) }
        }
        items(shown, key = { it.id }) { track ->
            TargetRow(
                track,
                time,
                TrackPredictor.predict(track, time.now, places),
                onHover = { onHover(track.id, it) },
            ) { onSelect(track.id) }
        }
    }
}

/** How many targets the list holds: active and tracked ones the filter lets through, and how many it hides. */
private class ListCounts(val active: Int, val tracked: Int, val hidden: Int)

@Composable
private fun TargetListHeader(
    counts: ListCounts,
    activeOnly: Boolean,
    onActiveOnlyChange: (Boolean) -> Unit,
    filter: ListFilter,
    profiles: List<TargetProfile>,
    onClose: () -> Unit,
) {
    var filterOpen by remember { mutableStateOf(false) }
    val hidden = counts.hidden
    val subtitle = listOfNotNull(
        stringResource(Res.string.targets_summary, counts.active, counts.tracked),
        if (hidden > 0) stringResource(Res.string.targets_summary_hidden, hidden) else null,
    ).joinToString(" · ")
    PanelHeader(stringResource(Res.string.targets_title), subtitle, onClose)
    Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            activeOnly,
            onClick = { onActiveOnlyChange(true) },
            label = { Text(stringResource(Res.string.targets_filter_active, counts.active)) },
        )
        FilterChip(
            !activeOnly,
            onClick = { onActiveOnlyChange(false) },
            label = { Text(stringResource(Res.string.targets_filter_all, counts.tracked)) },
        )
        FilterChip(
            filterOpen || filter.filter.isActive,
            onClick = { filterOpen = !filterOpen },
            label = {
                Text(
                    if (filter.filter.isActive) {
                        stringResource(Res.string.targets_filter_count, hidden)
                    } else {
                        stringResource(Res.string.targets_filter)
                    },
                )
            },
        )
    }
    if (filterOpen) {
        TargetFilterOptions(filter.filter, profiles, filter.onChange)
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun EmptyTargetList(everyTargetHidden: Boolean) {
    Text(
        stringResource(if (everyTargetHidden) Res.string.targets_all_hidden else Res.string.targets_empty),
        Modifier.padding(4.dp),
        style = MaterialTheme.typography.bodyMedium,
    )
}

/** Chips that show or hide probable types and each kind of target present (or already hidden). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TargetFilterOptions(filter: TargetFilter, profiles: List<TargetProfile>, onChange: (TargetFilter) -> Unit) {
    val counts = profiles.groupingBy { it.kind }.eachCount()
    val kinds = TargetKind.entries.filter { it in counts || it in filter.hiddenKinds }
    val probable = profiles.count { it.source == TargetProfile.Source.Probable }
    FlowRow(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            !filter.hideProbable,
            onClick = { onChange(filter.copy(hideProbable = !filter.hideProbable)) },
            label = { Text(stringResource(Res.string.targets_filter_probable, probable)) },
        )
        kinds.forEach { kind ->
            val shown = kind !in filter.hiddenKinds
            FilterChip(
                shown,
                onClick = {
                    onChange(
                        filter.copy(hiddenKinds = if (shown) filter.hiddenKinds + kind else filter.hiddenKinds - kind),
                    )
                },
                label = { Text(stringResource(Res.string.targets_filter_kind, kind.title(), counts[kind] ?: 0)) },
                leadingIcon = {
                    TargetIcon(
                        kind = kind,
                        headingDeg = 270f,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        size = 16.dp,
                    )
                },
            )
        }
        if (filter.isActive) {
            TextButton(onClick = { onChange(TargetFilter()) }) { Text(stringResource(Res.string.targets_show_all)) }
        }
    }
}

@Composable
private fun TargetRow(
    track: DroneTrack,
    time: PanelTime,
    prediction: ArrivalPrediction?,
    onHover: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    val hoverSource = remember { MutableInteractionSource() }
    val hovered by hoverSource.collectIsHoveredAsState()
    LaunchedEffect(hovered) { onHover(hovered) }
    // A row scrolled away or replaced by the detail view no longer reports its exit.
    DisposableEffect(Unit) { onDispose { onHover(false) } }
    val last = track.samples.last()
    val motion = TrackInterpolator.positionAt(track, time.now)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .hoverable(hoverSource)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
    ) {
        val profile = TargetClassifier.classify(track, motion?.speedKmh)
        TargetRowTitle(track, profile, motion)
        Row {
            Text(locationLabel(last), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text(
                formatAgo(Instant.fromEpochMilliseconds(last.t), time.local),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TargetRowDetails(track, profile, motion)
        prediction?.let {
            Text(
                stringResource(Res.string.targets_row_prediction, it.place.localName(), it.etaMinutes, it.distanceKm.toInt()),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = radarColors.warningText,
            )
        }
    }
    HorizontalDivider(
        Modifier.padding(horizontal = 8.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
    )
}

/** The target's model (and whether it is only probable), how it moves and how many reports it has. */
@Composable
private fun TargetRowDetails(track: DroneTrack, profile: TargetProfile, motion: InterpolatedPosition?) {
    val model = if (profile.source == TargetProfile.Source.Probable) {
        stringResource(Res.string.targets_model_probable, profile.modelTitle())
    } else {
        profile.modelTitle()
    }
    val reports = pluralStringResource(Res.plurals.targets_reports, track.samples.size, track.samples.size)
    Text(
        listOfNotNull(model, motionLabel(motion), reports).joinToString(" · "),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** A row's first line: the target's icon, name and status, and when it was last reported. */
@Composable
private fun TargetRowTitle(track: DroneTrack, profile: TargetProfile, motion: InterpolatedPosition?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TargetIcon(
            kind = profile.kind,
            headingDeg = (motion?.headingDeg ?: 270.0).toFloat(),
            color = levelColor(track.level),
            size = 26.dp,
        )
        Spacer(Modifier.width(8.dp))
        Text(targetName(track.id), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.width(8.dp))
        StatusTag(track.active)
        Spacer(Modifier.weight(1f))
        Text(
            formatTime(Instant.fromEpochMilliseconds(track.samples.last().t)),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun TargetDetail(
    track: DroneTrack,
    time: PanelTime,
    places: List<Place>,
    onBack: () -> Unit,
    onClose: () -> Unit,
) {
    val now = time.now
    val position = TrackInterpolator.positionAt(track, now)
    val prediction = TrackPredictor.predict(track, now, places)
    val route = TrackPredictor.route(track, now, places)
    val profile = TargetClassifier.classify(track, position?.speedKmh)

    StickyHeaderList(
        header = { TargetDetailHeader(track, onBack, onClose) },
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item {
            ProfileCard(
                profile = profile,
                level = track.level,
                headingDeg = (position?.headingDeg ?: 270.0).toFloat(),
                id = stringResource(Res.string.targets_track_id, targetName(track.id), track.id),
                alertIds = track.markerIds.map { it.substringBefore(':') }.distinct(),
            )
        }
        item { TargetStats(track, profile, position, now) }
        item { PredictionCard(prediction, active = track.active) }
        if (route.isNotEmpty()) {
            item { SectionTitle(stringResource(Res.string.targets_predicted_route)) }
            items(route.size) { index -> RouteStopRow(index, route[index], now) }
        }
        timeline(track, position, time)
        item { Footnote(stringResource(Res.string.targets_disclaimer)) }
    }
}

/** The target's name and where and how alarming it is, with the way back to the list. */
@Composable
private fun TargetDetailHeader(track: DroneTrack, onBack: () -> Unit, onClose: () -> Unit) {
    PanelHeader(
        title = stringResource(Res.string.targets_detail_title, targetName(track.id)),
        subtitle = listOfNotNull(
            track.oblastUid?.let { Regions.oblast(it)?.nameEn },
            track.level.fullTitle(),
            stringResource(if (track.active) Res.string.targets_state_active else Res.string.targets_state_cleared),
        ).joinToString(" · "),
        onClose = onClose,
        leading = { BackToListButton(onBack) },
    )
}

/** Speed, heading, distance flown, time tracked and, where its class says, the typical altitude. */
@Composable
private fun TargetStats(track: DroneTrack, profile: TargetProfile, position: InterpolatedPosition?, now: Long) {
    val trackedMinutes = ((now.coerceAtLeast(track.samples.last().t) - track.samples.first().t) / 60_000)
        .coerceAtLeast(0)
    val flownKm = TrackMetrics.distanceFlownKm(track, position)
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Stat(
                stringResource(Res.string.targets_stat_speed),
                position?.speedKmh?.let { stringResource(Res.string.unit_speed_approx, it.toInt()) } ?: "–",
                Modifier.weight(1f),
            )
            Stat(
                stringResource(Res.string.targets_stat_direction),
                position?.headingDeg?.let { stringResource(Res.string.unit_heading, compassTitle(it), it.toInt()) }
                    ?: "–",
                Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Stat(
                stringResource(Res.string.targets_stat_distance_flown),
                stringResource(Res.string.unit_km, flownKm.toInt()),
                Modifier.weight(1f),
            )
            Stat(
                stringResource(Res.string.targets_stat_tracked_for),
                stringResource(Res.string.unit_minutes, trackedMinutes),
                Modifier.weight(1f),
            )
        }
        profile.kind.typicalAltitudeM?.let { altitude ->
            Stat(
                stringResource(Res.string.targets_stat_altitude),
                stringResource(Res.string.targets_altitude_approx, formatAltitude(altitude)),
                Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Where the target is predicted to arrive next, or why there is no prediction. */
@Composable
private fun PredictionCard(prediction: ArrivalPrediction?, active: Boolean) {
    Column(
        Modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .fillMaxWidth()
            .background(
                if (prediction != null) {
                    radarColors.warning.copy(alpha = 0.18f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
                RoundedCornerShape(12.dp),
            )
            .padding(12.dp),
    ) {
        Text(
            stringResource(Res.string.targets_prediction),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (prediction != null) {
            Text(
                stringResource(Res.string.targets_prediction_eta, prediction.place.localName(), prediction.etaMinutes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                listOfNotNull(
                    stringResource(
                        Res.string.targets_prediction_detail,
                        prediction.distanceKm.toInt(),
                        prediction.speedKmh.toInt(),
                    ),
                    if (prediction.place.isFavorite) stringResource(Res.string.targets_prediction_favorite) else null,
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
            )
        } else {
            Text(
                if (active) {
                    stringResource(Res.string.targets_no_settlement, TrackPredictor.DEFAULT_RANGE_KM.toInt())
                } else {
                    stringResource(Res.string.targets_cleared)
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** The track's timeline, newest first: where it is estimated now (while active), then every report. */
private fun LazyListScope.timeline(track: DroneTrack, position: InterpolatedPosition?, time: PanelTime) {
    item { SectionTitle(stringResource(Res.string.targets_timeline)) }
    if (track.active && position != null) {
        item { EstimatedNowRow(position, time.now) }
    }
    val samples = track.samples.asReversed()
    items(samples.size) { index ->
        TimelineRow(
            samples[index],
            isLatest = index == 0,
            isOldest = index == samples.lastIndex,
            level = track.level,
            localNow = time.local,
        )
    }
}

@Composable
private fun BackToListButton(onBack: () -> Unit) {
    TextButton(onClick = onBack) { Text(stringResource(Res.string.targets_back_all)) }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp),
        style = MaterialTheme.typography.titleSmall,
    )
}

@Composable
private fun Footnote(text: String) {
    Text(
        text,
        Modifier.padding(16.dp),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** A threat on the map that no track follows yet, e.g. a single alert over a city. */
@Composable
private fun ThreatDetail(marker: ThreatMarker, time: PanelTime, onBack: () -> Unit, onClose: () -> Unit) {
    val profile = remember(marker.id, marker.message) { TargetClassifier.classify(marker) }
    StickyHeaderList(
        header = {
            PanelHeader(
                title = marker.title,
                subtitle = listOf(
                    marker.type.title(),
                    marker.level.fullTitle(),
                    stringResource(Res.string.targets_state_active),
                ).joinToString(" · "),
                onClose = onClose,
                leading = { BackToListButton(onBack) },
            )
        },
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item {
            ProfileCard(
                profile = profile,
                level = marker.level,
                headingDeg = 270f,
                id = null,
                alertIds = listOf(marker.id.substringBefore(':')),
            )
        }
        item {
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Stat(
                    stringResource(Res.string.targets_stat_since),
                    marker.startedAt?.let(::formatTime) ?: "–",
                    Modifier.weight(1f),
                )
                Stat(
                    stringResource(Res.string.targets_stat_reported),
                    marker.startedAt?.let { formatAgo(it, time.local) } ?: "–",
                    Modifier.weight(1f),
                )
            }
        }
        item { ThreatLocationCard(marker) }
        marker.message?.let { message ->
            item {
                SectionTitle(stringResource(Res.string.targets_message))
                Text(message, Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
        item { Footnote(stringResource(Res.string.targets_not_tracked_yet)) }
    }
}

/** Where a threat was reported, tinted with its alert level. */
@Composable
private fun ThreatLocationCard(marker: ThreatMarker) {
    Column(
        Modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .fillMaxWidth()
            .background(levelColor(marker.level).copy(alpha = 0.18f), RoundedCornerShape(12.dp))
            .padding(12.dp),
    ) {
        Text(
            stringResource(Res.string.targets_location),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(marker.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            listOf(marker.oblastName, locationTypeTitle(marker.locationType)).distinct().joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            coordinates(marker.point.lat, marker.point.lon),
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
        )
        if (marker.isRegionWide) {
            Text(
                stringResource(Res.string.targets_region_wide_position),
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun EstimatedNowRow(position: InterpolatedPosition, now: Long) {
    TimelineItem(
        dotColor = radarColors.warning,
        hollow = true,
        drawLineBelow = true,
        drawLineAbove = false,
    ) {
        Text(
            stringResource(Res.string.targets_now, formatTime(Instant.fromEpochMilliseconds(now))),
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            stringResource(position.mode.titleRes),
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            coordinates(position.lat, position.lon),
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
        )
    }
}

@Composable
private fun TimelineRow(
    sample: TrackSample,
    isLatest: Boolean,
    isOldest: Boolean,
    level: ThreatLevel,
    localNow: Instant,
) {
    TimelineItem(
        dotColor = levelColor(level),
        hollow = false,
        drawLineAbove = true,
        drawLineBelow = !isOldest,
    ) {
        Row {
            Text(formatClock(sample.t), fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
            Spacer(Modifier.width(8.dp))
            Text(
                formatAgo(Instant.fromEpochMilliseconds(sample.t), localNow),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (isLatest) {
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(Res.string.targets_latest_report),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Text(locationLabel(sample), style = MaterialTheme.typography.bodyMedium)
        Text(
            coordinates(sample.lat, sample.lon),
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
        )
    }
}

/** A row of the vertical timeline: a dot on a connecting line, with content to the right. */
@Composable
private fun TimelineItem(
    dotColor: Color,
    hollow: Boolean,
    drawLineAbove: Boolean,
    drawLineBelow: Boolean,
    content: @Composable () -> Unit,
) {
    val lineColor = MaterialTheme.colorScheme.outlineVariant
    Row(Modifier.padding(horizontal = 16.dp).height(IntrinsicSize.Min)) {
        Box(Modifier.width(20.dp).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.width(2.dp).height(6.dp).background(if (drawLineAbove) lineColor else Color.Transparent))
                Box(
                    Modifier
                        .size(12.dp)
                        .then(
                            if (hollow) {
                                Modifier.border(2.dp, dotColor, CircleShape)
                            } else {
                                Modifier.background(dotColor, CircleShape)
                            },
                        ),
                )
                Box(Modifier.width(2.dp).weight(1f).background(if (drawLineBelow) lineColor else Color.Transparent))
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.padding(bottom = 12.dp)) { content() }
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier) {
    Column(
        modifier
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StatusTag(active: Boolean) {
    val color = if (active) radarColors.dangerText else MaterialTheme.colorScheme.onSurfaceVariant
    Text(
        stringResource(if (active) Res.string.targets_badge_active else Res.string.targets_badge_cleared),
        Modifier
            .background(color.copy(alpha = STATUS_TINT), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 1.dp),
        color = color,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
private fun levelColor(level: ThreatLevel) = if (level == ThreatLevel.Red) radarColors.danger else radarColors.warning

/** Target type card: icon, model, maker, role and whether the model was reported or is inferred. */
@Composable
private fun ProfileCard(
    profile: TargetProfile,
    level: ThreatLevel,
    headingDeg: Float,
    id: String?,
    alertIds: List<String>,
) {
    Row(
        Modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        TargetIcon(
            kind = profile.kind,
            headingDeg = headingDeg,
            color = levelColor(level),
            size = 44.dp,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            ProfileTitle(profile)
            LabelValue(stringResource(Res.string.targets_label_class), profile.kind.title())
            LabelValue(stringResource(Res.string.targets_label_make), profile.makeTitle())
            LabelValue(stringResource(Res.string.targets_label_role), profile.roleTitle())
            profile.cruiseSpeedKmh?.let {
                LabelValue(
                    stringResource(Res.string.targets_label_typical_speed),
                    stringResource(Res.string.unit_speed_range, it.first, it.last),
                )
            }
            id?.let { LabelValue(stringResource(Res.string.targets_label_id), it) }
            if (alertIds.isNotEmpty()) {
                LabelValue(stringResource(Res.string.targets_label_alerts), alertIds.joinToString(", ") { "#$it" })
            }
            if (profile.source == TargetProfile.Source.Probable) {
                Text(
                    stringResource(Res.string.targets_probable_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** The model's name, tagged with whether an alert reported it or it is inferred. */
@Composable
private fun ProfileTitle(profile: TargetProfile) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            profile.modelTitle(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f, fill = false),
        )
        Spacer(Modifier.width(8.dp))
        val reported = profile.source == TargetProfile.Source.Reported
        Text(
            stringResource(if (reported) Res.string.targets_badge_reported else Res.string.targets_badge_probable),
            Modifier
                .background(
                    (if (reported) radarColors.ok else radarColors.warning).copy(alpha = STATUS_TINT),
                    RoundedCornerShape(4.dp),
                )
                .padding(horizontal = 6.dp, vertical = 1.dp),
            color = if (reported) radarColors.okText else radarColors.warningText,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun LabelValue(label: String, value: String) {
    Row {
        Text("$label  ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun RouteStopRow(index: Int, stop: ArrivalPrediction, now: Long) {
    Row(
        Modifier.padding(horizontal = 16.dp, vertical = 3.dp).fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(22.dp).background(radarColors.warning, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("${index + 1}", color = radarColors.onWarning, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                stop.place.localName() + if (stop.place.isFavorite) " ★" else "",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                stringResource(Res.string.targets_km_ahead, stop.distanceKm.toInt()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                stringResource(Res.string.unit_minutes_approx, stop.etaMinutes),
                fontWeight = FontWeight.Bold,
                color = radarColors.warningText,
            )
            Text(
                stringResource(
                    Res.string.targets_at_time,
                    formatTime(Instant.fromEpochMilliseconds(now + stop.etaMinutes * 60_000L)),
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun locationLabel(sample: TrackSample): String =
    listOfNotNull(sample.title, sample.oblastUid?.let { Regions.oblast(it)?.nameEn }).distinct().joinToString(" · ")

@Composable
private fun motionLabel(position: InterpolatedPosition?): String? {
    val speed = position?.speedKmh?.toInt() ?: return null
    val heading = position.headingDeg ?: return stringResource(Res.string.unit_speed_approx, speed)
    return stringResource(Res.string.unit_motion, speed, compassTitle(heading))
}

@Composable
private fun coordinates(lat: Double, lon: Double): String =
    stringResource(Res.string.coordinates_lat_lon, formatCoord(lat), formatCoord(lon))

/** Which of the eight compass points [deg] is closest to, counting clockwise from 0 for north to 7 for north-west. */
internal fun compassPoint(deg: Double): Int = (((deg % 360) + 382.5) / 45).toInt() % 8

internal fun compass(deg: Double): String = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")[compassPoint(deg)]

@Composable
private fun PreviewPanel(selectedTrackId: String?, dronesOnly: Boolean = true, theme: ThemeMode = ThemeMode.Dark) {
    val state = PreviewData.state(theme, dronesOnly = dronesOnly)
    RadarTheme(theme) {
        TargetsPanel(
            state.tracks, 0, TrackPredictor.cityPlaces, selectedTrackId,
            onSelect = {},
            onClose = {},
            clock = PreviewData::nowMs,
        )
    }
}

@Preview(name = "Targets · list · dark", widthDp = 380, heightDp = 640)
@Composable
private fun TargetsListDarkPreview() = PreviewPanel(selectedTrackId = null)

@Preview(name = "Targets · list · light", widthDp = 380, heightDp = 640)
@Composable
private fun TargetsListLightPreview() = PreviewPanel(selectedTrackId = null, theme = ThemeMode.Light)

@Preview(name = "Targets · list · all types", widthDp = 380, heightDp = 900)
@Composable
private fun TargetsListAllTypesPreview() = PreviewPanel(selectedTrackId = null, dronesOnly = false)

@Preview(name = "Targets · detail · cruise missile", widthDp = 380, heightDp = 1100)
@Composable
private fun TargetDetailMissilePreview() {
    val state = PreviewData.state(dronesOnly = false)
    val missile = state.tracks.filter { it.type == ThreatType.CruiseMissiles }.maxByOrNull { it.samples.size }?.id
    PreviewPanel(missile ?: PreviewData.busiestTrackId(state), dronesOnly = false)
}

@Preview(name = "Targets · detail · dark", widthDp = 380, heightDp = 1100)
@Composable
private fun TargetDetailDarkPreview() = PreviewPanel(PreviewData.busiestTrackId(PreviewData.state()))

@Preview(name = "Targets · detail · light", widthDp = 380, heightDp = 1100)
@Composable
private fun TargetDetailLightPreview() =
    PreviewPanel(PreviewData.busiestTrackId(PreviewData.state(ThemeMode.Light)), theme = ThemeMode.Light)

@Preview(name = "Targets · untracked threat", widthDp = 380, heightDp = 640)
@Composable
private fun ThreatDetailPreview() {
    val state = PreviewData.state()
    val threat = state.threats.firstOrNull { marker -> state.allTracks.none { marker.id in it.markerIds } }
        ?: state.threats.first()
    RadarTheme(ThemeMode.Dark) {
        TargetsPanel(
            state.tracks, 0, TrackPredictor.cityPlaces,
            selectedTrackId = null,
            onSelect = {},
            onClose = {},
            clock = PreviewData::nowMs,
            selectedThreat = threat,
        )
    }
}
