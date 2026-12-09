package com.bodnar.carpathians

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.bodnar.carpathians.database.FavoritePeakEntity
import com.bodnar.carpathians.database.FavoritesDao
import com.bodnar.carpathians.database.FavoritesDatabase
import com.bodnar.carpathians.database.PeakHighlightEntity
import com.bodnar.carpathians.database.PeakStatsEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FavoritesDatabaseTest {

    private lateinit var database: FavoritesDatabase
    private lateinit var dao: FavoritesDao

    @Before
    fun createDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder<FavoritesDatabase>(context)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        dao = database.favoritesDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    private fun peak(id: Int, name: String, range: String, height: Int) = FavoritePeakEntity(
        peakId = id, name = name, range = range, region = "Регіон",
        heightMeters = height, difficultyLevel = "hard",
        savedAtMillis = 0L, heightCategory = "high",
    )

    private fun stats(id: Int) = PeakStatsEntity(
        peakId = id, routeLengthKm = 8.0, ascentHours = 3.5,
        bestSeason = "літо", description = "опис",
    )

    private fun highlights(id: Int) = listOf(
        PeakHighlightEntity(peakId = id, kind = "fact", text = "цікавинка 1"),
        PeakHighlightEntity(peakId = id, kind = "fact", text = "цікавинка 2"),
    )

    @Test
    fun upsertStoresPeakWithRelations() = runBlocking {
        dao.upsert(peak(1, "Говерла", "Чорногора", 2061), stats(1), highlights(1))

        val saved = dao.observeFavorites().first()
        assertEquals(1, saved.size)
        val item = saved.first()
        assertEquals("Говерла", item.peak.name)
        assertNotNull(item.stats)
        assertEquals(2, item.highlights.size)
    }

    @Test
    fun rangeReportGroupsFavoritesByRange() = runBlocking {
        dao.upsert(peak(1, "Говерла", "Чорногора", 2061), stats(1), highlights(1))
        dao.upsert(peak(4, "Петрос", "Чорногора", 2020), stats(4), highlights(4))
        dao.upsert(peak(29, "Стій", "Полонина Боржава", 1681), stats(29), highlights(29))

        val report = dao.rangeReport()
        assertEquals("Чорногора", report.first().range)
        assertEquals(2, report.first().cnt)
        assertEquals(2061, report.first().maxHeight)
    }

    @Test
    fun deleteCascadeRemovesPeakAndRelations() = runBlocking {
        dao.upsert(peak(1, "Говерла", "Чорногора", 2061), stats(1), highlights(1))
        dao.deleteCascade(1)

        assertTrue(dao.observeFavorites().first().isEmpty())
        assertEquals(0, dao.count(1))
    }
}
