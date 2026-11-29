package id.my.andrianation.movie.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import id.my.andrianation.movie.utils.movieEntity
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MovieDaoTest {
    private lateinit var db: MovieDatabase
    private lateinit var dao: MovieDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), MovieDatabase::class.java)
            .allowMainThreadQueries().build()
        dao = db.movieDao()
    }
    @After
    fun tearDown() = db.close()

    /**
     * Skenario : urutan tampil
     * Given    : baris (p2,pos0), (p1,pos1), (p1,pos0)
     * When     : getMovies
     * Then     : terurut page lalu position
     */
    @Test
    fun `getMovies orders by page then position`() = runBlocking {
        dao.insertAll(listOf(movieEntity(3, 2, 0), movieEntity(2, 1, 1), movieEntity(1, 1, 0)))
        assertEquals(listOf(1, 2, 3), dao.getMovies().map { it.id })
    }

    /**
     * Skenario : id ganda
     * Given    : id 1 dimasukkan dua kali dengan title berbeda
     * When     : getMovies
     * Then     : satu baris dengan title terbaru (REPLACE)
     */
    @Test fun `insertAll replaces duplicate id`() = runBlocking {
        dao.insertAll(listOf(movieEntity(1, title = "Old")))
        dao.insertAll(listOf(movieEntity(1, title = "New")))
        assertEquals(listOf("New"), dao.getMovies().map { it.title })
    }

    /**
     * Skenario : clearMovies
     * Given    : ada 1 baris
     * When     : clearMovies
     * Then     : tabel kosong
     */
    @Test fun `clearMovies empties table`() = runBlocking {
        dao.insertAll(listOf(movieEntity(1))); dao.clearMovies()
        assertTrue(dao.getMovies().isEmpty())
    }

    /**
     * Skenario : replaceAll
     * Given    : cache lama id 1
     * When     : replaceAll(id 2)
     * Then     : hanya id 2 tersisa
     */
    @Test fun `replaceAll swaps content`() = runBlocking {
        dao.insertAll(listOf(movieEntity(1))); dao.replaceAll(listOf(movieEntity(2)))
        assertEquals(listOf(2), dao.getMovies().map { it.id })
    }

    /**
     * Skenario : getMaxPage
     * Given    : tabel kosong, lalu baris page 1 dan 3
     * When     : getMaxPage
     * Then     : null saat kosong, 3 setelah insert
     */
    @Test fun `getMaxPage returns highest page`() = runBlocking {
        assertNull(dao.getMaxPage())
        dao.insertAll(listOf(movieEntity(1, 1), movieEntity(2, 3)))
        assertEquals(3, dao.getMaxPage())
    }

    /**
     * Skenario : search case-insensitive dan literal %
     * Given    : "Batman", "100% Wolf", "Wolf"
     * When     : search("%bat%") dan search("%100\%%")
     * Then     : Batman; lalu hanya "100% Wolf"
     */
    @Test fun `search is case insensitive and honours escape`() = runBlocking {
        dao.insertAll(listOf(movieEntity(1, title = "Batman"), movieEntity(2, title = "100% Wolf"), movieEntity(3, title = "Wolf")))
        assertEquals(listOf(1), dao.search("%bat%").map { it.id })
        assertEquals(listOf(2), dao.search("%100\\%%").map { it.id })
    }

    /**
     * Skenario : detail upsert dan baca
     * Given    : detail id 1 json "{}" lalu "x"
     * When     : getDetail(1)
     * Then     : json terbaru; id lain null
     */
    @Test fun `upsertDetail and getDetail round trip`() = runBlocking {
        dao.upsertDetail(MovieDetailEntity(1, "{}", 1)); dao.upsertDetail(MovieDetailEntity(1, "x", 2))
        assertEquals("x", dao.getDetail(1)?.json); assertNull(dao.getDetail(2))
    }
}