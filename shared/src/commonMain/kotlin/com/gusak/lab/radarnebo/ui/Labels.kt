package com.gusak.lab.radarnebo.ui

import androidx.compose.runtime.Composable
import com.gusak.lab.radarnebo.data.ThreatLevel
import com.gusak.lab.radarnebo.data.ThreatType
import com.gusak.lab.radarnebo.geo.PlaceLanguage
import com.gusak.lab.radarnebo.geo.PlaceName
import com.gusak.lab.radarnebo.tracking.Place
import com.gusak.lab.radarnebo.tracking.PositionMode
import com.gusak.lab.radarnebo.tracking.TargetClassifier
import com.gusak.lab.radarnebo.tracking.TargetKind
import com.gusak.lab.radarnebo.tracking.TargetProfile
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import radarnebo.shared.generated.resources.Res
import radarnebo.shared.generated.resources.compass_e
import radarnebo.shared.generated.resources.compass_n
import radarnebo.shared.generated.resources.compass_ne
import radarnebo.shared.generated.resources.compass_nw
import radarnebo.shared.generated.resources.compass_s
import radarnebo.shared.generated.resources.compass_se
import radarnebo.shared.generated.resources.compass_sw
import radarnebo.shared.generated.resources.compass_w
import radarnebo.shared.generated.resources.kind_aeroballistic_missile
import radarnebo.shared.generated.resources.kind_air_defense
import radarnebo.shared.generated.resources.kind_attack_drone
import radarnebo.shared.generated.resources.kind_ballistic_missile
import radarnebo.shared.generated.resources.kind_cruise_missile
import radarnebo.shared.generated.resources.kind_decoy_drone
import radarnebo.shared.generated.resources.kind_guided_bomb
import radarnebo.shared.generated.resources.kind_jet_drone
import radarnebo.shared.generated.resources.kind_mig31k
import radarnebo.shared.generated.resources.kind_recon_drone
import radarnebo.shared.generated.resources.kind_strategic_bomber
import radarnebo.shared.generated.resources.kind_tactical_aircraft
import radarnebo.shared.generated.resources.level_red
import radarnebo.shared.generated.resources.level_red_full
import radarnebo.shared.generated.resources.level_yellow
import radarnebo.shared.generated.resources.level_yellow_full
import radarnebo.shared.generated.resources.location_type_city
import radarnebo.shared.generated.resources.location_type_hromada
import radarnebo.shared.generated.resources.location_type_oblast
import radarnebo.shared.generated.resources.location_type_raion
import radarnebo.shared.generated.resources.place_name_language
import radarnebo.shared.generated.resources.profile_air_defense_make
import radarnebo.shared.generated.resources.profile_air_defense_role
import radarnebo.shared.generated.resources.profile_ballistic_missile_make
import radarnebo.shared.generated.resources.profile_ballistic_missile_role
import radarnebo.shared.generated.resources.profile_cruise_missile_make
import radarnebo.shared.generated.resources.profile_cruise_missile_role
import radarnebo.shared.generated.resources.profile_gerbera_role
import radarnebo.shared.generated.resources.profile_guided_bomb_model
import radarnebo.shared.generated.resources.profile_guided_bomb_role
import radarnebo.shared.generated.resources.profile_jet_shahed_make
import radarnebo.shared.generated.resources.profile_jet_shahed_role
import radarnebo.shared.generated.resources.profile_kinzhal_role
import radarnebo.shared.generated.resources.profile_make_russia
import radarnebo.shared.generated.resources.profile_mig31k_role
import radarnebo.shared.generated.resources.profile_missile_unreported
import radarnebo.shared.generated.resources.profile_recon_drone_role
import radarnebo.shared.generated.resources.profile_shahed_make
import radarnebo.shared.generated.resources.profile_shahed_role
import radarnebo.shared.generated.resources.profile_strategic_bomber_role
import radarnebo.shared.generated.resources.profile_tactical_aircraft_role
import radarnebo.shared.generated.resources.profile_unknown_role
import radarnebo.shared.generated.resources.targets_position_extrapolated
import radarnebo.shared.generated.resources.targets_position_held
import radarnebo.shared.generated.resources.targets_position_interpolated
import radarnebo.shared.generated.resources.threat_air_defense
import radarnebo.shared.generated.resources.threat_ballistic_missiles
import radarnebo.shared.generated.resources.threat_cruise_missiles
import radarnebo.shared.generated.resources.threat_drones
import radarnebo.shared.generated.resources.threat_guided_bombs
import radarnebo.shared.generated.resources.threat_mig31k_departure
import radarnebo.shared.generated.resources.threat_missiles
import radarnebo.shared.generated.resources.threat_strategic_aviation
import radarnebo.shared.generated.resources.threat_tactical_aviation
import radarnebo.shared.generated.resources.threat_unknown

