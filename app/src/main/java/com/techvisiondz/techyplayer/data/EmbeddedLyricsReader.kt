package com.techvisiondz.techyplayer.data

import android.content.Context
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.nio.charset.Charset

/**
 * Reads lyrics embedded in common audio container tags without pulling in a
 * tagging dependency:
 *
 * - ID3v2.2/2.3/2.4 USLT (and TXXX descriptions containing "LYRIC")
 * - FLAC/OGG Vorbis comments (LYRICS, UNSYNCEDLYRICS, SYNCEDLYRICS)
 * - MP4/M4A ©lyr atoms
 *
 * The tag is decoded with the encoding declared by the container. LRC
 * timestamps inside the text are parsed later by [LyricsParser].
 */
object EmbeddedLyricsReader {

    private const val MAX_TAG_BYTES = 12 * 1024 * 1024

    fun read(context: Context, uri: Uri?): String? {
        if (uri == null) return null
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                parse(readCapped(stream))
            }
        }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    private fun readCapped(stream: InputStream): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(64 * 1024)
        var total = 0
        while (total < MAX_TAG_BYTES) {
            val read = stream.read(buffer)
            if (read <= 0) break
            val allowed = minOf(read, MAX_TAG_BYTES - total)
            output.write(buffer, 0, allowed)
            total += allowed
        }
        return output.toByteArray()
    }

    private fun parse(bytes: ByteArray): String? {
        if (bytes.size < 10) return null
        return when {
            bytes.ascii(0, 3) == "ID3" -> parseId3(bytes)
            bytes.ascii(0, 4) == "fLaC" -> parseFlac(bytes)
            else -> parseMp4(bytes)
        }
    }

    private fun parseId3(bytes: ByteArray): String? {
        if (bytes.size < 10) return null
        val major = bytes[3].toInt() and 0xFF
        if (major !in 2..4) return null
        val flags = bytes[5].toInt() and 0xFF
        val tagSize = syncSafeInt(bytes, 6, 4)
        val tagEnd = minOf(bytes.size, 10 + tagSize)

        var position = 10
        if (flags and 0x40 != 0) {
            position += if (major == 4) syncSafeInt(bytes, position, 4) else 4
        }

        while (position < tagEnd) {
            if (major == 2) {
                if (position + 6 > tagEnd) break
                val id = bytes.ascii(position, 3)
                if (!isValidFrameId(id)) break
                val frameSize = beInt(bytes, position + 3, 3)
                val dataStart = position + 6
                val dataEnd = minOf(tagEnd, dataStart + frameSize)
                if (id == "ULT") {
                    decodeUslt(bytes, dataStart, dataEnd)?.let { return it }
                }
                position = dataEnd
            } else {
                if (position + 10 > tagEnd) break
                val id = bytes.ascii(position, 4)
                if (!isValidFrameId(id)) break
                val rawSize = beInt(bytes, position + 4, 4)
                val syncSize = syncSafeInt(bytes, position + 4, 4)
                val frameSize = if (major == 4) {
                    if (syncSize in 0..(tagEnd - position - 10)) syncSize else rawSize
                } else {
                    rawSize
                }
                if (frameSize < 0) break
                val dataStart = position + 10
                val dataEnd = minOf(tagEnd, dataStart + frameSize)
                when (id) {
                    "USLT" -> decodeUslt(bytes, dataStart, dataEnd)?.let { return it }
                    "TXXX" -> decodeTxxx(bytes, dataStart, dataEnd)?.let { return it }
                }
                position = dataEnd
            }
        }
        return null
    }

    private fun decodeUslt(bytes: ByteArray, start: Int, end: Int): String? {
        if (end - start < 4) return null
        val encoding = bytes[start].toInt() and 0xFF
        var position = start + 4 // encoding + 3-byte language
        val terminator = if (encoding == 1 || encoding == 2) 2 else 1
        position = findTerminator(bytes, position, end, terminator)
        if (position < 0) return null
        position += terminator
        if (position >= end) return null
        return decodeText(bytes.copyOfRange(position, end), encoding)
    }

    private fun decodeTxxx(bytes: ByteArray, start: Int, end: Int): String? {
        if (end - start < 2) return null
        val encoding = bytes[start].toInt() and 0xFF
        val terminator = if (encoding == 1 || encoding == 2) 2 else 1
        val descriptionEnd = findTerminator(bytes, start + 1, end, terminator)
        if (descriptionEnd < 0) return null
        val description = decodeText(
            bytes.copyOfRange(start + 1, descriptionEnd),
            encoding
        ) ?: return null
        if (!description.contains("LYRIC", ignoreCase = true)) return null
        val valueStart = descriptionEnd + terminator
        if (valueStart >= end) return null
        return decodeText(bytes.copyOfRange(valueStart, end), encoding)
    }

    private fun parseFlac(bytes: ByteArray): String? {
        var position = 4
        while (position + 4 <= bytes.size) {
            val header = bytes[position].toInt() and 0xFF
            val lastBlock = header and 0x80 != 0
            val blockType = header and 0x7F
            val length = beInt(bytes, position + 1, 3)
            val dataStart = position + 4
            val dataEnd = dataStart + length
            if (length < 0 || dataEnd > bytes.size) break
            if (blockType == 4) {
                parseVorbisComment(bytes, dataStart, dataEnd)?.let { return it }
            }
            if (lastBlock) break
            position = dataEnd
        }
        return null
    }

    private fun parseVorbisComment(bytes: ByteArray, start: Int, end: Int): String? {
        var position = start
        if (position + 4 > end) return null
        val vendorLength = leInt(bytes, position, 4)
        if (vendorLength < 0) return null
        position += 4 + vendorLength
        if (position + 4 > end) return null
        val commentCount = leInt(bytes, position, 4)
        if (commentCount < 0) return null
        position += 4

        repeat(commentCount.coerceAtMost(10_000)) {
            if (position + 4 > end) return null
            val commentLength = leInt(bytes, position, 4)
            if (commentLength < 0 || position + 4 + commentLength > end) return null
            val comment = bytes.ascii(position + 4, commentLength, Charsets.UTF_8)
            position += 4 + commentLength
            val key = comment.substringBefore('=', "").trim()
            if (key.equals("LYRICS", ignoreCase = true) ||
                key.equals("UNSYNCEDLYRICS", ignoreCase = true) ||
                key.equals("SYNCEDLYRICS", ignoreCase = true) ||
                key.equals("LRC", ignoreCase = true)
            ) {
                return comment.substringAfter('=', "").takeIf { it.isNotBlank() }
            }
        }
        return null
    }

    private fun parseMp4(bytes: ByteArray): String? {
        var index = 4
        while (index + 16 <= bytes.size) {
            val isCopyrightLyrics =
                (bytes[index].toInt() and 0xFF) == 0xA9 &&
                    bytes[index + 1] == 'l'.code.toByte() &&
                    bytes[index + 2] == 'y'.code.toByte() &&
                    bytes[index + 3] == 'r'.code.toByte()
            val isPlainLyrics =
                bytes[index] == 'l'.code.toByte() &&
                    bytes[index + 1] == 'y'.code.toByte() &&
                    bytes[index + 2] == 'r'.code.toByte() &&
                    bytes[index + 3] == ' '.code.toByte()
            if (isCopyrightLyrics || isPlainLyrics) {
                if (bytes.ascii(index + 8, 4) == "data") {
                    val dataSize = beInt(bytes, index + 4, 4)
                    val payloadStart = index + 20
                    val payloadEnd = minOf(bytes.size, index + 4 + dataSize)
                    if (payloadStart in 0 until payloadEnd) {
                        val text = bytes.ascii(
                            payloadStart,
                            payloadEnd - payloadStart,
                            Charsets.UTF_8
                        )
                        if (text.isNotBlank()) return text
                    }
                }
            }
            index++
        }
        return null
    }

    private fun findTerminator(
        bytes: ByteArray,
        start: Int,
        end: Int,
        terminator: Int
    ): Int {
        var index = start
        while (index + terminator <= end) {
            if (terminator == 1) {
                if (bytes[index].toInt() == 0) return index
                index++
            } else {
                if (bytes[index].toInt() == 0 && bytes[index + 1].toInt() == 0) return index
                index += 2
            }
        }
        return -1
    }

    private fun decodeText(bytes: ByteArray, encoding: Int): String? {
        if (bytes.isEmpty()) return null
        val charset = when (encoding) {
            0 -> Charsets.ISO_8859_1
            1 -> Charsets.UTF_16
            2 -> Charsets.UTF_16BE
            3 -> Charsets.UTF_8
            else -> Charsets.ISO_8859_1
        }
        val decoded = runCatching { String(bytes, charset) }.getOrNull() ?: return null
        return decoded
            .removePrefix("\uFEFF")
            .trim('\u0000', ' ', '\n', '\r', '\t')
            .takeIf { it.isNotBlank() }
    }

    private fun isValidFrameId(id: String): Boolean =
        id.length >= 3 && id.all { it in 'A'..'Z' || it in '0'..'9' }

    private fun ByteArray.ascii(
        start: Int,
        length: Int,
        charset: Charset = Charsets.US_ASCII
    ): String {
        if (start < 0 || length < 0 || start + length > size) return ""
        return String(this, start, length, charset)
    }

    private fun beInt(bytes: ByteArray, start: Int, length: Int): Int {
        if (start < 0 || start + length > bytes.size) return -1
        var value = 0
        for (index in 0 until length) {
            value = (value shl 8) or (bytes[start + index].toInt() and 0xFF)
        }
        return value
    }

    private fun leInt(bytes: ByteArray, start: Int, length: Int): Int {
        if (start < 0 || start + length > bytes.size) return -1
        var value = 0
        for (index in length - 1 downTo 0) {
            value = (value shl 8) or (bytes[start + index].toInt() and 0xFF)
        }
        return value
    }

    private fun syncSafeInt(bytes: ByteArray, start: Int, length: Int): Int {
        if (start < 0 || start + length > bytes.size) return -1
        var value = 0
        for (index in 0 until length) {
            value = (value shl 7) or (bytes[start + index].toInt() and 0x7F)
        }
        return value
    }
}
