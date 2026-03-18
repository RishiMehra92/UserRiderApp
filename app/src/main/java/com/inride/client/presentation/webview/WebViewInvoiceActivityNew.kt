package com.inride.client.presentation.webview

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.print.PrintAttributes
import android.print.pdf.PrintedPdfDocument
import android.util.Log
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import com.inride.client.R
import com.inride.client.core.util.Utils
import com.inride.client.core.base.BaseActivity
import com.inride.client.databinding.ActivityPdfWebviewBinding
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.io.FileOutputStream

/**
 * NEW Kotlin version of WebViewInvoiceActivity (MVVM + Hilt migration).
 * Replaces the old WebViewInvoiceActivity for migrated flow.
 * Old WebViewInvoiceActivity.java is NOT modified or deleted.
 *
 * No ViewModel needed — this screen only loads a WebView URL
 * and exports the rendered page as a PDF.
 */
@AndroidEntryPoint
class WebViewInvoiceActivityNew : BaseActivity() {

    private lateinit var binding: ActivityPdfWebviewBinding

    /** Topbar views accessed via findViewById (include without android:id) */
    private lateinit var tvToolbarTitle: TextView
    private lateinit var rrBackView: RelativeLayout
    private lateinit var imgEdits: TextView
    private lateinit var pdLoadingDownload: ProgressBar

    private var invoiceURL: String = ""

    companion object {
        private const val TAG = "WebViewInvoiceNew"
        private const val PERMISSION_REQUEST_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPdfWebviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        invoiceURL = intent.getStringExtra("invoiceURL").orEmpty()
        initViews()
    }

    private fun initViews() {
        // Topbar views (from <include layout="@layout/topbar"> without android:id)
        pdLoadingDownload = findViewById(R.id.pdLoadingDownload)
        imgEdits = findViewById(R.id.imgEdit)
        rrBackView = findViewById(R.id.rr_backView)
        tvToolbarTitle = findViewById(R.id.tvToolbarTitle)

        imgEdits.visibility = View.GONE
        imgEdits.text = getString(R.string.downloads)
        tvToolbarTitle.text = getString(R.string.view_invoice)

        imgEdits.setOnClickListener { requestPermission() }

        rrBackView.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        // WebView setup
        binding.webpdfView.settings.javaScriptEnabled = true
        binding.webpdfView.setBackgroundColor(Color.WHITE)
        binding.webpdfView.evaluateJavascript(
            "document.body.style.margin='0'; document.body.style.padding='0';",
            null
        )

        if (invoiceURL.isNotEmpty()) {
            binding.webpdfView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    binding.pdLoading.visibility = View.GONE
                    imgEdits.visibility = View.VISIBLE
                }
            }
            binding.webpdfView.loadUrl(invoiceURL)
        }
    }

    // ─────────────────── PDF Export ───────────────────

    private fun saveWebViewAsPdf(webView: WebView, filePath: String) {
        webView.setBackgroundColor(Color.WHITE)
        pdLoadingDownload.visibility = View.VISIBLE
        imgEdits.visibility = View.GONE

        webView.postDelayed({
            try {
                val contentWidth = webView.width
                val contentHeight = (webView.contentHeight * webView.scale).toInt()

                if (contentHeight == 0 || contentWidth == 0) {
                    Log.e(TAG, "WebView has no content yet")
                    return@postDelayed
                }

                val attributes = PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                    .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                    .build()

                val document = PrintedPdfDocument(this, attributes)

                val pageWidth = attributes.mediaSize!!.widthMils * 72 / 1000
                val pageHeight = attributes.mediaSize!!.heightMils * 72 / 1000

                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
                val page = document.startPage(pageInfo)

                val canvas: Canvas = page.canvas
                canvas.drawColor(Color.WHITE)

                // Scale to fit both width and height
                val scaleX = pageWidth.toFloat() / contentWidth
                val scaleY = pageHeight.toFloat() / contentHeight
                val scale = minOf(scaleX, scaleY)

                // Center horizontally and vertically
                val xOffset = (pageWidth - contentWidth * scale) / 2f
                val yOffset = (pageHeight - contentHeight * scale) / 2f

                canvas.translate(xOffset, yOffset)
                canvas.scale(scale, scale)

                webView.draw(canvas)
                document.finishPage(page)

                val file = File(filePath)
                val out = FileOutputStream(file)
                document.writeTo(out)
                document.close()
                out.close()

                Log.d(TAG, "Saved PDF at ${file.absolutePath}")

                val uri = FileProvider.getUriForFile(
                    this,
                    "$packageName.provider",
                    file
                )
                sharePDF(uri)

            } catch (e: Exception) {
                Log.e(TAG, "Error saving PDF", e)
                pdLoadingDownload.visibility = View.GONE
                imgEdits.visibility = View.VISIBLE
            }
        }, 1000)
    }

    private fun sharePDF(fileUri: Uri) {
        pdLoadingDownload.visibility = View.GONE
        imgEdits.visibility = View.VISIBLE

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, fileUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        try {
            startActivity(Intent.createChooser(shareIntent, "Share PDF using"))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No app found to share PDF", Toast.LENGTH_SHORT).show()
        }
    }

    // ─────────────────── Permissions ───────────────────

    private fun requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val filePath = "${getExternalFilesDir(null)?.absolutePath}/InRideReceipt.pdf"
            saveWebViewAsPdf(binding.webpdfView, filePath)
        } else {
            val permissionsArray = arrayOf(
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE
            )

            if (Utils.hasPermissions(this, *permissionsArray)) {
                val filePath = "${getExternalFilesDir(null)?.absolutePath}/InRideReceipt.pdf"
                saveWebViewAsPdf(binding.webpdfView, filePath)
            } else {
                requestPermissions(permissionsArray, PERMISSION_REQUEST_CODE)
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                val filePath = "${getExternalFilesDir(null)?.absolutePath}/InRideReceipt.pdf"
                saveWebViewAsPdf(binding.webpdfView, filePath)
            } else {
                Log.d(TAG, "Storage permission denied")
            }
        }
    }
}
