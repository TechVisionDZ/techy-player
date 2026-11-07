package com.techvisiondz.techyplayer.media.model;

import android.net.Uri;

/** Simple model representing a local audio track. */
public class AudioTrack {

    public final String id;
    public final String title;
    public final String artist;
    public final String album;
    public final long durationMs;
    public final long dateAddedMs;
    public final long albumId;
    public final Uri contentUri;
    public final Uri albumArtUri;
    /** Device folder that contains the track, relative to shared storage when available. */
    public final String folderPath;

    public AudioTrack(
            String id,
            String title,
            String artist,
            String album,
            long durationMs,
            Uri contentUri,
            Uri albumArtUri
    ) {
        this(id, title, artist, album, durationMs, 0L, 0L, contentUri, albumArtUri, null);
    }

    public AudioTrack(
            String id,
            String title,
            String artist,
            String album,
            long durationMs,
            long dateAddedMs,
            long albumId,
            Uri contentUri,
            Uri albumArtUri
    ) {
        this(id, title, artist, album, durationMs, dateAddedMs, albumId,
                contentUri, albumArtUri, null);
    }

    public AudioTrack(
            String id,
            String title,
            String artist,
            String album,
            long durationMs,
            long dateAddedMs,
            long albumId,
            Uri contentUri,
            Uri albumArtUri,
            String folderPath
    ) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.durationMs = durationMs;
        this.dateAddedMs = dateAddedMs;
        this.albumId = albumId;
        this.contentUri = contentUri;
        this.albumArtUri = albumArtUri;
        this.folderPath = folderPath;
    }
}
