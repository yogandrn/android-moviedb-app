package id.my.andrianation.movie.data.repository

import com.google.gson.Gson
import id.my.andrianation.movie.data.local.MovieDao
import id.my.andrianation.movie.data.local.MovieDetailEntity
import id.my.andrianation.movie.data.retrofit.ApiService
import id.my.andrianation.movie.data.retrofit.InternetUnreachableException
import id.my.andrianation.movie.data.retrofit.NoConnectionException
import id.my.andrianation.movie.utils.ConnectivityChecker
import id.my.andrianation.movie.utils.assertThrowsSuspend
import id.my.andrianation.movie.utils.detailDto
import id.my.andrianation.movie.utils.httpException
import id.my.andrianation.movie.utils.listDto
import id.my.andrianation.movie.utils.movieEntity
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class MovieRepositoryImplTest {
    private val api = mock<ApiService>()
    private val dao = mock<MovieDao>()
    private val net = mock<ConnectivityChecker>()
    private val repo = MovieRepository(api, dao, net, now = { 123L })

    @Before
    fun setUp() { whenever(net.isNetworkAvailable()).thenReturn(true) }

    /**
     * Skenario : tidak ada jaringan
     * Given    : isNetworkAvailable false
     * When     : getMovies(1)
     * Then     : NoConnectionException; API dan DAO tidak disentuh
     */
    @Test fun `getMovies without network throws and touches nothing`() = runTest {
        whenever(net.isNetworkAvailable()).thenReturn(false)
        assertThrowsSuspend<NoConnectionException> { repo.getMovies(1) }
        verifyNoInteractions(api, dao)
    }

    /**
     * Skenario : sukses halaman 1
     * Given    : API mengembalikan 2 film
     * When     : getMovies(1)
     * Then     : replaceAll dipanggil, fromCache=false
     */
    @Test fun `getMovies page 1 clears and inserts`() = runTest {
        whenever(api.getMovies(1)).thenReturn(listDto(1, 5, 1, 2))
        val r = repo.getMovies(1)
        verify(dao).replaceAll(any())
        assertFalse(r.fromCache); assertEquals(listOf(1, 2), r.data.movies.map { it.id }); assertEquals(5, r.data.totalPages)
    }

    /**
     * Skenario : sukses halaman 2
     * Given    : API halaman 2 sukses
     * When     : getMovies(2)
     * Then     : insertAll dipanggil, replaceAll tidak
     */
    @Test fun `getMovies page 2 does not clear`() = runTest {
        whenever(api.getMovies(2)).thenReturn(listDto(2, 5, 3))
        repo.getMovies(2)
        verify(dao).insertAll(any()); verify(dao, never()).replaceAll(any())
    }

    /**
     * Skenario : timeout dengan cache
     * Given    : API timeout, DAO punya 1 baris
     * When     : getMovies(1)
     * Then     : fromCache=true berisi data cache
     */
    @Test fun `getMovies returns cache when network times out`() = runTest {
        whenever(api.getMovies(1)).thenAnswer { throw SocketTimeoutException() }
        whenever(dao.getMovies()).thenReturn(listOf(movieEntity(9)))
        whenever(dao.getMaxPage()).thenReturn(1)
        val r = repo.getMovies(1)
        assertTrue(r.fromCache); assertEquals(listOf(9), r.data.movies.map { it.id })
    }

    /**
     * Skenario : unknown host tanpa cache
     * Given    : API UnknownHostException, cache kosong
     * When     : getMovies(1)
     * Then     : InternetUnreachableException
     */
    @Test fun `getMovies unknown host with empty cache throws unreachable`() = runTest {
        whenever(api.getMovies(1)).thenAnswer { throw UnknownHostException() }
        whenever(dao.getMovies()).thenReturn(emptyList())
        assertThrowsSuspend<InternetUnreachableException> { repo.getMovies(1) }
    }

    /**
     * Skenario : HTTP error
     * Given    : API melempar HttpException 500
     * When     : getMovies(1)
     * Then     : HttpException diteruskan, cache tidak dibaca
     */
    @Test fun `getMovies rethrows http error`() = runTest {
        whenever(api.getMovies(1)).thenAnswer { throw httpException(500) }
        assertThrowsSuspend<HttpException> { repo.getMovies(1) }
        verify(dao, never()).getMovies()
    }

    /**
     * Skenario : search memakai pola ter-escape
     * Given    : query "50%_x"
     * When     : searchMovies
     * Then     : dao.search("%50\%\_x%")
     */
    @Test fun `searchMovies passes escaped pattern`() = runTest {
        whenever(dao.search(any())).thenReturn(emptyList())
        repo.searchMovies("50%_x")
        verify(dao).search("%50\\%\\_x%")
    }

    /**
     * Skenario : detail sukses
     * Given    : API mengembalikan detail
     * When     : getMovieDetail(1)
     * Then     : upsertDetail dipanggil, fromCache=false
     */
    @Test fun `getMovieDetail success upserts`() = runTest {
        whenever(api.getMovieDetail(1, "videos,reviews")).thenReturn(detailDto())
        val r = repo.getMovieDetail(1)
        verify(dao).upsertDetail(argThat { id == 1 && cachedAt == 123L })
        assertFalse(r.fromCache)
    }

    /**
     * Skenario : detail timeout dengan cache
     * Given    : API timeout, cache JSON valid
     * When     : getMovieDetail(1)
     * Then     : fromCache=true
     */
    @Test fun `getMovieDetail returns cache on timeout`() = runTest {
        whenever(api.getMovieDetail(1, "videos,reviews")).thenAnswer { throw SocketTimeoutException() }
        whenever(dao.getDetail(1)).thenReturn(MovieDetailEntity(1, Gson().toJson(detailDto()), 0))
        assertTrue(repo.getMovieDetail(1).fromCache)
    }

    /**
     * Skenario : detail timeout tanpa cache
     * Given    : API timeout, getDetail null
     * When     : getMovieDetail(1)
     * Then     : InternetUnreachableException
     */
    @Test fun `getMovieDetail timeout without cache throws`() = runTest {
        whenever(api.getMovieDetail(1, "videos,reviews")).thenAnswer { throw SocketTimeoutException() }
        whenever(dao.getDetail(1)).thenReturn(null)
        assertThrowsSuspend<InternetUnreachableException> { repo.getMovieDetail(1) }
    }

    /**
     * Skenario : detail tanpa jaringan
     * Given    : isNetworkAvailable false
     * When     : getMovieDetail(1)
     * Then     : NoConnectionException
     */
    @Test fun `getMovieDetail without network throws`() = runTest {
        whenever(net.isNetworkAvailable()).thenReturn(false)
        assertThrowsSuspend<NoConnectionException> { repo.getMovieDetail(1) }
    }

    /**
     * Skenario : JSON cache rusak
     * Given    : API timeout, cache json "{not json"
     * When     : getMovieDetail(1)
     * Then     : diperlakukan sebagai tanpa cache -> InternetUnreachableException
     */
    @Test fun `getMovieDetail corrupt cache is treated as missing`() = runTest {
        whenever(api.getMovieDetail(1, "videos,reviews")).thenAnswer { throw SocketTimeoutException() }
        whenever(dao.getDetail(1)).thenReturn(MovieDetailEntity(1, "{not json", 0))
        assertThrowsSuspend<InternetUnreachableException> { repo.getMovieDetail(1) }
    }

    /**
     * Skenario : escape LIKE
     * Given    : string berisi %, _, dan \
     * When     : escapeLike
     * Then     : tiap karakter diawali backslash
     */
    @Test
    fun `escapeLike escapes special characters`() = assertEquals("a\\%b\\_c\\\\d", "a%b_c\\d".escapeLike())

    /**
     * Skenario : escape LIKE untuk query biasa
     * Given    : "batman"
     * When     : escapeLike
     * Then     : tidak berubah
     */
    @Test fun `escapeLike leaves plain text`() = assertEquals("batman", "batman".escapeLike())
}