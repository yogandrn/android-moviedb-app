package id.my.andrianation.movie.utils

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Test

class FormattersTest {
    /**
     * Skenario : durasi
     * Given    : 126, 120, 45, 0, null
     * When     : formatRuntime
     * Then     : "2h 6m", "2h", "45m", "", ""
     */
    @Test fun `formatRuntime formats and hides empty`() {
        assertEquals("2h 6m", formatRuntime(126)); assertEquals("2h", formatRuntime(120)); assertEquals("45m", formatRuntime(45))
        assertEquals("", formatRuntime(0)); assertEquals("", formatRuntime(null))
    }

    /**
     * Skenario : tahun rilis
     * Given    : "2020-01-02", "2020", ""
     * When     : releaseYear
     * Then     : "2020", "", ""
     */
    @Test
    fun `releaseYear returns year or empty for bad format`() {
        assertEquals("2020", releaseYear("2020-01-02")); assertEquals("", releaseYear("2020")); assertEquals("", releaseYear(""))
    }

    /**
     * Skenario : rating satu desimal
     * Given    : 7.456
     * When     : formatRating
     * Then     : "7.5"
     */
    @Test fun `formatRating uses one decimal`() = assertEquals("7.5", formatRating(7.456))

    /**
     * Skenario : USD
     * Given    : 0 dan 1_000_000
     * When     : formatUsd
     * Then     : "" dan "$1,000,000"
     */
    @Test fun `formatUsd hides zero and formats amount`() {
        assertEquals("", formatUsd(0)); assertEquals("\$1,000,000", formatUsd(1_000_000))
    }

    /**
     * Skenario : tanggal rilis
     * Given    : "2020-01-02" dan "bukan tanggal"
     * When     : formatDate
     * Then     : memuat "2020"; string rusak -> ""
     */
    @Test fun `formatDate formats valid and blanks invalid`() {
        assertTrue(formatDate("2020-01-02").contains("2020")); assertEquals("", formatDate("bukan tanggal"))
    }
}