package com.techvisiondz.techyplayer.data

/**
 * Encodes playlists into a compact, line-based string so they can be persisted
 * in SharedPreferences without adding a serialization dependency.
 *
 * Format: one playlist per line, fields separated by tabs:
 * `id \t createdAt \t name \t trackId,trackId,...`
 *
 * User-visible names and track ids are escaped so tabs, newlines, commas and
 * backslashes can never corrupt the record. The codec is pure Kotlin and is
 * covered by unit tests.
 */
object PlaylistCodec {

    private const val RECORD_SEPARATOR = '\n'
    private const val FIELD_SEPARATOR = '\t'
    private const val TRACK_SEPARATOR = ','
    private const val ESCAPE = '\\'

    fun encode(playlists: List<Playlist>): String =
        playlists.joinToString(RECORD_SEPARATOR.toString()) { playlist ->
            listOf(
                escape(playlist.id),
                playlist.createdAtMs.toString(),
                escape(playlist.name),
                playlist.trackIds.joinToString(TRACK_SEPARATOR.toString()) { escape(it) }
            ).joinToString(FIELD_SEPARATOR.toString())
        }

    fun decode(raw: String?): List<Playlist> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(RECORD_SEPARATOR)
            .filter { it.isNotBlank() }
            .mapNotNull { record ->
                val fields = record.split(FIELD_SEPARATOR)
                if (fields.size < 4) return@mapNotNull null

                val id = unescape(fields[0])
                val createdAt = fields[1].toLongOrNull() ?: 0L
                val name = unescape(fields[2])
                if (id.isBlank() || name.isBlank()) return@mapNotNull null

                val trackIds = fields[3]
                    .split(TRACK_SEPARATOR)
                    .filter { it.isNotEmpty() }
                    .map(::unescape)
                    .filter { it.isNotBlank() }

                Playlist(
                    id = id,
                    name = name,
                    trackIds = trackIds,
                    createdAtMs = createdAt
                )
            }
    }

    private fun escape(value: String): String {
        val builder = StringBuilder(value.length)
        value.forEach { character ->
            when (character) {
                ESCAPE -> builder.append(ESCAPE).append(ESCAPE)
                FIELD_SEPARATOR -> builder.append(ESCAPE).append('t')
                RECORD_SEPARATOR -> builder.append(ESCAPE).append('n')
                TRACK_SEPARATOR -> builder.append(ESCAPE).append('c')
                else -> builder.append(character)
            }
        }
        return builder.toString()
    }

    private fun unescape(value: String): String {
        val builder = StringBuilder(value.length)
        var index = 0
        while (index < value.length) {
            val character = value[index]
            if (character == ESCAPE && index + 1 < value.length) {
                when (val next = value[index + 1]) {
                    ESCAPE -> builder.append(ESCAPE)
                    't' -> builder.append(FIELD_SEPARATOR)
                    'n' -> builder.append(RECORD_SEPARATOR)
                    'c' -> builder.append(TRACK_SEPARATOR)
                    else -> builder.append(next)
                }
                index += 2
            } else {
                builder.append(character)
                index++
            }
        }
        return builder.toString()
    }
}
