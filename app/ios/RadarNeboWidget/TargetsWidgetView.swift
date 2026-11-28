import SwiftUI
import WidgetKit

/// The widget in the layout for its size. The large one is the Android widget's full layout; the small and medium ones
/// fit its compact layout's counts, update time and map to the shapes of those sizes.
struct TargetsWidgetView: View {
    let entry: TargetsEntry
    @Environment(\.widgetFamily) private var family
    @Environment(\.colorScheme) private var colorScheme

    var body: some View {
        let palette = WidgetPalette.of(colorScheme)
        Group {
            switch family {
            case .systemSmall:
                SmallTargetsView(summary: entry.summary, palette: palette)
            case .systemMedium:
                MediumTargetsView(summary: entry.summary, palette: palette)
            default:
                LargeTargetsView(summary: entry.summary, palette: palette)
            }
        }
        .environment(\.locale, WidgetLanguage.locale)
        .containerBackground(palette.background, for: .widget)
    }
}

/// The count of targets in the air large, the other counts beside it and the map under them, with the update time in
/// the empty corner at the map's bottom left.
struct SmallTargetsView: View {
    let summary: TargetsSummary?
    let palette: WidgetPalette

    var body: some View {
        VStack(spacing: 4) {
            HStack(alignment: .top, spacing: 6) {
                VStack(alignment: .leading, spacing: 0) {
                    Count(value: summary?.targets.count)
                        .font(.system(size: 26, weight: .bold))
                        .foregroundStyle(palette.activeText)
                    Text("Active")
                        .font(.system(size: 10))
                        .foregroundStyle(palette.mutedText)
                }
                .lineLimit(1)
                Spacer(minLength: 0)
                VStack(alignment: .leading, spacing: 1) {
                    StatRow(value: summary?.stats?.today, label: "Today", size: 11, palette: palette)
                    StatRow(value: summary?.stats?.yesterday, label: "Yesterday", size: 11, palette: palette)
                    StatRow(value: summary?.stats?.thisMonth, label: "This month", size: 11, palette: palette)
                }
            }
            SummaryMap(summary: summary, palette: palette)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .overlay(alignment: .bottomLeading) {
                    if let summary {
                        // The background's colour around the letters keeps them readable where they cross the map.
                        UpdatedText(date: summary.updatedAt)
                            .font(.system(size: 8))
                            .foregroundStyle(palette.mutedText)
                            .lineLimit(1)
                            .shadow(color: palette.background, radius: 1)
                            .shadow(color: palette.background, radius: 1)
                    }
                }
        }
        .padding(10)
    }
}

/// A header over the counts in a column beside the map.
struct MediumTargetsView: View {
    let summary: TargetsSummary?
    let palette: WidgetPalette

    var body: some View {
        VStack(spacing: 6) {
            Header(summary: summary, palette: palette)
            HStack(spacing: 10) {
                VStack(alignment: .leading, spacing: 2) {
                    StatRow(
                        value: summary?.targets.count,
                        label: "Active",
                        size: 15,
                        color: palette.activeText,
                        palette: palette
                    )
                    StatRow(value: summary?.stats?.today, label: "Today", size: 15, palette: palette)
                    StatRow(value: summary?.stats?.yesterday, label: "Yesterday", size: 15, palette: palette)
                    StatRow(value: summary?.stats?.thisMonth, label: "This month", size: 15, palette: palette)
                }
                .fixedSize()
                SummaryMap(summary: summary, palette: palette)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            }
        }
        .padding(12)
    }
}

/// A header, the map, a row of counts under it and the targets of the last two weeks.
struct LargeTargetsView: View {
    let summary: TargetsSummary?
    let palette: WidgetPalette

    var body: some View {
        VStack(spacing: 8) {
            Header(summary: summary, palette: palette)
            SummaryMap(summary: summary, palette: palette)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
            HStack(alignment: .top, spacing: 4) {
                StatColumn(value: summary?.targets.count, label: "Active", color: palette.activeText, palette: palette)
                StatColumn(value: summary?.stats?.today, label: "Today", palette: palette)
                StatColumn(value: summary?.stats?.yesterday, label: "Yesterday", palette: palette)
                StatColumn(value: summary?.stats?.thisMonth, label: "This month", palette: palette)
            }
            if let days = summary?.stats?.days, !days.isEmpty {
                DailyTargetsChart(days: days, palette: palette)
            }
        }
        .padding(12)
    }
}

/// The map of the summary's alerts and targets, labelled when the data is simulated; a bare map before any data.
private struct SummaryMap: View {
    let summary: TargetsSummary?
    let palette: WidgetPalette

    var body: some View {
        WidgetMap(
            oblasts: .bundled,
            alertedOblasts: summary?.alertedOblasts ?? [:],
            targets: summary?.targets ?? [],
            palette: palette
        )
        .overlay(alignment: .bottomTrailing) {
            if summary?.simulated == true {
                Text("SIMULATED DATA")
                    .font(.system(size: 9, weight: .bold))
                    .foregroundStyle(palette.warningText)
            }
        }
    }
}

