package com.example.tmdbapp.data.repository

import coil3.network.HttpException
import com.example.tmdbapp.data.ApiResult
import com.example.tmdbapp.data.model.MovieDetail
import com.example.tmdbapp.data.model.MoviesResponse
import com.example.tmdbapp.data.remote.TmdbApi
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import okio.IOException
import java.net.SocketTimeoutException

class MovieRepositoryImpl constructor(
    private val api: TmdbApi,
) : MovieRepository {

    override suspend fun getPopularMovies(page: Int) =
        safeApiCall { api.getPopularMovies(page)}

    override suspend fun searchMovies(
        query: String,
        page: Int
    ): ApiResult<MoviesResponse> {
        if (query.isBlank()) {
            return ApiResult.Success(
                MoviesResponse(page = 1, results = emptyList(), totalPages = 0, totalResults = 0)
            )
        }
        return safeApiCall { api.searchMovies(query.trim(), page) }
    }

    override suspend fun getMovieDetail(movieId: Int): ApiResult<MovieDetail> =
        safeApiCall { api.getMovieDetail(movieId) }
}

private suspend fun <T> safeApiCall(call: suspend () -> T): ApiResult<T> =
    try {
        ApiResult.Success(call())
    } catch (e: CancellationException) {
        throw e
    } catch (e: SocketTimeoutException) {
        throw e
    } catch (e: IOException) {
        throw e
    } catch (e: HttpException) {
        throw e
    } catch (e: SerializationException) {
        throw e
    } catch (e: Exception) {
        throw e
    }
