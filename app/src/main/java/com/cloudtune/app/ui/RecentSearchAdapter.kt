package com.cloudtune.app.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cloudtune.app.databinding.ItemRecentSearchBinding

class RecentSearchAdapter(
    private val queries: MutableList<String>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<RecentSearchAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemRecentSearchBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRecentSearchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val query = queries[position]
        holder.binding.tvQuery.text = query
        holder.binding.root.setOnClickListener { onClick(query) }
        holder.binding.btnRemove.setOnClickListener {
            queries.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, queries.size)
        }
    }

    override fun getItemCount(): Int = queries.size
}
