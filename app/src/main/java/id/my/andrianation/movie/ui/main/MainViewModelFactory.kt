package id.my.andrianation.movie.ui.main

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.my.andrianation.movie.data.repository.MovieRepository

fun mainViewModelFactory(repository: MovieRepository): ViewModelProvider.Factory =
    viewModelFactory { initializer { MainViewModel(repository) } }