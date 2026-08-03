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
    fun `getMovies success with no movies reports hasMovies false`() = runTest {
        Mockito.`when`(movieRepository.getMovies()).thenReturn(emptyList())

        val viewModel = DashboardViewModel(movieRepository)

        val state = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(false, state.hasMovies)
    }

    @Test
    fun `getMovies failure updates state with error`() = runTest {
        Mockito.`when`(movieRepository.getMovies()).thenThrow(RuntimeException("boom"))

        val viewModel = DashboardViewModel(movieRepository)

        assertEquals(DashboardUiState.Error("boom"), viewModel.uiState.value)
    }

    @Test
    fun `onSearchQueryChanged updates searchQuery`() = runTest {
        Mockito.`when`(movieRepository.getMovies()).thenReturn(emptyList())

        val viewModel = DashboardViewModel(movieRepository)
        viewModel.onSearchQueryChanged("batman")

        val state = viewModel.uiState.value as DashboardUiState.Success
        assertEquals("batman", state.searchQuery)
    }

    @Test
    fun `onSearchQueryChanged filters movies by title case-insensitively`() = runTest {
        val batman = MovieEntity("Batman Begins", "2005-06-15", listOf("Action"), 8.2)
        val spiderMan = MovieEntity("Spider-Man", "2002-05-03", listOf("Action"), 7.3)
        Mockito.`when`(movieRepository.getMovies()).thenReturn(listOf(batman, spiderMan))

        val viewModel = DashboardViewModel(movieRepository)
        viewModel.onSearchQueryChanged("bat")

        val state = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(listOf(batman), state.movies)
        assertEquals(true, state.hasMovies)
    }

    @Test
    fun `search query matching nothing yields empty movies but hasMovies stays true`() = runTest {
        val movies = listOf(MovieEntity("Title", "2021-01-01", listOf("Action"), 7.3))
        Mockito.`when`(movieRepository.getMovies()).thenReturn(movies)

        val viewModel = DashboardViewModel(movieRepository)
        viewModel.onSearchQueryChanged("nonexistent")

        val state = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(emptyList<MovieEntity>(), state.movies)
        assertEquals(true, state.hasMovies)
    }

    @Test
    fun `clearing search query restores full movie list`() = runTest {
        val movies = listOf(
            MovieEntity("Batman Begins", "2005-06-15", listOf("Action"), 8.2),
            MovieEntity("Spider-Man", "2002-05-03", listOf("Action"), 7.3)
        )
        Mockito.`when`(movieRepository.getMovies()).thenReturn(movies)

        val viewModel = DashboardViewModel(movieRepository)
        viewModel.onSearchQueryChanged("bat")
        viewModel.onSearchQueryChanged("")

        val state = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(movies, state.movies)
    }
}
