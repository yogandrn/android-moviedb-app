package id.my.andrianation.movie.data.retrofit

import id.my.andrianation.movie.data.remote.MovieDetailDto
import id.my.andrianation.movie.data.remote.MovieListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("discover/movie")
    suspend fun getMovies(@Query("page") page: Int): MovieListResponseDto

    @GET("movie/{id}")
    suspend fun getMovieDetail(
        @Path("id") id: Int,
        @Query("append_to_response") appendToResponse: String, // repository sends "videos,reviews"
    ): MovieDetailDto
}