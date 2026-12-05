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
import com.cloudtune.app.utils.App
import coil3.Coil
import coil3.request.ImageRequest

class SongsAdapter(
    private val songs: List<Song>,
    private val onSongClick: (Song) -> Unit,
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

        Coil.with(context)
            .load(song.imageUrl.ifEmpty { "https://via.placeholder.com/150" })
            .placeholder(R.drawable.ic_cover_placeholder)
            .into(b.ivArt)

        val isDown = downloader.isLocalFilePresent(song)
        b.btnDownload.setImageResource(
            if (isDown) R.drawable.ic_delete else R.drawable.ic_download
        )
        b.btnDownload.setOnClickListener {
            if (isDown) {
                downloader.delete(song)
                Toast.makeText(context, R.string.msg_removed, Toast.LENGTH_SHORT).show()
            } else {
                downloader.download(song, { progress ->
                    // progress updates could be shown; kept minimal
                }, { path ->
                    if (path != null) {
                        Toast.makeText(context, R.string.msg_downloaded, Toast.LENGTH_SHORT).show()
                        notifyItemChanged(position)
                    } else {
                        Toast.makeText(context, R.string.error_playback, Toast.LENGTH_SHORT).show()
                    }
                })
            }
        }

        b.root.setOnClickListener { onSongClick(song) }
    }

    override fun getItemCount(): Int = songs.size
}
