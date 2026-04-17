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
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import com.inride.client.R
import com.inride.client.core.util.Utils
import com.inride.client.core.base.BaseActivity
import com.inride.client.core.util.singleClick
import com.inride.client.presentation.composables.WebViewScreen
import com.inride.client.presentation.theme.PoppinsText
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
class WebViewInvoiceActivity : BaseActivity() {

    private var invoiceURL: String = ""
    private var webViewRef: WebView? = null

    companion object {
        private const val TAG = "WebViewInvoiceNew"
        private const val PERMISSION_REQUEST_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        invoiceURL = intent.getStringExtra("invoiceURL").orEmpty()

        var showLoading by mutableStateOf(true)
        var isDownloadButtonVisible by mutableStateOf(false)
        var isDownloadInProgress by mutableStateOf(false)

        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                WebViewScreen(
                    title = getString(R.string.view_invoice),
                    onBackClick = { onBackPressedDispatcher.onBackPressed() },
                    showLoading = showLoading,
                    webViewContent = {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    settings.javaScriptEnabled = true
                                    setBackgroundColor(Color.WHITE)
                                    evaluateJavascript(
                                        "document.body.style.margin='0'; document.body.style.padding='0';",
                                        null
                                    )

                                    if (invoiceURL.isNotEmpty()) {
                                        webViewClient = object : WebViewClient() {
                                            override fun onPageFinished(view: WebView?, url: String?) {
                                                super.onPageFinished(view, url)
                                                showLoading = false
                                                isDownloadButtonVisible = true
                                            }
                                        }
                                        loadUrl(invoiceURL)
                                    }
                                    webViewRef = this
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    },
                    trailingContent = {
                        if (isDownloadButtonVisible) {
                            PoppinsText(
                                text = getString(R.string.download),
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.singleClick() {
                                    requestPermission(isDownloadInProgress) { inProgress ->
                                        isDownloadInProgress = inProgress
                                    }
                                },


                            )
//                            Icon(
//                                painter = painterResource(R.drawable.ic_down_new),
//                                contentDescription = "Download",
//                                modifier = Modifier
//                                    .size(24.dp)
//                                    .clickable {
//                                        requestPermission(isDownloadInProgress) { inProgress ->
//                                            isDownloadInProgress = inProgress
//                                        }
//                                    },
//                                tint = ComposeColor.Unspecified
//                            )
                        }
                    }
                )
            }
        }
        setContentView(composeView)
    }

    // ─────────────────── PDF Export ───────────────────

    private fun saveWebViewAsPdf(webView: WebView, filePath: String, onProgressChange: (Boolean) -> Unit) {
        webView.setBackgroundColor(Color.WHITE)
        onProgressChange(true)

        webView.postDelayed({
            try {
                val contentWidth = webView.width
                val contentHeight = (webView.contentHeight * webView.scale).toInt()

                if (contentHeight == 0 || contentWidth == 0) {
                    Log.e(TAG, "WebView has no content yet")
                    onProgressChange(false)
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
                sharePDF(uri, onProgressChange)

            } catch (e: Exception) {
                Log.e(TAG, "Error saving PDF", e)
                onProgressChange(false)
            }
        }, 1000)
    }

    private fun sharePDF(fileUri: Uri, onProgressChange: (Boolean) -> Unit) {
        onProgressChange(false)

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

    private fun requestPermission(onProgressChange: (Boolean) -> Unit) {
        webViewRef?.let { webView ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val filePath = "${getExternalFilesDir(null)?.absolutePath}/InRideReceipt.pdf"
                saveWebViewAsPdf(webView, filePath, onProgressChange)
            } else {
                val permissionsArray = arrayOf(
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                )

                if (Utils.hasPermissions(this, *permissionsArray)) {
                    val filePath = "${getExternalFilesDir(null)?.absolutePath}/InRideReceipt.pdf"
                    saveWebViewAsPdf(webView, filePath, onProgressChange)
                } else {
                    requestPermissions(permissionsArray, PERMISSION_REQUEST_CODE)
                }
            }
        }
    }

    private fun requestPermission(isInProgress: Boolean, onProgressChange: (Boolean) -> Unit) {
        if (!isInProgress) {
            requestPermission(onProgressChange)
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
                webViewRef?.let { webView ->
                    val filePath = "${getExternalFilesDir(null)?.absolutePath}/InRideReceipt.pdf"
                    saveWebViewAsPdf(webView, filePath) { }
                }
            } else {
                Log.d(TAG, "Storage permission denied")
            }
        }
    }
}
