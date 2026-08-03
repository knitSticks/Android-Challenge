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
        val movies = listOf(MovieEntity(1, "Title", "2021-01-01", listOf("Action"), 7.3))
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
        val batman = MovieEntity(2, "Batman Begins", "2005-06-15", listOf("Action"), 8.2)
        val spiderMan = MovieEntity(3, "Spider-Man", "2002-05-03", listOf("Action"), 7.3)
        Mockito.`when`(movieRepository.getMovies()).thenReturn(listOf(batman, spiderMan))

        val viewModel = DashboardViewModel(movieRepository)
        viewModel.onSearchQueryChanged("bat")

        val state = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(listOf(batman), state.movies)
        assertEquals(true, state.hasMovies)
    }

    @Test
    fun `search query matching nothing yields empty movies but hasMovies stays true`() = runTest {
        val movies = listOf(MovieEntity(1, "Title", "2021-01-01", listOf("Action"), 7.3))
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
            MovieEntity(2, "Batman Begins", "2005-06-15", listOf("Action"), 8.2),
            MovieEntity(3, "Spider-Man", "2002-05-03", listOf("Action"), 7.3)
        )
        Mockito.`when`(movieRepository.getMovies()).thenReturn(movies)

        val viewModel = DashboardViewModel(movieRepository)
        viewModel.onSearchQueryChanged("bat")
        viewModel.onSearchQueryChanged("")

        val state = viewModel.uiState.value as DashboardUiState.Success
        assertEquals(movies, state.movies)
    }

    @Test
    fun `retrying getMovies after an error succeeds`() = runTest {
        val movies = listOf(MovieEntity(1, "Title", "2021-01-01", listOf("Action"), 7.3))
        Mockito.`when`(movieRepository.getMovies())
            .thenThrow(RuntimeException("boom"))
            .thenReturn(movies)

        val viewModel = DashboardViewModel(movieRepository)
        assertEquals(DashboardUiState.Error("boom"), viewModel.uiState.value)

        viewModel.getMovies()

        assertEquals(DashboardUiState.Success(movies), viewModel.uiState.value)
    }

    @Test
    fun `refresh updates movies, preserves search query, and clears isRefreshing`() = runTest {
        val batman = MovieEntity(2, "Batman Begins", "2005-06-15", listOf("Action"), 8.2)
        val newMovie = MovieEntity(4, "New Release", "2026-01-01", listOf("Drama"), 9.0)
        Mockito.`when`(movieRepository.getMovies())
            .thenReturn(listOf(batman))
            .thenReturn(listOf(batman, newMovie))

        val viewModel = DashboardViewModel(movieRepository)
        viewModel.onSearchQueryChanged("bat")

        viewModel.refresh()

        val state = viewModel.uiState.value as DashboardUiState.Success
        assertEquals("bat", state.searchQuery)
        assertEquals(listOf(batman), state.movies)
        assertEquals(false, state.isRefreshing)
    }

    @Test
    fun `refresh failure transitions to error state`() = runTest {
        Mockito.`when`(movieRepository.getMovies())
            .thenReturn(emptyList())
            .thenThrow(RuntimeException("refresh failed"))

        val viewModel = DashboardViewModel(movieRepository)
        viewModel.refresh()

        assertEquals(DashboardUiState.Error("refresh failed"), viewModel.uiState.value)
    }

    @Test
    fun `refresh is a no-op when not in Success state`() = runTest {
        Mockito.`when`(movieRepository.getMovies()).thenThrow(RuntimeException("boom"))

        val viewModel = DashboardViewModel(movieRepository)
        val stateBeforeRefresh = viewModel.uiState.value

        viewModel.refresh()

        assertEquals(stateBeforeRefresh, viewModel.uiState.value)
    }
}
