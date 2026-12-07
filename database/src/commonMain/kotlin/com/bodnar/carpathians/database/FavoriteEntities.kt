package com.bodnar.carpathians.database

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.Relation

@Entity(tableName = "favorite_peaks")
data class FavoritePeakEntity(
    @PrimaryKey val peakId: Int,
    val name: String,
    val range: String,
    val region: String,
    val heightMeters: Int,
    val difficultyLevel: String,
    @ColumnInfo(defaultValue = "0") val savedAtMillis: Long,
    @ColumnInfo(defaultValue = "unknown") val heightCategory: String,
)

@Entity(tableName = "peak_stats")
data class PeakStatsEntity(
    @PrimaryKey val peakId: Int,
    val routeLengthKm: Double,
    val ascentHours: Double,
    val bestSeason: String,
    val description: String,
)

@Entity(tableName = "peak_highlights")
data class PeakHighlightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val peakId: Int,
    val kind: String,
    val text: String,
)

data class FavoritePeakWithDetails(
    @Embedded val peak: FavoritePeakEntity,
    @Relation(parentColumns = ["peakId"], entityColumns = ["peakId"])
    val stats: PeakStatsEntity?,
    @Relation(parentColumns = ["peakId"], entityColumns = ["peakId"])
    val highlights: List<PeakHighlightEntity>,
)

data class FavoriteRangeRow(
    val range: String,
    val cnt: Int,
    val maxHeight: Int,
)
