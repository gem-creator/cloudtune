package com.cloudtune.app.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cloudtune.app.R
import com.cloudtune.app.databinding.ItemSongCardBinding
import com.cloudtune.app.model.Song
import com.cloudtune.app.player.PlayerManager
import com.cloudtune.app.utils.ImageLoader

class SongsCardAdapter(
    private val songs: List<Song>,
    private val onSongClick: (Int, Song) -> Unit,
    private val context: Context
) : RecyclerView.Adapter<SongsCardAdapter.ViewHolder>() {

    private val player = PlayerManager.get(context)

    class ViewHolder(val binding: ItemSongCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSongCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val song = songs[position]
        val b = holder.binding
        b.tvTitle.text = song.title
        val mins = song.duration.toLongOrNull() ?: 0L
        b.tvSubtitle.text = "${song.artists} • ${mins / 60}:${String.format("%02d", mins % 60)}"
        ImageLoader.load(song.imageUrl, b.ivArt, R.drawable.ic_cover_placeholder)

        b.root.setOnClickListener { onSongClick(position, song) }
        b.btnCardPlay.setOnClickListener { onSongClick(position, song) }
    }

    override fun getItemCount(): Int = songs.size
}
