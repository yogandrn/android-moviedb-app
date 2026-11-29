package id.my.andrianation.movie.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.andrianation.movie.data.model.Movie
import id.my.andrianation.movie.data.repository.MovieRepository
import id.my.andrianation.movie.utils.ErrorMapper
import id.my.andrianation.movie.utils.ErrorType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

private const val SEARCH_DEBOUNCE_MS = 250L
private const val MIN_QUERY_LENGTH = 3

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class MainViewModel(private val repository: MovieRepository) : ViewModel() {
    private val _state = MutableStateFlow<MainUiState>(MainUiState.Loading)
    val state: StateFlow<MainUiState> = _state.asStateFlow()

    private val query = MutableStateFlow("")
    private var browse: MainUiState = MainUiState.Loading
    private var results: List<Movie>? = null
    private var page = 0
    private var totalPages = Int.MAX_VALUE

    init {
        load()
        viewModelScope.launch {
            query.map { it.trim() }
                .debounce(SEARCH_DEBOUNCE_MS)
                .distinctUntilChanged()
                .flatMapLatest { q ->
                    if (q.length < MIN_QUERY_LENGTH) flowOf<List<Movie>?>(null)
                    else flow { emit(repository.searchMovies(q)) }
                }
                .collect { results = it; publish() }
        }
    }

    fun onQueryChanged(text: String) { query.value = text }

    fun retry() = load()

    fun loadMore() {
        val s = browse as? MainUiState.Success ?: return
        if (results != null || s.isLoadingMore || s.loadMoreError != null || page >= totalPages) return
        fetchNext(s)
    }

    fun retryLoadMore() {
        val s = browse as? MainUiState.Success ?: return
        if (s.loadMoreError != null) fetchNext(s.copy(loadMoreError = null))
    }

    private fun load() {
        browse = MainUiState.Loading
        publish()
        viewModelScope.launch {
            browse = try {
                val loaded = repository.getMovies(1)
                page = loaded.data.page
                totalPages = loaded.data.totalPages
                MainUiState.Success(loaded.data.movies, loaded.fromCache, false, null, false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                MainUiState.Error(ErrorMapper.map(e))
            }
            publish()
        }
    }

    private fun fetchNext(from: MainUiState.Success) {
        browse = from.copy(isLoadingMore = true, loadMoreError = null)
        publish()
        viewModelScope.launch {
            browse = try {
                val loaded = repository.getMovies(page + 1)
                if (loaded.fromCache) {
                    // cache fallback returns the whole cache again: treat as failure, never append
                    from.copy(isLoadingMore = false, loadMoreError = ErrorType.InternetUnreachable)
                } else {
                    page = loaded.data.page
                    totalPages = loaded.data.totalPages
                    from.copy(
                        movies = (from.movies + loaded.data.movies).distinctBy { it.id },
                        isOffline = false, isLoadingMore = false, loadMoreError = null,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                from.copy(isLoadingMore = false, loadMoreError = ErrorMapper.map(e))
            }
            publish()
        }
    }

    private fun publish() {
        val b = browse
        _state.value = results?.let {
            MainUiState.Success(it, (b as? MainUiState.Success)?.isOffline == true, false, null, true)
        } ?: b
    }
}