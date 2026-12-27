package fr.leboncoin.domain.repository

import fr.leboncoin.domain.model.Album
import fr.leboncoin.domain.model.RefreshResult
import kotlinx.coroutines.flow.Flow

interface AlbumRepository {

    /** Emits the locally available albums, then every update. */
    fun observeAlbums(): Flow<List<Album>>

    /** Emits the album with this [albumId], or null when it is not in the local store. */
    fun observeAlbum(albumId: Int): Flow<Album?>

    /** Fetches the latest albums from the server. Never throws, except on cancellation. */
    suspend fun refreshAlbums(): RefreshResult

    suspend fun setFavorite(albumId: Int, isFavorite: Boolean)
}
