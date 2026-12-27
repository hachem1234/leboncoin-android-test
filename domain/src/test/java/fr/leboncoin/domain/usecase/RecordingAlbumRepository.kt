package fr.leboncoin.domain.usecase

import fr.leboncoin.domain.model.Album
import fr.leboncoin.domain.model.RefreshResult
import fr.leboncoin.domain.repository.AlbumRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class RecordingAlbumRepository(
    private val albums: List<Album> = emptyList(),
    private val refreshResult: RefreshResult = RefreshResult.Success,
) : AlbumRepository {

    val favoriteChanges = mutableListOf<Pair<Int, Boolean>>()
    var refreshCount = 0
        private set

    override fun observeAlbums(): Flow<List<Album>> = flowOf(albums)

    override fun observeAlbum(albumId: Int): Flow<Album?> = flowOf(albums.find { it.id == albumId })

    override suspend fun refreshAlbums(): RefreshResult {
        refreshCount++
        return refreshResult
    }

    override suspend fun setFavorite(albumId: Int, isFavorite: Boolean) {
        favoriteChanges += albumId to isFavorite
    }
}

fun testAlbum(id: Int) = Album(
    id = id,
    albumId = 1,
    title = "Album $id",
    imageUrl = "https://example.com/$id.png",
    thumbnailUrl = "https://example.com/$id-thumb.png",
    isFavorite = false,
)
