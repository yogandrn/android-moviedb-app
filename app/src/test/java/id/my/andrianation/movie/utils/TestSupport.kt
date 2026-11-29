package id.my.andrianation.movie.utils

import id.my.andrianation.movie.data.local.MovieEntity
import id.my.andrianation.movie.data.model.Movie
import id.my.andrianation.movie.data.model.MoviePage
import id.my.andrianation.movie.data.model.Video
import id.my.andrianation.movie.data.remote.CollectionDto
import id.my.andrianation.movie.data.remote.GenreDto
import id.my.andrianation.movie.data.remote.MovieDetailDto
import id.my.andrianation.movie.data.remote.MovieDto
import id.my.andrianation.movie.data.remote.MovieListResponseDto
import id.my.andrianation.movie.data.remote.ReviewsDto
import id.my.andrianation.movie.data.remote.VideoDto
import id.my.andrianation.movie.data.remote.VideosDto
import id.my.andrianation.movie.data.repository.Loaded
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import retrofit2.HttpException
import retrofit2.Response

class MainDispatcherRule(private val dispatcher: TestDispatcher = StandardTestDispatcher()) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}

suspend inline fun <reified T : Throwable> assertThrowsSuspend(block: suspend () -> Unit): T {
    try { block() } catch (e: Throwable) { if (e is T) return e else throw e }
    throw AssertionError("Expected ${T::class.simpleName}")
}

fun movie(id: Int = 1) = Movie(id, "Title $id", "/p$id.jpg", 7.5, "2020-01-02")

fun movieEntity(id: Int = 1, page: Int = 1, position: Int = 0, title: String = "Title $id") =
    MovieEntity(
        id,
        page,
        position,
        title,
        title,
        "en",
        "o",
        "/p.jpg",
        null,
        "2020-01-02",
        7.5,
        10,
        1.0,
        false
    )

fun movieDto(id: Int = 1, title: String? = "Title $id") =
    MovieDto(
        false,
        null,
        null,
        id,
        title,
        "en",
        "Orig",
        "o",
        1.0,
        "/p.jpg",
        "2020-01-02",
        null,
        false,
        7.5,
        10
    )

fun listDto(page: Int, totalPages: Int, vararg ids: Int) =
    MovieListResponseDto(page, ids.map { movieDto(it) }, totalPages, 100)

fun videoDto(key: String, site: String = "YouTube", type: String = "Trailer", official: Boolean = true) =
    VideoDto(
        "en",
        "US",
        "name $key",
        key,
        site,
        1080,
        type,
        official,
        "id$key",
        "2020-01-01T00:00:00.000Z"
    )

fun video(key: String, site: String = "YouTube", type: String = "Trailer", official: Boolean = true) =
    Video("en", "US", "name $key", key, site, 1080, type, official, "id$key", "2020")

fun detailDto(
    runtime: Int? = 126, genres: List<GenreDto>? = emptyList(), videos: VideosDto? = null,
    reviews: ReviewsDto? = null, collection: CollectionDto? = null,
) = MovieDetailDto(
    adult = false,
    backdropPath = null,
    belongsToCollection = collection,
    budget = 0,
    genres = genres,
    homepage = null,
    id = 1,
    imdbId = null,
    originCountry = null,
    originalLanguage = "en",
    originalTitle = "Orig",
    overview = "o",
    popularity = 1.0,
    posterPath = "/p.jpg",
    productionCompanies = null,
    productionCountries = null,
    releaseDate = "2020-01-02",
    revenue = 0,
    runtime = runtime,
    softcore = null,
    spokenLanguages = null,
    status = "Released",
    tagline = null,
    title = "Title 1",
    video = false,
    voteAverage = 7.5,
    voteCount = 10,
    videos = videos,
    reviews = reviews,
)

fun httpException(code: Int) = HttpException(Response.error<Any>(code, "".toResponseBody(null)))

fun loadedPage(vararg ids: Int, page: Int = 1, total: Int = 2, cache: Boolean = false) =
    Loaded(MoviePage(ids.map { movie(it) }, page, total), cache)