package fr.leboncoin.androidrecruitmenttestapp.ui.detail

import app.cash.turbine.test
import fr.leboncoin.androidrecruitmenttestapp.FakeAlbumRepository
import fr.leboncoin.androidrecruitmenttestapp.FakeAnalyticsHelper
import fr.leboncoin.androidrecruitmenttestapp.MainDispatcherRule
import fr.leboncoin.androidrecruitmenttestapp.testAlbum
import fr.leboncoin.domain.usecase.ObserveAlbumUseCase
import fr.leboncoin.domain.usecase.SetFavoriteUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AlbumDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeAlbumRepository()
    private val analyticsHelper = FakeAnalyticsHelper()
    private val album = testAlbum(id = 42)

    private fun createViewModel(albumId: Int = album.id) = AlbumDetailViewModel(
        albumId = albumId,
        observeAlbum = ObserveAlbumUseCase(repository),
        setFavorite = SetFavoriteUseCase(repository),
        analyticsHelper = analyticsHelper,
    )

    @Test
    fun `shows the album read from the local store`() = runTest {
        repository.setLocalAlbums(listOf(album))

        createViewModel().uiState.test {
            assertEquals(AlbumDetailUiState.Success(album), awaitItem())
        }
    }

    @Test
    fun `shows not found when the album is not stored locally`() = runTest {
        repository.setLocalAlbums(listOf(album))

        createViewModel(albumId = 7).uiState.test {
            assertEquals(AlbumDetailUiState.NotFound, awaitItem())
        }
    }

    @Test
    fun `toggling the favorite updates the displayed album`() = runTest {
        repository.setLocalAlbums(listOf(album))
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(AlbumDetailUiState.Success(album), awaitItem())

            viewModel.onFavoriteChange(isFavorite = true)

            assertEquals(AlbumDetailUiState.Success(album.copy(isFavorite = true)), awaitItem())
        }
    }

    @Test
    fun `tracks the screen view`() = runTest {
        createViewModel()

        assertEquals(listOf("AlbumDetail"), analyticsHelper.screenViews)
    }
}
