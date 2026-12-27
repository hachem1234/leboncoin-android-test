package fr.leboncoin.domain.usecase

import fr.leboncoin.domain.model.Album
import fr.leboncoin.domain.repository.AlbumRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAlbumsUseCase @Inject constructor(
    private val albumRepository: AlbumRepository,
) {
    operator fun invoke(): Flow<List<Album>> = albumRepository.observeAlbums()
}
