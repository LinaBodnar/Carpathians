package com.bodnar.carpathians

import com.bodnar.carpathians.domain.favorites.GetFavoriteRangeReportUseCase
import com.bodnar.carpathians.domain.favorites.InMemoryFavoritesStore
import com.bodnar.carpathians.domain.favorites.ObserveFavoriteIdsUseCase
import com.bodnar.carpathians.domain.favorites.ObserveFavoritesUseCase
import com.bodnar.carpathians.domain.favorites.ToggleFavoriteUseCase
import com.bodnar.carpathians.domain.peaks.Peak
import com.bodnar.carpathians.ui.favorites.FavoritesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

    private val store = InMemoryFavoritesStore()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = FavoritesViewModel(
        ObserveFavoritesUseCase(store),
        ObserveFavoriteIdsUseCase(store),
        ToggleFavoriteUseCase(store),
        GetFavoriteRangeReportUseCase(store),
    )

    private fun peak(id: Int, name: String, range: String, height: Int) = Peak(
        id = id, name = name, range = range, region = "Регіон",
        heightMeters = height, difficulty = "hard", routeLengthKm = 8.0,
        ascentHours = 3.5, bestSeason = "літо", description = "опис",
        highlights = emptyList(), nearbyTrails = emptyList(),
    )

    private val hoverla = peak(1, "Говерла", "Чорногора", 2061)
    private val petros = peak(4, "Петрос", "Чорногора", 2020)
    private val stih = peak(29, "Стій", "Полонина Боржава", 1681)

    @Test
    fun togglingFavoriteSavesItAndBuildsRangeReport() = runTest {
        val viewModel = viewModel()
        viewModel.toggle(hoverla, makeFavorite = true)
        viewModel.toggle(petros, makeFavorite = true)
        viewModel.toggle(stih, makeFavorite = true)

        assertEquals(setOf(1, 4, 29), store.observeFavoriteIds().first())

        val report = viewModel.report.value
        assertEquals("Чорногора", report.first().range)
        assertEquals(2, report.first().count)
        assertEquals(2061, report.first().maxHeight)
    }

    @Test
    fun removingSelectedFavoriteClearsSelection() = runTest {
        val viewModel = viewModel()
        viewModel.toggle(hoverla, makeFavorite = true)
        viewModel.select(hoverla)
        assertEquals(hoverla, viewModel.selected.value)

        viewModel.toggle(hoverla, makeFavorite = false)

        assertNull(viewModel.selected.value)
        assertEquals(emptySet(), store.observeFavoriteIds().first())
    }

    @Test
    fun favoritesStreamEmitsSavedPeaks() = runTest {
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.favorites.collect {} }

        viewModel.toggle(hoverla, makeFavorite = true)
        advanceUntilIdle()

        assertEquals(listOf("Говерла"), viewModel.favorites.value.map { it.name })
    }
}
