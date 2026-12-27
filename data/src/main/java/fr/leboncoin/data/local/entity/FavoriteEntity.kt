package fr.leboncoin.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Favorites live in their own table, without foreign key to [AlbumEntity], so that replacing the
 * album cache on refresh never drops them.
 */
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: Int,
)
