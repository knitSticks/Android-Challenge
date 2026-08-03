package com.podium.technicalchallenge.dashboard

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.podium.technicalchallenge.common.MovieEntity
import com.podium.technicalchallenge.common.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class DashboardUiState {
    data object Loading : DashboardUiState()

    data class Success(val allMovies: List<MovieEntity>, val searchQuery: String = "") : DashboardUiState() {
        val movies: List<MovieEntity>
            get() = allMovies.filter { it.title.contains(searchQuery, ignoreCase = true) }

        val hasMovies: Boolean
            get() = allMovies.isNotEmpty()
    }

    data class Error(val message: String) : DashboardUiState()
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val movieRepository: MovieRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        getMovies()
    }

    fun onSearchQueryChanged(query: String) {
        val current = _uiState.value
        if (current is DashboardUiState.Success) {
            _uiState.value = current.copy(searchQuery = query)
        }
    }

    fun getMovies() {
        viewModelScope.launch {
            _uiState.value = DashboardUiState.Loading
            try {
                val movies = movieRepository.getMovies()
                _uiState.value = DashboardUiState.Success(movies)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("DashboardViewModel", "Failed to load movies", e)
                _uiState.value = DashboardUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}
