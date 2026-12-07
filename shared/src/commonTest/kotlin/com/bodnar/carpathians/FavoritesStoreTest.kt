package com.bodnar.carpathians

import com.bodnar.carpathians.domain.favorites.InMemoryFavoritesStore
import com.bodnar.carpathians.domain.peaks.Peak
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FavoritesStoreTest {

    private fun peak(id: Int, range: String, height: Int) = Peak(
        id = id,
        name = "Peak $id",
        range = range,
        region = "Test",
        heightMeters = height,
        difficulty = "hard",
        routeLengthKm = 8.0,
        ascentHours = 3.5,
        bestSeason = "summer",
        description = "d",
        highlights = listOf("h1", "h2"),
        nearbyTrails = listOf("t1"),
    )

    @Test
    fun addRemoveTogglesMembership() = runTest {
        val store = InMemoryFavoritesStore()
        assertFalse(store.isFavorite(1))

        store.add(peak(1, "Чорногора", 2061))
        assertTrue(store.isFavorite(1))
        assertEquals(setOf(1), store.observeFavoriteIds().first())

        store.remove(1)
        assertFalse(store.isFavorite(1))
        assertTrue(store.observeFavoriteIds().first().isEmpty())
    }

    @Test
    fun rangeReportGroupsAndAggregates() = runTest {
        val store = InMemoryFavoritesStore()
        store.add(peak(1, "Чорногора", 2061))
        store.add(peak(2, "Чорногора", 2035))
        store.add(peak(3, "Свидовець", 1883))

        val report = store.rangeReport()
        assertEquals(2, report.size)
        val chornohora = report.first { it.range == "Чорногора" }
        assertEquals(2, chornohora.count)
        assertEquals(2061, chornohora.maxHeight)
        assertEquals("Чорногора", report.first().range)
    }
}
