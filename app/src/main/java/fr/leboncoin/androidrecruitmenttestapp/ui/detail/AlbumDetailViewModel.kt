package fr.leboncoin.androidrecruitmenttestapp.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.leboncoin.androidrecruitmenttestapp.analytics.AnalyticsHelper
import fr.leboncoin.domain.model.Album
import fr.leboncoin.domain.usecase.ObserveAlbumUseCase
import fr.leboncoin.domain.usecase.SetFavoriteUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The album is read from the local store, so the screen works offline. Only its id is passed
 * through navigation: it is restored with the back stack after a process death.
 */
@HiltViewModel(assistedFactory = AlbumDetailViewModel.Factory::class)
class AlbumDetailViewModel @AssistedInject constructor(
    @Assisted private val albumId: Int,
    observeAlbum: ObserveAlbumUseCase,
    private val setFavorite: SetFavoriteUseCase,
    analyticsHelper: AnalyticsHelper,
) : ViewModel() {

    val uiState: StateFlow<AlbumDetailUiState> = observeAlbum(albumId)
        .map { album -> album?.let(AlbumDetailUiState::Success) ?: AlbumDetailUiState.NotFound }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AlbumDetailUiState.Loading)

    init {
        analyticsHelper.trackScreenView(SCREEN_NAME)
    }

    fun onFavoriteChange(isFavorite: Boolean) {
        viewModelScope.launch { setFavorite(albumId, isFavorite) }
    }

    @AssistedFactory
    interface Factory {
        fun create(albumId: Int): AlbumDetailViewModel
    }

    private companion object {
        const val SCREEN_NAME = "AlbumDetail"
    }
}

sealed interface AlbumDetailUiState {
    data object Loading : AlbumDetailUiState
    data object NotFound : AlbumDetailUiState
    data class Success(val album: Album) : AlbumDetailUiState
}
