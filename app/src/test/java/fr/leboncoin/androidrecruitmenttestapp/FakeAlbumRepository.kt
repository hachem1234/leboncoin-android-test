package fr.leboncoin.androidrecruitmenttestapp

import fr.leboncoin.domain.model.Album
import fr.leboncoin.domain.model.RefreshResult
import fr.leboncoin.domain.repository.AlbumRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeAlbumRepository : AlbumRepository {

    private val localAlbums = MutableStateFlow<List<Album>>(emptyList())

    /** Albums written to the local store by the next successful refresh. */
    var remoteAlbums: List<Album> = emptyList()
    var nextRefreshResult: RefreshResult = RefreshResult.Success
    var refreshCount = 0
        private set

    override fun observeAlbums(): Flow<List<Album>> = localAlbums

    override suspend fun refreshAlbums(): RefreshResult {
        refreshCount++
        if (nextRefreshResult == RefreshResult.Success) localAlbums.value = remoteAlbums
        return nextRefreshResult
    }
}
