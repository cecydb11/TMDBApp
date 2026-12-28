package com.example.tmdbapp.fake

import com.example.tmdbapp.data.ApiResult
import com.example.tmdbapp.data.model.MovieDetail
import com.example.tmdbapp.data.model.MoviesResponse
import com.example.tmdbapp.data.repository.MovieRepository

/** androidTest-local copy of the unit-test fake (src/test and src/androidTest don't share source sets). */
class FakeMovieRepository : MovieRepository {

    var popularMoviesResult: ApiResult<MoviesResponse> =
        ApiResult.Success(MoviesResponse(page = 1, results = emptyList(), totalPages = 1, totalResults = 0))
    var movieDetailResult: ApiResult<MovieDetail> =
        ApiResult.Success(MovieDetail(id = 0, title = "", overview = ""))

    override suspend fun getPopularMovies(page: Int): ApiResult<MoviesResponse> = popularMoviesResult

    override suspend fun searchMovies(query: String, page: Int): ApiResult<MoviesResponse> =
        ApiResult.Success(MoviesResponse(page = 1, results = emptyList(), totalPages = 0, totalResults = 0))

    override suspend fun getMovieDetail(movieId: Int): ApiResult<MovieDetail> = movieDetailResult
}
