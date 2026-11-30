package com.bodnar.carpathians.domain.peaks

data class Peak(
    val id: Int,
    val name: String,
    val range: String,
    val region: String,
    val heightMeters: Int,
    val difficulty: String,
    val routeLengthKm: Double,
    val ascentHours: Double,
    val bestSeason: String,
    val description: String,
    val highlights: List<String>,
    val nearbyTrails: List<String>,
)

data class PeaksPage(
    val items: List<Peak>,
    val total: Int,
)
