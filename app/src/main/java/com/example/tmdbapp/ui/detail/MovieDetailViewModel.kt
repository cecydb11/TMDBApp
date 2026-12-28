package com.example.tmdbapp.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tmdbapp.data.model.MovieDetail
import com.example.tmdbapp.data.repository.MovieRepository
import com.example.tmdbapp.navigation.Detail
import com.example.tmdbapp.ui.common.UiState
import com.example.tmdbapp.ui.common.toUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovieDetailViewModel @Inject constructor(
    private val repository: MovieRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<MovieDetail>>(UiState.Loading)
    val uiState: StateFlow<UiState<MovieDetail>> = _uiState.asStateFlow()

    // Nav Compose's type-safe `composable<Detail>` still stores each route property under its
    // own name in the back-stack entry's SavedStateHandle, same as a traditional navArgument.
    private val movieId: Int = checkNotNull(savedStateHandle.get<Int>(Detail::movieId.name)) {
        "MovieDetailViewModel requires a '${Detail::movieId.name}' nav argument"
    }

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = repository.getMovieDetail(movieId).toUiState { it }
        }
    }

    fun retry() = loadDetail()
}
