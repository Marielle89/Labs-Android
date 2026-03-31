package com.example.laba6

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.text.util.Linkify
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView

class ScanFragment : Fragment(R.layout.fragment_scan) {

    private lateinit var barcodeView: DecoratedBarcodeView
    private lateinit var dbHelper: DBHelper
    private var isFlashOn = false

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { decodeUri(it) }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        barcodeView = view.findViewById(R.id.barcodeView)
        dbHelper = DBHelper(requireContext())

        barcodeView.statusView.visibility = View.GONE
        barcodeView.setStatusText("")

        val btnFlash = view.findViewById<Button>(R.id.btnFlashlight)
        val btnGallery = view.findViewById<Button>(R.id.btnGallery)

        btnFlash.setOnClickListener {
            if (isFlashOn) barcodeView.setTorchOff() else barcodeView.setTorchOn()
            isFlashOn = !isFlashOn
        }

        btnGallery.setOnClickListener {
            galleryLauncher.launch("image/*")
        }


        barcodeView.decodeContinuous(object : BarcodeCallback {
            override fun barcodeResult(result: BarcodeResult?) {
                result?.text?.let { text ->
                    barcodeView.pause()
                    saveAndShowPopup(text)
                }
            }
        })
    }

    private fun saveAndShowPopup(text: String) {
        dbHelper.insertScan(text, false)

        val textView = TextView(requireContext()).apply {
            this.text = text
            autoLinkMask = Linkify.WEB_URLS
            movementMethod = android.text.method.LinkMovementMethod.getInstance()
            setPadding(50, 40, 50, 20)
            textSize = 18f
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Результат сканування")
            .setView(textView)
            .setPositiveButton("Скопіювати") { _, _ ->
                val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("QR code", text))
                Toast.makeText(requireContext(), "Текст скопійовано", Toast.LENGTH_SHORT).show()
                barcodeView.resume()
            }
            .setNegativeButton("Закрити") { _, _ ->
                barcodeView.resume()
            }
            .setCancelable(false)
            .show()
    }

    private fun decodeUri(uri: Uri) {
        try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val intArray = IntArray(bitmap.width * bitmap.height)
            bitmap.getPixels(intArray, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)

            val source = RGBLuminanceSource(bitmap.width, bitmap.height, intArray)
            val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
            val result = MultiFormatReader().decode(binaryBitmap)

            saveAndShowPopup(result.text)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Код не знайдено на зображенні", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        barcodeView.resume()
    }

    override fun onPause() {
        super.onPause()
        barcodeView.pause()
    }
}