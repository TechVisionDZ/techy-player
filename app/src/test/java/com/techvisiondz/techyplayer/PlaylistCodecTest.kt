package com.techvisiondz.techyplayer

import com.techvisiondz.techyplayer.data.Playlist
import com.techvisiondz.techyplayer.data.PlaylistCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaylistCodecTest {

    @Test
    fun roundTrip_preservesNamesTracksAndOrder() {
        val playlists = listOf(
            Playlist(
                id = "playlist-1",
                name = "Morning mix",
                trackIds = listOf("1", "2", "3"),
                createdAtMs = 100L
            ),
            Playlist(
                id = "playlist-2",
                name = "Late night",
                trackIds = emptyList(),
                createdAtMs = 200L
            )
        )

        val decoded = PlaylistCodec.decode(PlaylistCodec.encode(playlists))

        assertEquals(playlists, decoded)
    }

    @Test
    fun roundTrip_escapesSeparatorsAndUnicode() {
        val playlist = Playlist(
            id = "id\twith\ttabs",
            name = "Rock, pop\nand \\ more",
            trackIds = listOf("10", "20,30", "40\\50"),
            createdAtMs = 42L
        )

        val decoded = PlaylistCodec.decode(PlaylistCodec.encode(listOf(playlist)))

        assertEquals(listOf(playlist), decoded)
    }

    @Test
    fun decode_returnsEmptyListForMissingOrBlankInput() {
        assertTrue(PlaylistCodec.decode(null).isEmpty())
        assertTrue(PlaylistCodec.decode("").isEmpty())
        assertTrue(PlaylistCodec.decode("   \n  ").isEmpty())
    }

    @Test
    fun decode_skipsMalformedRecords() {
        val encoded = PlaylistCodec.encode(
            listOf(
                Playlist("valid", "Valid playlist", listOf("1"), 1L)
            )
        )
        val malformed = "broken-record\n\n$encoded"

        val decoded = PlaylistCodec.decode(malformed)

        assertEquals(1, decoded.size)
        assertEquals("Valid playlist", decoded.first().name)
    }
}
