package id.my.andrianation.movie.ui.main

import id.my.andrianation.movie.data.model.Movie
import id.my.andrianation.movie.utils.ErrorType

sealed interface MainUiState {
    data object Loading : MainUiState
    data class Success(
        val movies: List<Movie>,
        val isOffline: Boolean,
        val isLoadingMore: Boolean,
        val loadMoreError: ErrorType?,
        val isSearching: Boolean,
    ) : MainUiState
    data class Error(val type: ErrorType) : MainUiState
}