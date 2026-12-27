package fr.leboncoin.data.repository

import fr.leboncoin.data.albumDto
import fr.leboncoin.data.network.api.AlbumApiService
import fr.leboncoin.data.network.model.AlbumDto
import fr.leboncoin.domain.model.DataError
import fr.leboncoin.domain.model.RefreshResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class OfflineFirstAlbumRepositoryTest {

    private val localStore = FakeLocalStore()
    private val api = FakeAlbumApiService()

    private fun TestScope.createRepository() = OfflineFirstAlbumRepository(
        albumApiService = api,
        albumDao = localStore,
        favoriteDao = localStore,
        defaultDispatcher = UnconfinedTestDispatcher(testScheduler),
    )

    @Test
    fun `refresh stores the remote albums and exposes them as domain models`() = runTest {
        val repository = createRepository()
        api.albums = listOf(albumDto(2), albumDto(1))

        val result = repository.refreshAlbums()

        assertEquals(RefreshResult.Success, result)
        val albums = repository.observeAlbums().first()
        assertEquals(listOf(1, 2), albums.map { it.id })
        assertEquals("https://placehold.co/600x600/1", albums.first().imageUrl)
    }

    @Test
    fun `refresh keeps favorites`() = runTest {
        val repository = createRepository()
        api.albums = listOf(albumDto(1), albumDto(2))
        repository.refreshAlbums()
        repository.setFavorite(albumId = 2, isFavorite = true)

        repository.refreshAlbums()

        assertEquals(listOf(false, true), repository.observeAlbums().first().map { it.isFavorite })
    }

    @Test
    fun `removing a favorite is reflected on the album`() = runTest {
        val repository = createRepository()
        api.albums = listOf(albumDto(1))
        repository.refreshAlbums()
        repository.setFavorite(albumId = 1, isFavorite = true)

        repository.setFavorite(albumId = 1, isFavorite = false)

        assertEquals(false, repository.observeAlbum(1).first()?.isFavorite)
    }

    @Test
    fun `a failed refresh keeps the cached albums`() = runTest {
        val repository = createRepository()
        api.albums = listOf(albumDto(1))
        repository.refreshAlbums()
        api.error = IOException("offline")

        repository.refreshAlbums()

        assertEquals(listOf(1), repository.observeAlbums().first().map { it.id })
    }

    @Test
    fun `network failures are reported as NETWORK`() =
        assertRefreshError(IOException("offline"), DataError.NETWORK)

    @Test
    fun `http errors are reported as SERVER`() = assertRefreshError(
        HttpException(Response.error<List<AlbumDto>>(500, "".toResponseBody())),
        DataError.SERVER,
    )

    @Test
    fun `malformed payloads are reported as SERVER`() =
        assertRefreshError(SerializationException("bad json"), DataError.SERVER)

    @Test
    fun `unexpected errors are reported as UNKNOWN instead of crashing`() =
        assertRefreshError(IllegalStateException("boom"), DataError.UNKNOWN)

    @Test
    fun `cancellation is propagated`() = runTest {
        val repository = createRepository()
        api.error = CancellationException("cancelled")

        val thrown = runCatching { repository.refreshAlbums() }.exceptionOrNull()

        assertTrue(thrown is CancellationException)
    }

    @Test
    fun `observing an unknown album emits null`() = runTest {
        val repository = createRepository()

        assertNull(repository.observeAlbum(404).first())
    }

    private fun assertRefreshError(error: Throwable, expected: DataError) = runTest {
        val repository = createRepository()
        api.error = error

        assertEquals(RefreshResult.Failure(expected), repository.refreshAlbums())
    }

    private class FakeAlbumApiService : AlbumApiService {
        var albums: List<AlbumDto> = emptyList()
        var error: Throwable? = null

        override suspend fun getAlbums(): List<AlbumDto> {
            error?.let { throw it }
            return albums
        }
    }
}
