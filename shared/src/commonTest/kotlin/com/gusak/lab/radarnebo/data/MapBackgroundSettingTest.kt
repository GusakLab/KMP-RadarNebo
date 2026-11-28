package com.gusak.lab.radarnebo.data

import kotlin.test.Test
import kotlin.test.assertEquals

class MapBackgroundSettingTest {
    private val storage = InMemoryStorage()

    @Test
    fun theRemovedNoMapChoiceReadsAsTheMap() {
        storage.putString("map_background", "None")

        assertEquals(MapBackground.Streets, SettingsRepository(storage).settings.value.mapBackground)
    }

    @Test
    fun satelliteSurvivesARestart() {
        SettingsRepository(storage).update { it.copy(mapBackground = MapBackground.Satellite) }

        assertEquals(MapBackground.Satellite, SettingsRepository(storage).settings.value.mapBackground)
    }
}
