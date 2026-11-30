package com.example.tmdbapp.ui.common

import androidx.room3.jarjarred.org.antlr.v4.tool.ErrorType
import com.example.tmdbapp.data.ApiResult

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val type: ErrorType, val message: String? = null) : UiState<Nothing>
}

fun <T, R> ApiResult<T>.toUiState(transform: (T) -> R): UiState<R> = when (this) {
    is ApiResult.Success -> UiState.Success(transform(data))
    is ApiResult.Error -> UiState.Error(type, message)
}