// The names of core's enums in the device's language. Core stays free of UI resources; its English labels are
// for logs and the server.

internal val TargetKind.titleRes: StringResource
    get() = when (this) {
        TargetKind.AttackDrone -> Res.string.kind_attack_drone
        TargetKind.JetDrone -> Res.string.kind_jet_drone
        TargetKind.DecoyDrone -> Res.string.kind_decoy_drone
        TargetKind.ReconDrone -> Res.string.kind_recon_drone
        TargetKind.CruiseMissile -> Res.string.kind_cruise_missile
        TargetKind.BallisticMissile -> Res.string.kind_ballistic_missile
        TargetKind.AeroballisticMissile -> Res.string.kind_aeroballistic_missile
        TargetKind.GuidedBomb -> Res.string.kind_guided_bomb
        TargetKind.TacticalAircraft -> Res.string.kind_tactical_aircraft
        TargetKind.StrategicBomber -> Res.string.kind_strategic_bomber
        TargetKind.MiG31K -> Res.string.kind_mig31k
        TargetKind.AirDefense -> Res.string.kind_air_defense
        TargetKind.Unknown -> Res.string.threat_unknown
    }

internal val ThreatType.titleRes: StringResource
    get() = when (this) {
        ThreatType.Drones -> Res.string.threat_drones
        ThreatType.BallisticMissiles -> Res.string.threat_ballistic_missiles
        ThreatType.CruiseMissiles -> Res.string.threat_cruise_missiles
        ThreatType.UnspecifiedMissiles -> Res.string.threat_missiles
        ThreatType.GuidedBombs -> Res.string.threat_guided_bombs
        ThreatType.TacticalAviation -> Res.string.threat_tactical_aviation
        ThreatType.StrategicAviation -> Res.string.threat_strategic_aviation
        ThreatType.Mig31k -> Res.string.threat_mig31k_departure
        ThreatType.AirDefense -> Res.string.threat_air_defense
        ThreatType.Unknown -> Res.string.threat_unknown
    }

/** "Red", "Yellow". */
internal val ThreatLevel.titleRes: StringResource
    get() = when (this) {
        ThreatLevel.Red -> Res.string.level_red
        ThreatLevel.Yellow -> Res.string.level_yellow
    }

/** "Red level", "Yellow level". */
internal val ThreatLevel.fullTitleRes: StringResource
    get() = when (this) {
        ThreatLevel.Red -> Res.string.level_red_full
        ThreatLevel.Yellow -> Res.string.level_yellow_full
    }

@Composable
internal fun TargetKind.title(): String = stringResource(titleRes)

@Composable
internal fun ThreatType.title(): String = stringResource(titleRes)

@Composable
internal fun ThreatLevel.title(): String = stringResource(titleRes)

@Composable
internal fun ThreatLevel.fullTitle(): String = stringResource(fullTitleRes)

/** How a target's current position was worked out. */
internal val PositionMode.titleRes: StringResource
    get() = when (this) {
        PositionMode.Interpolated -> Res.string.targets_position_interpolated
        PositionMode.Extrapolated -> Res.string.targets_position_extrapolated
        PositionMode.Held -> Res.string.targets_position_held
    }

private val compassPoints = listOf(
    Res.string.compass_n,
    Res.string.compass_ne,
    Res.string.compass_e,
    Res.string.compass_se,
    Res.string.compass_s,
    Res.string.compass_sw,
    Res.string.compass_w,
    Res.string.compass_nw,
)

/** "N", "NE", ...: the eight-point compass direction a heading of [deg] degrees points to. */
@Composable
internal fun compassTitle(deg: Double): String = stringResource(compassPoints[compassPoint(deg)])

