package id.my.andrianation.movie.ui.common

object ImageUrl {
    private const val BASE = "https://image.tmdb.org/t/p/"
    fun posterGrid(path: String?) = build("w342", path)
    fun posterDetail(path: String?) = build("w500", path)
    fun backdrop(path: String?) = build("w780", path)
    fun logo(path: String?) = build("w185", path)
    fun collectionPoster(path: String?) = build("w185", path)
    private fun build(size: String, path: String?) = path?.let { "$BASE$size$it" }
}