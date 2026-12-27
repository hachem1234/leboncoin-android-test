package fr.leboncoin.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import fr.leboncoin.data.local.entity.AlbumEntity
import fr.leboncoin.data.local.entity.AlbumWithFavorite
import kotlinx.coroutines.flow.Flow

@Dao
interface AlbumDao {

    @Query(
        """
        SELECT albums.*, favorites.id IS NOT NULL AS is_favorite
        FROM albums LEFT JOIN favorites ON favorites.id = albums.id
        ORDER BY albums.id
        """,
    )
    fun observeAll(): Flow<List<AlbumWithFavorite>>

    @Query(
        """
        SELECT albums.*, favorites.id IS NOT NULL AS is_favorite
        FROM albums LEFT JOIN favorites ON favorites.id = albums.id
        WHERE albums.id = :albumId
        """,
    )
    fun observeById(albumId: Int): Flow<AlbumWithFavorite?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(albums: List<AlbumEntity>)

    @Query("DELETE FROM albums")
    suspend fun deleteAll()

    /**
     * Replaces the whole cache in a single transaction: observers never see the intermediate empty
     * table, and albums removed on the server disappear locally.
     */
    @Transaction
    suspend fun replaceAll(albums: List<AlbumEntity>) {
        deleteAll()
        insertAll(albums)
    }
}
