package com.bodnar.carpathians.domain.favorites

import com.bodnar.carpathians.domain.peaks.Peak
import kotlinx.coroutines.flow.Flow

data class FavoriteRangeStat(
    val range: String,
    val count: Int,
    val maxHeight: Int,
)

interface FavoritesStore {
    fun observeFavorites(): Flow<List<Peak>>
    fun observeFavoriteIds(): Flow<Set<Int>>
    suspend fun isFavorite(peakId: Int): Boolean
    suspend fun add(peak: Peak)
    suspend fun remove(peakId: Int)
    suspend fun rangeReport(): List<FavoriteRangeStat>
}
