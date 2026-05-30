package com.nexreader.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.nexreader.R
import com.nexreader.reader.FileOpener
import com.nexreader.scanner.DocumentScanner
import com.nexreader.scanner.ScannedFile

class FileBrowserFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyState: TextView
    private lateinit var toolbar: androidx.appcompat.widget.Toolbar
    private var fileList = mutableListOf<ScannedFile>()
    private var adapter: FileAdapter? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_file_browser, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        recyclerView = view.findViewById(R.id.fileList)
        emptyState = view.findViewById(R.id.emptyState)
        toolbar = view.findViewById(R.id.toolbar)

        toolbar.title = getString(R.string.app_name)
        toolbar.inflateMenu(R.menu.menu_file_browser)
        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_about -> {
                    MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.about)
                        .setMessage(R.string.about_text)
                        .setPositiveButton("OK", null).show()
                    true
                }
                else -> false
            }
        }

        recyclerView.layoutManager = LinearLayoutManager(context)
        adapter = FileAdapter(fileList) { openFile(it) }
        recyclerView.adapter = adapter

        tryScanOrRequest()
    }

    override fun onResume() {
        super.onResume()
        if (fileList.isEmpty() && hasAccess()) scanFiles()
    }

    private fun hasAccess(): Boolean {
        if (Build.VERSION.SDK_INT >= 30) return Environment.isExternalStorageManager()
        return android.content.pm.PackageManager.PERMISSION_GRANTED ==
            requireContext().checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE)
    }

    private fun tryScanOrRequest() {
        if (hasAccess()) { scanFiles(); return }
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                startActivity(Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                    data = Uri.parse("package:${requireContext().packageName}")
                })
            } catch (_: Exception) {
                emptyState.text = "Abra Config > Apps > NexReader > Acesso a todos os arquivos"
                emptyState.visibility = View.VISIBLE
            }
        } else {
            requestPermissions(arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE), 100)
        }
    }

    private fun scanFiles() {
        emptyState.text = "Escaneando..."
        emptyState.visibility = View.VISIBLE
        val root = Environment.getExternalStorageDirectory()

        Thread {
            val files = try { DocumentScanner.scanDirectory(root) } catch (e: Exception) { emptyList() }
            activity?.runOnUiThread {
                fileList.clear(); fileList.addAll(files); adapter?.notifyDataSetChanged()
                if (fileList.isEmpty()) { emptyState.text = "Nenhum arquivo" } else { emptyState.visibility = View.GONE }
                toolbar.subtitle = "${fileList.size} arquivos"
            }
        }.start()
    }

    private fun openFile(f: ScannedFile) {
        if (f.extension == "pdf") {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, PdfViewerFragment.newInstance(f.file.absolutePath, f.name))
                .addToBackStack(null).commit()
            return
        }
        val result = FileOpener.readFile(f.file)
        if (result != null) {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, ReaderFragment.newInstance(f.file.absolutePath, f.name))
                .addToBackStack(null).commit()
        } else {
            Toast.makeText(context, R.string.error_cannot_read, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && hasAccess()) scanFiles()
    }
}

class FileAdapter(
    private val files: List<ScannedFile>,
    private val onClick: (ScannedFile) -> Unit
) : RecyclerView.Adapter<FileAdapter.VH>() {

    override fun onCreateViewHolder(p: ViewGroup, viewType: Int) = VH(LayoutInflater.from(p.context).inflate(R.layout.item_file, p, false))
    override fun onBindViewHolder(h: VH, i: Int) { val f = files[i]; h.n.text = f.name; h.d.text = f.formattedDate; h.s.text = f.formattedSize; h.itemView.setOnClickListener { onClick(f) } }
    override fun getItemCount() = files.size

    class VH(v: View) : RecyclerView.ViewHolder(v) { val n: TextView = v.findViewById(R.id.fileName); val d: TextView = v.findViewById(R.id.fileDate); val s: TextView = v.findViewById(R.id.fileSize) }
}
