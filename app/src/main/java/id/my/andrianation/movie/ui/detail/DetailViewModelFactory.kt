package id.my.andrianation.movie.ui.detail

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.my.andrianation.movie.data.repository.MovieRepository

fun detailViewModelFactory(repository: MovieRepository, movieId: Int): ViewModelProvider.Factory =
    viewModelFactory { initializer { DetailViewModel(repository, movieId) } }