/** "oblast", "raion", "city", "hromada"; an alert's other location types show as they come. */
@Composable
internal fun locationTypeTitle(locationType: String): String {
    val res = when (locationType) {
        "oblast" -> Res.string.location_type_oblast
        "raion" -> Res.string.location_type_raion
        "city" -> Res.string.location_type_city
        "hromada" -> Res.string.location_type_hromada
        else -> return locationType
    }
    return stringResource(res)
}

// Core has one profile per TargetKind, so the kind identifies the profile's make and role. Model names stay as
// they are, apart from those that are descriptions rather than names.

/** The profile's model: a name such as "Shahed-136 / Geran-2", or a description where there is no name. */
@Composable
internal fun TargetProfile.modelTitle(): String = when {
    kind == TargetKind.AirDefense -> stringResource(Res.string.threat_air_defense)
    kind == TargetKind.Unknown -> stringResource(Res.string.threat_unknown)
    kind == TargetKind.GuidedBomb -> stringResource(Res.string.profile_guided_bomb_model)
    // A missile alert that names no type borrows the cruise missile profile under another model.
    kind == TargetKind.CruiseMissile && model != TargetClassifier.all.first { it.kind == kind }.model ->
        stringResource(Res.string.profile_missile_unreported)
    else -> model
}

/** Who makes the profile's model; null for an unknown threat, whose maker core shows as a dash. */
private val TargetProfile.makeRes: StringResource?
    get() = when (kind) {
        TargetKind.AttackDrone -> Res.string.profile_shahed_make
        TargetKind.JetDrone -> Res.string.profile_jet_shahed_make
        TargetKind.CruiseMissile -> Res.string.profile_cruise_missile_make
        TargetKind.BallisticMissile -> Res.string.profile_ballistic_missile_make
        TargetKind.AirDefense -> Res.string.profile_air_defense_make
        TargetKind.DecoyDrone,
        TargetKind.ReconDrone,
        TargetKind.AeroballisticMissile,
        TargetKind.GuidedBomb,
        TargetKind.TacticalAircraft,
        TargetKind.StrategicBomber,
        TargetKind.MiG31K,
        -> Res.string.profile_make_russia
        TargetKind.Unknown -> null
    }

private val TargetProfile.roleRes: StringResource
    get() = when (kind) {
        TargetKind.AttackDrone -> Res.string.profile_shahed_role
        TargetKind.JetDrone -> Res.string.profile_jet_shahed_role
        TargetKind.DecoyDrone -> Res.string.profile_gerbera_role
        TargetKind.ReconDrone -> Res.string.profile_recon_drone_role
        TargetKind.CruiseMissile -> Res.string.profile_cruise_missile_role
        TargetKind.BallisticMissile -> Res.string.profile_ballistic_missile_role
        TargetKind.AeroballisticMissile -> Res.string.profile_kinzhal_role
        TargetKind.GuidedBomb -> Res.string.profile_guided_bomb_role
        TargetKind.TacticalAircraft -> Res.string.profile_tactical_aircraft_role
        TargetKind.StrategicBomber -> Res.string.profile_strategic_bomber_role
        TargetKind.MiG31K -> Res.string.profile_mig31k_role
        TargetKind.AirDefense -> Res.string.profile_air_defense_role
        TargetKind.Unknown -> Res.string.profile_unknown_role
    }

@Composable
internal fun TargetProfile.makeTitle(): String = makeRes?.let { stringResource(it) } ?: make

@Composable
internal fun TargetProfile.roleTitle(): String = stringResource(roleRes)

/** The language to name places in: the device's, with Russian taking Ukrainian, as the string resources do. */
@Composable
internal fun placeLanguage(): PlaceLanguage = when (stringResource(Res.string.place_name_language)) {
    "uk" -> PlaceLanguage.Ukrainian
    "nl" -> PlaceLanguage.Dutch
    else -> PlaceLanguage.English
}

/** This name in the device's language. */
@Composable
internal fun PlaceName.local(): String = of(placeLanguage())

/** A settlement's name in the device's language; a favorite's name as its user gave it. */
@Composable
internal fun Place.localName(): String = names?.of(placeLanguage()) ?: name
