package fr.leboncoin.data.repository

import fr.leboncoin.data.di.DefaultDispatcher
import fr.leboncoin.data.local.dao.AlbumDao
import fr.leboncoin.data.local.dao.FavoriteDao
import fr.leboncoin.data.local.entity.AlbumWithFavorite
import fr.leboncoin.data.local.entity.FavoriteEntity
import fr.leboncoin.data.mapper.toDomain
import fr.leboncoin.data.mapper.toEntity
import fr.leboncoin.data.network.api.AlbumApiService
import fr.leboncoin.data.network.model.AlbumDto
import fr.leboncoin.domain.model.Album
import fr.leboncoin.domain.model.RefreshResult
import fr.leboncoin.domain.repository.AlbumRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * The database is the single source of truth: the UI only observes Room, and the network is
 * used to refresh it. Data stays available offline and after a restart.
 */
internal class OfflineFirstAlbumRepository @Inject constructor(
    private val albumApiService: AlbumApiService,
    private val albumDao: AlbumDao,
    private val favoriteDao: FavoriteDao,
    @DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
) : AlbumRepository {

    override fun observeAlbums(): Flow<List<Album>> = albumDao.observeAll()
        .map { albums -> albums.map(AlbumWithFavorite::toDomain) }
        .flowOn(defaultDispatcher)

    override fun observeAlbum(albumId: Int): Flow<Album?> = albumDao.observeById(albumId)
        .map { album -> album?.toDomain() }

    override suspend fun refreshAlbums(): RefreshResult = runRefresh {
        val albums = albumApiService.getAlbums()
        val entities = withContext(defaultDispatcher) { albums.map(AlbumDto::toEntity) }
        albumDao.replaceAll(entities)
    }

    override suspend fun setFavorite(albumId: Int, isFavorite: Boolean) {
        if (isFavorite) favoriteDao.insert(FavoriteEntity(albumId)) else favoriteDao.delete(albumId)
    }
}
