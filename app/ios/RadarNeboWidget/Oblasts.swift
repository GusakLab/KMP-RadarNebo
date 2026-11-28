import Foundation

/// Ukraine's oblasts from `Oblasts.json`, which `tools/make-widget-map.py` generates from the app's
/// `UkraineGeometry.kt` and `Regions.kt`: their outlines for the map, and the names that find an alert's oblast.
struct Oblasts {
    let all: [Oblast]
    private let uidsByName: [String: Int]

    struct Oblast: Decodable {
        let uid: Int
        /// As alerts.in.ua writes them in `location_oblast`: Ukrainian, then English.
        let names: [String]
        /// Packed lon,lat pairs. Empty for Kyiv city and Sevastopol, which the outlines merge into their oblasts.
        let lonLat: [Double]
    }

    init(_ all: [Oblast]) {
        self.all = all
        uidsByName = Dictionary(
            all.flatMap { oblast in oblast.names.map { (Self.key($0), oblast.uid) } },
            uniquingKeysWith: { first, _ in first }
        )
    }

    /// The oblasts bundled with the widget, read once per process.
    static let bundled = Oblasts.load()

    /// The oblasts in the `Oblasts.json` of `bundle`. The widget can't draw without them, so a missing or broken
    /// file is a build defect, not a state to show.
    static func load(from bundle: Bundle = .main) -> Oblasts {
        guard let url = bundle.url(forResource: "Oblasts", withExtension: "json") else {
            preconditionFailure("Oblasts.json is not in \(bundle.bundlePath)")
        }
        do {
            return Oblasts(try JSONDecoder().decode(File.self, from: Data(contentsOf: url)).oblasts)
        } catch {
            preconditionFailure("Oblasts.json does not decode: \(error)")
        }
    }

    /// The uid of the oblast named `title`, in Ukrainian or English, as `Regions.oblastByTitle` finds it.
    func uid(named title: String) -> Int? {
        uidsByName[Self.key(title)]
    }

    func isOblast(_ uid: Int) -> Bool {
        all.contains { $0.uid == uid }
    }

    /// The alert's oblast, as `ThreatMapper.oblastUid` finds it: by the oblast's name, since alerts.in.ua's
    /// `location_oblast_uid` repeats the raion's or hromada's own UID; the UIDs count only when they are an oblast's.
    func uid(of alert: Alert) -> Int? {
        if let uid = alert.locationOblast.flatMap(uid(named:)) { return uid }
        let ownUid = alert.locationType == "oblast" ? alert.locationUid.flatMap { Int($0) } : nil
        return [alert.locationOblastUid?.value, ownUid].compactMap { $0 }.first(where: isOblast)
    }

    private static func key(_ name: String) -> String {
        name.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
    }

    private struct File: Decodable {
        let oblasts: [Oblast]
    }
}
