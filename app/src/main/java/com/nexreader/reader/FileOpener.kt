package com.nexreader.reader

import java.io.File

data class FileResult(
    val name: String,
    val content: String,
    val encoding: String,
    val lineCount: Int,
    val size: Long
)

object FileOpener {
    private const val MAX_TEXT_SIZE = 10 * 1024 * 1024
    private val OFFICE_EXTENSIONS = setOf("doc", "docx", "xls", "xlsx", "ppt", "pptx", "rtf")

    fun readFile(file: File): FileResult? {
        try {
            val ext = file.extension.lowercase()
            val content = when {
                ext in OFFICE_EXTENSIONS -> OfficeReader.read(file, ext)
                else -> readTextFile(file)
            } ?: return null
            return FileResult(file.name, content, "", content.lines().size, file.length())
        } catch (_: Exception) { return null }
    }

    private fun readTextFile(file: File): String? {
        if (file.length() > MAX_TEXT_SIZE) return null
        val bytes = file.readBytes()
        val charset = EncodingDetector.detect(bytes)
        return String(bytes, charset)
    }

    fun formatSize(bytes: Long): String = when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "${bytes / 1024} KB"
        else -> "${"%.1f".format(bytes.toDouble() / (1024 * 1024))} MB"
    }
}
