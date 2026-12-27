package fr.leboncoin.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ObserveAlbumUseCaseTest {

    private val observeAlbum = ObserveAlbumUseCase(
        RecordingAlbumRepository(listOf(testAlbum(id = 1), testAlbum(id = 2))),
    )

    @Test
    fun `emits the album with the requested id`() = runTest {
        assertEquals(testAlbum(id = 2), observeAlbum(albumId = 2).first())
    }

    @Test
    fun `emits null when the album is unknown`() = runTest {
        assertNull(observeAlbum(albumId = 42).first())
    }
}
