package com.bodnar.carpathians.domain.favorites

import com.bodnar.carpathians.domain.peaks.Peak
import kotlinx.coroutines.flow.Flow

class ObserveFavoritesUseCase(private val store: FavoritesStore) {
    operator fun invoke(): Flow<List<Peak>> = store.observeFavorites()
}

class ObserveFavoriteIdsUseCase(private val store: FavoritesStore) {
    operator fun invoke(): Flow<Set<Int>> = store.observeFavoriteIds()
}

class ToggleFavoriteUseCase(private val store: FavoritesStore) {
    suspend operator fun invoke(peak: Peak, makeFavorite: Boolean) {
        if (makeFavorite) store.add(peak) else store.remove(peak.id)
    }
}

class GetFavoriteRangeReportUseCase(private val store: FavoritesStore) {
    suspend operator fun invoke(): List<FavoriteRangeStat> = store.rangeReport()
}
