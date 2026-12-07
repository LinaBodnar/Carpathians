package com.bodnar.carpathians.database

import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

fun RoomDatabase.Builder<FavoritesDatabase>.buildFavoritesDatabase(): FavoritesDatabase =
    setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
