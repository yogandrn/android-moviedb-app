package id.my.andrianation.movie.data.model
data class Movie(
    val id: Int,
    val title: String,
    val posterPath: String?,
    val voteAverage: Double,
    val releaseDate: String,
)

data class MoviePage(val movies: List<Movie>, val page: Int, val totalPages: Int)
