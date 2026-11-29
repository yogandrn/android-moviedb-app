package id.my.andrianation.movie.data.model

import id.my.andrianation.movie.utils.video
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import org.junit.Test

class VideoTest {
    /**
     * Skenario : URL YouTube
     * Given    : video site "YouTube" key "abc"
     * When     : youtubeUrl dibaca
     * Then     : https://www.youtube.com/watch?v=abc
     */
    @Test
    fun `youtubeUrl for YouTube`() = assertEquals("https://www.youtube.com/watch?v=abc", video("abc").youtubeUrl)

    /**
     * Skenario : site bukan YouTube
     * Given    : video site "Vimeo"
     * When     : youtubeUrl dibaca
     * Then     : null
     */
    @Test fun `youtubeUrl null for other sites`() = assertNull(video("abc", site = "Vimeo").youtubeUrl)

    /**
     * Skenario : youtubeUrls memfilter non-YouTube
     * Given    : satu YouTube dan satu Vimeo
     * When     : youtubeUrls dibaca
     * Then     : hanya URL YouTube
     */
    @Test fun `youtubeUrls filters non YouTube`() =
        assertEquals(listOf("https://www.youtube.com/watch?v=a"), Videos(listOf(video("a"), video("b", site = "Vimeo"))).youtubeUrls)

    /**
     * Skenario : prioritas primary
     * Given    : Teaser, Trailer non-official, Trailer official
     * When     : primary dibaca
     * Then     : Trailer official; tanpa official -> Trailer; hanya Teaser -> Teaser; kosong -> null
     */
    @Test fun `primary follows priority`() {
        val teaser = video("t", type = "Teaser")
        val trailer = video("r", official = false)
        val official = video("o")
        assertEquals("o", Videos(listOf(teaser, trailer, official)).primary?.key)
        assertEquals("r", Videos(listOf(teaser, trailer)).primary?.key)
        assertEquals("t", Videos(listOf(teaser)).primary?.key)
        assertNull(Videos(emptyList()).primary)
    }
}