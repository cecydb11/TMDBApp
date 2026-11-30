package com.example.tmdbapp.data.repository

import com.example.tmdbapp.data.ApiResult
import com.example.tmdbapp.data.ErrorType
import com.example.tmdbapp.data.model.MovieDetail
import com.example.tmdbapp.data.model.MoviesResponse
import com.example.tmdbapp.data.remote.TmdbApi
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import okio.IOException
import retrofit2.HttpException
import java.net.SocketTimeoutException
import javax.inject.Inject

class MovieRepositoryImpl @Inject constructor(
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
        ApiResult.Error(ErrorType.Timeout, e.message)
    } catch (e: IOException) {
        ApiResult.Error(ErrorType.NoConnection, e.message)
    } catch (e: HttpException) {
        ApiResult.Error(ErrorType.Http, e.message)
    } catch (e: SerializationException) {
        ApiResult.Error(ErrorType.Parsing, e.message)
    } catch (e: Exception) {
        ApiResult.Error(ErrorType.Unknown, e.message)
    }
