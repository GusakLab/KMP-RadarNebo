import XCTest

/// The widget's own reading of the server's answers, which mirrors the app's `TargetsSummary.of` and
/// `BuildThreatPictureUseCase.alertedOblasts`. Runs on macOS, against the sources of the widget.
final class TargetsSummaryTests: XCTestCase {
    private let oblasts = Oblasts.load(from: Bundle(for: TargetsSummaryTests.self))
    private let now = Date(timeIntervalSince1970: 1_795_891_021)

    func testOnlyTargetsInTheAirAreShown() throws {
        let tracks = try decode(DroneTracksResponse.self, """
            {"serverTime":1,"pollIntervalMs":15000,"lastUpstreamFetch":1,"tracks":[
              {"id":"flying","type":"Drones","level":"Red","active":true,"samples":[]},
              {"id":"ended","type":"Drones","level":"Red","active":false,"samples":[]}]}
            """)
        let positions = try decode(DronePositionsResponse.self, """
            {"at":1,"positions":[
              {"trackId":"flying","lat":50.4,"lon":30.5,"mode":"Extrapolated","level":"Yellow"},
              {"trackId":"ended","lat":49.9,"lon":36.2,"mode":"Held","level":"Red"}]}
            """)

        let summary = summary(tracks: tracks, positions: positions)

        XCTAssertEqual(summary.targets, [TargetsSummary.Target(lat: 50.4, lon: 30.5, isRed: false)])
    }

    func testOblastsUnderAlertAreMarkedWholeOrInPart() throws {
        let alerts = try decode(ActiveAlertsResponse.self, """
            {"alerts":[
              {"id":1,"location_type":"oblast","alert_type":"air_raid","location_oblast":"Харківська область"},
              {"id":2,"location_type":"raion","alert_type":"air_raid","location_oblast":"Київська область"}]}
            """)

        let alerted = TargetsSummary.alertedOblasts(alerts.alerts ?? [], oblasts: oblasts)

        XCTAssertEqual(alerted, [22: true, 14: false])
    }

    func testAnAlertOfAnotherKindShadesItsOblastOnlyWithThreats() throws {
        let alerts = try decode(ActiveAlertsResponse.self, """
            {"alerts":[
              {"id":1,"location_type":"hromada","alert_type":"artillery_shelling","location_oblast":"Сумська область"},
              {"id":2,"location_type":"hromada","alert_type":"artillery_shelling","location_oblast":"Донецька область",
               "threats":[{"threat_type":"drones"}]}]}
            """)

        let alerted = TargetsSummary.alertedOblasts(alerts.alerts ?? [], oblasts: oblasts)

        XCTAssertEqual(alerted, [28: false])
    }

    func testAnOblastUidCountsWhenTheNameIsUnknown() throws {
        let alerts = try decode(ActiveAlertsResponse.self, """
            {"alerts":[
              {"id":1,"location_type":"raion","location_oblast":"","location_oblast_uid":"22"},
              {"id":2,"location_type":"oblast","location_oblast":"","location_uid":"20"},
              {"id":3,"location_type":"hromada","location_oblast":"","location_oblast_uid":1234}]}
            """)

        let alerted = TargetsSummary.alertedOblasts(alerts.alerts ?? [], oblasts: oblasts)

        XCTAssertEqual(alerted, [22: false, 20: true])
    }

    func testOblastsAreFoundByTheirUkrainianOrEnglishName() {
        XCTAssertEqual(oblasts.uid(named: "Харківська область"), 22)
        XCTAssertEqual(oblasts.uid(named: " kharkiv oblast "), 22)
        XCTAssertEqual(oblasts.uid(named: "м. Київ"), 31)
        XCTAssertNil(oblasts.uid(named: "Kharkiv"))
    }

    func testEveryOblastButTheTwoCitiesHasAnOutline() {
        let outlined = oblasts.all.filter { $0.lonLat.count >= 6 }.map(\.uid)

        XCTAssertEqual(outlined.count, 25)
        XCTAssertFalse(outlined.contains(30))
        XCTAssertFalse(outlined.contains(31))
    }

    func testMissingStatsStillGiveASummary() {
        let summary = summary(stats: nil)

        XCTAssertNil(summary.stats)
    }

    func testStatsCarryTheDaysWhenTheServerSendsThem() throws {
        let stats = try decode(TargetStatsResponse.self, """
            {"serverTime":1,"today":148,"yesterday":163,"thisMonth":4010,"simulated":false,
             "days":[{"date":"2026-11-27","count":163},{"date":"2026-11-28","count":148}]}
            """)

        let summary = summary(stats: stats)

        XCTAssertEqual(
            summary.stats,
            TargetsSummary.Stats(
                today: 148,
                yesterday: 163,
                thisMonth: 4010,
                days: [.init(date: "2026-11-27", count: 163), .init(date: "2026-11-28", count: 148)]
            )
        )
    }

    func testAnOlderServersStatsHaveNoDays() throws {
        let stats = try decode(TargetStatsResponse.self, #"{"serverTime":1,"today":1,"yesterday":2,"thisMonth":3}"#)

        XCTAssertEqual(summary(stats: stats).stats?.days, [])
    }

    func testSimulatedDataIsMarked() throws {
        let tracks = try decode(DroneTracksResponse.self, #"{"tracks":[],"simulated":true}"#)

        XCTAssertTrue(summary(tracks: tracks).simulated)
        XCTAssertFalse(summary().simulated)
    }

    func testTheEndpointFallsBackToTheDeployedServerWithoutTrailingSlashes() {
        XCTAssertEqual(ServerEndpoint(url: " ", accessKey: "").baseURL, "https://radar-nebo.worxbend.com")
        XCTAssertEqual(ServerEndpoint(url: "https://example.org//", accessKey: "").baseURL, "https://example.org")
    }

    func testTheEndpointNeverPrintsItsKey() {
        let endpoint = ServerEndpoint(url: "https://example.org", accessKey: "secret-key")

        XCTAssertFalse(String(describing: endpoint).contains("secret-key"))
    }

    func testTheCacheGivesBackTheSummaryItSaved() {
        let file = FileManager.default.temporaryDirectory.appending(path: UUID().uuidString + ".json")
        defer { try? FileManager.default.removeItem(at: file) }
        let cache = SummaryCache(file: file)
        let saved = TargetsSummary.example(at: now)

        cache.save(saved)

        XCTAssertEqual(cache.load(), saved)
    }

    private func summary(
        tracks: DroneTracksResponse? = nil,
        positions: DronePositionsResponse? = nil,
        stats: TargetStatsResponse? = nil
    ) -> TargetsSummary {
        TargetsSummary.of(
            alerts: [],
            tracks: tracks ?? DroneTracksResponse(tracks: [], simulated: nil),
            positions: positions ?? DronePositionsResponse(positions: []),
            stats: stats,
            oblasts: oblasts,
            updatedAt: now
        )
    }

    private func decode<T: Decodable>(_ type: T.Type, _ json: String) throws -> T {
        try JSONDecoder().decode(type, from: Data(json.utf8))
    }
}
