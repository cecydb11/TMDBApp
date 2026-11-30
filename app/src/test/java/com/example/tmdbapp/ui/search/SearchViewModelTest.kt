package com.example.tmdbapp.ui.search

import app.cash.turbine.test
import com.example.tmdbapp.data.ApiResult
import com.example.tmdbapp.data.ErrorType
import com.example.tmdbapp.data.model.Movie
import com.example.tmdbapp.data.model.MoviesResponse
import com.example.tmdbapp.fake.FakeMovieRepository
import com.example.tmdbapp.ui.common.UiState
import com.example.tmdbapp.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val fakeRepository = FakeMovieRepository()

    private val sampleMovie = Movie(
        id = 1,
        title = "Sample",
        overview = "Overview",
    )

    @Test
    fun `rapid successive query changes within the debounce window produce one repository call`() = runTest {
        fakeRepository.searchMoviesResult = ApiResult.Success(
            MoviesResponse(page = 1, results = listOf(sampleMovie), totalPages = 1, totalResults = 1),
        )
        val viewModel = SearchViewModel(fakeRepository)

        viewModel.uiState.test {
            assertEquals(SearchUiState(), awaitItem())

            viewModel.onQueryChange("s")
            viewModel.onQueryChange("sp")
            viewModel.onQueryChange("spi")
            advanceUntilIdle()

            assertEquals(UiState.Loading, awaitItem().results)
            assertEquals(SearchUiState("spi", UiState.Success(listOf(sampleMovie))), awaitItem())
        }
        assertEquals(1, fakeRepository.searchMoviesCallCount)
    }

    @Test
    fun `resolved query with Success repository result yields Success state`() = runTest {
        fakeRepository.searchMoviesResult = ApiResult.Success(
            MoviesResponse(page = 1, results = listOf(sampleMovie), totalPages = 1, totalResults = 1),
        )
        val viewModel = SearchViewModel(fakeRepository)

        viewModel.uiState.test {
            assertEquals(SearchUiState(), awaitItem())

            viewModel.onQueryChange("spider")
            advanceTimeBy(301)
            advanceUntilIdle()

            assertEquals(UiState.Loading, awaitItem().results)
            assertEquals(SearchUiState("spider", UiState.Success(listOf(sampleMovie))), awaitItem())
        }
    }

    @Test
    fun `resolved query with Error repository result yields Error state`() = runTest {
        fakeRepository.searchMoviesResult = ApiResult.Error(ErrorType.NoConnection, "offline")
        val viewModel = SearchViewModel(fakeRepository)

        viewModel.uiState.test {
            assertEquals(SearchUiState(), awaitItem())

            viewModel.onQueryChange("spider")
            advanceTimeBy(301)
            advanceUntilIdle()

            assertEquals(UiState.Loading, awaitItem().results)
            assertEquals(
                SearchUiState("spider", UiState.Error(ErrorType.NoConnection, "offline")),
                awaitItem(),
            )
        }
    }

    @Test
    fun `blank query yields Success empty list without calling the repository`() = runTest {
        fakeRepository.searchMoviesResult = ApiResult.Success(
            MoviesResponse(page = 1, results = listOf(sampleMovie), totalPages = 1, totalResults = 1),
        )
        val viewModel = SearchViewModel(fakeRepository)

        viewModel.uiState.test {
            assertEquals(SearchUiState(), awaitItem())

            viewModel.onQueryChange("spider")
            advanceTimeBy(301)
            advanceUntilIdle()
            assertEquals(UiState.Loading, awaitItem().results)
            assertEquals(SearchUiState("spider", UiState.Success(listOf(sampleMovie))), awaitItem())

            viewModel.onQueryChange("")
            advanceUntilIdle()

            assertEquals(UiState.Loading, awaitItem().results)
            assertEquals(SearchUiState("", UiState.Success(emptyList())), awaitItem())
        }
        assertEquals(1, fakeRepository.searchMoviesCallCount)
    }
}
