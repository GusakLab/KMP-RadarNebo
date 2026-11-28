import Foundation
import os
import WidgetKit

struct TargetsEntry: TimelineEntry {
    let date: Date
    /// Nil until the first fetch succeeds.
    let summary: TargetsSummary?
}

/// Fetches from the server itself, like the Android widget, so the widget stays fresh while the app is closed. A
/// failed fetch shows the last summary again, so the widget keeps what it showed rather than going blank.
struct TargetsProvider: TimelineProvider {
    func placeholder(in context: Context) -> TargetsEntry {
        TargetsEntry(date: .now, summary: .example(at: .now))
    }

    /// The gallery shows example data; a widget already placed shows its last summary, the quickest real answer.
    func getSnapshot(in context: Context, completion: @escaping (TargetsEntry) -> Void) {
        let summary = context.isPreview ? .example(at: .now) : SummaryCache.standard.load()
        completion(TargetsEntry(date: .now, summary: summary))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<TargetsEntry>) -> Void) {
        Task {
            let now = Date.now
            let fresh = await Self.load(at: now)
            if let fresh { SummaryCache.standard.save(fresh) }
            let entry = TargetsEntry(date: now, summary: fresh ?? SummaryCache.standard.load())
            completion(Timeline(entries: [entry], policy: .after(now.addingTimeInterval(Self.refreshInterval))))
        }
    }

    /// The summary from the server, as the app's `LoadTargetsSummaryUseCase` loads it: nil when the alerts, the
    /// tracks or their positions can't be fetched; missing stats alone still give a summary.
    private static func load(at now: Date) async -> TargetsSummary? {
        let api = RadarNeboAPI(endpoint: .bundled())
        async let alerts = api.activeAlerts()
        async let tracks = api.activeTracks()
        async let positions = api.positions()
        async let stats = api.targetStats()
        guard let alerts = await alerts, let tracks = await tracks, let positions = await positions else { return nil }
        return TargetsSummary.of(
            alerts: alerts.alerts ?? [],
            tracks: tracks,
            positions: positions,
            stats: await stats,
            oblasts: .bundled,
            updatedAt: now
        )
    }

    /// WidgetKit refreshes a widget within a daily budget, so asking more often only spends it sooner. Opening the app
    /// refreshes it at once, outside the budget.
    private static let refreshInterval: TimeInterval = 15 * 60
}

/// The last summary the widget fetched, in its own container: only the widget reads and writes it.
struct SummaryCache {
    let file: URL

    static let standard = SummaryCache(
        file: URL.cachesDirectory.appending(path: "targets-summary.json", directoryHint: .notDirectory)
    )

    /// Nil when nothing was saved yet, or the system cleared the caches.
    func load() -> TargetsSummary? {
        guard let data = try? Data(contentsOf: file) else { return nil }
        do {
            return try JSONDecoder().decode(TargetsSummary.self, from: data)
        } catch {
            Self.log.error("The saved summary does not decode: \(error.localizedDescription, privacy: .public)")
            return nil
        }
    }

    func save(_ summary: TargetsSummary) {
        do {
            try JSONEncoder().encode(summary).write(to: file, options: .atomic)
        } catch {
            Self.log.error("The summary was not saved: \(error.localizedDescription, privacy: .public)")
        }
    }

    private static let log = Logger(subsystem: "com.gusak.lab.radarnebo.widget", category: "cache")
}
