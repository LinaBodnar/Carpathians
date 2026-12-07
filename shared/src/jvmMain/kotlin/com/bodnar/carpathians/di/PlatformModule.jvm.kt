package com.bodnar.carpathians.di

import androidx.room3.Room
import com.bodnar.carpathians.database.FAVORITES_DB_FILE
import com.bodnar.carpathians.database.FavoritesDatabase
import com.bodnar.carpathians.database.buildFavoritesDatabase
import com.bodnar.carpathians.data.favorites.local.RoomFavoritesStore
import com.bodnar.carpathians.domain.favorites.FavoritesStore
import eu.anifantakis.lib.ksafe.KSafe
import eu.anifantakis.lib.ksafe.KSafeConfig
import org.koin.core.module.Module
import org.koin.dsl.module
import java.io.File

actual val platformModule: Module = module {
    // appNamespace відокремлює дані цього застосунку від інших на Desktop / Web
    single { KSafe(config = KSafeConfig(appNamespace = "com.bodnar.carpathians")) }

    single<FavoritesDatabase> {
        val dir = File(System.getProperty("user.home"), ".carpathians").apply { mkdirs() }
        val dbPath = File(dir, FAVORITES_DB_FILE).absolutePath
        Room.databaseBuilder<FavoritesDatabase>(dbPath).buildFavoritesDatabase()
    }
    single<FavoritesStore> { RoomFavoritesStore(get()) }
}
