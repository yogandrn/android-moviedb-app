package id.my.andrianation.movie.ui

import id.my.andrianation.movie.data.repository.MovieRepository
import id.my.andrianation.movie.data.retrofit.InternetUnreachableException
import id.my.andrianation.movie.data.retrofit.NoConnectionException
import id.my.andrianation.movie.ui.main.MainUiState
import id.my.andrianation.movie.ui.main.MainViewModel
import id.my.andrianation.movie.utils.ErrorType
import id.my.andrianation.movie.utils.MainDispatcherRule
import id.my.andrianation.movie.utils.httpException
import id.my.andrianation.movie.utils.loadedPage
import id.my.andrianation.movie.utils.movie
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class MainViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()
    private val repo = mock<MovieRepository>()

    private fun stubPage1(cache: Boolean = false) = runBlocking {
        whenever(repo.getMovies(1)).thenReturn(loadedPage(1, 2, page = 1, total = 2, cache = cache))
    }

    /**
     * Skenario : load awal
     * Given    : getMovies(1) sukses
     * When     : ViewModel dibuat lalu coroutine berjalan
     * Then     : Loading -> Success dengan 2 film
     */
    @Test fun `initial load goes Loading to Success`() = runTest {
        stubPage1()
        val vm = MainViewModel(repo)
        assertEquals(MainUiState.Loading, vm.state.value)
        runCurrent()
        assertEquals(MainUiState.Success(listOf(movie(1), movie(2)), false, false, null, false), vm.state.value)
    }

    /**
     * Skenario : flag offline
     * Given    : repository mengembalikan fromCache=true
     * When     : load awal selesai
     * Then     : isOffline=true
     */
    @Test fun `cache result sets offline flag`() = runTest {
        stubPage1(cache = true)
        val vm = MainViewModel(repo); runCurrent()
        assertTrue((vm.state.value as MainUiState.Success).isOffline)
    }

    /**
     * Skenario : error tiap tipe
     * Given    : repository melempar NoConnection, Unreachable, Http 404, RuntimeException
     * When     : load awal
     * Then     : Error dengan ErrorType yang sesuai
     */
    @Test fun `load failure maps every error type`() = runTest {
        val cases = listOf<Pair<Exception, ErrorType>>(
            NoConnectionException() to ErrorType.NoConnection,
            InternetUnreachableException() to ErrorType.InternetUnreachable,
            httpException(404) to ErrorType.Http(404),
            RuntimeException() to ErrorType.Unknown,
        )
        cases.forEach { (ex, type) ->
            val r = mock<MovieRepository>()
            whenever(r.getMovies(1)).thenAnswer { throw ex }
            val vm = MainViewModel(r); runCurrent()
            assertEquals(MainUiState.Error(type), vm.state.value)
        }
    }

    /**
     * Skenario : retry setelah error
     * Given    : panggilan pertama gagal, kedua sukses
     * When     : retry()
     * Then     : Error -> Success
     */
    @Test fun `retry reloads after error`() = runTest {
        whenever(repo.getMovies(1)).thenAnswer { throw NoConnectionException() }.thenReturn(loadedPage(1))
        val vm = MainViewModel(repo); runCurrent()
        assertTrue(vm.state.value is MainUiState.Error)
        vm.retry(); runCurrent()
        assertTrue(vm.state.value is MainUiState.Success)
    }

    /**
     * Skenario : load-more menambah item
     * Given    : halaman 1 (id 1) dan halaman 2 (id 2), total 2
     * When     : loadMore()
     * Then     : list berisi id 1 dan 2
     */
    @Test fun `loadMore appends next page`() = runTest {
        whenever(repo.getMovies(1)).thenReturn(loadedPage(1, page = 1))
        whenever(repo.getMovies(2)).thenReturn(loadedPage(2, page = 2))
        val vm = MainViewModel(repo); runCurrent()
        vm.loadMore(); runCurrent()
        assertEquals(listOf(1, 2), (vm.state.value as MainUiState.Success).movies.map { it.id })
    }

    /**
     * Skenario : berhenti di halaman terakhir
     * Given    : totalPages=2 dan halaman 2 sudah dimuat
     * When     : loadMore() lagi
     * Then     : getMovies(3) tidak dipanggil
     */
    @Test fun `loadMore stops at last page`() = runTest {
        whenever(repo.getMovies(1)).thenReturn(loadedPage(1, page = 1))
        whenever(repo.getMovies(2)).thenReturn(loadedPage(2, page = 2))
        val vm = MainViewModel(repo); runCurrent()
        vm.loadMore(); runCurrent(); vm.loadMore(); runCurrent()
        verify(repo, never()).getMovies(3)
    }

    /**
     * Skenario : load-more gagal
     * Given    : getMovies(2) gagal Unreachable
     * When     : loadMore()
     * Then     : list tetap, loadMoreError terisi, isLoadingMore=false
     */
    @Test fun `loadMore failure keeps list and sets error`() = runTest {
        whenever(repo.getMovies(1)).thenReturn(loadedPage(1, page = 1))
        whenever(repo.getMovies(2)).thenAnswer { throw InternetUnreachableException() }
        val vm = MainViewModel(repo); runCurrent()
        vm.loadMore(); runCurrent()
        val s = vm.state.value as MainUiState.Success
        assertEquals(listOf(1), s.movies.map { it.id })
        assertEquals(ErrorType.InternetUnreachable, s.loadMoreError); assertFalse(s.isLoadingMore)
    }

    /**
     * Skenario : query pendek
     * Given    : query "ab"
     * When     : menunggu lebih dari debounce
     * Then     : searchMovies tidak dipanggil, isSearching=false
     */
    @Test fun `query shorter than 3 shows normal list`() = runTest {
        stubPage1()
        val vm = MainViewModel(repo); runCurrent()
        vm.onQueryChanged("ab"); advanceTimeBy(300); runCurrent()
        verify(repo, never()).searchMovies(any())
        assertFalse((vm.state.value as MainUiState.Success).isSearching)
    }

    /**
     * Skenario : debounce tepat 250 ms
     * Given    : query "abc"
     * When     : maju 249 ms lalu 1 ms
     * Then     : belum emit di 249, emit di 250
     */
    @Test fun `search debounces exactly 250 ms`() = runTest {
        stubPage1()
        whenever(repo.searchMovies("abc")).thenReturn(listOf(movie(9)))
        val vm = MainViewModel(repo); runCurrent()
        vm.onQueryChanged("abc")
        advanceTimeBy(249); runCurrent()
        verify(repo, never()).searchMovies(any())
        advanceTimeBy(1); runCurrent()
        verify(repo).searchMovies("abc")
        assertEquals(listOf(9), (vm.state.value as MainUiState.Success).movies.map { it.id })
    }

    /**
     * Skenario : ketikan beruntun
     * Given    : "abc" lalu "abcd" setelah 100 ms
     * When     : waktu berjalan
     * Then     : hanya "abcd" yang dicari
     */
    @Test
    fun `rapid queries only process the last`() = runTest {
        stubPage1()
        whenever(repo.searchMovies(any())).thenReturn(emptyList())
        val vm = MainViewModel(repo); runCurrent()
        vm.onQueryChanged("abc"); advanceTimeBy(100); vm.onQueryChanged("abcd"); advanceTimeBy(250); runCurrent()
        verify(repo).searchMovies("abcd"); verify(repo, never()).searchMovies("abc")
    }

    /**
     * Skenario : hasil search kosong
     * Given    : searchMovies mengembalikan list kosong
     * When     : query "zzz" lewat debounce
     * Then     : Success kosong dengan isSearching=true
     */
    @Test fun `empty search result is Success with empty list`() = runTest {
        stubPage1()
        whenever(repo.searchMovies("zzz")).thenReturn(emptyList())
        val vm = MainViewModel(repo); runCurrent()
        vm.onQueryChanged("zzz"); advanceTimeBy(250); runCurrent()
        val s = vm.state.value as MainUiState.Success
        assertTrue(s.movies.isEmpty()); assertTrue(s.isSearching)
    }
}