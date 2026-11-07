package com.techvisiondz.techyplayer

import com.techvisiondz.techyplayer.media.model.AudioTrack
import com.techvisiondz.techyplayer.media.model.LibraryOrganizer
import com.techvisiondz.techyplayer.media.model.MusicSort
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryOrganizerTest {

    private fun track(
        id: String,
        title: String,
        artist: String = "Artist",
        album: String = "Album",
        durationMs: Long = 1_000L,
        dateAddedMs: Long = 0L,
        folderPath: String? = null
    ) = AudioTrack(
        id,
        title,
        artist,
        album,
        durationMs,
        dateAddedMs,
        0L,
        null,
        null,
        folderPath
    )

    @Test
    fun sortTracks_byTitleIsCaseInsensitive() {
        val tracks = listOf(
            track("1", "beta"),
            track("2", "Alpha"),
            track("3", "gamma")
        )
        val sorted = LibraryOrganizer.sortTracks(tracks, MusicSort.TITLE)
        assertEquals(listOf("Alpha", "beta", "gamma"), sorted.map { it.title })
    }

    @Test
    fun sortTracks_byArtistThenAlbumThenTitle() {
        val tracks = listOf(
            track("1", "Song B", artist = "Zed", album = "A"),
            track("2", "Song A", artist = "Amy", album = "B"),
            track("3", "Song C", artist = "Amy", album = "A")
        )
        val sorted = LibraryOrganizer.sortTracks(tracks, MusicSort.ARTIST)
        assertEquals(listOf("Song C", "Song A", "Song B"), sorted.map { it.title })
    }

    @Test
    fun sortTracks_byDurationIsDescending() {
        val tracks = listOf(
            track("1", "Short", durationMs = 1_000L),
            track("2", "Long", durationMs = 9_000L),
            track("3", "Medium", durationMs = 5_000L)
        )
        val sorted = LibraryOrganizer.sortTracks(tracks, MusicSort.DURATION)
        assertEquals(listOf("Long", "Medium", "Short"), sorted.map { it.title })
    }

    @Test
    fun sortTracks_byRecentlyAddedIsDescending() {
        val tracks = listOf(
            track("1", "Old", dateAddedMs = 100L),
            track("2", "New", dateAddedMs = 300L),
            track("3", "Middle", dateAddedMs = 200L)
        )
        val sorted = LibraryOrganizer.sortTracks(tracks, MusicSort.RECENTLY_ADDED)
        assertEquals(listOf("New", "Middle", "Old"), sorted.map { it.title })
    }

    @Test
    fun filterTracks_matchesTitleArtistAlbumAndFolder() {
        val tracks = listOf(
            track("1", "Night Drive", artist = "Nova", album = "Neon"),
            track("2", "Morning", artist = "Sun", album = "Day", folderPath = "Music/Chill")
        )
        assertEquals(1, LibraryOrganizer.filterTracks(tracks, "night").size)
        assertEquals(1, LibraryOrganizer.filterTracks(tracks, "nova").size)
        assertEquals(1, LibraryOrganizer.filterTracks(tracks, "day").size)
        assertEquals(1, LibraryOrganizer.filterTracks(tracks, "chill").size)
        assertEquals(2, LibraryOrganizer.filterTracks(tracks, "  ").size)
    }

    @Test
    fun groupByArtist_placesUnknownArtistLastAndSortsAlbums() {
        val tracks = listOf(
            track("1", "A", artist = "Zed", album = "Two"),
            track("2", "B", artist = "Zed", album = "One"),
            track("3", "C", artist = "")
        )
        val groups = LibraryOrganizer.groupByArtist(tracks)
        assertEquals(listOf("Zed", ""), groups.map { it.name })
        assertEquals(listOf("B", "A"), groups[0].tracks.map { it.title })
    }

    @Test
    fun groupByAlbum_separatesAlbumsWithTheSameNameByArtist() {
        val tracks = listOf(
            track("1", "A", artist = "One", album = "Greatest"),
            track("2", "B", artist = "Two", album = "Greatest")
        )
        val groups = LibraryOrganizer.groupByAlbum(tracks)
        assertEquals(2, groups.size)
        assertEquals(setOf("One", "Two"), groups.map { it.artist }.toSet())
    }

    @Test
    fun folderNodes_returnsImmediateChildrenWithCounts() {
        val tracks = listOf(
            track("1", "A", folderPath = "Music/Rock/Classic"),
            track("2", "B", folderPath = "Music/Rock/Classic"),
            track("3", "C", folderPath = "Music/Jazz"),
            track("4", "D", folderPath = "Other")
        )
        val nodes = LibraryOrganizer.folderNodes(tracks, "")
        assertEquals(listOf("Music", "Other"), nodes.map { it.name })
        val music = nodes.first { it.name == "Music" }
        assertEquals(3, music.trackCount)
        assertEquals(2, music.subfolderCount)
    }

    @Test
    fun tracksInFolder_onlyReturnsDirectChildren() {
        val tracks = listOf(
            track("1", "Direct", folderPath = "Music/Rock"),
            track("2", "Nested", folderPath = "Music/Rock/Live")
        )
        val direct = LibraryOrganizer.tracksInFolder(tracks, "Music/Rock")
        assertEquals(listOf("Direct"), direct.map { it.title })
    }

    @Test
    fun allTracksInFolder_includesDescendants() {
        val tracks = listOf(
            track("1", "Direct", folderPath = "Music/Rock"),
            track("2", "Nested", folderPath = "Music/Rock/Live"),
            track("3", "Elsewhere", folderPath = "Music/Jazz")
        )
        val all = LibraryOrganizer.allTracksInFolder(tracks, "Music/Rock")
        assertEquals(listOf("Direct", "Nested"), all.map { it.title })
    }

    @Test
    fun breadcrumbsAndParentFolder_walkTheHierarchy() {
        assertEquals(
            listOf("Music", "Rock", "Live"),
            LibraryOrganizer.breadcrumbs("Music/Rock/Live").map { it.name }
        )
        assertEquals("Music/Rock", LibraryOrganizer.parentFolder("Music/Rock/Live"))
        assertEquals("", LibraryOrganizer.parentFolder("Music"))
        assertEquals("", LibraryOrganizer.parentFolder(""))
    }

    @Test
    fun normalizeFolder_handlesSlashesAndWhitespace() {
        assertEquals("Music/Rock", LibraryOrganizer.normalizeFolder(" /Music\\Rock/ "))
        assertEquals("", LibraryOrganizer.normalizeFolder(null))
    }

    @Test
    fun metadataKey_treatsPlatformSentinelsAsUnknown() {
        assertEquals("", LibraryOrganizer.metadataKey(null))
        assertEquals("", LibraryOrganizer.metadataKey("   "))
        assertEquals("", LibraryOrganizer.metadataKey("Unknown"))
        assertEquals("", LibraryOrganizer.metadataKey("<unknown>"))
        assertEquals("Real", LibraryOrganizer.metadataKey(" Real "))
    }

    @Test
    fun sortTracks_handlesUnknownMetadataDeterministically() {
        val tracks = listOf(
            track("1", "B", artist = "Unknown"),
            track("2", "A", artist = "Unknown"),
            track("3", "C", artist = "Zed")
        )
        val sorted = LibraryOrganizer.sortTracks(tracks, MusicSort.ARTIST)
        assertTrue(sorted.map { it.title }.indexOf("A") < sorted.map { it.title }.indexOf("B"))
        assertEquals("C", sorted.last().title)
    }
}
