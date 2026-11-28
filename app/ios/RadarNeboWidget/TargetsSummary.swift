import Foundation

/// What the widget shows, as the app's `TargetsSummary` for the Android widget: where the targets in the air are,
/// which oblasts are under alert, and how many targets there were lately.
struct TargetsSummary: Codable, Equatable {
    /// One position per target in the air.
    let targets: [Target]
    /// Oblasts under an alert, by uid: true when it covers the whole oblast, false for part of it.
    let alertedOblasts: [Int: Bool]
    /// Nil when the server has no stats (an older server) or did not answer for them.
    let stats: Stats?
    /// The server serves simulated data, which the widget must label as such.
    let simulated: Bool
    /// When the widget fetched it.
    let updatedAt: Date

    struct Target: Codable, Equatable {
        let lat: Double
        let lon: Double
        /// A red alert level; otherwise yellow, a preliminary warning.
        let isRed: Bool
    }

    struct Stats: Codable, Equatable {
        let today: Int
        let yesterday: Int
        let thisMonth: Int
        /// The last 14 Kyiv days, oldest first, ending with today; empty from older servers.
        let days: [DayCount]
    }

    /// How many targets were in the air on `date`, a Kyiv calendar day as ISO-8601 (`2026-11-28`).
    struct DayCount: Codable, Equatable {
        let date: String
        let count: Int
    }
}

extension TargetsSummary {
    /// The summary of the server's answers, fetched at `updatedAt`. The targets are the positions of the tracks the
    /// server calls active, which it rechecks at every poll as the app's `TrackInterpolator.isActive` does.
    static func of(
        alerts: [Alert],
        tracks: DroneTracksResponse,
        positions: DronePositionsResponse,
        stats: TargetStatsResponse?,
        oblasts: Oblasts,
        updatedAt: Date
    ) -> TargetsSummary {
        let active = Set(tracks.tracks.filter(\.active).map(\.id))
        return TargetsSummary(
            targets: positions.positions
                .filter { active.contains($0.trackId) }
                .map { Target(lat: $0.lat, lon: $0.lon, isRed: $0.level != "Yellow") },
            alertedOblasts: alertedOblasts(alerts, oblasts: oblasts),
            stats: stats.map {
                Stats(today: $0.today, yesterday: $0.yesterday, thisMonth: $0.thisMonth, days: $0.days ?? [])
            },
            simulated: tracks.simulated == true || stats?.simulated == true,
            updatedAt: updatedAt
        )
    }

    /// Oblasts under an air raid alert or one with threats, as `BuildThreatPictureUseCase.alertedOblasts` finds
    /// them: true when an alert covers the whole oblast, false when they cover only part of it.
    static func alertedOblasts(_ alerts: [Alert], oblasts: Oblasts) -> [Int: Bool] {
        var result: [Int: Bool] = [:]
        for alert in alerts where (alert.alertType ?? "air_raid") == "air_raid" || !(alert.threats ?? []).isEmpty {
            guard let uid = oblasts.uid(of: alert) else { continue }
            result[uid] = (result[uid] ?? false) || alert.locationType == "oblast"
        }
        return result
    }

    /// Example data for the widget gallery, with the Android widget preview's counts.
    static func example(at now: Date) -> TargetsSummary {
        TargetsSummary(
            targets: [
                Target(lat: 50.62, lon: 34.42, isRed: true),
                Target(lat: 49.86, lon: 35.62, isRed: true),
                Target(lat: 49.33, lon: 33.81, isRed: false),
            ],
            alertedOblasts: [20: true, 22: true, 19: false, 9: false],
            stats: Stats(
                today: 42,
                yesterday: 57,
                thisMonth: 1280,
                days: zip(15...28, [61, 88, 35, 70, 96, 102, 64, 48, 37, 52, 90, 74, 57, 42]).map {
                    DayCount(date: "2026-11-\($0)", count: $1)
                }
            ),
            simulated: false,
            updatedAt: now.addingTimeInterval(-60)
        )
    }
}
