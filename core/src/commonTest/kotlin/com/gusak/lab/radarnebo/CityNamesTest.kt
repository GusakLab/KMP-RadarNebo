package com.gusak.lab.radarnebo

import com.gusak.lab.radarnebo.geo.PlaceLanguage
import com.gusak.lab.radarnebo.geo.Regions
import com.gusak.lab.radarnebo.geo.UkraineCities
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CityNamesTest {
    private fun city(name: String) = UkraineCities.all.filter { it.name == name }.maxBy { it.population }

    @Test
    fun citiesAreNamedInEveryLanguage() {
        val kharkiv = city("Kharkiv").names
        assertEquals("Kharkiv", kharkiv.of(PlaceLanguage.English))
        assertEquals("Харків", kharkiv.of(PlaceLanguage.Ukrainian))
        assertEquals("Charkiv", kharkiv.of(PlaceLanguage.Dutch))
    }

    @Test
    fun withoutADutchNameTheEnglishOneShows() {
        assertEquals("Konotop", city("Konotop").names.of(PlaceLanguage.Dutch))
    }

    @Test
    fun everyCityHasAUkrainianNameInCyrillic() {
        val missing = UkraineCities.all.filterNot { it.names.ukrainian.any { c -> c in 'А'..'я' || c in "ІіЇїЄєҐґ" } }
        assertTrue(missing.isEmpty(), "no Ukrainian name: ${missing.map { it.name }}")
    }

    @Test
    fun presetCitiesTakeTheirNamesFromTheMapsList() {
        val unnamed = Regions.cities.filter { it.names.ukrainian == it.name }
        assertTrue(unnamed.isEmpty(), "not in UkraineCities: ${unnamed.map { it.name }}")
        assertEquals("Київ", Regions.cities.first { it.name == "Kyiv" }.names.ukrainian)
    }
}
