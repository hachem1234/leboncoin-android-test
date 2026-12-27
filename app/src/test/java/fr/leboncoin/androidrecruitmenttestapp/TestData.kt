package fr.leboncoin.androidrecruitmenttestapp

import fr.leboncoin.domain.model.Album

fun testAlbum(id: Int) = Album(
    id = id,
    albumId = 1,
    title = "Album $id",
    imageUrl = "https://placehold.co/600x600",
    thumbnailUrl = "https://placehold.co/150x150",
    isFavorite = false,
)
