package com.gusak.lab.radarnebo.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gusak.lab.radarnebo.data.AppSettings
import com.gusak.lab.radarnebo.data.ColorPalette
import com.gusak.lab.radarnebo.data.MapBackground
import com.gusak.lab.radarnebo.data.ThemeMode
import com.gusak.lab.radarnebo.tracking.TargetClassifier
import com.gusak.lab.radarnebo.tracking.TargetProfile
import com.gusak.lab.radarnebo.ui.map.TargetIcon
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import radarnebo.shared.generated.resources.Res
import radarnebo.shared.generated.resources.common_add
import radarnebo.shared.generated.resources.common_open
import radarnebo.shared.generated.resources.map_background_satellite
import radarnebo.shared.generated.resources.map_background_streets
import radarnebo.shared.generated.resources.map_preview_satellite_dark
import radarnebo.shared.generated.resources.map_preview_satellite_light
import radarnebo.shared.generated.resources.map_preview_streets_dark
import radarnebo.shared.generated.resources.map_preview_streets_light
import radarnebo.shared.generated.resources.palette_blue_honor
import radarnebo.shared.generated.resources.palette_catppuccin
import radarnebo.shared.generated.resources.palette_dracula
import radarnebo.shared.generated.resources.palette_nord
import radarnebo.shared.generated.resources.palette_obsidian_plum
import radarnebo.shared.generated.resources.palette_radar
import radarnebo.shared.generated.resources.palette_smoked_copper
import radarnebo.shared.generated.resources.palette_solarized
import radarnebo.shared.generated.resources.settings_add_widget
import radarnebo.shared.generated.resources.settings_add_widget_description
import radarnebo.shared.generated.resources.settings_category_alerts_tracking
import radarnebo.shared.generated.resources.settings_category_appearance
import radarnebo.shared.generated.resources.settings_category_developer
import radarnebo.shared.generated.resources.settings_category_map
import radarnebo.shared.generated.resources.settings_category_target_types
import radarnebo.shared.generated.resources.settings_category_widget
import radarnebo.shared.generated.resources.settings_color_scheme
import radarnebo.shared.generated.resources.settings_color_scheme_description
import radarnebo.shared.generated.resources.settings_drones_only
import radarnebo.shared.generated.resources.settings_drones_only_description
import radarnebo.shared.generated.resources.settings_frontline
import radarnebo.shared.generated.resources.settings_frontline_description
import radarnebo.shared.generated.resources.settings_map_background
import radarnebo.shared.generated.resources.settings_map_background_description
import radarnebo.shared.generated.resources.settings_max_drones
import radarnebo.shared.generated.resources.settings_max_drones_description
import radarnebo.shared.generated.resources.settings_refresh_interval
import radarnebo.shared.generated.resources.settings_refresh_interval_description
import radarnebo.shared.generated.resources.settings_request_inspector
import radarnebo.shared.generated.resources.settings_request_inspector_description
import radarnebo.shared.generated.resources.settings_target_types_description
import radarnebo.shared.generated.resources.settings_targets_timeline
import radarnebo.shared.generated.resources.settings_targets_timeline_description
import radarnebo.shared.generated.resources.settings_theme
import radarnebo.shared.generated.resources.settings_theme_description
import radarnebo.shared.generated.resources.settings_warning_radius
import radarnebo.shared.generated.resources.settings_warning_radius_description
import radarnebo.shared.generated.resources.settings_widget_refresh_interval
import radarnebo.shared.generated.resources.settings_widget_refresh_interval_description
import radarnebo.shared.generated.resources.theme_dark
import radarnebo.shared.generated.resources.theme_light
import radarnebo.shared.generated.resources.theme_system
import radarnebo.shared.generated.resources.unit_km
import radarnebo.shared.generated.resources.unit_minutes
import radarnebo.shared.generated.resources.unit_seconds
import radarnebo.shared.generated.resources.unit_speed_range
import kotlin.math.roundToInt

