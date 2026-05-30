package com.nexreader.scanner

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ScannedFile(
    val file: File,
    val name: String,
    val size: Long,
    val lastModified: Long
) {
    val extension: String get() = name.substringAfterLast('.', "").lowercase()
    val formattedDate: String get() = dateFormat.format(Date(lastModified))
    val formattedSize: String get() = when {
        size < 1024 -> "$size B"
        size < 1024 * 1024 -> "${size / 1024} KB"
        else -> "${"%.1f".format(size.toDouble() / (1024 * 1024))} MB"
    }
    companion object {
        private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    }
}

object DocumentScanner {
    private val SUPPORTED_EXTENSIONS = setOf(
        "txt", "log", "text",
        "md", "markdown",
        "kt", "kts", "java", "xml", "html", "htm", "css", "js", "ts", "mjs", "cjs",
        "json", "yaml", "yml", "toml", "ini", "cfg", "conf", "properties", "env", "gitignore",
        "sh", "bash", "zsh", "ps1",
        "py", "cpp", "c", "h", "rs", "go", "sql", "gradle", "groovy",
        "csv", "tsv", "rst", "tex", "svg",
        "doc", "docx", "xls", "xlsx", "ppt", "pptx", "rtf",
        "pdf"
    )
    private const val MAX_FILES = 1000

    fun scanDirectory(root: File): List<ScannedFile> {
        val result = mutableListOf<ScannedFile>()
        scanRecursive(root, result, 0)
        return result.sortedBy { it.name.lowercase() }
    }

    private fun scanRecursive(dir: File, result: MutableList<ScannedFile>, depth: Int) {
        if (result.size >= MAX_FILES || depth > 8) return
        val children = dir.listFiles() ?: return
        for (child in children.sortedBy { it.name.lowercase() }) {
            if (result.size >= MAX_FILES) return
            if (child.name.startsWith('.')) continue
            if (child.isDirectory) {
                scanRecursive(child, result, depth + 1)
            } else if (child.isFile) {
                val ext = child.extension.lowercase()
                if (ext in SUPPORTED_EXTENSIONS && child.length() > 0) {
                    result.add(ScannedFile(child, child.name, child.length(), child.lastModified()))
                }
            }
        }
    }
}
