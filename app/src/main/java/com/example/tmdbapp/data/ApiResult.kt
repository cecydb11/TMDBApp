package com.example.tmdbapp.data

import androidx.room3.jarjarred.org.antlr.v4.tool.ErrorType

sealed interface ApiResult<T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(val type: ErrorType, val message: String? = null) : ApiResult<Nothing>
}

enum class ErrorType { NoConnection, Timeout, Http, Parsing, Unknown }