/** A change to the settings, as [SettingsScreen] hands it on: a function from the old settings to the new. */
private typealias SettingsChange = ((AppSettings) -> AppSettings) -> Unit

/**
 * Settings, grouped into categories: each a card of rows with a title, a description and the control. Scrolls
 * itself; shown in a [GlassDialog] over the map.
 */
@Composable
internal fun SettingsScreen(
    settings: AppSettings,
    onChange: ((AppSettings) -> AppSettings) -> Unit,
    modifier: Modifier = Modifier,
    /** Opens the request inspector; null hides the Developer section. */
    onOpenRequests: (() -> Unit)? = null,
    /** Asks the launcher to pin the home screen widget; null hides the Widget section. */
    onAddWidget: (() -> Unit)? = null,
) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AppearanceSection(settings, onChange)
        MapSection(settings, onChange)
        AlertsSection(settings, onChange)
        if (onAddWidget != null) WidgetSection(settings, onChange, onAddWidget)
        if (onOpenRequests != null) {
            SettingsSection(stringResource(Res.string.settings_category_developer), "{ }") {
                SettingRow(
                    stringResource(Res.string.settings_request_inspector),
                    stringResource(Res.string.settings_request_inspector_description),
                ) {
                    OutlinedButton(onClick = onOpenRequests) { Text(stringResource(Res.string.common_open)) }
                }
            }
        }
        SettingsSection(stringResource(Res.string.settings_category_target_types), "✈") {
            Text(
                stringResource(Res.string.settings_target_types_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TargetClassifier.all.forEach {
                Spacer(Modifier.height(12.dp))
                TargetTypeRow(it)
            }
        }
    }
}

@Composable
private fun AppearanceSection(settings: AppSettings, onChange: SettingsChange) {
    SettingsSection(stringResource(Res.string.settings_category_appearance), "◐") {
        SettingBlock(stringResource(Res.string.settings_theme), stringResource(Res.string.settings_theme_description)) {
            Segmented(
                options = ThemeMode.entries,
                selected = settings.themeMode,
                label = {
                    when (it) {
                        ThemeMode.System -> stringResource(Res.string.theme_system)
                        ThemeMode.Light -> stringResource(Res.string.theme_light)
                        ThemeMode.Dark -> stringResource(Res.string.theme_dark)
                    }
                },
                onSelect = { mode -> onChange { it.copy(themeMode = mode) } },
            )
        }
        SectionDivider()
        SettingBlock(
            stringResource(Res.string.settings_map_background),
            stringResource(Res.string.settings_map_background_description),
        ) {
            MapBackgroundPicker(
                settings.mapBackground,
                onSelect = { background -> onChange { it.copy(mapBackground = background) } },
            )
        }
        SectionDivider()
        PaletteSlider(settings.colorPalette, onSelect = { palette -> onChange { it.copy(colorPalette = palette) } })
    }
}

@Composable
private fun MapSection(settings: AppSettings, onChange: SettingsChange) {
    SettingsSection(stringResource(Res.string.settings_category_map), "◎") {
        SliderSetting(
            title = stringResource(Res.string.settings_max_drones),
            description = stringResource(Res.string.settings_max_drones_description),
            value = settings.maxMapMarkers,
            range = AppSettings.MAX_MARKERS_RANGE,
            format = { "$it" },
            onChange = { v -> onChange { it.copy(maxMapMarkers = v) } },
        )
        SectionDivider()
        SwitchSetting(
            title = stringResource(Res.string.settings_frontline),
            description = stringResource(Res.string.settings_frontline_description),
            checked = settings.showFrontline,
            onCheckedChange = { v -> onChange { it.copy(showFrontline = v) } },
        )
    }
}

