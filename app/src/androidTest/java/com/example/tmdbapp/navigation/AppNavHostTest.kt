package com.example.tmdbapp.navigation

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.testing.TestNavHostController
import androidx.navigation.toRoute
import com.example.tmdbapp.data.ApiResult
import com.example.tmdbapp.data.model.Movie
import com.example.tmdbapp.data.model.MoviesResponse
import com.example.tmdbapp.fake.FakeMovieRepository
import com.example.tmdbapp.ui.detail.DetailScreen
import com.example.tmdbapp.ui.detail.MovieDetailViewModel
import com.example.tmdbapp.ui.home.HomeScreen
import com.example.tmdbapp.ui.home.HomeViewModel
import com.example.tmdbapp.ui.search.SearchScreen
import com.example.tmdbapp.ui.search.SearchViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/**
 * Exercises the real route graph (Home/Search/Detail) and the real screen composables, but
 * builds its own NavHost wiring instead of calling the production AppNavHost() so each screen's
 * ViewModel can be constructed directly against a FakeMovieRepository, with no Hilt test
 * component required.
 */
class AppNavHostTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var navController: TestNavHostController
    private val fakeRepository = FakeMovieRepository()

    private val sampleMovie = Movie(id = 42, title = "Sample Movie", overview = "Overview")

    private fun setContentWithTestGraph() {
        fakeRepository.popularMoviesResult = ApiResult.Success(
            MoviesResponse(page = 1, results = listOf(sampleMovie), totalPages = 1, totalResults = 1),
        )

        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            NavHost(navController = navController, startDestination = Home) {
                composable<Home> {
                    HomeScreen(
                        viewModel = HomeViewModel(fakeRepository),
                        onMovieClick = { movieId -> navController.navigate(Detail(movieId)) },
                        onSearchClick = { navController.navigate(Search) },
                    )
                }
                composable<Search> {
                    SearchScreen(
                        viewModel = SearchViewModel(fakeRepository),
                        onMovieClick = { movieId -> navController.navigate(Detail(movieId)) },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable<Detail> { backStackEntry ->
                    val detail: Detail = backStackEntry.toRoute()
                    DetailScreen(
                        viewModel = MovieDetailViewModel(
                            fakeRepository,
                            SavedStateHandle(mapOf(Detail::movieId.name to detail.movieId)),
                        ),
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }

    @Test
    fun clickingMovieItem_navigatesToDetailWithCorrectId() {
        setContentWithTestGraph()

        composeTestRule.onNodeWithTag("movie_item_42").performClick()
        composeTestRule.waitForIdle()

        val currentRoute = navController.currentBackStackEntry?.toRoute<Detail>()
        assertEquals(Detail(movieId = 42), currentRoute)
    }

    @Test
    fun backFromDetail_returnsToHome() {
        setContentWithTestGraph()

        composeTestRule.onNodeWithTag("movie_item_42").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("back_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(Home, navController.currentBackStackEntry?.toRoute<Home>())
        assertNull(navController.previousBackStackEntry)
    }
}
