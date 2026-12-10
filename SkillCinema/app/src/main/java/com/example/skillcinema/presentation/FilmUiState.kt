package com.example.skillcinema.presentation

sealed interface FilmUiState<out T> {

    data object Initial : FilmUiState<Nothing>

    data class Loading(val movieId: Int) : FilmUiState<Nothing>

    data class Success<T>(val movie: T) : FilmUiState<T>

    data class Error(val movieId: Int, val message: String) : FilmUiState<Nothing>

}