@Composable
private fun AlertsSection(settings: AppSettings, onChange: SettingsChange) {
    SettingsSection(stringResource(Res.string.settings_category_alerts_tracking), "⚠") {
        SliderSetting(
            title = stringResource(Res.string.settings_warning_radius),
            description = stringResource(Res.string.settings_warning_radius_description),
            value = settings.proximityRadiusKm,
            range = AppSettings.RADIUS_RANGE,
            format = { stringResource(Res.string.unit_km, it) },
            onChange = { v -> onChange { it.copy(proximityRadiusKm = v) } },
        )
        SectionDivider()
        SwitchSetting(
            title = stringResource(Res.string.settings_drones_only),
            description = stringResource(Res.string.settings_drones_only_description),
            checked = settings.dronesOnly,
            onCheckedChange = { v -> onChange { it.copy(dronesOnly = v) } },
        )
        SectionDivider()
        TargetWindowSetting(
            settings.targetWindowMinutes,
            onChange = { v -> onChange { it.copy(targetWindowMinutes = v) } },
        )
        SectionDivider()
        SliderSetting(
            title = stringResource(Res.string.settings_refresh_interval),
            description = stringResource(Res.string.settings_refresh_interval_description),
            value = settings.pollSeconds,
            range = AppSettings.POLL_RANGE,
            format = { stringResource(Res.string.unit_seconds, it) },
            onChange = { v -> onChange { it.copy(pollSeconds = v) } },
        )
    }
}

@Composable
private fun WidgetSection(settings: AppSettings, onChange: SettingsChange, onAddWidget: () -> Unit) {
    SettingsSection(stringResource(Res.string.settings_category_widget), "▦") {
        SettingRow(
            stringResource(Res.string.settings_add_widget),
            stringResource(Res.string.settings_add_widget_description),
        ) {
            OutlinedButton(onClick = onAddWidget) { Text(stringResource(Res.string.common_add)) }
        }
        SectionDivider()
        SliderSetting(
            title = stringResource(Res.string.settings_widget_refresh_interval),
            description = stringResource(Res.string.settings_widget_refresh_interval_description),
            value = settings.widgetRefreshMinutes,
            range = AppSettings.WIDGET_REFRESH_RANGE,
            format = { stringResource(Res.string.unit_minutes, it) },
            onChange = { v -> onChange { it.copy(widgetRefreshMinutes = v) } },
        )
    }
}

/** A category: a glyph and title over a translucent card holding its settings. */
@Composable
private fun SettingsSection(title: String, glyph: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Row(Modifier.padding(start = 4.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(glyph, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.width(8.dp))
            Text(
                title.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp,
            )
        }
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f))
                .border(1.dp, radarColors.glassRimShade, RoundedCornerShape(20.dp))
                .padding(16.dp),
            content = content,
        )
    }
}

