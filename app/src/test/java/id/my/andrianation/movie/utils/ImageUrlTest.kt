package id.my.andrianation.movie.utils

import id.my.andrianation.movie.ui.common.ImageUrl
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import org.junit.Test

class ImageUrlTest {
    /**
     * Skenario : path null
     * Given    : path null
     * When     : posterGrid
     * Then     : null
     */
    @Test fun `null path gives null url`() = assertNull(ImageUrl.posterGrid(null))

    /**
     * Skenario : ukuran per jenis gambar
     * Given    : path "/a.jpg"
     * When     : posterGrid dan backdrop
     * Then     : w342 dan w780
     */
    @Test
    fun `uses expected sizes`() {
        assertEquals("https://image.tmdb.org/t/p/w342/a.jpg", ImageUrl.posterGrid("/a.jpg"))
        assertEquals("https://image.tmdb.org/t/p/w780/a.jpg", ImageUrl.backdrop("/a.jpg"))
    }
}