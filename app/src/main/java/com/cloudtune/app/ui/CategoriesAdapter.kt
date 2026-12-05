package com.cloudtune.app.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.cloudtune.app.R
import com.cloudtune.app.databinding.ItemCategoryBinding

class CategoriesAdapter(
    private val categories: List<String>,
    private val onClick: (String) -> Unit,
    private val context: Context
) : RecyclerView.Adapter<CategoriesAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemCategoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val name = categories[position]
        val b = holder.binding
        b.tvName.text = name
        b.root.setOnClickListener { onClick(name) }
    }

    override fun getItemCount(): Int = categories.size
}
