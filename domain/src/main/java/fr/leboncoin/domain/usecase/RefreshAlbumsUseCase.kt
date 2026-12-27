package fr.leboncoin.domain.usecase

import fr.leboncoin.domain.model.RefreshResult
import fr.leboncoin.domain.repository.AlbumRepository
import javax.inject.Inject

class RefreshAlbumsUseCase @Inject constructor(
    private val albumRepository: AlbumRepository,
) {
    suspend operator fun invoke(): RefreshResult = albumRepository.refreshAlbums()
}
