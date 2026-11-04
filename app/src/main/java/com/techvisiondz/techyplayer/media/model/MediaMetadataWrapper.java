package com.techvisiondz.techyplayer.media.model;

import android.net.Uri;
import androidx.annotation.OptIn;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.MediaMetadata.Builder;
import androidx.media3.common.util.UnstableApi;

@OptIn(markerClass = UnstableApi.class)
public class MediaMetadataWrapper {

    public final String title;
    public final String artist;
    public final String album;
    public final long durationMs;
    public final Uri albumArtUri;

    public MediaMetadataWrapper(String title, String artist, String album, long durationMs, Uri albumArtUri) {
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.durationMs = durationMs;
        this.albumArtUri = albumArtUri;
    }

    public static MediaMetadataWrapper from(MediaMetadata metadata) {
        if (metadata == null) return null;
        return new MediaMetadataWrapper(
                String.valueOf(metadata.title),
                String.valueOf(metadata.artist),
                String.valueOf(metadata.albumTitle),
                metadata.durationMs,
                metadata.artworkUri
        );
    }
}