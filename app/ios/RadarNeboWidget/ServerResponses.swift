import Foundation

// The parts of the server's `/v1` responses the widget reads, decoded like the app's core types. Fields the app gives
// a default are optional here, so a response without them still decodes; unknown fields are ignored.

/// `GET /v1/alerts/active.json`, in the alerts.in.ua format.
struct ActiveAlertsResponse: Decodable {
    let alerts: [Alert]?
}

struct Alert: Decodable {
    let locationType: String?
    let alertType: String?
    let locationOblast: String?
    let locationUid: String?
    /// Despite the name, alerts.in.ua puts the raion's or hromada's own UID here; the oblast's name decides.
    let locationOblastUid: LenientInt?
    let threats: [Threat]?

    /// Only whether an alert has threats matters here.
    struct Threat: Decodable {}

    enum CodingKeys: String, CodingKey {
        case locationType = "location_type"
        case alertType = "alert_type"
        case locationOblast = "location_oblast"
        case locationUid = "location_uid"
        case locationOblastUid = "location_oblast_uid"
        case threats
    }
}

/// A number in alerts.in.ua that older RadarNebo servers sent as a string, as the app's `LenientIntSerializer`
/// reads it: nil when it is neither.
struct LenientInt: Decodable {
    let value: Int?

    init(from decoder: Decoder) throws {
        let container = try decoder.singleValueContainer()
        if let number = try? container.decode(Int.self) {
            value = number
        } else if let text = try? container.decode(String.self) {
            value = Int(text.trimmingCharacters(in: .whitespacesAndNewlines))
        } else {
            value = nil
        }
    }
}

/// `GET /v1/drones/tracks.json`.
struct DroneTracksResponse: Decodable {
    let tracks: [Track]
    /// True when the server serves simulated data, which clients must label as such.
    let simulated: Bool?

    struct Track: Decodable {
        let id: String
        /// The server's verdict at its last poll: an alert for the target is open and its newest report is recent.
        let active: Bool
    }
}

/// `GET /v1/drones/positions.json`.
struct DronePositionsResponse: Decodable {
    let positions: [Position]

    struct Position: Decodable {
        let trackId: String
        let lat: Double
        let lon: Double
        /// `Red` or `Yellow`.
        let level: String
    }
}

/// `GET /v1/drones/stats.json`: targets in the air per Kyiv calendar period.
struct TargetStatsResponse: Decodable {
    let today: Int
    let yesterday: Int
    let thisMonth: Int
    let simulated: Bool?
    /// The last 14 days, oldest first, ending with today; missing from older servers.
    let days: [TargetsSummary.DayCount]?
}
