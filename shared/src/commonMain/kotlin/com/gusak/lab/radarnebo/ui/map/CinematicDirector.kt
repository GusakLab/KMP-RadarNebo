package com.gusak.lab.radarnebo.ui.map

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalInspectionMode
import com.gusak.lab.radarnebo.data.FavoriteLocation
import com.gusak.lab.radarnebo.domain.ProximityHit
import com.gusak.lab.radarnebo.domain.ThreatMarker
import com.gusak.lab.radarnebo.geo.GeoPoint
import com.gusak.lab.radarnebo.ui.title
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import radarnebo.shared.generated.resources.Res
import radarnebo.shared.generated.resources.cinematic_active_threats
import radarnebo.shared.generated.resources.cinematic_distance
import radarnebo.shared.generated.resources.cinematic_favorite_clear
import radarnebo.shared.generated.resources.cinematic_no_threats_within
import radarnebo.shared.generated.resources.cinematic_overview
import radarnebo.shared.generated.resources.cinematic_region_wide
import radarnebo.shared.generated.resources.cinematic_threat_near
import radarnebo.shared.generated.resources.cinematic_tracking
import kotlin.math.max

/** One camera "shot" in cinematic mode, framing its [subject]. */
internal data class CinematicShot(
    val key: String,
    val subject: Subject,
    val focus: GeoPoint,
    val zoom: Float,
    val threatId: String? = null,
) {
    /** What a shot is about, which its caption describes. */
    sealed interface Subject {
        data class ThreatNearFavorite(val hit: ProximityHit) : Subject
        data class FavoriteClear(val favorite: FavoriteLocation, val radiusKm: Int) : Subject
        data class Hotspot(val threat: ThreatMarker) : Subject
        data class Overview(val threatCount: Int) : Subject
    }
}

/** The shot's caption headline: "THREAT NEAR HOME", "KYIV · CLEAR". */
@Composable
internal fun CinematicShot.title(): String = when (val s = subject) {
    is CinematicShot.Subject.ThreatNearFavorite ->
        stringResource(Res.string.cinematic_threat_near, s.hit.favorite.name.uppercase())
    is CinematicShot.Subject.FavoriteClear ->
        stringResource(Res.string.cinematic_favorite_clear, s.favorite.name.uppercase())
    is CinematicShot.Subject.Hotspot -> stringResource(Res.string.cinematic_tracking, s.threat.title.uppercase())
    is CinematicShot.Subject.Overview -> stringResource(Res.string.cinematic_overview)
}

/** The line under the shot's headline: the threat and how near it is, or what the shot shows. */
@Composable
internal fun CinematicShot.subtitle(): String = when (val s = subject) {
    is CinematicShot.Subject.ThreatNearFavorite -> {
        val hit = s.hit
        val where = if (hit.insideRegion) {
            stringResource(Res.string.cinematic_region_wide, hit.threat.oblastName)
        } else {
            stringResource(Res.string.cinematic_distance, hit.distanceKm.toInt(), hit.threat.title)
        }
        listOf(hit.threat.type.title(), hit.threat.level.title().uppercase(), where).joinToString(" · ")
    }
    is CinematicShot.Subject.FavoriteClear -> stringResource(Res.string.cinematic_no_threats_within, s.radiusKm)
    is CinematicShot.Subject.Hotspot ->
        listOf(s.threat.type.title(), s.threat.level.title().uppercase(), s.threat.oblastName).joinToString(" · ")
    is CinematicShot.Subject.Overview ->
        pluralStringResource(Res.plurals.cinematic_active_threats, s.threatCount, s.threatCount)
}

internal object ShotPlanner {
    private const val UKRAINE_SPAN_KM = 1300f

    /**
     * Threats near points of interest come first. With nothing nearby, the camera patrols the
     * favorites and then the busiest threats so the screen keeps telling a story.
     */
    fun plan(
        proximity: List<ProximityHit>,
        favorites: List<FavoriteLocation>,
        threats: List<ThreatMarker>,
        radiusKm: Int,
    ): List<CinematicShot> {
        if (proximity.isNotEmpty()) return proximity.map { threatNearFavorite(it, radiusKm) }
        val patrol = favorites.map { favoriteClear(it, radiusKm) }
        val hotspots = threats.take(4).map(::hotspot)
        val overview = CinematicShot(
            key = "overview",
            subject = CinematicShot.Subject.Overview(threats.size),
            focus = MapProjection.toGeo(MapProjection.bounds.center),
            zoom = 1f,
        )
        return listOf(overview) + patrol + hotspots
    }

    private fun threatNearFavorite(hit: ProximityHit, radiusKm: Int): CinematicShot {
        val f = hit.favorite.point
        val t = hit.threat.point
        val span = max(max(hit.distanceKm.toFloat() * 3f, radiusKm * 2.6f), 60f)
        return CinematicShot(
            key = "hit:${hit.favorite.id}:${hit.threat.id}",
            subject = CinematicShot.Subject.ThreatNearFavorite(hit),
            focus = if (hit.insideRegion) f else GeoPoint((f.lat + t.lat) / 2, (f.lon + t.lon) / 2),
            zoom = zoomForSpan(span),
            threatId = hit.threat.id,
        )
    }

