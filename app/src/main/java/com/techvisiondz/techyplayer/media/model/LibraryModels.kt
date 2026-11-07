package com.techvisiondz.techyplayer.media.model

import java.util.Locale

/** Sort orders offered by the All songs section of the library. */
enum class MusicSort {
    TITLE,
    ARTIST,
    ALBUM,
    DURATION,
    RECENTLY_ADDED
}

data class ArtistGroup(
    val name: String,
    val tracks: List<AudioTrack>
)

data class AlbumGroup(
    val name: String,
    val artist: String,
    val tracks: List<AudioTrack>
) {
    /** The first track with artwork is used as the album cover. */
    val artworkTrack: AudioTrack?
        get() = tracks.firstOrNull { it.albumArtUri != null } ?: tracks.firstOrNull()
}

data class FolderNode(
    val name: String,
    val path: String,
    val trackCount: Int,
    val subfolderCount: Int
)

data class FolderCrumb(
    val name: String,
    val path: String
)

/**
 * Pure helpers used by the music library. They are kept free of Android
 * dependencies so grouping, sorting and folder navigation can be unit tested.
 */
object LibraryOrganizer {

    private const val UNKNOWN_KEY = ""

    fun metadataKey(value: String?): String {
        val trimmed = value?.trim().orEmpty()
        return if (trimmed.isEmpty() ||
            trimmed.equals("Unknown", ignoreCase = true) ||
            trimmed.equals("<unknown>", ignoreCase = true)
        ) {
            UNKNOWN_KEY
        } else {
            trimmed
        }
    }

