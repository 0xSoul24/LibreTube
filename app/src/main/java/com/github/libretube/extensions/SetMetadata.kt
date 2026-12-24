package com.github.libretube.extensions

import android.media.MediaMetadata as PlatformMediaMetadata
import androidx.annotation.OptIn
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import com.github.libretube.api.JsonHelper
import com.github.libretube.api.obj.Streams
import com.github.libretube.constants.IntentData
import com.github.libretube.db.obj.DownloadChapter
import com.github.libretube.db.obj.DownloadWithItems

@OptIn(UnstableApi::class)
fun MediaItem.Builder.setMetadata(streams: Streams, videoId: String) = apply {
    // Avoid reaching the max parcelable size of 1MB for binder transactions.
    val clearedStreams = streams.copy(audioStreams = emptyList(), videoStreams = emptyList())
    val extras = buildBundle {
        put(PlatformMediaMetadata.METADATA_KEY_TITLE, streams.title)
        put(PlatformMediaMetadata.METADATA_KEY_ARTIST, streams.uploader)
        put(IntentData.videoId, videoId)
        // JSON-encode as work-around for https://github.com/androidx/media/issues/564
        put(IntentData.streams, JsonHelper.json.encodeToString(clearedStreams))
        put(IntentData.chapters, JsonHelper.json.encodeToString(streams.chapters))
    }
    setMediaMetadata(
        MediaMetadata.Builder()
            .setTitle(streams.title)
            .setArtist(streams.uploader)
            .setDurationMs(streams.duration.times(1000))
            .setArtworkUri(streams.thumbnailUrl.toUri())
            .setComposer(streams.uploaderUrl.orEmpty().toID())
            .setExtras(extras)
            // send a unique timestamp to notify that the metadata changed, even if playing the same video twice
            .setTrackNumber(System.currentTimeMillis().mod(Int.MAX_VALUE))
            .build()
    )
}

@OptIn(UnstableApi::class)
fun MediaItem.Builder.setMetadata(downloadWithItems: DownloadWithItems) = apply {
    val [download, downloadItems, downloadChapters] = downloadWithItems
    val chapters = downloadChapters.map(DownloadChapter::toChapterSegment)
    val streams = downloadWithItems.toStreams()

    val extras = buildBundle {
        put(PlatformMediaMetadata.METADATA_KEY_TITLE, download.title)
        put(PlatformMediaMetadata.METADATA_KEY_ARTIST, download.uploader)
        put(IntentData.videoId, download.videoId)
        put(IntentData.streams, JsonHelper.json.encodeToString(streams))
        put(IntentData.chapters, JsonHelper.json.encodeToString(chapters))
    }
    setMediaMetadata(
        MediaMetadata.Builder()
            .setTitle(download.title)
            .setArtist(download.uploader)
            .setDurationMs(download.duration?.times(1000))
            .setArtworkUri(download.thumbnailPath?.toAndroidUri())
            .setExtras(extras)
            // send a unique timestamp to notify that the metadata changed, even if playing the same video twice
            .setTrackNumber(System.currentTimeMillis().mod(Int.MAX_VALUE))
            .build()
    )
}
