package fr.leboncoin.androidrecruitmenttestapp.ui.albums

import fr.leboncoin.androidrecruitmenttestapp.FakeAlbumRepository
import fr.leboncoin.androidrecruitmenttestapp.FakeAnalyticsHelper
import fr.leboncoin.androidrecruitmenttestapp.MainDispatcherRule
import fr.leboncoin.androidrecruitmenttestapp.testAlbum
import fr.leboncoin.domain.model.DataError
import fr.leboncoin.domain.model.RefreshResult
import fr.leboncoin.domain.usecase.ObserveAlbumsUseCase
import fr.leboncoin.domain.usecase.RefreshAlbumsUseCase
import fr.leboncoin.domain.usecase.SetFavoriteUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AlbumsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeAlbumRepository()
    private val analyticsHelper = FakeAnalyticsHelper()
    private val albums = listOf(testAlbum(1), testAlbum(2))

    private fun TestScope.createViewModel(): AlbumsViewModel {
        val viewModel = AlbumsViewModel(
            observeAlbums = ObserveAlbumsUseCase(repository),
            refreshAlbums = RefreshAlbumsUseCase(repository),
            setFavorite = SetFavoriteUseCase(repository),
            analyticsHelper = analyticsHelper,
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        return viewModel
    }

    @Test
    fun `shows loading while the first refresh runs with an empty cache`() = runTest {
        repository.refreshGate = CompletableDeferred()

        val viewModel = createViewModel()

        assertEquals(AlbumsUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun `shows albums once the refresh succeeds`() = runTest {
        repository.remoteAlbums = albums

        val viewModel = createViewModel()

        assertEquals(AlbumsUiState.Content(albums, isRefreshing = false, refreshError = null), viewModel.uiState.value)
    }

    @Test
    fun `shows cached albums while refreshing`() = runTest {
        repository.setLocalAlbums(albums)
        repository.refreshGate = CompletableDeferred()

        val viewModel = createViewModel()

        assertEquals(AlbumsUiState.Content(albums, isRefreshing = true, refreshError = null), viewModel.uiState.value)
    }

    @Test
    fun `shows an error when the refresh fails and nothing is cached`() = runTest {
        repository.nextRefreshResult = RefreshResult.Failure(DataError.NETWORK)

        val viewModel = createViewModel()

        assertEquals(AlbumsUiState.Error(DataError.NETWORK), viewModel.uiState.value)
    }

    @Test
    fun `keeps cached albums and reports the error when the refresh fails offline`() = runTest {
        repository.setLocalAlbums(albums)
        repository.nextRefreshResult = RefreshResult.Failure(DataError.NETWORK)

        val viewModel = createViewModel()

        assertEquals(
            AlbumsUiState.Content(albums, isRefreshing = false, refreshError = DataError.NETWORK),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `clears the refresh error once it has been shown`() = runTest {
        repository.setLocalAlbums(albums)
        repository.nextRefreshResult = RefreshResult.Failure(DataError.SERVER)
        val viewModel = createViewModel()

        viewModel.onRefreshErrorShown()

        assertEquals(AlbumsUiState.Content(albums, isRefreshing = false, refreshError = null), viewModel.uiState.value)
    }

    @Test
    fun `retry after an error shows the albums`() = runTest {
        repository.nextRefreshResult = RefreshResult.Failure(DataError.NETWORK)
        val viewModel = createViewModel()

        repository.nextRefreshResult = RefreshResult.Success
        repository.remoteAlbums = albums
        viewModel.refresh()

        assertEquals(AlbumsUiState.Content(albums, isRefreshing = false, refreshError = null), viewModel.uiState.value)
    }

    @Test
    fun `shows the empty state when the server returns no album`() = runTest {
        val viewModel = createViewModel()

        assertEquals(AlbumsUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `loads only once even when the UI subscribes again, as after a rotation`() = runTest {
        repository.remoteAlbums = albums
        val viewModel = createViewModel()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        assertEquals(1, repository.refreshCount)
    }

    @Test
    fun `ignores a refresh request while one is already running`() = runTest {
        repository.refreshGate = CompletableDeferred()
        val viewModel = createViewModel()

        viewModel.refresh()

        assertEquals(1, repository.refreshCount)
    }

    @Test
    fun `marking an album as favorite updates the list`() = runTest {
        repository.remoteAlbums = albums
        val viewModel = createViewModel()

        viewModel.onFavoriteChange(albumId = 2, isFavorite = true)

        val content = viewModel.uiState.value as AlbumsUiState.Content
        assertEquals(listOf(false, true), content.albums.map { it.isFavorite })
    }

    @Test
    fun `tracks the screen once and each album selection`() = runTest {
        repository.remoteAlbums = albums
        val viewModel = createViewModel()

        viewModel.onAlbumClick(albums[1])

        assertEquals(listOf("Albums"), analyticsHelper.screenViews)
        assertEquals(listOf("2"), analyticsHelper.selections)
    }
}
