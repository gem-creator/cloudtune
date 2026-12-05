package com.cloudtune.app.model

import android.os.Parcel
import android.os.Parcelable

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
) : Parcelable {

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeString(title)
        parcel.writeString(artists)
        parcel.writeString(album)
        parcel.writeString(year)
        parcel.writeString(language)
        parcel.writeString(imageUrl)
        parcel.writeString(albumId)
        parcel.writeString(duration)
        parcel.writeString(encryptedMediaUrl)
        parcel.writeString(mediaPreviewUrl)
        parcel.writeString(permaUrl)
        parcel.writeByte(if (isDownloaded) 1 else 0)
        parcel.writeString(localPath)
    }

    override fun describeContents(): Int = 0

    companion object {
        @JvmField
        val CREATOR: Parcelable.Creator<Song> = object : Parcelable.Creator<Song> {
            override fun createFromParcel(parcel: Parcel): Song {
                return Song(
                    id = parcel.readString() ?: "",
                    title = parcel.readString() ?: "",
                    artists = parcel.readString() ?: "",
                    album = parcel.readString() ?: "",
                    year = parcel.readString() ?: "",
                    language = parcel.readString() ?: "",
                    imageUrl = parcel.readString() ?: "",
                    albumId = parcel.readString() ?: "",
                    duration = parcel.readString() ?: "",
                    encryptedMediaUrl = parcel.readString() ?: "",
                    mediaPreviewUrl = parcel.readString() ?: "",
                    permaUrl = parcel.readString() ?: "",
                    isDownloaded = parcel.readByte().toInt() != 0,
                    localPath = parcel.readString() ?: ""
                )
            }

            override fun newArray(size: Int): Array<Song?> = arrayOfNulls(size)
        }
    }
}
