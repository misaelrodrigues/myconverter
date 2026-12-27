package br.imgpdf

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

class MainActivity : Activity() {

    private lateinit var web: WebView
    private var fileCallback: ValueCallback<Array<Uri>>? = null

    @Volatile
    private var pickSource = "files"

    private val prefs by lazy { getSharedPreferences("imgpdf", MODE_PRIVATE) }

    private fun pastaUri(): Uri? = prefs.getString("pasta", null)?.let { Uri.parse(it) }

    private val flagsPasta =
        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pedirPermissoes()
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
                val primeiro = if (pickSource == "gallery") intentGaleria() else intentArquivos()
                return try {
                    startActivityForResult(primeiro, REQ_FILES)
                    true
                } catch (e: Exception) {
                    try {
                        startActivityForResult(intentArquivos(), REQ_FILES)
                        true
                    } catch (e2: Exception) {
                        fileCallback = null
                        Toast.makeText(this@MainActivity, "Não consegui abrir o seletor de imagens", Toast.LENGTH_LONG).show()
                        false
                    }
                }
            }
        }
        web.loadUrl("file:///android_asset/index.html")
    }

    /** Seletor de arquivos do Android (pastas, Downloads, nuvem etc.). */
    private fun intentArquivos(): Intent =
        Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

    /** Galeria de fotos: seletor de fotos do sistema (Android 13+) ou app de galeria. */
    private fun intentGaleria(): Intent =
        if (Build.VERSION.SDK_INT >= 33) {
            Intent(MediaStore.ACTION_PICK_IMAGES).apply {
                putExtra(MediaStore.EXTRA_PICK_IMAGES_MAX, MediaStore.getPickImagesMaxLimit())
            }
        } else {
            Intent(Intent.ACTION_PICK).apply {
                setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*")
                putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            }
        }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == REQ_FILES) {
            fileCallback?.onReceiveValue(extrairUris(resultCode, data))
            fileCallback = null
        } else if (requestCode == REQ_FOLDER) {
            val tree = data?.data
            if (resultCode == RESULT_OK && tree != null) {
                try {
                    contentResolver.takePersistableUriPermission(tree, flagsPasta)
                    prefs.edit().putString("pasta", tree.toString()).apply()
                } catch (e: Exception) {
                    Toast.makeText(this, "Não consegui usar essa pasta", Toast.LENGTH_LONG).show()
                }
            }
            web.evaluateJavascript("window.onFolderChanged&&onFolderChanged()", null)
        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    private fun extrairUris(resultCode: Int, data: Intent?): Array<Uri>? {
        if (resultCode != RESULT_OK || data == null) return null
        val lista = ArrayList<Uri>()
        data.clipData?.let { c ->
            for (i in 0 until c.itemCount) c.getItemAt(i).uri?.let { lista.add(it) }
        }
        if (lista.isEmpty()) data.data?.let { lista.add(it) }
        return if (lista.isEmpty()) null else lista.toTypedArray()
    }

    private fun pedirPermissoes() {
        if (Build.VERSION.SDK_INT < 23) return
        val lista = ArrayList<String>()
        if (Build.VERSION.SDK_INT >= 33) {
            lista.add(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            lista.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            if (Build.VERSION.SDK_INT < 29) lista.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
        val faltam = lista.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (faltam.isNotEmpty()) requestPermissions(faltam.toTypedArray(), REQ_PERM)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        web.evaluateJavascript("window.handleBack?handleBack():false") { r ->
            if (r != "true") finish()
        }
    }

    /** Funções que a página chama (objeto "Android" no JavaScript). */
    inner class Bridge {
        private var out: OutputStream? = null
        private var uri: Uri? = null
        private var arquivo: File? = null
        private var treeMode = false

        @JavascriptInterface
        fun setSource(s: String) {
            pickSource = s
        }

        @JavascriptInterface
        fun getFolderName(): String {
            val u = pastaUri() ?: return ""
            return try {
                val id = DocumentsContract.getTreeDocumentId(u)
                val nome = id.substringAfter(':', "")
                if (nome.isEmpty()) "/" else nome
            } catch (e: Exception) {
                ""
            }
        }

        @JavascriptInterface
        fun chooseFolder() {
            runOnUiThread {
                try {
                    val i = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
                        addFlags(flagsPasta or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                    }
                    startActivityForResult(i, REQ_FOLDER)
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity, "Não consegui abrir o seletor de pastas", Toast.LENGTH_LONG).show()
                }
            }
        }

        @JavascriptInterface
        fun clearFolder() {
            pastaUri()?.let {
                try { contentResolver.releasePersistableUriPermission(it, flagsPasta) } catch (_: Exception) {}
            }
            prefs.edit().remove("pasta").apply()
        }

        @JavascriptInterface
        fun setTheme(escuro: Boolean) {
            runOnUiThread {
                val barra = Color.parseColor(if (escuro) "#1b2027" else "#ffffff")
                val fundo = Color.parseColor(if (escuro) "#12151a" else "#f6f7f9")
                window.statusBarColor = barra
                window.navigationBarColor = fundo
                web.setBackgroundColor(fundo)
                var f = window.decorView.systemUiVisibility
                if (Build.VERSION.SDK_INT >= 23) {
                    f = if (escuro) f and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
                    else f or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                }
                if (Build.VERSION.SDK_INT >= 26) {
                    f = if (escuro) f and View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv()
                    else f or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                }
                window.decorView.systemUiVisibility = f
            }
        }

        @JavascriptInterface
        fun begin(name: String): Boolean {
            treeMode = false
            arquivo = null
            uri = null
            out = null
            val tree = pastaUri()
            if (tree != null) {
                try {
                    if (beginTree(tree, name)) return true
                } catch (e: Exception) {
                }
                treeMode = false
                uri = null
                out = null
                runOnUiThread {
                    Toast.makeText(
                        this@MainActivity,
                        "Não consegui usar a pasta escolhida. Salvando em Downloads.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            return try {
                if (Build.VERSION.SDK_INT >= 29) beginQ(name) else beginLegacy(name)
            } catch (e: Exception) {
                false
            }
        }

        /** Pasta personalizada escolhida nas configurações. */
        private fun beginTree(tree: Uri, name: String): Boolean {
            val pai = DocumentsContract.buildDocumentUriUsingTree(
                tree, DocumentsContract.getTreeDocumentId(tree)
            )
            val doc = DocumentsContract.createDocument(contentResolver, pai, "application/pdf", name)
                ?: return false
            uri = doc
            treeMode = true
            out = contentResolver.openOutputStream(doc)
            return out != null
        }

        private fun beginQ(name: String): Boolean {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, name)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            out = uri?.let { contentResolver.openOutputStream(it) }
            return out != null
        }

        /** Android 5 a 9: grava direto na pasta Downloads. */
        private fun beginLegacy(name: String): Boolean {
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            dir.mkdirs()
            val base = name.removeSuffix(".pdf")
            var f = File(dir, name)
            var n = 1
            while (f.exists()) {
                f = File(dir, "$base ($n).pdf")
                n++
            }
            arquivo = f
            out = FileOutputStream(f)
            return true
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
            val f = arquivo
            if (f != null) {
                MediaScannerConnection.scanFile(
                    this@MainActivity, arrayOf(f.absolutePath), arrayOf("application/pdf"), null
                )
            } else if (!treeMode) {
                finalizarQ()
            }
            runOnUiThread {
                Toast.makeText(this@MainActivity, "PDF salvo em Downloads", Toast.LENGTH_LONG).show()
            }
            true
        } catch (e: Exception) {
            false
        }

        private fun finalizarQ() {
            val values = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
            contentResolver.update(uri!!, values, null, null)
        }

        @JavascriptInterface
        fun abort() {
            try { out?.close() } catch (_: Exception) {}
            out = null
            arquivo?.let { try { it.delete() } catch (_: Exception) {} }
            arquivo = null
            uri?.let {
                try {
                    if (treeMode) DocumentsContract.deleteDocument(contentResolver, it)
                    else contentResolver.delete(it, null, null)
                } catch (_: Exception) {}
            }
            uri = null
        }
    }

    companion object {
        private const val REQ_FILES = 1001
        private const val REQ_PERM = 1002
        private const val REQ_FOLDER = 1003
    }
}
