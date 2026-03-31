package com.example.laba6

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder

class CreateFragment : Fragment(R.layout.fragment_create) {
    private lateinit var dbHelper: DBHelper

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DBHelper(requireContext())

        val editInput = view.findViewById<EditText>(R.id.editQrText)
        val btnGenerate = view.findViewById<Button>(R.id.btnGenerate)

        btnGenerate.setOnClickListener {
            val text = editInput.text.toString().trim()
            if (text.isNotEmpty()) {
                try {
                    val encoder = BarcodeEncoder()
                    val bitmap = encoder.encodeBitmap(text, BarcodeFormat.QR_CODE, 600, 600)

                    dbHelper.insertScan(text, true)

                    showResultDialog(bitmap)

                    editInput.text.clear()

                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Помилка під час створення: ${e.toString()}", Toast.LENGTH_LONG).show()
                    e.printStackTrace()
                }
            } else {
                Toast.makeText(requireContext(), "Введіть текст", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showResultDialog(bitmap: Bitmap) {
        val imageView = ImageView(requireContext()).apply {
            setImageBitmap(bitmap)
            setPadding(30, 30, 30, 30)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Готово")
            .setView(imageView)
            .setPositiveButton("Зберегти до галереї") { _, _ -> saveToGallery(bitmap) }
            .setNeutralButton("Скопіювати зображення") { _, _ -> copyImageToClipboard(bitmap) }
            .setNegativeButton("Закрити", null)
            .show()
    }

    private fun saveToGallery(bitmap: Bitmap) {
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "QR_${System.currentTimeMillis()}.png")
            put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
        }
        val resolver = requireContext().contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

        uri?.let {
            resolver.openOutputStream(it)?.use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            Toast.makeText(requireContext(), "Збережено до галереї", Toast.LENGTH_SHORT).show()
        }
    }

    private fun copyImageToClipboard(bitmap: Bitmap) {
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        }
        val resolver = requireContext().contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

        if (uri != null) {
            resolver.openOutputStream(uri)?.use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newUri(resolver, "QR image", uri)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(requireContext(), "Зображення скопійовано", Toast.LENGTH_SHORT).show()
        }
    }
}