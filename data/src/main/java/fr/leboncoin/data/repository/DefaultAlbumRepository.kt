package fr.leboncoin.data.repository

import fr.leboncoin.data.network.api.AlbumApiService
import fr.leboncoin.data.network.model.AlbumDto
import fr.leboncoin.data.network.model.toDomain
import fr.leboncoin.domain.model.Album
import fr.leboncoin.domain.model.RefreshResult
import fr.leboncoin.domain.repository.AlbumRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DefaultAlbumRepository @Inject constructor(
    private val albumApiService: AlbumApiService,
) : AlbumRepository {

    private val albums = MutableStateFlow<List<Album>>(emptyList())

    override fun observeAlbums(): Flow<List<Album>> = albums.asStateFlow()

    override suspend fun refreshAlbums(): RefreshResult = runRefresh {
        albums.value = albumApiService.getAlbums().map(AlbumDto::toDomain)
    }
}
