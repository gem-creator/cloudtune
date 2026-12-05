package com.cloudtune.app.network

import com.cloudtune.app.model.Song
import com.google.gson.annotations.SerializedName

data class JioSaavnSearchResponse(
    @SerializedName("total") val total: String = "",
    @SerializedName("start") val start: String = "",
    @SerializedName("results") val results: List<JioSaavnSong> = emptyList()
)

data class JioSaavnSong(
    @SerializedName("id") val id: String = "",
    @SerializedName("song") val title: String = "",
    @SerializedName("primary_artists") val artists: String = "",
    @SerializedName("album") val album: String = "",
    @SerializedName("year") val year: String = "",
    @SerializedName("language") val language: String = "",
    @SerializedName("image") val image: String = "",
    @SerializedName("albumid") val albumId: String = "",
    @SerializedName("duration") val duration: String = "",
    @SerializedName("encrypted_media_url") val encryptedMediaUrl: String = "",
    @SerializedName("media_preview_url") val mediaPreviewUrl: String = "",
    @SerializedName("perma_url") val permaUrl: String = "",
    @SerializedName("is_drm") val isDrm: Int = 0
) {
    fun toSong(): Song =
        Song(
            id = id,
            title = title,
            artists = artists.ifEmpty { "Unknown Artist" },
            album = album.ifEmpty { "Unknown Album" },
            year = year,
            language = language,
            imageUrl = image,
            albumId = albumId,
            duration = duration,
            encryptedMediaUrl = encryptedMediaUrl,
            mediaPreviewUrl = mediaPreviewUrl,
            permaUrl = permaUrl
        )
}
