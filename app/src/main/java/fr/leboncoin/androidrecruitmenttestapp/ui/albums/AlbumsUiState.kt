package fr.leboncoin.androidrecruitmenttestapp.ui.albums

import fr.leboncoin.domain.model.Album
import fr.leboncoin.domain.model.DataError

sealed interface AlbumsUiState {

    data object Loading : AlbumsUiState

    data object Empty : AlbumsUiState

    /** Nothing could be loaded, neither from the cache nor from the network. */
    data class Error(val error: DataError) : AlbumsUiState

    /**
     * @param refreshError set when the latest refresh failed while cached albums are still
     * displayed; cleared once the message has been shown.
     */
    data class Content(
        val albums: List<Album>,
        val isRefreshing: Boolean,
        val refreshError: DataError?,
    ) : AlbumsUiState
}
