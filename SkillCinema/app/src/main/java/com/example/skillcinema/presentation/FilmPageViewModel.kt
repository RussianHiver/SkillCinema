package com.example.skillcinema.presentation

import androidx.lifecycle.ViewModel
import com.example.skillcinema.data.MovieDataDTO
import com.example.skillcinema.domain.OneMovieUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FilmPageViewModel (private val oneMovieUseCase: OneMovieUseCase): ViewModel() {

    private val _filmUiState = MutableStateFlow<FilmUiState<MovieDataDTO>>(FilmUiState.Initial)

    val filmUiState = _filmUiState.asStateFlow()

}