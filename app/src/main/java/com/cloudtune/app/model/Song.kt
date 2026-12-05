package com.cloudtune.app.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Song(
    val id: String = "",
    val title: String = "",
    val artists: String = "",
    val album: String = "",
    val year: String = "",
    val language: String = "",
    val imageUrl: String = "",
    val albumId: String = "",
    val duration: String = "",
    val encryptedMediaUrl: String = "",
    val mediaPreviewUrl: String = "",
    val permaUrl: String = "",
    val isDownloaded: Boolean = false,
    val localPath: String = ""
) : Parcelable
