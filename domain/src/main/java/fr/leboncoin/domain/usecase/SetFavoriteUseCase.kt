package fr.leboncoin.domain.usecase

import fr.leboncoin.domain.repository.AlbumRepository
import javax.inject.Inject

class SetFavoriteUseCase @Inject constructor(
    private val albumRepository: AlbumRepository,
) {
    suspend operator fun invoke(albumId: Int, isFavorite: Boolean) =
        albumRepository.setFavorite(albumId, isFavorite)
}
