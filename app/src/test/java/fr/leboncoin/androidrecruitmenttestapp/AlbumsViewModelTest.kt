package fr.leboncoin.androidrecruitmenttestapp

import fr.leboncoin.domain.model.Album
import fr.leboncoin.domain.usecase.ObserveAlbumsUseCase
import fr.leboncoin.domain.usecase.RefreshAlbumsUseCase
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AlbumsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeAlbumRepository()

    private fun createViewModel() = AlbumsViewModel(
        observeAlbums = ObserveAlbumsUseCase(repository),
        refreshAlbums = RefreshAlbumsUseCase(repository),
    )

    @Test
    fun loadsAlbums_exposesRefreshedAlbums() = runTest {
        val album = Album(id = 1, albumId = 1, title = "t", imageUrl = "u", thumbnailUrl = "tu")
        repository.remoteAlbums = listOf(album)

        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.albums.collect() }

        assertEquals(listOf(album), viewModel.albums.value)
        assertEquals(1, repository.refreshCount)
    }
}
