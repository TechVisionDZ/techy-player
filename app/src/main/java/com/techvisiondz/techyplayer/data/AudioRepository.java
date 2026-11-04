package com.techvisiondz.techyplayer.data;

import android.Manifest;
import android.content.ContentUris;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import androidx.core.content.ContextCompat;
import com.techvisiondz.techyplayer.media.model.AudioTrack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AudioRepository {

    private static final Uri ALBUM_ART_BASE_URI =
            Uri.parse("content://media/external/audio/albumart");

    private final Context context;

    public AudioRepository(Context context) {
        this.context = context;
    }

    public List<AudioTrack> getAllTracks() {
        if (!hasReadPermission()) {
            return Collections.emptyList();
        }
        return queryAudioStore();
    }

    private boolean hasReadPermission() {
        String permission;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_AUDIO;
        } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        } else {
            return true;
        }
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED;
    }

    private List<AudioTrack> queryAudioStore() {
        List<AudioTrack> tracks = new ArrayList<>();
        String[] projection = {
                android.provider.MediaStore.Audio.Media._ID,
                android.provider.MediaStore.Audio.Media.TITLE,
                android.provider.MediaStore.Audio.Media.ARTIST,
                android.provider.MediaStore.Audio.Media.ALBUM,
                android.provider.MediaStore.Audio.Media.DURATION,
                android.provider.MediaStore.Audio.Media.DATE_ADDED,
                android.provider.MediaStore.Audio.Media.ALBUM_ID
        };

        Uri externalAudio = android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        try (Cursor cursor = context.getContentResolver().query(
                externalAudio,
                projection,
                null,
                null,
                android.provider.MediaStore.Audio.Media.DEFAULT_SORT_ORDER)) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    long id = cursor.getLong(0);
                    String title = cursor.isNull(1) ? "" : cursor.getString(1);
                    String artist = cursor.isNull(2) ? "" : cursor.getString(2);
                    String album = cursor.isNull(3) ? "" : cursor.getString(3);
                    long duration = cursor.isNull(4) ? 0 : cursor.getLong(4);
                    long dateAddedSeconds = cursor.isNull(5) ? 0 : cursor.getLong(5);
                    long albumId = cursor.isNull(6) ? 0 : cursor.getLong(6);
                    Uri contentUri = ContentUris.withAppendedId(
                            android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id);
                    Uri albumArtUri = buildAlbumArtUri(albumId);

                    tracks.add(new AudioTrack(
                            String.valueOf(id),
                            title,
                            artist,
                            album,
                            duration,
                            dateAddedSeconds * 1000L,
                            albumId,
                            contentUri,
                            albumArtUri
                    ));
                }
            }
        }
        return tracks;
    }

    /**
     * MediaStore exposes embedded audio artwork through the albumart content
     * provider. Using the album id is more reliable than appending an audio id
     * to the images collection.
     */
    private Uri buildAlbumArtUri(long albumId) {
        if (albumId <= 0L) return null;
        return ContentUris.withAppendedId(ALBUM_ART_BASE_URI, albumId);
    }

    public AudioTrack getTrackById(String id) {
        List<AudioTrack> all = getAllTracks();
        for (AudioTrack track : all) {
            if (track.id.equals(id)) {
                return track;
            }
        }
        return null;
    }

    public List<AudioTrack> searchTracks(String query) {
        if (query == null || query.isEmpty()) return getAllTracks();
        List<AudioTrack> all = getAllTracks();
        List<AudioTrack> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        for (AudioTrack track : all) {
            if (track.title.toLowerCase().contains(lowerQuery)
                    || track.artist.toLowerCase().contains(lowerQuery)
                    || track.album.toLowerCase().contains(lowerQuery)) {
                results.add(track);
            }
        }
        return results;
    }
}