    private fun favoriteClear(favorite: FavoriteLocation, radiusKm: Int) = CinematicShot(
        key = "fav:${favorite.id}",
        subject = CinematicShot.Subject.FavoriteClear(favorite, radiusKm),
        focus = favorite.point,
        zoom = zoomForSpan(radiusKm * 3.5f),
    )

    private fun hotspot(threat: ThreatMarker) = CinematicShot(
        key = "hot:${threat.id}",
        subject = CinematicShot.Subject.Hotspot(threat),
        focus = threat.point,
        zoom = zoomForSpan(if (threat.isRegionWide) 320f else 160f),
        threatId = threat.id,
    )

    private fun zoomForSpan(spanKm: Float) = (UKRAINE_SPAN_KM / spanKm).coerceIn(1.5f, MapCamera.MAX_ZOOM)
}

/**
 * Runs the cinematic camera through [CinematicShot]s. With [start], it opens already framing that shot
 * and holds it: IDE previews and screenshots render only the first frames, before any fly-to.
 */
@Stable
internal class CinematicDirector(private val start: CinematicShot? = null) {
    private val startCenter = start?.let { MapProjection.toWorld(it.focus) } ?: MapCamera.Overview.center
    private val cx = Animatable(startCenter.x)
    private val cy = Animatable(startCenter.y)
    private val zoom = Animatable(start?.zoom ?: MapCamera.Overview.zoom)

    var currentShot by mutableStateOf(start)
        private set
    var shotIndex by mutableStateOf(0)
        private set
    var shotCount by mutableStateOf(0)
        private set

    val camera: MapCamera get() = MapCamera(Offset(cx.value, cy.value), zoom.value)

    suspend fun run(shots: State<List<CinematicShot>>) {
        if (start != null) {
            shotCount = shots.value.size
            shotIndex = shots.value.indexOf(start).coerceAtLeast(0)
            awaitCancellation()
        }
        var index = 0
        var lastKey: String? = null
        while (true) {
            val list = shots.value
            if (list.isEmpty()) {
                delay(500)
                continue
            }
            // A new threat near a point of interest preempts the patrol order.
            val urgent = list.firstOrNull {
                it.subject is CinematicShot.Subject.ThreatNearFavorite && it.key != lastKey
            }
            val shot = if (urgent != null && currentShot?.subject !is CinematicShot.Subject.ThreatNearFavorite) {
                urgent
            } else {
                list[index % list.size]
            }
            shotIndex = list.indexOf(shot)
            shotCount = list.size
            currentShot = shot
            lastKey = shot.key
            flyTo(MapProjection.toWorld(shot.focus), shot.zoom)
            drift(shot)
            index = shotIndex + 1
        }
    }

    /** Fly-to with a zoom-out arc so long hops read as travel instead of a jump cut. */
    private suspend fun flyTo(target: Offset, targetZoom: Float) = coroutineScope {
        val distance = (target - Offset(cx.value, cy.value)).getDistance()
        val closest = minOf(zoom.value, targetZoom)
        val arcZoom = if (distance > 1.2f) max(1f, closest * 0.45f) else closest
        val duration = (1800 + distance * 260).toInt().coerceAtMost(3600)
        launch { cx.animateTo(target.x, tween(duration, easing = FastOutSlowInEasing)) }
        launch { cy.animateTo(target.y, tween(duration, easing = FastOutSlowInEasing)) }
        launch {
            zoom.animateTo(arcZoom, tween(duration / 2, easing = FastOutSlowInEasing))
            zoom.animateTo(targetZoom, tween(duration / 2, easing = FastOutSlowInEasing))
        }
    }

    /** Slow push-in while holding on the subject, like a documentary camera. */
    private suspend fun drift(shot: CinematicShot) = coroutineScope {
        val hold = if (shot.subject is CinematicShot.Subject.ThreatNearFavorite) 7000 else 5000
        val nudge = 0.15f / shot.zoom
        launch { zoom.animateTo(shot.zoom * 1.2f, tween(hold, easing = LinearEasing)) }
        launch { cx.animateTo(cx.value + nudge, tween(hold, easing = LinearEasing)) }
    }
}

@Composable
internal fun rememberCinematicDirector(shots: List<CinematicShot>): CinematicDirector {
    val preview = LocalInspectionMode.current
    val director = remember {
        // The shot the live director would pick first: a threat near a favorite, else the first in order.
        val first = shots.firstOrNull { it.subject is CinematicShot.Subject.ThreatNearFavorite } ?: shots.firstOrNull()
        CinematicDirector(start = if (preview) first else null)
    }
    val latest = rememberUpdatedState(shots)
    LaunchedEffect(director) { director.run(latest) }
    return director
}
