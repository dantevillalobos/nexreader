package com.nexreader.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.appbar.MaterialToolbar
import com.nexreader.R
import com.nexreader.reader.FileOpener
import com.nexreader.reader.SyntaxHighlighter
import java.io.File

class ReaderFragment : Fragment() {

    private lateinit var toolbar: MaterialToolbar
    private lateinit var textContent: TextView
    private lateinit var scrollView: ScrollView
    private var scaleFactor = 1f
    private var baseSize = 13f
    private lateinit var scaleDetector: ScaleGestureDetector

    companion object {
        private const val ARG_PATH = "path"; private const val ARG_NAME = "name"
        fun newInstance(path: String, name: String = "") = ReaderFragment().apply {
            arguments = Bundle().apply { putString(ARG_PATH, path); putString(ARG_NAME, name) }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_reader, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        toolbar = view.findViewById(R.id.toolbar)
        textContent = view.findViewById(R.id.textContent)
        scrollView = view.findViewById(R.id.scrollView)
        toolbar.setNavigationOnClickListener { parentFragmentManager.popBackStack() }

        scaleDetector = ScaleGestureDetector(requireContext(), ScaleListener())

        textContent.setOnTouchListener { v, event ->
            scaleDetector.onTouchEvent(event)
            if (scaleDetector.isInProgress) v.parent.requestDisallowInterceptTouchEvent(true)
            false
        }

        val path = arguments?.getString(ARG_PATH) ?: ""
        val name = arguments?.getString(ARG_NAME) ?: ""
        if (path.isNotEmpty()) load(File(path), name)
    }

    private fun load(file: File, name: String) {
        val r = FileOpener.readFile(file) ?: return
        toolbar.title = name.ifEmpty { r.name }
        toolbar.subtitle = getString(R.string.file_info, r.name, r.lineCount, FileOpener.formatSize(r.size))
        textContent.text = SyntaxHighlighter.highlight(r.content, r.name)
        scrollView.scrollTo(0, 0)
    }

    private inner class ScaleListener : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
            baseSize = textContent.textSize / scaleFactor
            return true
        }

        override fun onScale(detector: ScaleGestureDetector): Boolean {
            scaleFactor *= detector.scaleFactor
            scaleFactor = scaleFactor.coerceIn(0.4f, 3f)
            textContent.textSize = baseSize * scaleFactor
            return true
        }
    }
}
