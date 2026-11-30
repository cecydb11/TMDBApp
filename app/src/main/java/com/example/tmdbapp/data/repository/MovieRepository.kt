package com.example.tmdbapp.data.repository

import com.example.tmdbapp.data.ApiResult
import com.example.tmdbapp.data.model.MovieDetail
import com.example.tmdbapp.data.model.MoviesResponse

interface MovieRepository {
    suspend fun getPopularMovies(page: Int = 1): ApiResult<MoviesResponse>
    suspend fun searchMovies(query: String, page: Int = 1): ApiResult<MoviesResponse>
    suspend fun getMovieDetail(movieId: Int): ApiResult<MovieDetail>
}