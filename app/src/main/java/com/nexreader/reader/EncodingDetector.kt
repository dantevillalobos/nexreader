package com.nexreader.reader

import java.nio.ByteBuffer
import java.nio.charset.Charset

object EncodingDetector {

    fun detect(bytes: ByteArray): Charset {
        if (bytes.size < 4) return Charsets.UTF_8

        val b0 = bytes[0].toInt() and 0xFF
        val b1 = bytes[1].toInt() and 0xFF
        val b2 = bytes[2].toInt() and 0xFF
        val b3 = bytes[3].toInt() and 0xFF

        return when {
            b0 == 0xEF && b1 == 0xBB && b2 == 0xBF -> Charsets.UTF_8
            b0 == 0xFF && b1 == 0xFE -> Charsets.UTF_16LE
            b0 == 0xFE && b1 == 0xFF -> Charsets.UTF_16BE
            b0 == 0x00 && b1 == 0x00 && b2 == 0xFE && b3 == 0xFF -> Charset.forName("UTF-32BE")
            b0 == 0xFF && b1 == 0xFE && b2 == 0x00 && b3 == 0x00 -> Charset.forName("UTF-32LE")
            else -> detectByContent(bytes)
        }
    }

    private fun detectByContent(bytes: ByteArray): Charset {
        val sample = bytes.take(4096).toByteArray()
        val candidates = listOf(
            Charsets.UTF_8,
            Charsets.ISO_8859_1,
            Charset.forName("WINDOWS-1252"),
            Charset.forName("ISO-8859-15")
        )
        for (charset in candidates) {
            try {
                val decoded = charset.newDecoder().decode(ByteBuffer.wrap(sample)).toString()
                if (!decoded.contains('\uFFFD')) return charset
            } catch (_: Exception) { }
        }
        return Charsets.UTF_8
    }
}
