import SwiftUI
import WidgetKit

/// The home screen widget on iOS and the desktop widget on macOS: the targets in the air on a map of Ukraine, and how
/// many there were today, yesterday and this month, as on Android. Tapping it opens the app.
@main
struct TargetsWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "TargetsWidget", provider: TargetsProvider()) { entry in
            TargetsWidgetView(entry: entry)
        }
        .configurationDisplayName(Text(verbatim: "RadarNebo"))
        .description(Text("Map of the oblasts under alert and the targets in the air, with today's counts"))
        .supportedFamilies([.systemSmall, .systemMedium, .systemLarge])
        // The layouts set their own padding: the map reaches closer to the edge than text does.
        .contentMarginsDisabled()
    }
}
