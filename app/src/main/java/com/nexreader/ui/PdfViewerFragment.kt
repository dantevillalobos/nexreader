package com.nexreader.ui

import android.graphics.Bitmap
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ScaleGestureDetector
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.fragment.app.Fragment
import com.google.android.material.appbar.MaterialToolbar
import com.nexreader.R
import com.nexreader.reader.PdfReader
import java.io.File

class PdfViewerFragment : Fragment() {

    private lateinit var container: LinearLayout
    private var pages: List<PdfReader.PdfPage> = emptyList()
    private var scaleFactor = 1f
    private var screenWidth = 0

    companion object {
        private const val ARG_PATH = "path"; private const val ARG_NAME = "name"
        fun newInstance(path: String, name: String = "") = PdfViewerFragment().apply {
            arguments = Bundle().apply { putString(ARG_PATH, path); putString(ARG_NAME, name) }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_pdf, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val toolbar = view.findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { parentFragmentManager.popBackStack() }

        val path = arguments?.getString(ARG_PATH) ?: ""
        val name = arguments?.getString(ARG_NAME) ?: ""
        toolbar.title = name.ifEmpty { "PDF" }

        container = view.findViewById(R.id.pageContainer)
        screenWidth = resources.displayMetrics.widthPixels - 32

        val pages = PdfReader.renderPages(File(path))
        if (pages == null || pages.isEmpty()) { toolbar.subtitle = "Erro ao abrir PDF"; return }
        this.pages = pages
        toolbar.subtitle = "${pages.size} páginas"
        renderPages()

        val scaleDetector = ScaleGestureDetector(requireContext(), object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                scaleFactor *= detector.scaleFactor
                scaleFactor = scaleFactor.coerceIn(0.5f, 4f)
                renderPages()
                return true
            }
        })
        view.setOnTouchListener { v, event ->
            scaleDetector.onTouchEvent(event)
            if (scaleDetector.isInProgress) v.parent.requestDisallowInterceptTouchEvent(true)
            false
        }
    }

    private fun renderPages() {
        container.removeAllViews()
        val w = (screenWidth * scaleFactor).toInt()
        for (page in pages) {
            val iv = ImageView(context)
            val h = (w.toFloat() / page.bitmap.width * page.bitmap.height).toInt()
            val scaled = Bitmap.createScaledBitmap(page.bitmap, w, h, true)
            iv.setImageBitmap(scaled)
            iv.adjustViewBounds = true
            iv.setPadding(0, 0, 0, 16)
            container.addView(iv)
        }
    }
}
