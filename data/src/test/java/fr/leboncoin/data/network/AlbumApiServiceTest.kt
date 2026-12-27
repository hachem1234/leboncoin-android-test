package fr.leboncoin.data.network

import fr.leboncoin.data.di.NetworkModule
import fr.leboncoin.data.di.createAlbumApiService
import fr.leboncoin.data.network.api.AlbumApiService
import fr.leboncoin.data.network.model.AlbumDto
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class AlbumApiServiceTest {

    private val server = MockWebServer()
    private lateinit var api: AlbumApiService

    @Before
    fun setUp() {
        server.start()
        api = createAlbumApiService(server.url("/"), OkHttpClient(), NetworkModule.provideJson())
    }

    @After
    fun tearDown() {
        server.close()
    }

    @Test
    fun `requests the technical test endpoint`() = runTest {
        server.enqueue(MockResponse.Builder().body("[]").build())

        api.getAlbums()

        assertEquals("/android-technical-test/technical-test.json", server.takeRequest().url.encodedPath)
    }

    @Test
    fun `parses the payload and ignores unknown fields`() = runTest {
        val body = """
            [
              {
                "albumId": 1,
                "id": 1,
                "title": "accusamus beatae ad facilis cum similique qui sunt",
                "url": "https://placehold.co/600x600/92c952/white/png",
                "thumbnailUrl": "https://placehold.co/150x150/92c952/white/png",
                "unexpected": true
              }
            ]
        """.trimIndent()
        server.enqueue(MockResponse.Builder().body(body).build())

        val albums = api.getAlbums()

        val expected = AlbumDto(
            id = 1,
            albumId = 1,
            title = "accusamus beatae ad facilis cum similique qui sunt",
            url = "https://placehold.co/600x600/92c952/white/png",
            thumbnailUrl = "https://placehold.co/150x150/92c952/white/png",
        )
        assertEquals(listOf(expected), albums)
    }
}
