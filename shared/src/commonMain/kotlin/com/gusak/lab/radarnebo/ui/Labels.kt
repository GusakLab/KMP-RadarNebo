package com.gusak.lab.radarnebo.ui

import androidx.compose.runtime.Composable
import com.gusak.lab.radarnebo.data.ThreatLevel
import com.gusak.lab.radarnebo.data.ThreatType
import com.gusak.lab.radarnebo.tracking.TargetKind
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import radarnebo.shared.generated.resources.Res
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
