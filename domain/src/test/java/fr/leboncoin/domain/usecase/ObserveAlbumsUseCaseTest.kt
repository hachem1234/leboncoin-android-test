package fr.leboncoin.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveAlbumsUseCaseTest {

    @Test
    fun `emits the albums of the repository`() = runTest {
        val albums = listOf(testAlbum(id = 1), testAlbum(id = 2))
        val observeAlbums = ObserveAlbumsUseCase(RecordingAlbumRepository(albums))

        assertEquals(albums, observeAlbums().first())
    }
}
