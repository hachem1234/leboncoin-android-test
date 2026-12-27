package fr.leboncoin.androidrecruitmenttestapp

import fr.leboncoin.domain.model.Album
import fr.leboncoin.domain.model.RefreshResult
import fr.leboncoin.domain.repository.AlbumRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeAlbumRepository : AlbumRepository {

    private val localAlbums = MutableStateFlow<List<Album>>(emptyList())

    /** Albums written to the local store by the next successful refresh. */
    var remoteAlbums: List<Album> = emptyList()
    var nextRefreshResult: RefreshResult = RefreshResult.Success

    /** When set, refreshes suspend until it is completed, to observe the in-progress state. */
    var refreshGate: CompletableDeferred<Unit>? = null
    var refreshCount = 0
        private set

    fun setLocalAlbums(albums: List<Album>) {
        localAlbums.value = albums
    }

    override fun observeAlbums(): Flow<List<Album>> = localAlbums

    override fun observeAlbum(albumId: Int): Flow<Album?> =
        localAlbums.map { albums -> albums.find { it.id == albumId } }

    override suspend fun refreshAlbums(): RefreshResult {
        refreshCount++
        refreshGate?.await()
        if (nextRefreshResult == RefreshResult.Success) localAlbums.value = remoteAlbums
        return nextRefreshResult
    }

    override suspend fun setFavorite(albumId: Int, isFavorite: Boolean) {
        localAlbums.update { albums ->
            albums.map { if (it.id == albumId) it.copy(isFavorite = isFavorite) else it }
        }
    }
}
