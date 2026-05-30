package com.nexreader.reader

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.File

object PdfReader {
    private const val MAX_PAGES = 100

    data class PdfPage(val bitmap: Bitmap, val pageNumber: Int)

    fun renderPages(file: File): List<PdfPage>? {
        val fd = try { ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY) } catch (_: Exception) { null } ?: return null
        val renderer = try { PdfRenderer(fd) } catch (_: Exception) { try { fd.close() } catch (_: Exception) { }; null } ?: return null

        val pages = mutableListOf<PdfPage>()
        val count = renderer.pageCount.coerceAtMost(MAX_PAGES)
        for (i in 0 until count) {
            try {
                val page = renderer.openPage(i)
                val bitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                pages.add(PdfPage(bitmap, i + 1))
                page.close()
            } catch (_: Exception) { }
        }
        renderer.close()
        try { fd.close() } catch (_: Exception) { }
        return if (pages.isEmpty()) null else pages
    }
}
