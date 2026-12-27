package fr.leboncoin.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import fr.leboncoin.data.repository.OfflineFirstAlbumRepository
import fr.leboncoin.domain.repository.AlbumRepository

@Module
@InstallIn(SingletonComponent::class)
internal abstract class RepositoryModule {

    @Binds
    abstract fun bindAlbumRepository(repository: OfflineFirstAlbumRepository): AlbumRepository
}
