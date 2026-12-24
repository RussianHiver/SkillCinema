package com.example.skillcinema.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillcinema.data.MovieDataDTO
import com.example.skillcinema.data.SeasonsAndEpisodesDTO
import com.example.skillcinema.domain.OneMovieUseCase
import com.example.skillcinema.domain.SeasonsAndEpisodesUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FilmPageViewModel(
    private val oneMovieUseCase: OneMovieUseCase,
    private val seasonsAndEpisodesUseCase: SeasonsAndEpisodesUseCase
) : ViewModel() {

    private val _filmUiState = MutableStateFlow<FilmUiState<MovieDataDTO>>(FilmUiState.Initial)

    val filmUiState = _filmUiState.asStateFlow()

    private val _seasonsAndEpisodes = MutableStateFlow<SeasonsAndEpisodesDTO?>(null)

    val seasonsAndEpisodes = _seasonsAndEpisodes.asStateFlow()

    fun loadMovie(movieId: Int) {
        _filmUiState.value = FilmUiState.Loading(movieId)

        viewModelScope.launch {
            try {
                val movie = oneMovieUseCase.getOneMovie(movieId)
                _filmUiState.value = FilmUiState.Success(movie)
            } catch (error: CancellationException) {
                throw error
            } catch (exception: Exception) {
                _filmUiState.value =
                    FilmUiState.Error(
                        movieId = movieId,
                        message = exception.message ?: "Не удалось загрузить фильм"
                    )
            }
        }
    }

}