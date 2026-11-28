import SwiftUI

/// Ukraine's oblasts, shaded where an alert is on, with a dot per target in the air: the Android widget's map, drawn
/// as shapes. An equirectangular projection, squeezed to the country's mid latitude, is close enough at this size.
struct WidgetMap: View {
    let oblasts: Oblasts
    /// Oblast uid to true when the alert covers all of it, false for part of it, as the app's map shades them.
    let alertedOblasts: [Int: Bool]
    let targets: [TargetsSummary.Target]
    let palette: WidgetPalette

    var body: some View {
        let yellow = targets.filter { !$0.isRed }
        let red = targets.filter(\.isRed)
        ZStack {
            Outlines(oblasts: oblasts.all).fill(palette.land)
            Outlines(oblasts: alerted(whole: false)).fill(palette.alertPart)
            Outlines(oblasts: alerted(whole: true)).fill(palette.alertWhole)
            Outlines(oblasts: oblasts.all).stroke(palette.border, lineWidth: 0.6)
            // Red over yellow, so a red target stays visible where they overlap.
            Dots(targets: yellow, scale: Dots.glowScale).fill(palette.yellowTarget.opacity(Self.glowOpacity))
            Dots(targets: red, scale: Dots.glowScale).fill(palette.redTarget.opacity(Self.glowOpacity))
            Dots(targets: yellow, scale: 1).fill(palette.yellowTarget)
            Dots(targets: red, scale: 1).fill(palette.redTarget)
        }
        .aspectRatio(Projection.aspectRatio, contentMode: .fit)
        .accessibilityElement()
        .accessibilityLabel(Text("Map of Ukraine with the oblasts under alert and the targets in the air"))
    }

    private func alerted(whole: Bool) -> [Oblasts.Oblast] {
        oblasts.all.filter { alertedOblasts[$0.uid] == whole }
    }

    /// The Android widget's glow alpha, 70 of 255.
    private static let glowOpacity = 0.27
}

/// The Android widget's projection: lon and lat scaled linearly into the map's frame.
private struct Projection {
    let rect: CGRect

    func point(lon: Double, lat: Double) -> CGPoint {
        CGPoint(
            x: rect.minX + (lon - Self.west) / (Self.east - Self.west) * rect.width,
            y: rect.minY + (Self.north - lat) / (Self.north - Self.south) * rect.height
        )
    }

    static let west = 22.0
    static let east = 40.4
    static let south = 44.2
    static let north = 52.5
    /// Width over height of the map, with a degree of longitude shortened to its length at the mid latitude.
    static let aspectRatio = (east - west) * cos((south + north) / 2 * .pi / 180) / (north - south)
}

private struct Outlines: Shape {
    let oblasts: [Oblasts.Oblast]

    func path(in rect: CGRect) -> Path {
        let projection = Projection(rect: rect)
        var path = Path()
        for oblast in oblasts where oblast.lonLat.count >= 6 {
            let lonLat = oblast.lonLat
            path.move(to: projection.point(lon: lonLat[0], lat: lonLat[1]))
            for i in stride(from: 2, to: lonLat.count - 1, by: 2) {
                path.addLine(to: projection.point(lon: lonLat[i], lat: lonLat[i + 1]))
            }
            path.closeSubpath()
        }
        return path
    }
}

/// A dot per target, sized to the map as on Android, but never too small to see on the small widget.
private struct Dots: Shape {
    let targets: [TargetsSummary.Target]
    /// The dot's radius in core radii: the glow behind it is larger.
    let scale: Double

    func path(in rect: CGRect) -> Path {
        let projection = Projection(rect: rect)
        let radius = max(rect.width / 110, 1.6) * scale
        let size = CGSize(width: 2 * radius, height: 2 * radius)
        var path = Path()
        for target in targets {
            let center = projection.point(lon: target.lon, lat: target.lat)
            path.addEllipse(in: CGRect(origin: CGPoint(x: center.x - radius, y: center.y - radius), size: size))
        }
        return path
    }

    static let glowScale = 2.4
}
