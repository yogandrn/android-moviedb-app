package id.my.andrianation.movie.data.repository

import com.google.gson.Gson
import id.my.andrianation.movie.data.local.MovieDao
import id.my.andrianation.movie.data.local.MovieDetailEntity
import id.my.andrianation.movie.data.model.Movie
import id.my.andrianation.movie.data.model.MovieDetail
import id.my.andrianation.movie.data.model.MoviePage
import id.my.andrianation.movie.data.remote.MovieDetailDto
import id.my.andrianation.movie.data.retrofit.ApiService
import id.my.andrianation.movie.data.retrofit.InternetUnreachableException
import id.my.andrianation.movie.data.retrofit.NoConnectionException
import id.my.andrianation.movie.utils.ConnectivityChecker
import id.my.andrianation.movie.utils.toDomain
import id.my.andrianation.movie.utils.toEntity
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class Loaded<T>(val data: T, val fromCache: Boolean)

class MovieRepository(
    private val api: ApiService,
    private val dao: MovieDao,
    private val connectivity: ConnectivityChecker,
    private val gson: Gson = Gson(),
    private val now: () -> Long = System::currentTimeMillis,
)  {

     suspend fun getMovies(page: Int): Loaded<MoviePage> {
        if (!connectivity.isNetworkAvailable()) throw NoConnectionException() as Throwable
        return try {
            val res = api.getMovies(page)
            val entities = res.results.orEmpty().mapIndexed { i, dto -> dto.toEntity(page, i) }
            if (page == 1) dao.replaceAll(entities) else dao.insertAll(entities)
            Loaded(MoviePage(entities.map { it.toDomain() }, res.page, res.totalPages), false)
        } catch (e: SocketTimeoutException) {
            cachedMovies(e)
        } catch (e: UnknownHostException) {
            cachedMovies(e)
        }
    }

     suspend fun searchMovies(query: String): List<Movie> =
        dao.search("%${query.escapeLike()}%").map { it.toDomain() }

     suspend fun getMovieDetail(id: Int): Loaded<MovieDetail> {
        if (!connectivity.isNetworkAvailable()) throw NoConnectionException()
        return try {
            val dto = api.getMovieDetail(id, "videos,reviews")
            dao.upsertDetail(MovieDetailEntity(id, gson.toJson(dto), now()))
            Loaded(dto.toDomain(), false)
        } catch (e: SocketTimeoutException) {
            cachedDetail(id, e)
        } catch (e: UnknownHostException) {
            cachedDetail(id, e)
        }
    }

    private suspend fun cachedMovies(cause: Exception): Loaded<MoviePage> {
        val cached = dao.getMovies()
        if (cached.isEmpty()) throw InternetUnreachableException(cause)
        // totalPages is unknown offline; Int.MAX_VALUE lets the VM keep trying
        return Loaded(MoviePage(cached.map { it.toDomain() }, dao.getMaxPage() ?: 1, Int.MAX_VALUE), true)
    }

    private suspend fun cachedDetail(id: Int, cause: Exception): Loaded<MovieDetail> {
        val detail = dao.getDetail(id)?.let {
            runCatching { gson.fromJson(it.json, MovieDetailDto::class.java).toDomain() }.getOrNull()
        } ?: throw InternetUnreachableException(cause) // missing or corrupt cache
        return Loaded(detail, true)
    }
}

internal fun String.escapeLike() = replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")