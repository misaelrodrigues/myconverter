package br.imgpdf

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.widget.Toast
import java.io.OutputStream

class MainActivity : Activity() {

    private lateinit var web: WebView
    private var fileCallback: ValueCallback<Array<Uri>>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pedirPermissaoFotos()
        web = WebView(this)
        setContentView(web)

        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            allowContentAccess = true
        }
        web.addJavascriptInterface(Bridge(), "Android")
        web.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                view: WebView,
                callback: ValueCallback<Array<Uri>>,
                params: FileChooserParams
            ): Boolean {
                fileCallback?.onReceiveValue(null)
                fileCallback = callback
                val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "image/*"
                    putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                }
                return try {
                    startActivityForResult(Intent.createChooser(intent, "Escolher imagens"), REQ_FILES)
                    true
                } catch (e: Exception) {
                    fileCallback = null
                    Toast.makeText(this@MainActivity, "Não consegui abrir o seletor de imagens", Toast.LENGTH_LONG).show()
                    false
                }
            }
        }
        web.loadUrl("file:///android_asset/index.html")
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == REQ_FILES) {
            val uris = WebChromeClient.FileChooserParams.parseResult(resultCode, data)
            Toast.makeText(this, "Seletor entregou ${uris?.size ?: 0} arquivo(s)", Toast.LENGTH_SHORT).show()
            fileCallback?.onReceiveValue(uris)
            fileCallback = null
        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    private fun pedirPermissaoFotos() {
        val perm = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES
                   else Manifest.permission.READ_EXTERNAL_STORAGE
        if (checkSelfPermission(perm) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(perm), REQ_PERM)
        }
    }

    /** Grava o PDF na pasta Downloads, em pedaços, para aguentar arquivos grandes. */
    inner class Bridge {
        private var out: OutputStream? = null
        private var uri: Uri? = null

        @JavascriptInterface
        fun begin(name: String): Boolean = try {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, name)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            out = uri?.let { contentResolver.openOutputStream(it) }
            out != null
        } catch (e: Exception) {
            false
        }

        @JavascriptInterface
        fun chunk(b64: String): Boolean = try {
            out!!.write(Base64.decode(b64, Base64.DEFAULT))
            true
        } catch (e: Exception) {
            false
        }

        @JavascriptInterface
        fun end(): Boolean = try {
            out?.close()
            out = null
            val values = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
            contentResolver.update(uri!!, values, null, null)
            runOnUiThread {
                Toast.makeText(this@MainActivity, "PDF salvo em Downloads", Toast.LENGTH_LONG).show()
            }
            true
        } catch (e: Exception) {
            false
        }

        @JavascriptInterface
        fun abort() {
            try { out?.close() } catch (_: Exception) {}
            out = null
            uri?.let { try { contentResolver.delete(it, null, null) } catch (_: Exception) {} }
            uri = null
        }
    }

    companion object {
        private const val REQ_FILES = 1001
        private const val REQ_PERM = 1002
    }
}