    fun filterTracks(tracks: List<AudioTrack>, query: String): List<AudioTrack> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return tracks
        return tracks.filter { track ->
            track.title.contains(trimmed, ignoreCase = true) ||
                track.artist.contains(trimmed, ignoreCase = true) ||
                track.album.contains(trimmed, ignoreCase = true) ||
                track.folderPath.orEmpty().contains(trimmed, ignoreCase = true)
        }
    }

    fun sortTracks(tracks: List<AudioTrack>, sort: MusicSort): List<AudioTrack> {
        val comparator: Comparator<AudioTrack> = when (sort) {
            MusicSort.TITLE -> compareBy(
                { metadataKey(it.title).lowercase(Locale.ROOT) },
                { metadataKey(it.artist).lowercase(Locale.ROOT) }
            )
            MusicSort.ARTIST -> compareBy(
                { metadataKey(it.artist).lowercase(Locale.ROOT) },
                { metadataKey(it.album).lowercase(Locale.ROOT) },
                { metadataKey(it.title).lowercase(Locale.ROOT) }
            )
            MusicSort.ALBUM -> compareBy(
                { metadataKey(it.album).lowercase(Locale.ROOT) },
                { metadataKey(it.artist).lowercase(Locale.ROOT) },
                { metadataKey(it.title).lowercase(Locale.ROOT) }
            )
            MusicSort.DURATION -> compareByDescending<AudioTrack> { it.durationMs }
                .thenBy { metadataKey(it.title).lowercase(Locale.ROOT) }
            MusicSort.RECENTLY_ADDED -> compareByDescending<AudioTrack> { it.dateAddedMs }
                .thenBy { metadataKey(it.title).lowercase(Locale.ROOT) }
        }
        return tracks.sortedWith(comparator)
    }

    fun groupByArtist(tracks: List<AudioTrack>): List<ArtistGroup> =
        tracks.groupBy { metadataKey(it.artist) }
            .map { (artist, artistTracks) ->
                ArtistGroup(name = artist, tracks = sortTracks(artistTracks, MusicSort.ALBUM))
            }
            .sortedWith(
                compareBy(
                    { it.name.isEmpty() },
                    { it.name.lowercase(Locale.ROOT) }
                )
            )

    fun albumKey(name: String?, artist: String?): String =
        metadataKey(name) + "\u0000" + metadataKey(artist)

    fun groupByAlbum(tracks: List<AudioTrack>): List<AlbumGroup> =
        tracks.groupBy { albumKey(it.album, it.artist) }
            .map { (_, albumTracks) ->
                val first = albumTracks.first()
                AlbumGroup(
                    name = metadataKey(first.album),
                    artist = metadataKey(first.artist),
                    tracks = sortTracks(albumTracks, MusicSort.TITLE)
                )
            }
            .sortedWith(
                compareBy(
                    { it.name.isEmpty() },
                    { it.name.lowercase(Locale.ROOT) },
                    { it.artist.lowercase(Locale.ROOT) }
                )
            )

    fun normalizeFolder(path: String?): String =
        path.orEmpty().trim().replace('\\', '/').trim('/')

    /** Immediate child folders of [currentPath], with recursive song counts. */
    fun folderNodes(tracks: List<AudioTrack>, currentPath: String): List<FolderNode> {
        val root = normalizeFolder(currentPath)
        val prefix = if (root.isEmpty()) "" else "$root/"
        val grouped = mutableMapOf<String, MutableList<AudioTrack>>()

        tracks.forEach { track ->
            val folder = normalizeFolder(track.folderPath)
            if (folder.isEmpty() || folder == root) return@forEach
            if (root.isNotEmpty() && !folder.startsWith(prefix)) return@forEach
            val remainder = if (root.isEmpty()) folder else folder.removePrefix(prefix)
            if (remainder.isEmpty()) return@forEach
            val segment = remainder.substringBefore('/')
            val nodePath = if (root.isEmpty()) segment else "$root/$segment"
            grouped.getOrPut(nodePath) { mutableListOf() }.add(track)
        }

        return grouped.map { (path, folderTracks) ->
            val segment = path.substringAfterLast('/')
            val subfolderCount = folderTracks.map { track ->
                val folder = normalizeFolder(track.folderPath)
                val remainder = if (root.isEmpty()) folder else folder.removePrefix(prefix)
                val rest = remainder.removePrefix(segment).trimStart('/')
                rest.substringBefore('/').takeIf { it.isNotEmpty() }
            }.filterNotNull().distinct().size
            FolderNode(
                name = segment,
                path = path,
                trackCount = folderTracks.size,
                subfolderCount = subfolderCount
            )
        }.sortedBy { it.name.lowercase(Locale.ROOT) }
    }

    /** Songs directly inside [currentPath]. */
    fun tracksInFolder(tracks: List<AudioTrack>, currentPath: String): List<AudioTrack> {
        val root = normalizeFolder(currentPath)
        return sortTracks(
            tracks.filter { normalizeFolder(it.folderPath) == root },
            MusicSort.TITLE
        )
    }

    /** All songs inside [currentPath] and its descendants. */
    fun allTracksInFolder(tracks: List<AudioTrack>, currentPath: String): List<AudioTrack> {
        val root = normalizeFolder(currentPath)
        if (root.isEmpty()) return sortTracks(tracks, MusicSort.TITLE)
        val prefix = "$root/"
        return sortTracks(
            tracks.filter {
                val folder = normalizeFolder(it.folderPath)
                folder == root || folder.startsWith(prefix)
            },
            MusicSort.TITLE
        )
    }

    fun breadcrumbs(currentPath: String): List<FolderCrumb> {
        val normalized = normalizeFolder(currentPath)
        if (normalized.isEmpty()) return emptyList()
        val segments = normalized.split('/')
        val crumbs = mutableListOf<FolderCrumb>()
        var path = ""
        segments.forEach { segment ->
            path = if (path.isEmpty()) segment else "$path/$segment"
            crumbs.add(FolderCrumb(name = segment, path = path))
        }
        return crumbs
    }

    fun parentFolder(currentPath: String): String {
        val normalized = normalizeFolder(currentPath)
        if (normalized.isEmpty()) return ""
        return normalized.substringBeforeLast('/', "")
    }
}
