package com.example.tmdbapp.ui.detail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.example.tmdbapp.data.ApiResult
import com.example.tmdbapp.data.ErrorType
import com.example.tmdbapp.data.model.MovieDetail
import com.example.tmdbapp.fake.FakeMovieRepository
import com.example.tmdbapp.navigation.Detail
import com.example.tmdbapp.ui.common.UiState
import com.example.tmdbapp.util.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test

class MovieDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val fakeRepository = FakeMovieRepository()

    private val sampleDetail = MovieDetail(
        id = 42,
        title = "Sample",
        overview = "Overview",
    )

    private fun viewModel(movieId: Int = 42) =
        MovieDetailViewModel(fakeRepository, SavedStateHandle(mapOf(Detail::movieId.name to movieId)))

    @Test
    fun `initial state is Loading before the repository call resolves`() = runTest {
        fakeRepository.movieDetailResult = ApiResult.Success(sampleDetail)

        assertEquals(UiState.Loading, viewModel().uiState.value)
    }

    @Test
    fun `Success repository result updates state to Success with detail`() = runTest {
        fakeRepository.movieDetailResult = ApiResult.Success(sampleDetail)

        viewModel().uiState.test {
            assertEquals(UiState.Loading, awaitItem())
            assertEquals(UiState.Success(sampleDetail), awaitItem())
        }
    }

    @Test
    fun `Error repository result updates state to Error`() = runTest {
        fakeRepository.movieDetailResult = ApiResult.Error(ErrorType.Http, "not found")

        viewModel().uiState.test {
            assertEquals(UiState.Loading, awaitItem())
            assertEquals(UiState.Error(ErrorType.Http, "not found"), awaitItem())
        }
    }

    @Test
    fun `missing movieId in SavedStateHandle throws on construction`() {
        assertThrows(IllegalStateException::class.java) {
            MovieDetailViewModel(fakeRepository, SavedStateHandle())
        }
    }
}
