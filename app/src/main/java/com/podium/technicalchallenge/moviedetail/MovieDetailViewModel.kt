package com.podium.technicalchallenge.moviedetail

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.podium.technicalchallenge.common.MovieDetail
import com.podium.technicalchallenge.common.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class MovieDetailUiState {
    data object Loading : MovieDetailUiState()
    data class Success(val movie: MovieDetail) : MovieDetailUiState()
    data class Error(val message: String) : MovieDetailUiState()
}

@HiltViewModel
class MovieDetailViewModel @Inject constructor(
    private val movieRepository: MovieRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val movieId: Int = checkNotNull(savedStateHandle["movieId"]) {
        "MovieDetailDestination requires a movieId nav argument"
    }

    private val _uiState = MutableStateFlow<MovieDetailUiState>(MovieDetailUiState.Loading)
    val uiState: StateFlow<MovieDetailUiState> = _uiState.asStateFlow()

    init {
        getMovie()
    }

    fun getMovie() {
        viewModelScope.launch {
            _uiState.value = MovieDetailUiState.Loading
            try {
                val movie = movieRepository.getMovie(movieId)
                _uiState.value = MovieDetailUiState.Success(movie)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MovieDetailViewModel", "Failed to load movie", e)
                _uiState.value = MovieDetailUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}
