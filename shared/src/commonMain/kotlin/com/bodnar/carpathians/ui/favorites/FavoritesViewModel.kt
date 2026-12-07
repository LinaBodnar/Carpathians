package com.bodnar.carpathians.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bodnar.carpathians.domain.favorites.FavoriteRangeStat
import com.bodnar.carpathians.domain.favorites.GetFavoriteRangeReportUseCase
import com.bodnar.carpathians.domain.favorites.ObserveFavoriteIdsUseCase
import com.bodnar.carpathians.domain.favorites.ObserveFavoritesUseCase
import com.bodnar.carpathians.domain.favorites.ToggleFavoriteUseCase
import com.bodnar.carpathians.domain.peaks.Peak
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(
    observeFavorites: ObserveFavoritesUseCase,
    observeFavoriteIds: ObserveFavoriteIdsUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val getRangeReport: GetFavoriteRangeReportUseCase,
) : ViewModel() {

    val favorites: StateFlow<List<Peak>> = observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val favoriteIds: StateFlow<Set<Int>> = observeFavoriteIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private val _report = MutableStateFlow<List<FavoriteRangeStat>>(emptyList())
    val report: StateFlow<List<FavoriteRangeStat>> = _report.asStateFlow()

    private val _selected = MutableStateFlow<Peak?>(null)
    val selected: StateFlow<Peak?> = _selected.asStateFlow()

    fun select(peak: Peak?) {
        _selected.value = peak
    }

    fun toggle(peak: Peak, makeFavorite: Boolean) {
        viewModelScope.launch {
            toggleFavorite(peak, makeFavorite)
            refreshReport()
            if (!makeFavorite && _selected.value?.id == peak.id) _selected.value = null
        }
    }

    fun refreshReport() {
        viewModelScope.launch { _report.value = getRangeReport() }
    }
}