/// The app's name, and how long ago the data was fetched on the right.
private struct Header: View {
    let summary: TargetsSummary?
    let palette: WidgetPalette

    var body: some View {
        HStack(alignment: .firstTextBaseline, spacing: 8) {
            Text(verbatim: "RadarNebo")
                .font(.system(size: 13, weight: .bold))
                .foregroundStyle(palette.text)
            if let summary {
                // A time that the system keeps current takes all the width it is offered; its words go right.
                UpdatedText(date: summary.updatedAt)
                    .font(.system(size: 11))
                    .foregroundStyle(palette.mutedText)
                    .lineLimit(1)
                    .multilineTextAlignment(.trailing)
                    .frame(maxWidth: .infinity, alignment: .trailing)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

/// A count and its label on one line.
private struct StatRow: View {
    let value: Int?
    let label: LocalizedStringKey
    let size: CGFloat
    var color: Color?
    let palette: WidgetPalette

    var body: some View {
        HStack(alignment: .firstTextBaseline, spacing: 4) {
            Count(value: value)
                .font(.system(size: size, weight: .bold))
                .foregroundStyle(color ?? palette.text)
            Text(label)
                .font(.system(size: size * 0.75))
                .foregroundStyle(palette.mutedText)
        }
        .lineLimit(1)
        .minimumScaleFactor(0.8)
    }
}

/// A count over its label.
private struct StatColumn: View {
    let value: Int?
    let label: LocalizedStringKey
    var color: Color?
    let palette: WidgetPalette

    var body: some View {
        VStack(spacing: 0) {
            Count(value: value)
                .font(.system(size: 18, weight: .bold))
                .foregroundStyle(color ?? palette.text)
            Text(label)
                .font(.system(size: 10))
                .foregroundStyle(palette.mutedText)
        }
        .lineLimit(1)
        .minimumScaleFactor(0.8)
        .frame(maxWidth: .infinity)
    }
}

/// A count as plain digits, as on Android, or a dash before there is one.
private struct Count: View {
    let value: Int?

    var body: some View {
        Text(verbatim: value.map(String.init) ?? "–")
    }
}

/// How long ago the widget fetched its data, kept current by the system between refreshes.
private struct UpdatedText: View {
    let date: Date

    var body: some View {
        Text("Updated \(Text(.currentDate, format: .reference(to: date, allowedFields: [.day, .hour, .minute])))")
    }
}

/// Targets per Kyiv day as bars, oldest on the left and today, in the accent colour, on the right, like the app's
/// chart: each bar carries its count, and the day of the month sits under it.
private struct DailyTargetsChart: View {
    let days: [TargetsSummary.DayCount]
    let palette: WidgetPalette

    var body: some View {
        let highest = Double(max(days.map(\.count).max() ?? 0, 1))
        VStack(alignment: .leading, spacing: 2) {
            Text("Targets per day")
                .font(.system(size: 10))
                .foregroundStyle(palette.mutedText)
            HStack(alignment: .bottom, spacing: 3) {
                ForEach(Array(days.enumerated()), id: \.offset) { index, day in
                    let isToday = index == days.count - 1
                    VStack(spacing: 1) {
                        Text(verbatim: String(day.count))
                            .font(.system(size: 8, weight: isToday ? .bold : .regular))
                            .foregroundStyle(isToday ? palette.text : palette.mutedText)
                        UnevenRoundedRectangle(topLeadingRadius: 2, topTrailingRadius: 2)
                            .fill(isToday ? palette.accent : palette.accent.opacity(0.45))
                            .frame(height: barHeight(day.count, highest: highest))
                        Text(verbatim: dayOfMonth(day.date))
                            .font(.system(size: 8, weight: isToday ? .bold : .regular))
                            .foregroundStyle(isToday ? palette.text : palette.mutedText)
                    }
                    .lineLimit(1)
                    .minimumScaleFactor(0.6)
                    .frame(maxWidth: .infinity)
                }
            }
        }
    }

    /// A bar's height for `count`, at least a sliver when there was any target.
    private func barHeight(_ count: Int, highest: Double) -> Double {
        count > 0 ? max(Self.barArea * Double(count) / highest, 2) : 0
    }

    /// `2026-11-08` is the 8th.
    private func dayOfMonth(_ date: String) -> String {
        String(date.suffix(2).drop { $0 == "0" })
    }

    private static let barArea = 28.0
}

/// The language the widget's text is in: the localization iOS picked for it. Russian is a copy of the Ukrainian
/// text (as on Android), so dates in it are worded in Ukrainian too, not mixed into Russian.
enum WidgetLanguage {
    static var locale: Locale {
        let language = Bundle.main.preferredLocalizations.first ?? "en"
        return Locale(identifier: language == "ru" ? "uk" : language)
    }
}
