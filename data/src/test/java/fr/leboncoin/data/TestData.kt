package fr.leboncoin.data

import fr.leboncoin.data.local.entity.AlbumEntity
import fr.leboncoin.data.network.model.AlbumDto

fun albumDto(id: Int) = AlbumDto(
    id = id,
    albumId = 1,
    title = "Album $id",
    url = "https://placehold.co/600x600/$id",
    thumbnailUrl = "https://placehold.co/150x150/$id",
)

fun albumEntity(id: Int) = AlbumEntity(
    id = id,
    albumId = 1,
    title = "Album $id",
    url = "https://placehold.co/600x600/$id",
    thumbnailUrl = "https://placehold.co/150x150/$id",
)
