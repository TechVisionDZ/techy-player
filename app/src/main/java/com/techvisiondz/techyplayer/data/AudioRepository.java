package com.techvisiondz.techyplayer.data;

import android.Manifest;
import android.content.ContentUris;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import androidx.core.content.ContextCompat;
import com.techvisiondz.techyplayer.media.model.AudioTrack;
import java.io.File;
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_AUDIO;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        } else {
            return true;
        }
        return ContextCompat.checkSelfPermission(context, permission)
                == PackageManager.PERMISSION_GRANTED;
    }

    private List<AudioTrack> queryAudioStore() {
        List<AudioTrack> tracks = new ArrayList<>();

        List<String> columns = new ArrayList<>();
        columns.add(MediaStore.Audio.Media._ID);
        columns.add(MediaStore.Audio.Media.TITLE);
        columns.add(MediaStore.Audio.Media.ARTIST);
        columns.add(MediaStore.Audio.Media.ALBUM);
        columns.add(MediaStore.Audio.Media.DURATION);
        columns.add(MediaStore.Audio.Media.DATE_ADDED);
        columns.add(MediaStore.Audio.Media.ALBUM_ID);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            columns.add(MediaStore.Audio.Media.RELATIVE_PATH);
        } else {
            // DATA is deprecated on modern Android but remains the only way to
            // resolve a folder on pre-scoped-storage devices.
            //noinspection deprecation
            columns.add(MediaStore.Audio.Media.DATA);
        }

        Uri externalAudio = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        try (Cursor cursor = context.getContentResolver().query(
                externalAudio,
                columns.toArray(new String[0]),
                null,
                null,
                MediaStore.Audio.Media.DEFAULT_SORT_ORDER)) {
            if (cursor != null) {
                int idIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
                int titleIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE);
                int artistIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST);
                int albumIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM);
                int durationIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION);
                int dateAddedIndex =
                        cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED);
                int albumIdIndex = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID);
                int folderIndex = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                        ? cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.RELATIVE_PATH)
                        : cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);

                while (cursor.moveToNext()) {
                    long id = cursor.getLong(idIndex);
                    String title = cursor.isNull(titleIndex) ? "" : cursor.getString(titleIndex);
                    String artist = cursor.isNull(artistIndex) ? "" : cursor.getString(artistIndex);
                    String album = cursor.isNull(albumIndex) ? "" : cursor.getString(albumIndex);
                    long duration = cursor.isNull(durationIndex) ? 0 : cursor.getLong(durationIndex);
                    long dateAddedSeconds =
                            cursor.isNull(dateAddedIndex) ? 0 : cursor.getLong(dateAddedIndex);
                    long albumId = cursor.isNull(albumIdIndex) ? 0 : cursor.getLong(albumIdIndex);
                    String rawFolder =
                            cursor.isNull(folderIndex) ? null : cursor.getString(folderIndex);

                    Uri contentUri = ContentUris.withAppendedId(
                            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id);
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
                            albumArtUri,
                            normalizeFolderPath(rawFolder)
                    ));
                }
            }
        }
        return tracks;
    }

    /**
     * MediaStore returns relative paths with a trailing slash on Android 10+,
     * and absolute paths through DATA on older devices. Both are normalized to
     * a slash-separated path relative to shared storage so the folder browser
     * shows meaningful names instead of storage prefixes.
     */
    static String normalizeFolderPath(String rawPath) {
        if (rawPath == null) return null;
        String path = rawPath.trim().replace('\\', '/');
        if (path.isEmpty()) return null;

        if (path.startsWith("/")) {
            // On pre-Q devices DATA is the full file path, so drop the file
            // name before resolving the containing folder.
            int lastSlash = path.lastIndexOf('/');
            if (lastSlash > 0) {
                path = path.substring(0, lastSlash);
            }

            List<String> roots = new ArrayList<>();
            File external = Environment.getExternalStorageDirectory();
            if (external != null) {
                roots.add(external.getAbsolutePath().replace('\\', '/'));
            }
            roots.add("/storage/emulated/0");
            roots.add("/sdcard");
            boolean stripped = false;
            for (String root : roots) {
                if (path.equals(root)) {
                    path = "";
                    stripped = true;
                    break;
                }
                if (path.startsWith(root + "/")) {
                    path = path.substring(root.length() + 1);
                    stripped = true;
                    break;
                }
            }
            // A path that is still absolute cannot be expressed relative to
            // shared storage; keep only the final folder segment.
            if (!stripped && path.startsWith("/")) {
                path = path.substring(path.lastIndexOf('/') + 1);
            }
        }

        while (path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return path.isEmpty() ? null : path;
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
