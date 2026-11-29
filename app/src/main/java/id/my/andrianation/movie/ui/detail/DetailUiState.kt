package id.my.andrianation.movie.ui.detail

import id.my.andrianation.movie.data.model.MovieDetail
import id.my.andrianation.movie.utils.ErrorType

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val detail: MovieDetail, val isOffline: Boolean) : DetailUiState
    data class Error(val type: ErrorType) : DetailUiState
}