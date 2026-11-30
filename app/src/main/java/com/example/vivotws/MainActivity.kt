package com.example.vivotws

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private var pendingApkFile: File? = null
    private var progressDialog: ProgressDialog? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            addJavascriptInterface(UpdateBridge(), "AndroidUpdater")
            loadUrl("file:///android_asset/index.html")
        }

        setContentView(webView)
    }

    private fun getCurrentVersionCode(): Long {
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, 0)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
        } catch (_: Exception) {
            1L
        }
    }

    fun checkForUpdate(versionJsonUrl: String, showNoUpdateToast: Boolean = true) {
        Thread {
            try {
                val conn = (URL(versionJsonUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 15000
                    useCaches = false
                    setRequestProperty("Cache-Control", "no-cache")
                }
                val text = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()

                val json = JSONObject(text)
                val remoteVersionCode = json.optLong("versionCode", 0L)
                val remoteVersionName = json.optString("versionName", "")
                val apkUrl = json.optString("apkUrl", "")
                val changelog = json.optString("changelog", "发现新版本，是否立即更新？")

                val localCode = getCurrentVersionCode()
                runOnUiThread {
                    if (remoteVersionCode > localCode && apkUrl.isNotBlank()) {
                        AlertDialog.Builder(this)
                            .setTitle("发现新版本 $remoteVersionName")
                            .setMessage(changelog)
                            .setPositiveButton("立即更新") { _, _ ->
                                downloadAndInstallApk(apkUrl)
                            }
                            .setNegativeButton("稍后", null)
                            .show()
                    } else if (showNoUpdateToast) {
                        Toast.makeText(this, "当前已是最新版本", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    if (showNoUpdateToast) {
                        Toast.makeText(this, "检查更新失败: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }.start()
    }

    fun downloadAndInstallApk(apkUrl: String) {
        runOnUiThread {
            progressDialog?.dismiss()
            progressDialog = ProgressDialog(this).apply {
                setTitle("正在下载更新")
                setMessage("已下载 0%")
                setCancelable(false)
                show()
            }
        }

        Thread {
            try {
                val url = URL(apkUrl)
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 20000
                    readTimeout = 60000
                    instanceFollowRedirects = true
                }
                val totalLength = conn.contentLength.toLong()
                val updateDir = File(cacheDir, "updates").apply { mkdirs() }
                val outFile = File(updateDir, "vivo-store-latest.apk")

                conn.inputStream.use { input ->
                    FileOutputStream(outFile).use { output ->
                        val buffer = ByteArray(8192)
                        var downloaded = 0L
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalLength > 0) {
                                val percent = ((downloaded * 100) / totalLength).toInt()
                                runOnUiThread {
                                    progressDialog?.setMessage("已下载 $percent%")
                                }
                            }
                        }
                        output.flush()
                    }
                }
                conn.disconnect()

                runOnUiThread {
                    progressDialog?.dismiss()
                    progressDialog = null
                    triggerInstall(outFile)
                }
            } catch (e: Exception) {
                runOnUiThread {
                    progressDialog?.dismiss()
                    progressDialog = null
                    Toast.makeText(this, "下载失败: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    private fun triggerInstall(apkFile: File) {
        if (!apkFile.exists()) {
            Toast.makeText(this, "安装包不存在", Toast.LENGTH_SHORT).show()
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!packageManager.canRequestPackageInstalls()) {
                pendingApkFile = apkFile
                Toast.makeText(this, "请先允许此应用安装未知应用", Toast.LENGTH_LONG).show()
                val intent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
                return
            }
        }

        val apkUri: Uri = FileProvider.getUriForFile(
            this,
            "$packageName.fileprovider",
            apkFile
        )

        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(installIntent)
    }

    override fun onResume() {
        super.onResume()
        val file = pendingApkFile
        if (file != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && packageManager.canRequestPackageInstalls()) {
            pendingApkFile = null
            triggerInstall(file)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }

    inner class UpdateBridge {
        @JavascriptInterface
        fun checkUpdate(versionJsonUrl: String) {
            checkForUpdate(versionJsonUrl, showNoUpdateToast = true)
        }

        @JavascriptInterface
        fun installFromUrl(apkUrl: String) {
            downloadAndInstallApk(apkUrl)
        }
    }
}
