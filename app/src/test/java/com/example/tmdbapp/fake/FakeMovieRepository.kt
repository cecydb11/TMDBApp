package com.example.tmdbapp.fake

import com.example.tmdbapp.data.ApiResult
import com.example.tmdbapp.data.model.MovieDetail
import com.example.tmdbapp.data.model.MoviesResponse
import com.example.tmdbapp.data.repository.MovieRepository

class FakeMovieRepository : MovieRepository {

    var popularMoviesResult: ApiResult<MoviesResponse> =
        ApiResult.Success(MoviesResponse(page = 1, results = emptyList(), totalPages = 1, totalResults = 0))
    var searchMoviesResult: ApiResult<MoviesResponse> =
        ApiResult.Success(MoviesResponse(page = 1, results = emptyList(), totalPages = 1, totalResults = 0))
    var movieDetailResult: ApiResult<MovieDetail> =
        ApiResult.Success(MovieDetail(id = 0, title = "", overview = ""))

    var popularMoviesCallCount = 0
    var searchMoviesCallCount = 0
    var movieDetailCallCount = 0

    override suspend fun getPopularMovies(page: Int): ApiResult<MoviesResponse> {
        popularMoviesCallCount++
        return popularMoviesResult
    }

    override suspend fun searchMovies(query: String, page: Int): ApiResult<MoviesResponse> {
        if (query.isBlank()) {
            return ApiResult.Success(
                MoviesResponse(page = 1, results = emptyList(), totalPages = 0, totalResults = 0),
            )
        }
        searchMoviesCallCount++
        return searchMoviesResult
    }

    override suspend fun getMovieDetail(movieId: Int): ApiResult<MovieDetail> {
        movieDetailCallCount++
        return movieDetailResult
    }
}
