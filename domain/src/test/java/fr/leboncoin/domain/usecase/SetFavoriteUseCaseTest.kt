package fr.leboncoin.domain.usecase

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SetFavoriteUseCaseTest {

    @Test
    fun `forwards the favorite change to the repository`() = runTest {
        val repository = RecordingAlbumRepository()
        val setFavorite = SetFavoriteUseCase(repository)

        setFavorite(albumId = 7, isFavorite = true)
        setFavorite(albumId = 7, isFavorite = false)

        assertEquals(listOf(7 to true, 7 to false), repository.favoriteChanges)
    }
}
