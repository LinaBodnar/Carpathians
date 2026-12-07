package com.bodnar.carpathians.domain.favorites

import com.bodnar.carpathians.domain.peaks.Peak
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class InMemoryFavoritesStore : FavoritesStore {

    private val state = MutableStateFlow<Map<Int, Peak>>(emptyMap())

    override fun observeFavorites(): Flow<List<Peak>> =
        state.map { it.values.sortedBy(Peak::name) }

    override fun observeFavoriteIds(): Flow<Set<Int>> =
        state.map { it.keys.toSet() }

    override suspend fun isFavorite(peakId: Int): Boolean =
        state.value.containsKey(peakId)

    override suspend fun add(peak: Peak) =
        state.update { it + (peak.id to peak) }

    override suspend fun remove(peakId: Int) =
        state.update { it - peakId }

    override suspend fun rangeReport(): List<FavoriteRangeStat> =
        state.value.values
            .groupBy(Peak::range)
            .map { (range, peaks) ->
                FavoriteRangeStat(range, peaks.size, peaks.maxOf(Peak::heightMeters))
            }
            .sortedWith(compareByDescending(FavoriteRangeStat::count).thenBy(FavoriteRangeStat::range))
}
