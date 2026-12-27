package fr.leboncoin.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import fr.leboncoin.data.local.dao.AlbumDao
import fr.leboncoin.data.local.entity.AlbumEntity

@Database(
    entities = [AlbumEntity::class],
    version = 1,
    exportSchema = true,
)
internal abstract class LeboncoinDatabase : RoomDatabase() {
    abstract fun albumDao(): AlbumDao
}
