package fr.leboncoin.domain.usecase

import fr.leboncoin.domain.model.DataError
import fr.leboncoin.domain.model.RefreshResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RefreshAlbumsUseCaseTest {

    @Test
    fun `refreshes once and returns the repository result`() = runTest {
        val failure = RefreshResult.Failure(DataError.NETWORK)
        val repository = RecordingAlbumRepository(refreshResult = failure)

        assertEquals(failure, RefreshAlbumsUseCase(repository)())
        assertEquals(1, repository.refreshCount)
    }
}
