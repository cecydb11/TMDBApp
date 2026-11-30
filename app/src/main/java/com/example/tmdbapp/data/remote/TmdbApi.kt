package com.example.tmdbapp.data.remote

import com.example.tmdbapp.data.model.MovieDetail
import com.example.tmdbapp.data.model.MoviesResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {

    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("page") page: Int = 1,
    ): MoviesResponse

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
    ): MoviesResponse

    @GET("movie/{id}")
    suspend fun getMovieDetail(
        @Path("id") movieId: Int,
    ): MovieDetail
}