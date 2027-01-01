package com.huzaifa.newsrewards

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.huzaifa.newsrewards.databinding.ItemStoryBinding

class StoryAdapter(
    private val items: List<Story>,
    private val onTap: (Story) -> Unit
) : RecyclerView.Adapter<StoryAdapter.VH>() {

    inner class VH(private val b: ItemStoryBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(s: Story) {
            b.tvMeta.text = "${s.category} · ${s.city} · ${s.readTime}"
            b.tvTitle.text = s.title
            b.tvSummary.text = s.summary
            b.tvAuthor.text = "By ${s.author}"
            b.root.setOnClickListener { onTap(s) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemStoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])

    override fun getItemCount() = items.size
}
