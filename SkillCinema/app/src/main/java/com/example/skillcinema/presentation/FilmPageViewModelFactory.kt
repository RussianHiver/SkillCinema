package com.example.skillcinema.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.skillcinema.domain.OneMovieUseCase
import com.example.skillcinema.domain.SeasonsAndEpisodesUseCase

class FilmPageViewModelFactory(
    private val oneMovieUseCase: OneMovieUseCase,
    private val seasonsAndEpisodesUseCase: SeasonsAndEpisodesUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FilmPageViewModel::class.java)) {
            return FilmPageViewModel(
                oneMovieUseCase = oneMovieUseCase,
                seasonsAndEpisodesUseCase = seasonsAndEpisodesUseCase
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}