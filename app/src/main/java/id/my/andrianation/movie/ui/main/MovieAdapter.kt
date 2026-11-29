package id.my.andrianation.movie.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import id.my.andrianation.movie.R
import id.my.andrianation.movie.data.model.Movie
import id.my.andrianation.movie.databinding.ItemFooterBinding
import id.my.andrianation.movie.databinding.ItemMovieBinding
import id.my.andrianation.movie.ui.common.ImageUrl
import id.my.andrianation.movie.ui.common.loadImage
import id.my.andrianation.movie.utils.ErrorType
import id.my.andrianation.movie.utils.formatRating
import id.my.andrianation.movie.utils.message
import id.my.andrianation.movie.utils.releaseYear

private const val TYPE_MOVIE = 0
private const val TYPE_FOOTER = 1
private const val LOAD_MORE_THRESHOLD = 6

sealed interface Row {
    data class Item(val movie: Movie) : Row
    data class Footer(val loading: Boolean, val error: ErrorType?) : Row
}

fun MainUiState.Success.toRows(): List<Row> {
    val items = movies.map { Row.Item(it) }
    return if (!isSearching && (isLoadingMore || loadMoreError != null)) items + Row.Footer(isLoadingMore, loadMoreError) else items
}

fun shouldLoadMore(lastVisible: Int, itemCount: Int) = lastVisible >= itemCount - LOAD_MORE_THRESHOLD

private object Diff : DiffUtil.ItemCallback<Row>() {
    override fun areItemsTheSame(a: Row, b: Row) =
        (a is Row.Item && b is Row.Item && a.movie.id == b.movie.id) || (a is Row.Footer && b is Row.Footer)
    override fun areContentsTheSame(a: Row, b: Row) = a == b
}

class MovieAdapter(
    private val onClick: (Movie, View) -> Unit,
    private val onRetry: () -> Unit,
) : ListAdapter<Row, RecyclerView.ViewHolder>(Diff) {
    private var lastAnimated = -1

    fun isFooter(position: Int) = getItem(position) is Row.Footer

    override fun getItemViewType(position: Int) = if (isFooter(position)) TYPE_FOOTER else TYPE_MOVIE

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_FOOTER) FooterHolder(ItemFooterBinding.inflate(inflater, parent, false))
        else MovieHolder(ItemMovieBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = getItem(position)) {
            is Row.Item -> { (holder as MovieHolder).bind(row.movie); animateIn(holder.itemView, position) }
            is Row.Footer -> (holder as FooterHolder).bind(row)
        }
    }

    private fun animateIn(view: View, position: Int) {
        view.animate().cancel()
        if (position <= lastAnimated) { view.alpha = 1f; view.translationY = 0f; return }
        lastAnimated = position
        view.alpha = 0f
        view.translationY = view.resources.getDimension(R.dimen.space_16)
        view.animate().alpha(1f).translationY(0f).setDuration(250)
            .setInterpolator(AnimationUtils.loadInterpolator(view.context, android.R.interpolator.fast_out_slow_in))
            .start()
    }

    private inner class MovieHolder(private val b: ItemMovieBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(movie: Movie) {
            b.title.text = movie.title
            val year = releaseYear(movie.releaseDate)
            b.year.text = year
            b.year.isVisible = year.isNotEmpty()
            b.badge.text = b.root.context.getString(R.string.rating_badge, formatRating(movie.voteAverage))
            b.poster.transitionName = "poster_${movie.id}"
            b.poster.contentDescription = movie.title
            b.poster.loadImage(ImageUrl.posterGrid(movie.posterPath))
            b.root.setOnClickListener { onClick(movie, b.poster) }
        }
    }

    private inner class FooterHolder(private val b: ItemFooterBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(row: Row.Footer) {
            b.progress.isVisible = row.loading
            b.message.isVisible = row.error != null
            b.retry.isVisible = row.error != null
            row.error?.let { b.message.text = it.message(b.root.context) }
            b.retry.setOnClickListener { onRetry() }
        }
    }
}