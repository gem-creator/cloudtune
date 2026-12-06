package com.cloudtune.app.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.cloudtune.app.R
import com.cloudtune.app.databinding.ItemSongListBinding
import com.cloudtune.app.model.Song
import com.cloudtune.app.player.DownloadManager
import com.cloudtune.app.player.PlayerManager
import com.cloudtune.app.utils.ImageLoader

class SongsAdapter(
    private val songs: List<Song>,
    private val onSongClick: (Int, Song) -> Unit,
    private val context: Context
) : RecyclerView.Adapter<SongsAdapter.ViewHolder>() {

    private val player = PlayerManager.get(context)
    private val downloader = DownloadManager(context)

    class ViewHolder(val binding: ItemSongListBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSongListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val song = songs[position]
        val b = holder.binding
        b.tvTitle.text = song.title
        b.tvSubtitle.text = "${song.artists} • ${song.album}"
        ImageLoader.load(song.imageUrl, b.ivArt, R.drawable.ic_cover_placeholder)

        val alreadyDownloaded = downloader.isLocalFilePresent(song)
        b.btnDownload.setImageResource(
            if (alreadyDownloaded) R.drawable.ic_delete else R.drawable.ic_download
        )
        b.btnDownload.setOnClickListener {
            if (downloader.isLocalFilePresent(song)) {
                downloader.delete(song)
                Toast.makeText(context, R.string.msg_removed, Toast.LENGTH_SHORT).show()
            } else {
                downloader.download(song, { }, { path ->
                    if (path != null) {
                        Toast.makeText(context, R.string.msg_downloaded, Toast.LENGTH_SHORT).show()
                        notifyItemChanged(position)
                    } else {
                        Toast.makeText(context, R.string.error_playback, Toast.LENGTH_SHORT).show()
                    }
                })
            }
        }

        b.root.setOnClickListener { onSongClick(position, song) }
    }

    override fun getItemCount(): Int = songs.size
}
