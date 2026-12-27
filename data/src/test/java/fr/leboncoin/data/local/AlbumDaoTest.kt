package fr.leboncoin.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import fr.leboncoin.data.albumEntity
import fr.leboncoin.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Runs the real SQL queries against an in-memory database. */
@RunWith(RobolectricTestRunner::class)
class AlbumDaoTest {

    private lateinit var database: LeboncoinDatabase

    @Before
    fun setUp() {
        database = Room
            .inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LeboncoinDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `albums are sorted by id`() = runTest {
        database.albumDao().replaceAll(listOf(albumEntity(3), albumEntity(1), albumEntity(2)))

        assertEquals(listOf(1, 2, 3), database.albumDao().observeAll().first().map { it.album.id })
    }

    @Test
    fun `replaceAll removes albums missing from the new list`() = runTest {
        database.albumDao().replaceAll(listOf(albumEntity(1), albumEntity(2)))

        database.albumDao().replaceAll(listOf(albumEntity(2)))

        assertEquals(listOf(2), database.albumDao().observeAll().first().map { it.album.id })
    }

    @Test
    fun `favorites are joined and survive a cache replacement`() = runTest {
        database.albumDao().replaceAll(listOf(albumEntity(1), albumEntity(2)))
        database.favoriteDao().insert(FavoriteEntity(id = 2))

        database.albumDao().replaceAll(listOf(albumEntity(1), albumEntity(2)))

        assertEquals(listOf(false, true), database.albumDao().observeAll().first().map { it.isFavorite })
    }

    @Test
    fun `deleting a favorite unflags the album`() = runTest {
        database.albumDao().replaceAll(listOf(albumEntity(1)))
        database.favoriteDao().insert(FavoriteEntity(id = 1))

        database.favoriteDao().delete(albumId = 1)

        assertEquals(false, database.albumDao().observeById(1).first()?.isFavorite)
    }

    @Test
    fun `observeById emits null for an unknown album`() = runTest {
        assertNull(database.albumDao().observeById(404).first())
    }
}
