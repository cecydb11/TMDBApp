package com.example.tmdbapp.ui.home

import app.cash.turbine.test
import com.example.tmdbapp.data.ApiResult
import com.example.tmdbapp.data.ErrorType
import com.example.tmdbapp.data.model.Movie
import com.example.tmdbapp.data.model.MoviesResponse
import com.example.tmdbapp.fake.FakeMovieRepository
import com.example.tmdbapp.ui.common.UiState
import com.example.tmdbapp.util.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val fakeRepository = FakeMovieRepository()

    private val sampleMovie = Movie(
        id = 1,
        title = "Sample",
        overview = "Overview",
    )

    @Test
    fun `initial state is Loading before the repository call resolves`() = runTest {
        fakeRepository.popularMoviesResult = ApiResult.Success(
            MoviesResponse(page = 1, results = listOf(sampleMovie), totalPages = 1, totalResults = 1),
        )
        val viewModel = HomeViewModel(fakeRepository)

        assertEquals(UiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun `Success repository result updates state to Success with movie list`() = runTest {
        fakeRepository.popularMoviesResult = ApiResult.Success(
            MoviesResponse(page = 1, results = listOf(sampleMovie), totalPages = 1, totalResults = 1),
        )
        val viewModel = HomeViewModel(fakeRepository)

        viewModel.uiState.test {
            assertEquals(UiState.Loading, awaitItem())
            assertEquals(UiState.Success(listOf(sampleMovie)), awaitItem())
        }
    }

    @Test
    fun `Error repository result updates state to Error`() = runTest {
        fakeRepository.popularMoviesResult = ApiResult.Error(ErrorType.NoConnection, "offline")
        val viewModel = HomeViewModel(fakeRepository)

        viewModel.uiState.test {
            assertEquals(UiState.Loading, awaitItem())
            assertEquals(UiState.Error(ErrorType.NoConnection, "offline"), awaitItem())
        }
    }

    @Test
    fun `retry re-fetches and can transition back to Success after an error`() = runTest {
        fakeRepository.popularMoviesResult = ApiResult.Error(ErrorType.NoConnection, "offline")
        val viewModel = HomeViewModel(fakeRepository)

        viewModel.uiState.test {
            assertEquals(UiState.Loading, awaitItem())
            assertEquals(UiState.Error(ErrorType.NoConnection, "offline"), awaitItem())

            fakeRepository.popularMoviesResult = ApiResult.Success(
                MoviesResponse(page = 1, results = listOf(sampleMovie), totalPages = 1, totalResults = 1),
            )
            viewModel.retry()

            assertEquals(UiState.Loading, awaitItem())
            assertEquals(UiState.Success(listOf(sampleMovie)), awaitItem())
        }
    }
}
