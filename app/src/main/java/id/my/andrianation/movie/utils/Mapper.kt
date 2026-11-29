package id.my.andrianation.movie.utils

import id.my.andrianation.movie.data.local.MovieEntity
import id.my.andrianation.movie.data.model.Genre
import id.my.andrianation.movie.data.model.Movie
import id.my.andrianation.movie.data.model.MovieCollection
import id.my.andrianation.movie.data.model.MovieDetail
import id.my.andrianation.movie.data.model.ProductionCompany
import id.my.andrianation.movie.data.model.ProductionCountry
import id.my.andrianation.movie.data.model.Review
import id.my.andrianation.movie.data.model.ReviewList
import id.my.andrianation.movie.data.model.SpokenLanguage
import id.my.andrianation.movie.data.model.Video
import id.my.andrianation.movie.data.model.Videos
import id.my.andrianation.movie.data.remote.MovieDetailDto
import id.my.andrianation.movie.data.remote.MovieDto
import id.my.andrianation.movie.data.remote.ReviewDto
import id.my.andrianation.movie.data.remote.VideoDto

fun MovieDto.toEntity(page: Int, position: Int) = MovieEntity(
    id = id, page = page, position = position,
    title = title.orEmpty(), originalTitle = originalTitle.orEmpty(),
    originalLanguage = originalLanguage.orEmpty(), overview = overview.orEmpty(),
    posterPath = posterPath, backdropPath = backdropPath, releaseDate = releaseDate.orEmpty(),
    voteAverage = voteAverage, voteCount = voteCount, popularity = popularity, adult = adult,
)

fun MovieEntity.toDomain() = Movie(id, title, posterPath, voteAverage, releaseDate)

fun MovieDetailDto.toDomain() = MovieDetail(
    id = id, title = title.orEmpty(), originalTitle = originalTitle.orEmpty(),
    tagline = tagline.orEmpty(), overview = overview.orEmpty(),
    posterPath = posterPath, backdropPath = backdropPath, releaseDate = releaseDate.orEmpty(),
    runtime = runtime ?: 0, voteAverage = voteAverage, voteCount = voteCount,
    status = status.orEmpty(), adult = adult,
    genres = genres.orEmpty().map { Genre(it.id, it.name.orEmpty()) },
    popularity = popularity, originalLanguage = originalLanguage.orEmpty(),
    spokenLanguages = spokenLanguages.orEmpty().map { SpokenLanguage(it.englishName.orEmpty()) },
    originCountries = originCountry.orEmpty(),
    productionCountries = productionCountries.orEmpty()
        .map { ProductionCountry(it.name.orEmpty()) },
    productionCompanies = productionCompanies.orEmpty()
        .map { ProductionCompany(it.id, it.name.orEmpty(), it.logoPath) },
    budget = budget, revenue = revenue, homepage = homepage.orEmpty(), imdbId = imdbId.orEmpty(),
    collection = belongsToCollection?.let {
        MovieCollection(
            it.id,
            it.name.orEmpty(),
            it.posterPath
        )
    },
    videos = Videos(videos?.results.orEmpty().map { it.toDomain() }),
    reviews = ReviewList(
        reviews?.results.orEmpty().map { it.toDomain() },
        reviews?.totalResults ?: 0
    ),
)

private fun VideoDto.toDomain() = Video(
    iso6391.orEmpty(), iso31661.orEmpty(), name.orEmpty(), key.orEmpty(), site.orEmpty(),
    size, type.orEmpty(), official, id.orEmpty(), publishedAt.orEmpty(),
)

private fun ReviewDto.toDomain() = Review(
    id.orEmpty(), author.orEmpty(), authorDetails?.rating, createdAt.orEmpty(), content.orEmpty(),
)