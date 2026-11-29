package id.my.andrianation.movie.utils

import id.my.andrianation.movie.data.model.Movie
import id.my.andrianation.movie.data.remote.VideosDto
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import org.junit.Test

class MappersTest {
    /**
     * Skenario : DTO film dipetakan ke entity
     * Given    : MovieDto id=5
     * When     : toEntity(page=3, position=7)
     * Then     : page dan position terisi sesuai argumen
     */
    @Test
    fun `dto to entity keeps page and position`() {
        val e = movieDto(5).toEntity(3, 7)
        assertEquals(5, e.id); assertEquals(3, e.page); assertEquals(7, e.position)
    }

    /**
     * Skenario : field null pada DTO list
     * Given    : title null
     * When     : toEntity
     * Then     : title menjadi string kosong, tidak crash
     */
    @Test fun `dto to entity is null safe`() {
        assertEquals("", movieDto(title = null).toEntity(1, 0).title)
    }

    /**
     * Skenario : entity ke domain
     * Given    : MovieEntity lengkap
     * When     : toDomain
     * Then     : id, title, poster, rating, tanggal terbawa
     */
    @Test fun `entity to domain maps fields`() {
        assertEquals(Movie(2, "Title 2", "/p.jpg", 7.5, "2020-01-02"), movieEntity(2).toDomain())
    }

    /**
     * Skenario : DetailDto dengan list/obyek null
     * Given    : genres, videos, reviews, collection bernilai null; runtime null
     * When     : toDomain
     * Then     : list kosong, collection null, runtime 0, total review 0
     */
    @Test fun `detail dto to domain is null safe`() {
        val d = detailDto(runtime = null, genres = null).toDomain()
        assertTrue(d.genres.isEmpty()); assertTrue(d.videos.results.isEmpty())
        assertNull(d.collection); assertEquals(0, d.runtime); assertEquals(0, d.reviews.totalResults)
    }

    /**
     * Skenario : DetailDto membawa videos
     * Given    : satu video YouTube key "k"
     * When     : toDomain
     * Then     : Videos terbentuk dan primary = video itu
     */
    @Test fun `detail dto builds Videos`() {
        val d = detailDto(videos = VideosDto(listOf(videoDto("k")))).toDomain()
        assertEquals("k", d.videos.primary?.key)
    }
}