package fr.leboncoin.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded

data class AlbumWithFavorite(
    @Embedded val album: AlbumEntity,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean,
)
