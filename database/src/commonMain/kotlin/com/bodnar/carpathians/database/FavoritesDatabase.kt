package com.bodnar.carpathians.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor

@Database(
    entities = [
        FavoritePeakEntity::class,
        PeakStatsEntity::class,
        PeakHighlightEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(FavoritesDatabaseConstructor::class)
abstract class FavoritesDatabase : RoomDatabase() {
    abstract fun favoritesDao(): FavoritesDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT", "KotlinNoActualForExpect")
expect object FavoritesDatabaseConstructor : RoomDatabaseConstructor<FavoritesDatabase> {
    override fun initialize(): FavoritesDatabase
}

const val FAVORITES_DB_FILE: String = "favorites.db"
