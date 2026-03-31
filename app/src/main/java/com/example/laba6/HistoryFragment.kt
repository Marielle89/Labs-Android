package com.example.laba6

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.provider.MediaStore
import android.text.util.Linkify
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder

class HistoryFragment : Fragment(R.layout.fragment_history) {

    private lateinit var dbHelper: DBHelper
    private lateinit var container: LinearLayout

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DBHelper(requireContext())
        container = view.findViewById(R.id.historyContainer)
    }

    override fun onResume() {
        super.onResume()
        loadHistory()
    }

    private fun loadHistory() {
        container.removeAllViews()
        val records = dbHelper.getAllScans()

        records.forEach { record ->
            val itemLayout = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 24, 16, 24)
                setBackgroundResource(android.R.drawable.list_selector_background)
                isClickable = true
                setOnClickListener {
                    if (record.isCreated) showCreatedDialog(record) else showScannedDialog(record)
                }
            }

            val tvText = TextView(requireContext()).apply {
                text = record.text
                textSize = 18f
            }

            val tvDate = TextView(requireContext()).apply {
                val typeStr = if (record.isCreated) "Створено" else "Відскановано"
                text = "$typeStr | ${record.date}"
                textSize = 14f
                alpha = 0.6f
            }

            itemLayout.addView(tvText)
            itemLayout.addView(tvDate)
            container.addView(itemLayout)

            val divider = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2)
                setBackgroundColor(Color.LTGRAY)
            }
            container.addView(divider)
        }
    }

    private fun showScannedDialog(record: QRRecord) {
        val textView = TextView(requireContext()).apply {
            text = record.text
            autoLinkMask = Linkify.WEB_URLS
            movementMethod = android.text.method.LinkMovementMethod.getInstance()
            setPadding(50, 40, 50, 20)
            textSize = 18f
        }

        AlertDialog.Builder(requireContext())
            .setTitle(record.date)
            .setView(textView)
            .setPositiveButton("Скопіювати текст") { _, _ -> copyText(record.text) }
            .setNegativeButton("Видалити") { _, _ -> deleteRecord(record.id) }
            .setNeutralButton("Закрити", null)
            .show()
    }

    private fun showCreatedDialog(record: QRRecord) {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(40, 40, 40, 20)
        }

        var bitmap: Bitmap? = null
        try {
            val encoder = BarcodeEncoder()
            bitmap = encoder.encodeBitmap(record.text, BarcodeFormat.QR_CODE, 500, 500)
            val imageView = ImageView(requireContext()).apply {
                setImageBitmap(bitmap)
                setPadding(0, 0, 0, 20)
            }
            layout.addView(imageView)
        } catch (e: Exception) { e.printStackTrace() }

        val textView = TextView(requireContext()).apply {
            text = record.text
            autoLinkMask = Linkify.WEB_URLS
            movementMethod = android.text.method.LinkMovementMethod.getInstance()
            textSize = 16f
            gravity = Gravity.CENTER
        }
        layout.addView(textView)

        AlertDialog.Builder(requireContext())
            .setTitle(record.date)
            .setView(layout)
            .setPositiveButton("Скопіювати зображення QR-коду") { _, _ -> bitmap?.let { copyImage(it) } }
            .setNeutralButton("Скопіювати текст") { _, _ -> copyText(record.text) }
            .setNegativeButton("Видалити") { _, _ -> deleteRecord(record.id) }
            .show()
    }

    private fun deleteRecord(id: Long) {
        dbHelper.readableDatabase.execSQL("DELETE FROM scans WHERE id = $id")
        loadHistory()
    }

    private fun copyText(text: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("QR Code", text))
        Toast.makeText(requireContext(), "Текст скопійовано", Toast.LENGTH_SHORT).show()
    }

    private fun copyImage(bitmap: Bitmap) {
        val contentValues = ContentValues().apply { put(MediaStore.Images.Media.MIME_TYPE, "image/png") }
        val resolver = requireContext().contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

        if (uri != null) {
            resolver.openOutputStream(uri)?.use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newUri(resolver, "QR Image", uri))
            Toast.makeText(requireContext(), "Зображення скопійовано", Toast.LENGTH_SHORT).show()
        }
    }
}