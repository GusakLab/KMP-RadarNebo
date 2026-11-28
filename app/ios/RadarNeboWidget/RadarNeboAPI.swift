import Foundation
import os

/// Reads the RadarNebo server's `/v1` API, the same endpoints as the app's `RadarNeboApi`. The widget calls no
/// Kotlin: the `/v1` contract, which only ever grows, is what it shares with the app.
///
/// Every call answers nil on any failure, and logs why; the widget then keeps showing what it has.
struct RadarNeboAPI {
    let endpoint: ServerEndpoint
    var session: URLSession = .shared

    func activeAlerts() async -> ActiveAlertsResponse? {
        await get("/v1/alerts/active.json")
    }

    /// The tracks in flight. An older server ignores `active` and sends every track; the caller filters them again.
    func activeTracks() async -> DroneTracksResponse? {
        await get("/v1/drones/tracks.json?active=true")
    }

    /// Where every target the server draws is now, interpolated or dead-reckoned by the server.
    func positions() async -> DronePositionsResponse? {
        await get("/v1/drones/positions.json")
    }

    func targetStats() async -> TargetStatsResponse? {
        await get("/v1/drones/stats.json")
    }

    private func get<Response: Decodable>(_ path: String) async -> Response? {
        guard let url = URL(string: endpoint.baseURL + path) else {
            Self.log.error("Not a server URL: \(endpoint.baseURL, privacy: .public)")
            return nil
        }
        var request = URLRequest(url: url, timeoutInterval: Self.timeout)
        if !endpoint.accessKey.isEmpty {
            request.setValue("Bearer \(endpoint.accessKey)", forHTTPHeaderField: "Authorization")
        }
        do {
            let (data, response) = try await session.data(for: request)
            let status = (response as? HTTPURLResponse)?.statusCode ?? 0
            guard status == 200 else {
                Self.log.error("GET \(path, privacy: .public) answered \(status)")
                return nil
            }
            return try JSONDecoder().decode(Response.self, from: data)
        } catch {
            Self.log.error("GET \(path, privacy: .public) failed: \(error.localizedDescription, privacy: .public)")
            return nil
        }
    }

    /// The app's request timeout.
    private static let timeout: TimeInterval = 15
    private static let log = Logger(subsystem: "com.gusak.lab.radarnebo.widget", category: "server")
}

/// The server and key the build baked in from `client.properties`, as the app's `ServerDefaults`: a blank server
/// means the deployed one, and a blank key sends none. The description masks the key, so it never reaches a log.
struct ServerEndpoint: CustomStringConvertible {
    /// The server's address without a trailing slash.
    let baseURL: String
    let accessKey: String

    init(url: String, accessKey: String) {
        var base = url.trimmingCharacters(in: .whitespaces)
        if base.isEmpty { base = Self.defaultServerURL }
        while base.hasSuffix("/") { base.removeLast() }
        baseURL = base
        self.accessKey = accessKey.trimmingCharacters(in: .whitespaces)
    }

    var description: String {
        "ServerEndpoint(\(baseURL), key: \(accessKey.isEmpty ? "none" : "***"))"
    }

    /// The endpoint in `ClientConfig.plist`, which `Configuration/write-client-config.sh` writes into the widget's
    /// bundle; without that file, the deployed server and no key.
    static func bundled(in bundle: Bundle = .main) -> ServerEndpoint {
        let values = bundle.url(forResource: "ClientConfig", withExtension: "plist")
            .flatMap { NSDictionary(contentsOf: $0) as? [String: String] } ?? [:]
        return ServerEndpoint(url: values["ServerURL"] ?? "", accessKey: values["AccessKey"] ?? "")
    }

    /// The deployed RadarNebo server, the app's `RadarNeboApi.DEFAULT_SERVER_URL`.
    static let defaultServerURL = "https://radar-nebo.worxbend.com"
}
