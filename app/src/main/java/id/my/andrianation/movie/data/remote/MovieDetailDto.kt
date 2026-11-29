package id.my.andrianation.movie.data.remote

import com.google.gson.annotations.SerializedName

data class MovieDetailDto(
    @SerializedName("adult") val adult: Boolean,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("belongs_to_collection") val belongsToCollection: CollectionDto?,
    @SerializedName("budget") val budget: Long,
    @SerializedName("genres") val genres: List<GenreDto>?,
    @SerializedName("homepage") val homepage: String?,
    @SerializedName("id") val id: Int,
    @SerializedName("imdb_id") val imdbId: String?,
    @SerializedName("origin_country") val originCountry: List<String>?,
    @SerializedName("original_language") val originalLanguage: String?,
    @SerializedName("original_title") val originalTitle: String?,
    @SerializedName("overview") val overview: String?,
    @SerializedName("popularity") val popularity: Double,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("production_companies") val productionCompanies: List<ProductionCompanyDto>?,
    @SerializedName("production_countries") val productionCountries: List<ProductionCountryDto>?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("revenue") val revenue: Long,
    @SerializedName("runtime") val runtime: Int?,
    @SerializedName("softcore") val softcore: Boolean?,
    @SerializedName("spoken_languages") val spokenLanguages: List<SpokenLanguageDto>?,
    @SerializedName("status") val status: String?,
    @SerializedName("tagline") val tagline: String?,
    @SerializedName("title") val title: String?,
    @SerializedName("video") val video: Boolean,
    @SerializedName("vote_average") val voteAverage: Double,
    @SerializedName("vote_count") val voteCount: Int,
    @SerializedName("videos") val videos: VideosDto?,
    @SerializedName("reviews") val reviews: ReviewsDto?,
)

data class CollectionDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
)
data class GenreDto(@SerializedName("id") val id: Int, @SerializedName("name") val name: String?)
data class ProductionCompanyDto(
    @SerializedName("id") val id: Int,
    @SerializedName("logo_path") val logoPath: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("origin_country") val originCountry: String?,
)
data class ProductionCountryDto(
    @SerializedName("iso_3166_1") val iso31661: String?,
    @SerializedName("name") val name: String?,
)
data class SpokenLanguageDto(
    @SerializedName("english_name") val englishName: String?,
    @SerializedName("iso_639_1") val iso6391: String?,
    @SerializedName("name") val name: String?,
)
data class VideosDto(@SerializedName("results") val results: List<VideoDto>?)
data class VideoDto(
    @SerializedName("iso_639_1") val iso6391: String?,
    @SerializedName("iso_3166_1") val iso31661: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("key") val key: String?,
    @SerializedName("site") val site: String?,
    @SerializedName("size") val size: Int,
    @SerializedName("type") val type: String?,
    @SerializedName("official") val official: Boolean,
    @SerializedName("id") val id: String?,
    @SerializedName("published_at") val publishedAt: String?,
)
data class ReviewsDto(
    @SerializedName("page") val page: Int,
    @SerializedName("results") val results: List<ReviewDto>?,
    @SerializedName("total_pages") val totalPages: Int,
    @SerializedName("total_results") val totalResults: Int,
)
data class ReviewDto(
    @SerializedName("author") val author: String?,
    @SerializedName("author_details") val authorDetails: AuthorDetailsDto?,
    @SerializedName("content") val content: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("id") val id: String?,
    @SerializedName("updated_at") val updatedAt: String?,
    @SerializedName("url") val url: String?,
)
data class AuthorDetailsDto(
    @SerializedName("name") val name: String?,
    @SerializedName("username") val username: String?,
    @SerializedName("avatar_path") val avatarPath: String?,
    @SerializedName("rating") val rating: Double?,
)