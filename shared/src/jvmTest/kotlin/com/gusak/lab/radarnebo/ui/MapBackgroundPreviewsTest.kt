package com.gusak.lab.radarnebo.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import com.gusak.lab.radarnebo.data.MapBackground
import com.gusak.lab.radarnebo.data.ThemeMode
import com.gusak.lab.radarnebo.ui.map.LocalMapTiles
import com.gusak.lab.radarnebo.ui.map.MapTiles
import com.gusak.lab.radarnebo.ui.map.TileSource
import com.gusak.lab.radarnebo.ui.map.UkraineMap
import com.gusak.lab.radarnebo.ui.preview.PreviewData
import io.ktor.client.HttpClient
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.junit.Assume.assumeTrue
import java.io.File
import kotlin.test.Test
import kotlin.test.assertNotNull

/**
 * Renders the pictures of Kyiv that Settings shows for each map background, in each theme, into
 * composeResources/drawable. Satellite tiles are downloaded, so it only runs on request:
 * `./gradlew :shared:jvmTest --tests '*MapBackgroundPreviewsTest*' -PmapBackgroundPreviews`.
 */
@OptIn(ExperimentalTestApi::class)
class MapBackgroundPreviewsTest {
    private val out = System.getProperty("map.previews.dir")?.let(::File)

    @Test
    fun kyivInEveryBackgroundAndTheme() {
        assumeTrue("run with -PmapBackgroundPreviews", out != null)
        for (background in MapBackground.entries) for (theme in listOf(ThemeMode.Light, ThemeMode.Dark)) {
            shoot(background, theme)
        }
    }

    private fun shoot(background: MapBackground, theme: ThemeMode) {
        runDesktopComposeUiTest(WIDTH_PX, HEIGHT_PX) {
            var tiles: MapTiles? = null
            mainClock.autoAdvance = false
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(DENSITY)) {
                    val scope = rememberCoroutineScope()
                    val mapTiles = remember { MapTiles(HttpClient(), scope = scope).also { tiles = it } }
                    RadarTheme(theme) {
                        CompositionLocalProvider(LocalMapTiles provides mapTiles) {
                            UkraineMap(
                                camera = PreviewData.camera(PreviewData.city("Kyiv"), ZOOM),
                                threats = emptyList(),
                                alertedOblasts = emptyMap(),
                                favorites = emptyList(),
                                alertedFavoriteIds = emptySet(),
                                proximityRadiusKm = 0,
                                modifier = Modifier.fillMaxSize(),
                                tileSource = TileSource.of(background, dark = theme == ThemeMode.Dark),
                                clock = PreviewData::nowMs,
                            )
                        }
                    }
                }
            }
            // Tile downloads run on real threads: wait for each frame's to land.
            repeat(SETTLE_FRAMES) {
                mainClock.advanceTimeBy(FRAME_MS)
                waitUntil("map tiles loaded", TILE_TIMEOUT_MS) { tiles?.isLoading != true }
            }
            val image = Image.makeFromBitmap(captureToImage().asSkiaBitmap())
            val webp = assertNotNull(image.encodeToData(EncodedImageFormat.WEBP, WEBP_QUALITY)).bytes
            val name = "map_preview_${background.name.lowercase()}_${theme.name.lowercase()}.webp"
            File(out, name).writeBytes(webp)
        }
    }

    private companion object {
        const val WIDTH_PX = 600
        const val HEIGHT_PX = 360
        const val DENSITY = 3f
        /** Close enough that Kyiv and the Dnipro fill the picture. */
        const val ZOOM = 9f
        const val SETTLE_FRAMES = 40
        const val FRAME_MS = 50L
        const val TILE_TIMEOUT_MS = 60_000L
        const val WEBP_QUALITY = 85
    }
}
