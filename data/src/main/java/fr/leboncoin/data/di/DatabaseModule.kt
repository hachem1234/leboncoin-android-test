package fr.leboncoin.data.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import fr.leboncoin.data.local.LeboncoinDatabase
import fr.leboncoin.data.local.dao.AlbumDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LeboncoinDatabase =
        Room.databaseBuilder(context, LeboncoinDatabase::class.java, "leboncoin.db").build()

    @Provides
    fun provideAlbumDao(database: LeboncoinDatabase): AlbumDao = database.albumDao()
}
