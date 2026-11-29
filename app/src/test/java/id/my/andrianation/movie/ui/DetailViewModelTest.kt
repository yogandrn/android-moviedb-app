package id.my.andrianation.movie.ui

import id.my.andrianation.movie.data.repository.Loaded
import id.my.andrianation.movie.data.repository.MovieRepository
import id.my.andrianation.movie.data.retrofit.InternetUnreachableException
import id.my.andrianation.movie.data.retrofit.NoConnectionException
import id.my.andrianation.movie.ui.detail.DetailUiState
import id.my.andrianation.movie.ui.detail.DetailViewModel
import id.my.andrianation.movie.utils.ErrorType
import id.my.andrianation.movie.utils.MainDispatcherRule
import id.my.andrianation.movie.utils.detailDto
import id.my.andrianation.movie.utils.httpException
import id.my.andrianation.movie.utils.toDomain
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever

class DetailViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()
    private val repo = mock<MovieRepository>()
    private val detail = detailDto().toDomain()

    /**
     * Skenario : load sukses
     * Given    : getMovieDetail(1) sukses online
     * When     : ViewModel dibuat
     * Then     : Loading -> Success(isOffline=false)
     */
    @Test fun `load goes Loading to Success`() = runTest {
        whenever(repo.getMovieDetail(1)).thenReturn(Loaded(detail, false))
        val vm = DetailViewModel(repo, 1)
        assertEquals(DetailUiState.Loading, vm.state.value)
        runCurrent()
        assertEquals(DetailUiState.Success(detail, false), vm.state.value)
    }

    /**
     * Skenario : flag offline
     * Given    : fromCache=true
     * When     : load selesai
     * Then     : isOffline=true
     */
    @Test fun `cache result sets offline flag`() = runTest {
        whenever(repo.getMovieDetail(1)).thenReturn(Loaded(detail, true))
        val vm = DetailViewModel(repo, 1); runCurrent()
        assertTrue((vm.state.value as DetailUiState.Success).isOffline)
    }

    /**
     * Skenario : error tiap tipe
     * Given    : repository gagal dengan 4 jenis exception
     * When     : load
     * Then     : Error dengan ErrorType yang sesuai
     */
    @Test fun `load failure maps every error type`() = runTest {
        val cases = listOf<Pair<Exception, ErrorType>>(
            NoConnectionException() to ErrorType.NoConnection,
            InternetUnreachableException() to ErrorType.InternetUnreachable,
            httpException(500) to ErrorType.Http(500),
            RuntimeException() to ErrorType.Unknown,
        )
        cases.forEach { (ex, type) ->
            val r = mock<MovieRepository>()
            whenever(r.getMovieDetail(1)).thenAnswer { throw ex }
            val vm = DetailViewModel(r, 1); runCurrent()
            assertEquals(DetailUiState.Error(type), vm.state.value)
        }
    }

    /**
     * Skenario : retry
     * Given    : panggilan pertama gagal, kedua sukses
     * When     : retry()
     * Then     : Error -> Success
     */
    @Test fun `retry reloads`() = runTest {
        whenever(repo.getMovieDetail(1)).thenAnswer { throw NoConnectionException() }.thenReturn(Loaded(detail, false))
        val vm = DetailViewModel(repo, 1); runCurrent()
        vm.retry(); runCurrent()
        assertTrue(vm.state.value is DetailUiState.Success)
    }
}