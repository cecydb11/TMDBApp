package com.example.tmdbapp.ui.search

import com.example.tmdbapp.data.model.Movie
import com.example.tmdbapp.ui.common.UiState

data class SearchUiState(
    val query: String = "",
    val results: UiState<List<Movie>> = UiState.Success(emptyList()),
)
