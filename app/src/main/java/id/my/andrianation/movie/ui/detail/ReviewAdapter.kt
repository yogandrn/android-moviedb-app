package id.my.andrianation.movie.ui.detail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import id.my.andrianation.movie.R
import id.my.andrianation.movie.data.model.Review
import id.my.andrianation.movie.databinding.ItemReviewBinding
import id.my.andrianation.movie.utils.formatDate
import id.my.andrianation.movie.utils.formatRating

private const val COLLAPSED_LINES = 6

fun List<Review>.newestFirst(): List<Review> = sortedByDescending { it.createdAt }

class ReviewAdapter : RecyclerView.Adapter<ReviewAdapter.Holder>() {
    private var items = emptyList<Review>()
    private val expanded = mutableSetOf<String>()

    fun submit(list: List<Review>) { items = list; notifyDataSetChanged() }

    override fun getItemCount() = items.size
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemReviewBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(items[position])

    inner class Holder(private val b: ItemReviewBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(r: Review) {
            val isExpanded = r.id in expanded
            b.avatar.text = r.author.take(1).uppercase()
            b.author.text = r.author
            b.rating.isVisible = r.rating != null
            r.rating?.let { b.rating.text = b.root.context.getString(R.string.rating_badge, formatRating(it)) }
            b.date.text = formatDate(r.createdAt.take(10))
            b.content.text = r.content
            b.content.maxLines = if (isExpanded) Int.MAX_VALUE else COLLAPSED_LINES
            b.toggle.setText(if (isExpanded) R.string.show_less else R.string.read_more)
            b.toggle.isVisible = isExpanded
            b.content.post {
                val l = b.content.layout
                if (!isExpanded && l != null && l.lineCount > 0 && l.getEllipsisCount(l.lineCount - 1) > 0) b.toggle.isVisible = true
            }
            b.toggle.setOnClickListener {
                if (!expanded.remove(r.id)) expanded.add(r.id)
                notifyItemChanged(bindingAdapterPosition)
            }
        }
    }
}