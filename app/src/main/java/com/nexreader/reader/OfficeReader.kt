package com.nexreader.reader

import org.apache.poi.hslf.usermodel.HSLFSlideShow
import org.apache.poi.hslf.usermodel.HSLFTextShape
import org.apache.poi.hssf.extractor.ExcelExtractor
import org.apache.poi.hssf.usermodel.HSSFWorkbook
import org.apache.poi.hwpf.extractor.WordExtractor
import org.apache.poi.openxml4j.util.ZipSecureFile
import org.apache.poi.xslf.usermodel.XMLSlideShow
import org.apache.poi.xslf.usermodel.XSLFTextShape
import org.apache.poi.xssf.extractor.XSSFExcelExtractor
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.apache.poi.xwpf.extractor.XWPFWordExtractor
import org.apache.poi.xwpf.usermodel.XWPFDocument
import java.io.File
import java.io.FileInputStream

object OfficeReader {

    private const val MAX_SIZE = 20 * 1024 * 1024
    init { ZipSecureFile.setMinInflateRatio(0.001) }

    fun read(file: File, ext: String): String? {
        if (file.length() > MAX_SIZE) return null
        return try {
            when (ext) {
                "doc", "rtf" -> FileInputStream(file).use { WordExtractor(it).text }
                "docx" -> XWPFDocument(FileInputStream(file)).use { XWPFWordExtractor(it).text }
                "xls" -> HSSFWorkbook(FileInputStream(file)).use { ExcelExtractor(it).text }
                "xlsx" -> XSSFWorkbook(FileInputStream(file)).use { XSSFExcelExtractor(it).text }
                "ppt" -> readPpt(file)
                "pptx" -> readPptx(file)
                else -> null
            }
        } catch (_: Exception) { null }
    }

    private fun readPpt(file: File): String {
        val show = HSLFSlideShow(FileInputStream(file))
        val sb = StringBuilder()
        for (slide in show.slides) {
            sb.appendLine("--- Slide ${slide.slideNumber} ---")
            for (shape in slide.shapes) {
                if (shape is HSLFTextShape) try { sb.appendLine(shape.text) } catch (_: Exception) { }
            }
            sb.appendLine()
        }
        show.close()
        return sb.toString()
    }

    private fun readPptx(file: File): String {
        val show = XMLSlideShow(FileInputStream(file))
        val sb = StringBuilder()
        for (slide in show.slides) {
            sb.appendLine("--- Slide ${slide.slideNumber} ---")
            for (shape in slide.shapes) {
                if (shape is XSLFTextShape) try { sb.appendLine(shape.text) } catch (_: Exception) { }
            }
            sb.appendLine()
        }
        show.close()
        return sb.toString()
    }
}
