package id.my.andrianation.movie.ui.detail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import id.my.andrianation.movie.data.model.Video
import id.my.andrianation.movie.databinding.ItemVideoBinding

class VideoAdapter(private val onSelect: (Video) -> Unit) : RecyclerView.Adapter<VideoAdapter.Holder>() {
    private var items = emptyList<Video>()
    private var selectedKey: String? = null

    fun submit(list: List<Video>, selected: Video) { items = list; selectedKey = selected.key; notifyDataSetChanged() }

    override fun getItemCount() = items.size
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemVideoBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(items[position])

    inner class Holder(private val b: ItemVideoBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(v: Video) {
            b.root.text = v.name
            b.root.isSelected = v.key == selectedKey
            b.root.setOnClickListener { selectedKey = v.key; notifyDataSetChanged(); onSelect(v) }
        }
    }
}