@Composable
private fun SectionDivider() =
    HorizontalDivider(
        Modifier.padding(vertical = 14.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
    )

@Composable
private fun SettingTitle(title: String, description: String?, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        if (description != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Title and description with the control beside them. */
@Composable
private fun SettingRow(
    title: String,
    description: String?,
    modifier: Modifier = Modifier,
    control: @Composable () -> Unit,
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        SettingTitle(title, description, Modifier.weight(1f))
        Spacer(Modifier.width(16.dp))
        control()
    }
}

/** Title and description with a wide control below them. */
@Composable
private fun SettingBlock(title: String, description: String?, control: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        SettingTitle(title, description)
        Spacer(Modifier.height(12.dp))
        control()
    }
}

/** The whole row toggles the switch. */
@Composable
private fun SwitchSetting(title: String, description: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    SettingRow(
        title,
        description,
        Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
    ) {
        Switch(checked, onCheckedChange = null)
    }
}

@Composable
private fun SliderSetting(
    title: String,
    description: String,
    value: Int,
    range: IntRange,
    format: @Composable (Int) -> String,
    onChange: (Int) -> Unit,
) {
    val valueRange = range.first.toFloat()..range.last.toFloat()
    val slider = remember(value, valueRange) { SliderState(value.toFloat(), steps = 0, valueRange) }
    Column(Modifier.fillMaxWidth()) {
        SettingRow(title, description) {
            Text(
                format(slider.value.roundToInt()),
                Modifier
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Slider(
            slider,
            onValueChange = { slider.value = it },
            onValueChangeFinished = { onChange(slider.value.roundToInt()) },
        )
    }
}

/**
 * Stops of the targets timeline slider: fine steps for the last hour, coarser ones up to
 * [AppSettings.TARGET_WINDOW_RANGE].
 */
private val TARGET_WINDOW_STOPS = listOf(10, 15, 20, 30, 45, 60, 90, 120, 180, 240, 360, 480, 720, 960, 1200, 1500)

/** The targets timeline on a stepped slider, so ten minutes and a day are both easy to pick. */
@Composable
private fun TargetWindowSetting(minutes: Int, onChange: (Int) -> Unit) {
    val nearest = TARGET_WINDOW_STOPS.indices.minBy { kotlin.math.abs(TARGET_WINDOW_STOPS[it] - minutes) }
    SliderSetting(
        title = stringResource(Res.string.settings_targets_timeline),
        description = stringResource(Res.string.settings_targets_timeline_description),
        value = nearest,
        range = TARGET_WINDOW_STOPS.indices,
        format = { formatDuration(TARGET_WINDOW_STOPS[it]) },
        onChange = { onChange(TARGET_WINDOW_STOPS[it]) },
    )
}

@Composable
private fun <T> Segmented(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = selected == option,
                onClick = { onSelect(option) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
            ) { Text(label(option), maxLines = 1) }
        }
    }
}

/** Display name of a colour scheme. */
@Composable
internal fun ColorPalette.label(): String = stringResource(
    when (this) {
        ColorPalette.Radar -> Res.string.palette_radar
        ColorPalette.Nord -> Res.string.palette_nord
        ColorPalette.Dracula -> Res.string.palette_dracula
        ColorPalette.Solarized -> Res.string.palette_solarized
        ColorPalette.Catppuccin -> Res.string.palette_catppuccin
        ColorPalette.ObsidianPlum -> Res.string.palette_obsidian_plum
        ColorPalette.SmokedCopper -> Res.string.palette_smoked_copper
        ColorPalette.BlueHonor -> Res.string.palette_blue_honor
    },
)

/**
 * The colour schemes on a stepped slider, one checkpoint per scheme. The chip shows the scheme under the thumb,
 * with its background and accent in the current light or dark variant; the scheme applies on release.
 */
@Composable
private fun PaletteSlider(selected: ColorPalette, onSelect: (ColorPalette) -> Unit) {
    val palettes = ColorPalette.entries
    val last = palettes.lastIndex.toFloat()
    val slider = remember(selected) {
        SliderState(selected.ordinal.toFloat(), steps = palettes.size - 2, 0f..last)
    }
    val shown = palettes[slider.value.roundToInt()]
    val shownName = shown.label()
    Column(Modifier.fillMaxWidth()) {
        SettingRow(
            stringResource(Res.string.settings_color_scheme),
            stringResource(Res.string.settings_color_scheme_description),
        ) {
            PaletteChip(shown, paletteSwatch(shown, radarColors.isDark))
        }
        Slider(
            slider,
            modifier = Modifier.semantics { stateDescription = shownName },
            onValueChange = { slider.value = it },
            onValueChangeFinished = { onSelect(palettes[slider.value.roundToInt()]) },
        )
    }
}

@Composable
private fun PaletteChip(palette: ColorPalette, swatch: PaletteSwatch) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .background(colors.primaryContainer, RoundedCornerShape(8.dp))
            .padding(start = 6.dp, top = 4.dp, end = 10.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(18.dp).clip(CircleShape).background(swatch.background)
                .border(1.dp, colors.outlineVariant, CircleShape),
        ) {
            Box(Modifier.size(9.dp).align(Alignment.Center).clip(CircleShape).background(swatch.accent))
        }
        Spacer(Modifier.width(6.dp))
        Text(palette.label(), style = MaterialTheme.typography.labelLarge, color = colors.onPrimaryContainer)
    }
}

