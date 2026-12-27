package fr.leboncoin.data.repository

import fr.leboncoin.data.local.dao.AlbumDao
import fr.leboncoin.data.local.dao.FavoriteDao
import fr.leboncoin.data.local.entity.AlbumEntity
import fr.leboncoin.data.local.entity.AlbumWithFavorite
import fr.leboncoin.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** In-memory replacement of both DAOs, mirroring the join done by the real queries. */
class FakeLocalStore : AlbumDao, FavoriteDao {

    private val albums = MutableStateFlow<List<AlbumEntity>>(emptyList())
    private val favoriteIds = MutableStateFlow<Set<Int>>(emptySet())

    override fun observeAll(): Flow<List<AlbumWithFavorite>> =
        combine(albums, favoriteIds) { albums, favorites ->
            albums.sortedBy { it.id }.map { AlbumWithFavorite(it, it.id in favorites) }
        }

    override fun observeById(albumId: Int): Flow<AlbumWithFavorite?> =
        observeAll().map { albums -> albums.find { it.album.id == albumId } }

    override suspend fun insertAll(albums: List<AlbumEntity>) {
        this.albums.update { current ->
            (current.associateBy { it.id } + albums.associateBy { it.id }).values.toList()
        }
    }

    override suspend fun deleteAll() {
        albums.value = emptyList()
    }

    override suspend fun insert(favorite: FavoriteEntity) {
        favoriteIds.update { it + favorite.id }
    }

    override suspend fun delete(albumId: Int) {
        favoriteIds.update { it - albumId }
    }
}
