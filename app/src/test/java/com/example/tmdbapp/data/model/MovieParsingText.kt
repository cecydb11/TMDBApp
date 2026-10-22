package com.example.tmdbapp.data.model

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MovieParsingTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `popular movies response parses into MoviesResponse`() {
        val raw = """
            {
            "page": 1,
              "results": [
                {
                    "adult": false,
                    "backdrop_path": "/subj7knTn4DeS6KS7qI66EQKe9i.jpg",
                    "genre_ids": [
                        878,
                        28,
                        12
                    ],
                    "id": 969681,
                    "title": "Spider-Man: Brand New Day",
                    "original_language": "en",
                    "original_title": "Spider-Man: Brand New Day",
                    "overview": "Fighting crime full-time as Spider-Man in a world that doesn't remember him—and the pressure of seeing his old friends move on without him—sparks a change in Peter Parker he may not have the power to control. But that transformation might also be the only thing that can stop a shocking new threat to the city and those he loves - a powerful villain no one can even see.",
                    "popularity": 1024.5071,
                    "poster_path": "/bjiS5ipwxb9JFy3XRRN4OAilSeX.jpg",
                    "release_date": "2026-07-29",
                    "softcore": false,
                    "video": false,
                    "vote_average": 8.4,
                    "vote_count": 5182
                },
                {
                    "adult": false,
                    "backdrop_path": "/3icyRAqgakNcQn6aDVz9libFmBA.jpg",
                    "genre_ids": [
                        27,
                        878,
                        12
                    ],
                    "id": 1423191,
                    "title": "Resident Evil",
                    "original_language": "en",
                    "original_title": "Resident Evil",
                    "overview": "Medical courier Bryan unwittingly finds himself fighting for survival as one fateful, horrifying night collapses around him in chaos.",
                    "popularity": 667.2432,
                    "softcore": false,
                    "video": false,
                    "vote_average": 7.3,
                    "vote_count": 890
                },
                {
                    "adult": false,
                    "backdrop_path": "/p40lmrdI4blcAPZQMTPaiy5v5Ym.jpg",
                    "genre_ids": [
                        27,
                        53
                    ],
                    "id": 1291595,
                    "title": "Insidious: Out of the Further",
                    "original_language": "en",
                    "original_title": "Insidious: Out of the Further",
                    "overview": "Gemma, a young mother raising her daughter in the house she grew up in, discovers she can travel into The Further, the purgatorial realm of lost souls at the heart of the Insidious universe. When something evil comes after her, Gemma discovers an ability that changes everything: she doesn't just enter The Further, she can bring what lives there back to the real world. Once the demons realize her power, our world becomes their playground.",
                    "popularity": 552.5952,
                    "poster_path": "/4tTrW9dXCByS5wt2pXVWb58zNjz.jpg",
                    "release_date": "2026-08-19",
                    "softcore": false,
                    "video": false,
                    "vote_average": 7.689,
                    "vote_count": 644
                } 
              ],
              "total_pages": 500,
              "total_results": 10000
            }
        """.trimIndent()

        val response = json.decodeFromString<MoviesResponse>(raw)

        assertEquals(1, response.page)
        assertEquals(3, response.results.size)
        assertEquals(500, response.totalPages)
        assertEquals("Spider-Man: Brand New Day", response.results[0].title)
        assertEquals("/bjiS5ipwxb9JFy3XRRN4OAilSeX.jpg", response.results[0].posterPath)
        assertNull(response.results[1].posterPath)
        assertNull(response.results[1].releaseDate)
    }
}