/** Each map background as a picture of Kyiv in it, in the current light or dark variant. */
@Composable
private fun MapBackgroundPicker(selected: MapBackground, onSelect: (MapBackground) -> Unit) {
    val dark = radarColors.isDark
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MapBackground.entries.forEach { background ->
            MapBackgroundCard(
                background,
                isSelected = background == selected,
                dark = dark,
                onClick = { onSelect(background) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MapBackgroundCard(
    background: MapBackground,
    isSelected: Boolean,
    dark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    val (picture, label) = when (background) {
        MapBackground.Streets ->
            (if (dark) Res.drawable.map_preview_streets_dark else Res.drawable.map_preview_streets_light) to
                Res.string.map_background_streets
        MapBackground.Satellite ->
            (if (dark) Res.drawable.map_preview_satellite_dark else Res.drawable.map_preview_satellite_light) to
                Res.string.map_background_satellite
    }
    Column(
        modifier
            .clip(shape)
            .border(if (isSelected) 2.dp else 1.dp, if (isSelected) colors.primary else colors.outlineVariant, shape)
            .selectable(isSelected, role = Role.RadioButton, onClick = onClick),
    ) {
        Image(
            painterResource(picture),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().aspectRatio(PREVIEW_ASPECT),
            contentScale = ContentScale.Crop,
        )
        Row(
            Modifier
                .fillMaxWidth()
                .background(if (isSelected) colors.primaryContainer else colors.surface.copy(alpha = 0.5f))
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isSelected) Text("✓ ", color = colors.onPrimaryContainer, style = MaterialTheme.typography.labelLarge)
            Text(
                stringResource(label),
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) colors.onPrimaryContainer else colors.onSurface,
            )
        }
    }
}

/** The pictures' shape, as MapBackgroundPreviewsTest renders them (600 × 360 px). */
private const val PREVIEW_ASPECT = 600f / 360f

/** Legend entry: the icon in both alert colours, the class, typical models and what it does. */
@Composable
private fun TargetTypeRow(profile: TargetProfile) {
    Row(verticalAlignment = Alignment.Top) {
        Row(Modifier.background(radarColors.mapBackground, RoundedCornerShape(8.dp)).padding(4.dp)) {
            TargetIcon(profile.kind, headingDeg = 0f, color = radarColors.danger, size = 30.dp)
            TargetIcon(profile.kind, headingDeg = 0f, color = radarColors.warning, size = 30.dp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(profile.kind.title(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            val speed = profile.cruiseSpeedKmh?.let { stringResource(Res.string.unit_speed_range, it.first, it.last) }
            Text(
                listOfNotNull(profile.modelTitle(), speed).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                profile.roleTitle(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(name = "Settings · dark", widthDp = 420, heightDp = 1000)
@Composable
private fun SettingsScreenDarkPreview() {
    RadarTheme(ThemeMode.Dark) { Surface { SettingsScreen(AppSettings(themeMode = ThemeMode.Dark), onChange = {}) } }
}

@Preview(name = "Settings · target types", widthDp = 420, heightDp = 1000)
@Composable
private fun SettingsTargetTypesPreview() {
    RadarTheme(ThemeMode.Dark) {
        Surface {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TargetClassifier.all.forEach { TargetTypeRow(it) }
            }
        }
    }
}

@Preview(name = "Settings · light", widthDp = 420, heightDp = 1000)
@Composable
private fun SettingsScreenLightPreview() {
    RadarTheme(ThemeMode.Light) { Surface { SettingsScreen(AppSettings(themeMode = ThemeMode.Light), onChange = {}) } }
}
