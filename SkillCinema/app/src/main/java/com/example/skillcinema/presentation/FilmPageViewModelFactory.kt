package com.example.skillcinema.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.skillcinema.domain.OneMovieUseCase

class FilmPageViewModelFactory(private val oneMovieUseCase: OneMovieUseCase): ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return FilmPageViewModel(oneMovieUseCase = oneMovieUseCase) as T
    }
}