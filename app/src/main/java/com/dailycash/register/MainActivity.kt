package com.dailycash.register

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private var filePathCallback: ValueCallback<Array<Uri>>? = null
    private var cameraUri: Uri? = null

    // "user" (selfie), "environment" (back) or "gallery" - set by the page before it opens a picker
    @Volatile
    private var pendingMode: String = "gallery"

    inner class Bridge {
        @JavascriptInterface
        fun setFacing(mode: String) {
            pendingMode = mode
        }

        @JavascriptInterface
        fun printPage() {
            printNamed("Daily_Cash_Register")
        }

        @JavascriptInterface
        fun printPageNamed(name: String) {
            printNamed(name)
        }

        private fun printNamed(name: String) {
            runOnUiThread {
                val pm = getSystemService(Context.PRINT_SERVICE) as PrintManager
                val adapter = webView.createPrintDocumentAdapter(name)
                val attrs = PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4.asLandscape())
                    .build()
                pm.print(name, adapter, attrs)
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        setContentView(webView)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            useWideViewPort = true
            loadWithOverviewMode = true
            textZoom = 100
        }

        webView.addJavascriptInterface(Bridge(), "AndroidBridge")
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                view: WebView?,
                callback: ValueCallback<Array<Uri>>?,
                params: FileChooserParams?
            ): Boolean {
                filePathCallback?.onReceiveValue(null)
                filePathCallback = callback

                val intent: Intent
                if (pendingMode == "user" || pendingMode == "environment") {
                    val dir = File(cacheDir, "photos").apply { mkdirs() }
                    val photo = File(dir, "photo_${System.currentTimeMillis()}.jpg")
                    cameraUri = FileProvider.getUriForFile(
                        this@MainActivity, "$packageName.fileprovider", photo
                    )
                    intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                        putExtra(MediaStore.EXTRA_OUTPUT, cameraUri)
                        addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        // Hint for front/back camera (honoured by most camera apps)
                        val front = pendingMode == "user"
                        putExtra("android.intent.extras.CAMERA_FACING", if (front) 1 else 0)
                        putExtra("android.intent.extras.LENS_FACING_FRONT", if (front) 1 else 0)
                        putExtra("android.intent.extra.USE_FRONT_CAMERA", front)
                    }
                } else {
                    cameraUri = null
                    intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "image/*"
                    }
                }

                return try {
                    startActivityForResult(intent, REQ_FILE)
                    true
                } catch (e: Exception) {
                    filePathCallback?.onReceiveValue(null)
                    filePathCallback = null
                    false
                }
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Let the page handle Back (history/register -> home); close the app from Home
                webView.evaluateJavascript("(window.handleBack ? window.handleBack() : false)") { result ->
                    if (result != "true") finish()
                }
            }
        })

        webView.loadUrl("file:///android_asset/index.html")
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQ_FILE) return

        var result: Array<Uri>? = null
        if (resultCode == Activity.RESULT_OK) {
            val picked = data?.data
            result = when {
                picked != null -> arrayOf(picked)
                cameraUri != null -> arrayOf(cameraUri!!)
                else -> null
            }
        }
        filePathCallback?.onReceiveValue(result)
        filePathCallback = null
        cameraUri = null
    }

    companion object {
        private const val REQ_FILE = 1001
    }
}
