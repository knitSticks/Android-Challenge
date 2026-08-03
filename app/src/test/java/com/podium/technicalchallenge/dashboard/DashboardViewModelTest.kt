package com.podium.technicalchallenge.dashboard

import com.podium.technicalchallenge.MainDispatcherRule
import com.podium.technicalchallenge.common.MovieEntity
import com.podium.technicalchallenge.common.MovieRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito

class DashboardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val movieRepository: MovieRepository = Mockito.mock(MovieRepository::class.java)

    @Test
    fun `getMovies success updates state with movies`() = runTest {
        val movies = listOf(MovieEntity("Title", "2021-01-01", listOf("Action"), 7.3))
        Mockito.`when`(movieRepository.getMovies()).thenReturn(movies)

        val viewModel = DashboardViewModel(movieRepository)

        assertEquals(DashboardUiState.Success(movies), viewModel.uiState.value)
    }

    @Test
    fun `getMovies failure updates state with error`() = runTest {
        Mockito.`when`(movieRepository.getMovies()).thenThrow(RuntimeException("boom"))

        val viewModel = DashboardViewModel(movieRepository)

        assertEquals(DashboardUiState.Error("boom"), viewModel.uiState.value)
    }
}
