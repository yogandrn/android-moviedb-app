package id.my.andrianation.movie.ui.detail

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.andrianation.movie.data.repository.MovieRepository
import id.my.andrianation.movie.utils.ErrorMapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException


class DetailViewModel(private val repository: MovieRepository, private val movieId: Int) : ViewModel() {
    private val _state = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    init { load() }

    fun retry() = load()

    private fun load() {
        Log.d("DBG", "VM load() id=$movieId")
        _state.value = DetailUiState.Loading
        viewModelScope.launch {
            Log.d("DBG", "VM calling repository")
            _state.value = try {
                val loaded = repository.getMovieDetail(movieId)
                Log.d("DBG", "VM success")
                DetailUiState.Success(loaded.data, loaded.fromCache)
            } catch (e: CancellationException) {
                Log.d("DBG", "VM cancelled", e)
                throw e
            } catch (e: Exception) {
                Log.e("DBG", "VM failed", e)
                DetailUiState.Error(ErrorMapper.map(e))
            }
        }
    }
}