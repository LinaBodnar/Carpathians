package com.bodnar.carpathians.di

import androidx.room3.Room
import com.bodnar.carpathians.database.FAVORITES_DB_FILE
import com.bodnar.carpathians.database.FavoritesDatabase
import com.bodnar.carpathians.database.buildFavoritesDatabase
import com.bodnar.carpathians.data.favorites.local.RoomFavoritesStore
import com.bodnar.carpathians.domain.favorites.FavoritesStore
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { KSafe(androidContext()) }

    single<FavoritesDatabase> {
        val context = androidContext()
        val dbPath = context.getDatabasePath(FAVORITES_DB_FILE).absolutePath
        Room.databaseBuilder<FavoritesDatabase>(context, dbPath).buildFavoritesDatabase()
    }
    single<FavoritesStore> { RoomFavoritesStore(get()) }
}
