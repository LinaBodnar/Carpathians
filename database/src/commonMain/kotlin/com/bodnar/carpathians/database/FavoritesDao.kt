package com.bodnar.carpathians.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritesDao {

    @Transaction
    @Query("SELECT * FROM favorite_peaks ORDER BY name")
    fun observeFavorites(): Flow<List<FavoritePeakWithDetails>>

    @Query("SELECT peakId FROM favorite_peaks")
    fun observeFavoriteIds(): Flow<List<Int>>

    @Query("SELECT COUNT(*) FROM favorite_peaks WHERE peakId = :peakId")
    suspend fun count(peakId: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPeak(peak: FavoritePeakEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStats(stats: PeakStatsEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlights(highlights: List<PeakHighlightEntity>)

    @Query("DELETE FROM peak_highlights WHERE peakId = :peakId")
    suspend fun deleteHighlights(peakId: Int)

    @Query("DELETE FROM peak_stats WHERE peakId = :peakId")
    suspend fun deleteStats(peakId: Int)

    @Query("DELETE FROM favorite_peaks WHERE peakId = :peakId")
    suspend fun deletePeak(peakId: Int)

    @Transaction
    suspend fun upsert(
        peak: FavoritePeakEntity,
        stats: PeakStatsEntity,
        highlights: List<PeakHighlightEntity>,
    ) {
        insertPeak(peak)
        insertStats(stats)
        deleteHighlights(peak.peakId)
        insertHighlights(highlights)
    }

    @Transaction
    suspend fun deleteCascade(peakId: Int) {
        deleteHighlights(peakId)
        deleteStats(peakId)
        deletePeak(peakId)
    }

    @Query(
        """
        SELECT `range` AS `range`, COUNT(*) AS cnt, MAX(heightMeters) AS maxHeight
        FROM favorite_peaks
        GROUP BY `range`
        ORDER BY cnt DESC, `range`
        """
    )
    suspend fun rangeReport(): List<FavoriteRangeRow>
}
