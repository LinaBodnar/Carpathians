package com.bodnar.carpathians.data.favorites.local

import com.bodnar.carpathians.database.FavoritePeakEntity
import com.bodnar.carpathians.database.FavoritePeakWithDetails
import com.bodnar.carpathians.database.FavoritesDatabase
import com.bodnar.carpathians.database.PeakHighlightEntity
import com.bodnar.carpathians.database.PeakStatsEntity
import com.bodnar.carpathians.domain.favorites.FavoriteRangeStat
import com.bodnar.carpathians.domain.favorites.FavoritesStore
import com.bodnar.carpathians.domain.peaks.Peak
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val KIND_HIGHLIGHT = "highlight"
private const val KIND_TRAIL = "trail"

class RoomFavoritesStore(database: FavoritesDatabase) : FavoritesStore {

    private val dao = database.favoritesDao()

    override fun observeFavorites(): Flow<List<Peak>> =
        dao.observeFavorites().map { rows -> rows.map { it.toPeak() } }

    override fun observeFavoriteIds(): Flow<Set<Int>> =
        dao.observeFavoriteIds().map { it.toSet() }

    override suspend fun isFavorite(peakId: Int): Boolean = dao.count(peakId) > 0

    override suspend fun add(peak: Peak) {
        dao.upsert(peak.toEntity(), peak.toStats(), peak.toHighlights())
    }

    override suspend fun remove(peakId: Int) {
        dao.deleteCascade(peakId)
    }

    override suspend fun rangeReport(): List<FavoriteRangeStat> =
        dao.rangeReport().map { FavoriteRangeStat(it.range, it.cnt, it.maxHeight) }
}

private fun Peak.toEntity() = FavoritePeakEntity(
    peakId = id,
    name = name,
    range = range,
    region = region,
    heightMeters = heightMeters,
    difficultyLevel = difficulty,
    savedAtMillis = System.currentTimeMillis(),
    heightCategory = heightCategoryOf(heightMeters),
)

private fun heightCategoryOf(heightMeters: Int): String = when {
    heightMeters >= 2000 -> "high"
    heightMeters >= 1500 -> "mid"
    else -> "low"
}

private fun Peak.toStats() = PeakStatsEntity(
    peakId = id,
    routeLengthKm = routeLengthKm,
    ascentHours = ascentHours,
    bestSeason = bestSeason,
    description = description,
)

private fun Peak.toHighlights(): List<PeakHighlightEntity> =
    highlights.map { PeakHighlightEntity(peakId = id, kind = KIND_HIGHLIGHT, text = it) } +
        nearbyTrails.map { PeakHighlightEntity(peakId = id, kind = KIND_TRAIL, text = it) }

private fun FavoritePeakWithDetails.toPeak() = Peak(
    id = peak.peakId,
    name = peak.name,
    range = peak.range,
    region = peak.region,
    heightMeters = peak.heightMeters,
    difficulty = peak.difficultyLevel,
    routeLengthKm = stats?.routeLengthKm ?: 0.0,
    ascentHours = stats?.ascentHours ?: 0.0,
    bestSeason = stats?.bestSeason.orEmpty(),
    description = stats?.description.orEmpty(),
    highlights = highlights.filter { it.kind == KIND_HIGHLIGHT }.map { it.text },
    nearbyTrails = highlights.filter { it.kind == KIND_TRAIL }.map { it.text },
)
