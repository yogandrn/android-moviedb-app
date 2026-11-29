package id.my.andrianation.movie.data.model
data class Genre(val id: Int, val name: String)
data class MovieCollection(val id: Int, val name: String, val posterPath: String?)
data class ProductionCompany(val id: Int, val name: String, val logoPath: String?)
data class ProductionCountry(val name: String)
data class SpokenLanguage(val englishName: String)
data class Review(val id: String, val author: String, val rating: Double?, val createdAt: String, val content: String)
data class ReviewList(val results: List<Review>, val totalResults: Int)

data class Video(
    val iso6391: String,
    val iso31661: String,
    val name: String,
    val key: String,
    val site: String,
    val size: Int,
    val type: String,
    val official: Boolean,
    val id: String,
    val publishedAt: String,
) {
    /** Ready-to-use YouTube watch URL; null when the site is not YouTube. */
    val youtubeUrl: String?
        get() = if (site.equals("YouTube", true)) "https://www.youtube.com/watch?v=$key" else null
}

data class Videos(val results: List<Video>) {
    val youtubeUrls: List<String> get() = results.mapNotNull { it.youtubeUrl }

    /** Priority: official Trailer, Trailer, Teaser, first YouTube item; null if none. */
    val primary: Video?
        get() {
            val yt = results.filter { it.youtubeUrl != null }
            return yt.firstOrNull { it.official && it.type == "Trailer" }
                ?: yt.firstOrNull { it.type == "Trailer" }
                ?: yt.firstOrNull { it.type == "Teaser" }
                ?: yt.firstOrNull()
        }
}

data class MovieDetail(
    val id: Int,
    val title: String,
    val originalTitle: String,
    val tagline: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseDate: String,
    val runtime: Int,
    val voteAverage: Double,
    val voteCount: Int,
    val status: String,
    val adult: Boolean,
    val genres: List<Genre>,
    val popularity: Double,
    val originalLanguage: String,
    val spokenLanguages: List<SpokenLanguage>,
    val originCountries: List<String>,
    val productionCountries: List<ProductionCountry>,
    val productionCompanies: List<ProductionCompany>,
    val budget: Long,
    val revenue: Long,
    val homepage: String,
    val imdbId: String,
    val collection: MovieCollection?,
    val videos: Videos,
    val reviews: ReviewList,
)
