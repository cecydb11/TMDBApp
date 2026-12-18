package com.example.tmdbapp.data

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(val type: ErrorType, val message: String? = null) : ApiResult<Nothing>
}

enum class ErrorType { NoConnection, Timeout, Http, Parsing, Unknown }