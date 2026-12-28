package com.example.tmdbapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tmdbapp.ui.detail.DetailScreen
import com.example.tmdbapp.ui.home.HomeScreen
import com.example.tmdbapp.ui.search.SearchScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Home,
        modifier = modifier,
    ) {
        composable<Home> {
            HomeScreen(
                onMovieClick = { movieId -> navController.navigate(Detail(movieId)) },
                onSearchClick = { navController.navigate(Search) },
            )
        }
        composable<Search> {
            SearchScreen(
                onMovieClick = { movieId -> navController.navigate(Detail(movieId)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<Detail> {
            DetailScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
