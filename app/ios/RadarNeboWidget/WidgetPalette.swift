import SwiftUI

/// The widget's colours: the Android widget's when dark, the app's light Radar palette (`RadarColors.Light`) when
/// light.
struct WidgetPalette {
    let background: Color
    let land: Color
    let border: Color
    let alertWhole: Color
    let alertPart: Color
    let redTarget: Color
    let yellowTarget: Color
    let text: Color
    let mutedText: Color
    /// The count of targets in the air.
    let activeText: Color
    let warningText: Color
    /// Today's bar in the chart; earlier days are a lighter shade of it.
    let accent: Color

    static func of(_ scheme: ColorScheme) -> WidgetPalette {
        scheme == .dark ? dark : light
    }

    static let dark = WidgetPalette(
        background: Color(argb: 0xFF10_1820),
        land: Color(argb: 0xFF1E_2A36),
        border: Color(argb: 0xFF46_607A),
        alertWhole: Color(argb: 0x66E5_484D),
        alertPart: Color(argb: 0x40F5_A524),
        redTarget: Color(argb: 0xFFFF_5252),
        yellowTarget: Color(argb: 0xFFFF_B020),
        text: .white,
        mutedText: Color(argb: 0xB3FF_FFFF),
        activeText: Color(argb: 0xFFFF_5252),
        warningText: Color(argb: 0xFFFF_B020),
        accent: Color(argb: 0xFF3D_D9EB)
    )

    static let light = WidgetPalette(
        background: Color(argb: 0xFFE9_EEF3),
        land: .white,
        border: Color(argb: 0xFF9D_B2C7),
        alertWhole: Color(argb: 0x59E5_484D),
        alertPart: Color(argb: 0x52F5_A524),
        redTarget: Color(argb: 0xFFE0_3B40),
        yellowTarget: Color(argb: 0xFFBB_7000),
        text: Color(argb: 0xFF0E_1822),
        mutedText: Color(argb: 0xBF0E_1822),
        activeText: Color(argb: 0xFFA1_2A2E),
        warningText: Color(argb: 0xFF83_4E00),
        accent: Color(argb: 0xFF08_707E)
    )
}

extension Color {
    /// A colour written as Android writes one: 0xAARRGGBB.
    init(argb: UInt32) {
        self.init(
            .sRGB,
            red: Double(argb >> 16 & 0xFF) / 255,
            green: Double(argb >> 8 & 0xFF) / 255,
            blue: Double(argb & 0xFF) / 255,
            opacity: Double(argb >> 24 & 0xFF) / 255
        )
    }
}
