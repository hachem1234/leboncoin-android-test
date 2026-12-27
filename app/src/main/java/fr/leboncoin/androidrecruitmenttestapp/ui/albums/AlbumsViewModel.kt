package fr.leboncoin.androidrecruitmenttestapp.ui.albums

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.leboncoin.domain.model.Album
import fr.leboncoin.domain.model.DataError
import fr.leboncoin.domain.model.RefreshResult
import fr.leboncoin.domain.usecase.ObserveAlbumsUseCase
import fr.leboncoin.domain.usecase.RefreshAlbumsUseCase
import fr.leboncoin.domain.usecase.SetFavoriteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AlbumsViewModel @Inject constructor(
    observeAlbums: ObserveAlbumsUseCase,
    private val refreshAlbums: RefreshAlbumsUseCase,
    private val setFavorite: SetFavoriteUseCase,
) : ViewModel() {

    private val refreshState = MutableStateFlow(RefreshState())

    val uiState: StateFlow<AlbumsUiState> = combine(observeAlbums(), refreshState, ::toUiState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AlbumsUiState.Loading)

    init {
        // Runs once per ViewModel, so a rotation does not trigger a new download.
        refresh()
    }

    fun refresh() {
        if (refreshState.value.isRefreshing) return
        refreshState.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            val error = (refreshAlbums() as? RefreshResult.Failure)?.error
            refreshState.value = RefreshState(isRefreshing = false, error = error)
        }
    }

    fun onFavoriteChange(albumId: Int, isFavorite: Boolean) {
        viewModelScope.launch { setFavorite(albumId, isFavorite) }
    }

    fun onRefreshErrorShown() {
        refreshState.update { it.copy(error = null) }
    }

    private fun toUiState(albums: List<Album>, refresh: RefreshState): AlbumsUiState = when {
        albums.isNotEmpty() -> AlbumsUiState.Content(albums, refresh.isRefreshing, refresh.error)
        refresh.isRefreshing -> AlbumsUiState.Loading
        refresh.error != null -> AlbumsUiState.Error(refresh.error)
        else -> AlbumsUiState.Empty
    }

    private data class RefreshState(
        val isRefreshing: Boolean = false,
        val error: DataError? = null,
    )
}
