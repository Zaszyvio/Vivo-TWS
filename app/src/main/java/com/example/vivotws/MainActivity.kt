package com.example.vivotws

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val LOCAL_VERSION_CODE = 4
private const val LOCAL_VERSION_NAME = "v1.1.1"
private const val VERSION_JSON_URL = "https://raw.githubusercontent.com/Zaszyvio/Vivo-TWS/main/version.json"
private const val DEFAULT_APK_URL = "https://github.com/Zaszyvio/Vivo-TWS/raw/refs/heads/main/vivo-store-latest.apk"
private const val PREFS_NAME = "vivo_liquid_store_v1"
private const val KEY_LAST_CRASH = "last_crash_log"

data class DayRosterSummary(
    val dayLabel: String,
    val dateStr: String,
    val shortDate: String,
    val fullDay: List<String>,
    val morning: List<String>,
    val night: List<String>
)

data class StoreStockItem(
    val id: String,
    val model: String,
    val color: String,
    val category: String,
    val stock: Int,
    val sold: Int
)

data class RemoteUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val notes: String
)

private data class LiquidPalette(
    val isDark: Boolean,
    val pageBg: androidx.compose.ui.graphics.Color,
    val text: androidx.compose.ui.graphics.Color,
    val muted: androidx.compose.ui.graphics.Color,
    val blue: androidx.compose.ui.graphics.Color,
    val blueAccent: androidx.compose.ui.graphics.Color,
    val surfaceSoft: androidx.compose.ui.graphics.Color,
    val surfaceBorder: androidx.compose.ui.graphics.Color,
    val glassHighlight: androidx.compose.ui.graphics.Color,
    val inputBg: androidx.compose.ui.graphics.Color
)

private fun getLiquidPalette(isDark: Boolean): LiquidPalette = if (isDark) {
    LiquidPalette(
        isDark = true,
        pageBg = androidx.compose.ui.graphics.Color(0xFF05070C),
        text = androidx.compose.ui.graphics.Color(0xFFF8FAFC),
        muted = androidx.compose.ui.graphics.Color(0xFF94A3B8),
        blue = androidx.compose.ui.graphics.Color(0xFF3B82F6),
        blueAccent = androidx.compose.ui.graphics.Color(0xFF93C5FD),
        surfaceSoft = androidx.compose.ui.graphics.Color(0x1AFFFFFF),
        surfaceBorder = androidx.compose.ui.graphics.Color(0x40FFFFFF),
        glassHighlight = androidx.compose.ui.graphics.Color(0x33FFFFFF),
        inputBg = androidx.compose.ui.graphics.Color(0x22FFFFFF)
    )
} else {
    LiquidPalette(
        isDark = false,
        pageBg = androidx.compose.ui.graphics.Color(0xFFF1F5F9),
        text = androidx.compose.ui.graphics.Color(0xFF0F172A),
        muted = androidx.compose.ui.graphics.Color(0xFF64748B),
        blue = androidx.compose.ui.graphics.Color(0xFF2563EB),
        blueAccent = androidx.compose.ui.graphics.Color(0xFF1D4ED8),
        surfaceSoft = androidx.compose.ui.graphics.Color(0x73FFFFFF),
        surfaceBorder = androidx.compose.ui.graphics.Color(0x55FFFFFF),
        glassHighlight = androidx.compose.ui.graphics.Color(0xAAFFFFFF),
        inputBg = androidx.compose.ui.graphics.Color(0xD9FFFFFF)
    )
}

private data class UiStrings(
    val badgeRole: String,
    val darkBtn: String,
    val lightBtn: String,
    val accountTitle: String,
    val displayNameHint: String,
    val emailHint: String,
    val saveAccount: String,
    val a11yTitle: String,
    val btnOpacityLabel: String,
    val tabOpacityLabel: String,
    val fontScaleLabel: String,
    val dropletScaleLabel: String,
    val langUpdateTitle: String,
    val releaseNotesBtn: String,
    val checkUpdateBtn: String,
    val latestVersionFmt: String
)

private fun getUiStrings(lang: String): UiStrings = when (lang) {
    "en" -> UiStrings(
        badgeRole = "Manager",
        darkBtn = "Dark",
        lightBtn = "Light",
        accountTitle = "Account & Store",
        displayNameHint = "Display Name",
        emailHint = "Email (name@gmail.com)",
        saveAccount = "Save Account",
        a11yTitle = "Droplet Glass & Display",
        btnOpacityLabel = "Glass Opacity",
        tabOpacityLabel = "Dock Opacity",
        fontScaleLabel = "Font Scale",
        dropletScaleLabel = "Droplet Shine",
        langUpdateTitle = "Language & Updates",
        releaseNotesBtn = "Release Notes",
        checkUpdateBtn = "Check Update",
        latestVersionFmt = "Up to date (%s)"
    )
    "ms" -> UiStrings(
        badgeRole = "Pengurus",
        darkBtn = "Gelap",
        lightBtn = "Cerah",
        accountTitle = "Akaun & Kedai",
        displayNameHint = "Nama Paparan",
        emailHint = "Emel (name@gmail.com)",
        saveAccount = "Simpan Akaun",
        a11yTitle = "Kaca Titisan & Paparan",
        btnOpacityLabel = "Kelegapan Kaca",
        tabOpacityLabel = "Kelegapan Bar Bawah",
        fontScaleLabel = "Saiz Fon",
        dropletScaleLabel = "Kilauan Titisan",
        langUpdateTitle = "Bahasa & Kemas Kini",
        releaseNotesBtn = "Nota Keluaran",
        checkUpdateBtn = "Semak Kemas Kini",
        latestVersionFmt = "Versi terkini (%s)"
    )
    else -> UiStrings(
        badgeRole = "店长端",
        darkBtn = "暗黑",
        lightBtn = "浅色",
        accountTitle = "账号与门店",
        displayNameHint = "显示名称",
        emailHint = "邮箱 (name@gmail.com)",
        saveAccount = "保存账号",
        a11yTitle = "水滴玻璃与显示",
        btnOpacityLabel = "玻璃透明度",
        tabOpacityLabel = "底栏透明度",
        fontScaleLabel = "字体大小",
        dropletScaleLabel = "水滴光泽强度",
        langUpdateTitle = "语言与更新",
        releaseNotesBtn = "更新日志",
        checkUpdateBtn = "检查更新",
        latestVersionFmt = "已是最新版本 (%s)"
    )
}

class MainActivity : ComponentActivity() {
    private var pendingApkFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        installCrashRecorder()
        super.onCreate(savedInstanceState)
        setContent {
            VivoLiquidGlassApp(
                onDownloadAndInstallApk = { apkUrl, onProgress, onFinish ->
                    downloadAndInstallApk(apkUrl, onProgress, onFinish)
                }
            )
        }
    }

    private fun installCrashRecorder() {
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val timeStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                val stackLines = throwable.stackTrace.take(8).joinToString("\n") { "  at $it" }
                val summary = buildString {
                    append("时间: $timeStr\n")
                    append("线程: ${thread.name}\n")
                    append("异常: ${throwable.javaClass.name}: ${throwable.message ?: "无详细信息"}\n")
                    append(stackLines)
                }
                getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_LAST_CRASH, summary)
                    .commit()
            } catch (_: Exception) {
            }
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    override fun onResume() {
        super.onResume()
        val file = pendingApkFile
        if (file != null && file.exists() && canInstallFromUnknownSources()) {
            pendingApkFile = null
            installApkFile(file)
        }
    }

    private fun canInstallFromUnknownSources(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun installApkFile(apkFile: File) {
        if (!apkFile.exists()) {
            Toast.makeText(this, "安装包不存在", Toast.LENGTH_SHORT).show()
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !packageManager.canRequestPackageInstalls()) {
            pendingApkFile = apkFile
            Toast.makeText(this, "请先允许此应用安装未知应用", Toast.LENGTH_LONG).show()
            try {
                val intent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            } catch (_: Exception) {
                Toast.makeText(this, "请在设置中开启未知来源安装权限", Toast.LENGTH_LONG).show()
            }
            return
        }

        try {
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", apkFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "调起安装失败: ${e.localizedMessage ?: "未知错误"}", Toast.LENGTH_LONG).show()
        }
    }

    fun downloadAndInstallApk(
        apkUrl: String,
        onProgress: (String) -> Unit,
        onFinish: (Boolean, String) -> Unit
    ) {
        val safeUrl = sanitizeApkUrl(apkUrl)
        Thread {
            try {
                val conn = (URL(safeUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 20000
                    readTimeout = 60000
                    instanceFollowRedirects = true
                    useCaches = false
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    conn.disconnect()
                    Handler(Looper.getMainLooper()).post {
                        onFinish(false, "下载失败 (HTTP $code)")
                    }
                    return@Thread
                }

                val total = conn.contentLength.toLong()
                val dir = File(cacheDir, "updates").apply { mkdirs() }
                val outFile = File(dir, "vivo-store-latest.apk")

                conn.inputStream.use { input ->
                    FileOutputStream(outFile).use { output ->
                        val buf = ByteArray(8192)
                        var downloaded = 0L
                        var read: Int
                        while (input.read(buf).also { read = it } != -1) {
                            output.write(buf, 0, read)
                            downloaded += read
                            if (total > 0) {
                                val pct = ((downloaded * 100) / total).toInt().coerceIn(0, 100)
                                Handler(Looper.getMainLooper()).post {
                                    onProgress("正在下载更新 $pct%...")
                                }
                            }
                        }
                        output.flush()
                    }
                }
                conn.disconnect()

                Handler(Looper.getMainLooper()).post {
                    onFinish(true, "下载完成，正在调起安装...")
                    installApkFile(outFile)
                }
            } catch (e: Exception) {
                Handler(Looper.getMainLooper()).post {
                    onFinish(false, "下载失败: ${e.localizedMessage ?: "网络异常"}")
                }
            }
        }.start()
    }
}

private fun sanitizeApkUrl(rawUrl: String): String {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty() || trimmed.contains("你的域名") || trimmed.contains("仓库网址")) {
        return DEFAULT_APK_URL
    }
    return trimmed
}

private fun fetchRemoteUpdate(onResult: (RemoteUpdateInfo?, String?) -> Unit) {
    Thread {
        try {
            val conn = (URL(VERSION_JSON_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                requestMethod = "GET"
                useCaches = false
            }
            val code = conn.responseCode
            if (code == 200) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val info = RemoteUpdateInfo(
                    versionCode = json.optInt("versionCode", LOCAL_VERSION_CODE),
                    versionName = json.optString("versionName", LOCAL_VERSION_NAME),
                    apkUrl = sanitizeApkUrl(
                        json.optString("apkUrl", json.optString("downloadUrl", DEFAULT_APK_URL))
                    ),
                    notes = json.optString("notes", json.optString("changelog", ""))
                )
                Handler(Looper.getMainLooper()).post { onResult(info, null) }
            } else {
                Handler(Looper.getMainLooper()).post { onResult(null, "检查失败 (HTTP $code)") }
            }
            conn.disconnect()
        } catch (e: Exception) {
            Handler(Looper.getMainLooper()).post {
                onResult(null, "网络错误: ${e.localizedMessage ?: "无法连接"}")
            }
        }
    }.start()
}

private fun defaultStocks(): List<StoreStockItem> = listOf(
    StoreStockItem("1", "Vivo V40 5G", "Stellar Silver", "Phone", 5, 2),
    StoreStockItem("2", "Vivo V40 Pro", "Moonlight White", "Phone", 3, 1),
    StoreStockItem("3", "Vivo Y28", "Gleaming Orange", "Phone", 6, 4),
    StoreStockItem("4", "Vivo TWS 3e", "Dark Indigo", "Accessory", 8, 5)
)

private fun loadStocks(raw: String?): List<StoreStockItem> {
    if (raw.isNullOrBlank()) return defaultStocks()
    return try {
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val model = o.optString("model", "").trim()
            if (model.isEmpty()) return@mapNotNull null
            StoreStockItem(
                id = o.optString("id", "$i"),
                model = model,
                color = o.optString("color", "Standard"),
                category = o.optString("category", "Phone"),
                stock = o.optInt("stock", 0).coerceAtLeast(0),
                sold = o.optInt("sold", 0).coerceAtLeast(0)
            )
        }.ifEmpty { defaultStocks() }
    } catch (_: Exception) {
        defaultStocks()
    }
}

private fun saveStocksJson(list: List<StoreStockItem>): String {
    val arr = JSONArray()
    list.forEach { item ->
        arr.put(
            JSONObject().apply {
                put("id", item.id)
                put("model", item.model)
                put("color", item.color)
                put("category", item.category)
                put("stock", item.stock)
                put("sold", item.sold)
            }
        )
    }
    return arr.toString()
}

private fun parseStockArray(arr: JSONArray): List<StoreStockItem> {
    val result = mutableListOf<StoreStockItem>()
    for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val model = o.optString("model", o.optString("Model", "")).trim()
        if (model.isEmpty()) continue
        val rawCat = o.optString("category", o.optString("Category", "Phone")).trim()
        val normCat = if (rawCat.contains("acc", true) || rawCat.contains("tws", true)) "Accessory" else "Phone"
        val rowNum = o.optInt("row", i + 1)
        result.add(
            StoreStockItem(
                id = o.optString("id", "${rowNum}_$i"),
                model = model,
                color = o.optString("color", o.optString("Color", "Standard")).trim().ifEmpty { "Standard" },
                category = normCat.ifEmpty { "Phone" },
                stock = o.optInt("stock", o.optInt("Stock", 0)).coerceAtLeast(0),
                sold = o.optInt("sold", o.optInt("Sold", 0)).coerceAtLeast(0)
            )
        )
    }
    return result
}

private fun pullGoogleSheetData(
    scriptUrl: String,
    onResult: (List<StoreStockItem>?, Map<String, String>?, Map<Int, String>?, String?) -> Unit
) {
    val cleanUrl = scriptUrl.trim()
    if (cleanUrl.isEmpty()) {
        onResult(null, null, null, "请先填写 Google Apps Script URL")
        return
    }
    Thread {
        try {
            val sep = if (cleanUrl.contains("?")) "&" else "?"
            val reqUrl = URL("${cleanUrl}${sep}action=pull&t=${System.currentTimeMillis()}")
            val conn = (reqUrl.openConnection() as HttpURLConnection).apply {
                connectTimeout = 12000
                readTimeout = 12000
                requestMethod = "GET"
                instanceFollowRedirects = true
                useCaches = false
            }
            val code = conn.responseCode
            val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader()?.use { it.readText() } ?: ""
            conn.disconnect()

            if (code !in 200..299) {
                Handler(Looper.getMainLooper()).post { onResult(null, null, null, "拉取失败 (HTTP $code)") }
                return@Thread
            }

            val token = JSONTokener(body).nextValue()
            var parsedStocks: List<StoreStockItem>? = null
            val parsedShifts = mutableMapOf<String, String>()
            val parsedNames = mutableMapOf<Int, String>()

            when (token) {
                is JSONArray -> {
                    val items = parseStockArray(token)
                    if (items.isNotEmpty()) parsedStocks = items
                }
                is JSONObject -> {
                    val stockArr = token.optJSONArray("stocks")
                        ?: token.optJSONArray("inventory")
                        ?: token.optJSONArray("data")
                        ?: token.optJSONArray("items")
                    if (stockArr != null) {
                        val items = parseStockArray(stockArr)
                        if (items.isNotEmpty()) parsedStocks = items
                    }

                    val shiftObj = token.optJSONObject("shifts") ?: token.optJSONObject("schedule")
                    if (shiftObj != null) {
                        val keys = shiftObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            val v = shiftObj.optString(k, "")
                            if (v.isNotEmpty()) parsedShifts[k] = v
                        }
                    }

                    val namesArr = token.optJSONArray("staffNames") ?: token.optJSONArray("names")
                    if (namesArr != null) {
                        for (i in 0 until minOf(4, namesArr.length())) {
                            val n = namesArr.optString(i, "").trim()
                            if (n.isNotEmpty()) parsedNames[i] = n
                        }
                    }
                }
            }

            Handler(Looper.getMainLooper()).post {
                onResult(
                    parsedStocks,
                    parsedShifts.ifEmpty { null },
                    parsedNames.ifEmpty { null },
                    null
                )
            }
        } catch (e: Exception) {
            Handler(Looper.getMainLooper()).post {
                onResult(null, null, null, "同步出错: ${e.localizedMessage ?: "请检查链接或权限"}")
            }
        }
    }.start()
}

private fun pushGoogleSheetData(
    scriptUrl: String,
    stocks: List<StoreStockItem>,
    shifts: Map<String, String>,
    staffNames: Map<Int, String>,
    onDone: (Boolean, String) -> Unit
) {
    val cleanUrl = scriptUrl.trim()
    if (cleanUrl.isEmpty()) return
    val payload = JSONObject().apply {
        put("action", "sync")
        put("stocks", JSONArray(saveStocksJson(stocks)))
        put("shifts", JSONObject().apply {
            shifts.forEach { (k, v) -> put(k, v) }
        })
        put("staffNames", JSONArray().apply {
            for (i in 0..3) put(staffNames[i] ?: "")
        })
    }.toString()

    Thread {
        try {
            val conn = (URL(cleanUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 12000
                readTimeout = 12000
                requestMethod = "POST"
                doOutput = true
                instanceFollowRedirects = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
            conn.outputStream.use { os ->
                os.write(payload.toByteArray(Charsets.UTF_8))
            }
            val code = conn.responseCode
            conn.disconnect()
            Handler(Looper.getMainLooper()).post {
                if (code in 200..302) {
                    onDone(true, "已同步到 Google Sheets")
                } else {
                    onDone(false, "推送状态 HTTP $code")
                }
            }
        } catch (e: Exception) {
            Handler(Looper.getMainLooper()).post {
                onDone(false, "推送失败: ${e.localizedMessage ?: "网络异常"}")
            }
        }
    }.start()
}

private fun fetchQrBitmap(urlText: String, onLoaded: (Bitmap?) -> Unit) {
    val clean = sanitizeApkUrl(urlText)
    val encoded = URLEncoder.encode(clean, "UTF-8")
    val api = "https://api.qrserver.com/v1/create-qr-code/?size=320x320&data=$encoded"
    Thread {
        try {
            val conn = (URL(api).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
            }
            val bmp = if (conn.responseCode == 200) BitmapFactory.decodeStream(conn.inputStream) else null
            conn.disconnect()
            Handler(Looper.getMainLooper()).post { onLoaded(bmp) }
        } catch (_: Exception) {
            Handler(Looper.getMainLooper()).post { onLoaded(null) }
        }
    }.start()
}

private fun buildWeekRosterSummaries(
    anchorDate: LocalDate,
    staffNames: Map<Int, String>,
    shifts: Map<String, String>
): List<DayRosterSummary> {
    val monday = anchorDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val dayNames = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
    val fmt = DateTimeFormatter.ofPattern("MM/dd")
    return (0..6).map { offset ->
        val d = monday.plusDays(offset.toLong())
        val fullDay = mutableListOf<String>()
        val morning = mutableListOf<String>()
        val night = mutableListOf<String>()

        for (i in 0..3) {
            val code = shifts["${i}_$d"] ?: ""
            val name = staffNames[i]?.trim().takeUnless { it.isNullOrEmpty() } ?: "员工 $i"
            when (code) {
                "FULL", "早晚", "全天", "full day" -> fullDay.add(name)
                "M", "早", "早班" -> morning.add(name)
                "N", "晚", "晚班" -> night.add(name)
            }
        }

        DayRosterSummary(
            dayLabel = dayNames[offset],
            dateStr = d.toString(),
            shortDate = d.format(fmt),
            fullDay = fullDay,
            morning = morning,
            night = night
        )
    }
}

private fun formatWeekRosterText(shopTitle: String, summaries: List<DayRosterSummary>): String {
    val sb = StringBuilder()
    sb.append("$shopTitle 周排班表\n")
    summaries.forEach { day ->
        sb.append("\n${day.dayLabel} (${day.shortDate})\n")
        sb.append("- 全天: ${if (day.fullDay.isEmpty()) "-" else day.fullDay.joinToString(", ")}\n")
        sb.append("- 早班: ${if (day.morning.isEmpty()) "-" else day.morning.joinToString(", ")}\n")
        sb.append("- 晚班: ${if (day.night.isEmpty()) "-" else day.night.joinToString(", ")}\n")
    }
    return sb.toString()
}

private fun createRosterBitmapAndGetUri(
    context: Context,
    title: String,
    days: List<DayRosterSummary>
): Uri {
    val width = 760
    val headerH = 128
    val rowH = 112
    val footerH = 44
    val height = headerH + days.size * rowH + footerH

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val bgPaint = Paint().apply {
        shader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            intArrayOf(
                Color.parseColor("#020617"),
                Color.parseColor("#0F172A"),
                Color.parseColor("#1E3A8A")
            ),
            null,
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 32f
        isFakeBoldText = true
    }
    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#93C5FD")
        textSize = 20f
    }
    canvas.drawText(title.ifEmpty { "Vivo The Waterfront Shop" }, 40f, 62f, titlePaint)
    canvas.drawText("Weekly Schedule (${days.first().shortDate} - ${days.last().shortDate})", 40f, 96f, subPaint)

    val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#18FFFFFF") }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#38FFFFFF")
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#882563EB") }
    val dayTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 23f
        isFakeBoldText = true
    }
    val dateTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DBEAFE")
        textSize = 15f
    }
    val lineTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F8FAFC")
        textSize = 21f
    }

    days.forEachIndexed { i, d ->
        val top = (headerH + i * rowH).toFloat()
        val rect = RectF(36f, top, width - 36f, top + rowH - 14f)
        canvas.drawRoundRect(rect, 20f, 20f, cardPaint)
        canvas.drawRoundRect(rect, 20f, 20f, borderPaint)

        val badgeRect = RectF(54f, top + 18f, 150f, top + 80f)
        canvas.drawRoundRect(badgeRect, 14f, 14f, badgePaint)
        canvas.drawText(d.dayLabel, 74f, top + 48f, dayTextPaint)
        canvas.drawText(d.shortDate, 78f, top + 70f, dateTextPaint)

        val lines = mutableListOf<String>()
        if (d.fullDay.isNotEmpty()) lines.add("Full day: ${d.fullDay.joinToString(", ")}")
        if (d.morning.isNotEmpty()) lines.add("Morning: ${d.morning.joinToString(", ")}")
        if (d.night.isNotEmpty()) lines.add("Night: ${d.night.joinToString(", ")}")
        if (lines.isEmpty()) lines.add("-")

        lines.forEachIndexed { li, contentLine ->
            val yPos = if (lines.size == 1) top + 56f else top + 38f + li * 34f
            canvas.drawText(contentLine, 174f, yPos, lineTextPaint)
        }
    }

    val outFile = File(context.cacheDir, "shared_schedule.png")
    FileOutputStream(outFile).use { fos ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
    }
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
}

private fun shiftBadgeStyle(code: String): Triple<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color, String> {
    return when (code) {
        "早班" -> Triple(androidx.compose.ui.graphics.Color(0x4D3B82F6), androidx.compose.ui.graphics.Color.White, "早班")
        "晚班" -> Triple(androidx.compose.ui.graphics.Color(0x4D6366F1), androidx.compose.ui.graphics.Color(0xFFE0E7FF), "晚班")
        "full day" -> Triple(androidx.compose.ui.graphics.Color(0x4D0EA5E9), androidx.compose.ui.graphics.Color.White, "Full")
        "offday" -> Triple(androidx.compose.ui.graphics.Color(0x3894A3B8), androidx.compose.ui.graphics.Color.White, "Off")
        "unpaid leave" -> Triple(androidx.compose.ui.graphics.Color(0x3864748B), androidx.compose.ui.graphics.Color(0xFFE2E8F0), "无薪")
        "annual leave" -> Triple(androidx.compose.ui.graphics.Color(0x4DFFFFFF), androidx.compose.ui.graphics.Color.White, "年假")
        "training" -> Triple(androidx.compose.ui.graphics.Color(0x4D38BDF8), androidx.compose.ui.graphics.Color.White, "培训")
        else -> Triple(androidx.compose.ui.graphics.Color(0x4D3B82F6), androidx.compose.ui.graphics.Color.White, code)
    }
}

/**
 * 动态滑动水滴选择条：
 * 选中时水滴胶囊会顺滑滑到对应选项下方/上方，并在切换瞬间产生水滴弹动与光泽流动。
 */
@Composable
private fun SlidingDropletSelectorRow(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    palette: LiquidPalette,
    fontScale: Float,
    dropletStrength: Float,
    heightDp: Int = 36,
    modifier: Modifier = Modifier
) {
    val shineFactor = dropletStrength.coerceIn(0.2f, 1.5f)
    var moveTick by remember { mutableIntStateOf(0) }

    val stretchX by animateFloatAsState(
        targetValue = if (moveTick % 2 == 1) 1.12f else 1.04f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow),
        label = "chipStretchX"
    )
    val squashY by animateFloatAsState(
        targetValue = if (moveTick % 2 == 1) 0.90f else 0.97f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
        label = "chipSquashY"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "chipDropletPulse")
    val coreAlpha by infiniteTransition.animateFloat(
        initialValue = 0.24f,
        targetValue = 0.44f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "chipCoreAlpha"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(palette.surfaceSoft)
            .border(1.dp, palette.surfaceBorder, RoundedCornerShape(13.dp))
            .padding(3.dp)
    ) {
        val count = items.size.coerceAtLeast(1)
        val spacingPx = 4.dp.toPx()
        val totalInnerWidthPx = constraints.maxWidth.toFloat() - 6.dp.toPx()
        val itemWidthPx = ((totalInnerWidthPx - spacingPx * (count - 1)) / count).coerceAtLeast(1f)
        val targetOffsetPx = selectedIndex * (itemWidthPx + spacingPx)

        val animatedOffsetPx by animateFloatAsState(
            targetValue = targetOffsetPx,
            animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessLow),
            label = "chipOffsetPx"
        )

        if (selectedIndex >= 0) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(animatedOffsetPx.roundToInt(), 0) }
                    .width(itemWidthPx.toDp())
                    .fillMaxHeight()
                    .graphicsLayer {
                        scaleX = stretchX
                        scaleY = squashY
                    }
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                androidx.compose.ui.graphics.Color.White.copy(alpha = (coreAlpha * shineFactor).coerceAtMost(0.65f)),
                                palette.blue.copy(alpha = 0.42f),
                                palette.blueAccent.copy(alpha = 0.14f)
                            ),
                            radius = (itemWidthPx * 0.65f).coerceAtLeast(48f)
                        )
                    )
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f),
                                androidx.compose.ui.graphics.Color.White.copy(alpha = 0.25f),
                                palette.blueAccent.copy(alpha = 0.5f)
                            )
                        ),
                        RoundedCornerShape(10.dp)
                    )
            ) {
                // 柔和月牙反光（无细横线）
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 6.dp, top = 3.dp)
                        .width((itemWidthPx.toDp() * 0.36f).coerceAtLeast(14.dp))
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    androidx.compose.ui.graphics.Color.White.copy(alpha = (0.45f * shineFactor).coerceAtMost(0.7f)),
                                    androidx.compose.ui.graphics.Color.Transparent
                                )
                            )
                        )
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { idx, label ->
                val isSelected = idx == selectedIndex
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) androidx.compose.ui.graphics.Color.White else palette.text,
                    label = "chipLabelColor"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            moveTick++
                            onSelect(idx)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = textColor,
                        fontSize = (11.5 * fontScale).sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassDropletBottomBar(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    palette: LiquidPalette,
    opacity: Float,
    fontScale: Float,
    dropletStrength: Float,
    modifier: Modifier = Modifier
) {
    val barBg = if (palette.isDark) {
        Brush.verticalGradient(
            listOf(
                androidx.compose.ui.graphics.Color(0xFF1E293B).copy(alpha = 0.84f),
                androidx.compose.ui.graphics.Color(0xFF0F172A).copy(alpha = 0.90f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                androidx.compose.ui.graphics.Color.White.copy(alpha = 0.90f),
                androidx.compose.ui.graphics.Color(0xFFE2E8F0).copy(alpha = 0.86f)
            )
        )
    }

    val shineFactor = dropletStrength.coerceIn(0.2f, 1.5f)
    var moveTick by remember { mutableIntStateOf(0) }

    // 切换时水滴先横向拉伸、纵向略扁，再回弹
    val dropletStretchX by animateFloatAsState(
        targetValue = if (moveTick % 2 == 1) 1.13f else 1.04f,
        animationSpec = spring(dampingRatio = 0.40f, stiffness = Spring.StiffnessMediumLow),
        label = "navDropletStretchX"
    )
    val dropletSquashY by animateFloatAsState(
        targetValue = if (moveTick % 2 == 1) 0.89f else 0.97f,
        animationSpec = spring(dampingRatio = 0.44f, stiffness = Spring.StiffnessMediumLow),
        label = "navDropletSquashY"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "navDropletBreath")
    val bubbleGlow by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.48f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "navBubbleGlow"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .shadow(12.dp, RoundedCornerShape(29.dp), clip = false)
            .clip(RoundedCornerShape(29.dp))
            .background(barBg)
            .border(1.dp, palette.surfaceBorder, RoundedCornerShape(29.dp))
            .graphicsLayer { alpha = opacity }
            .padding(5.dp)
    ) {
        val count = tabs.size.coerceAtLeast(1)
        val gapPx = 6.dp.toPx()
        val innerWidthPx = constraints.maxWidth.toFloat() - 10.dp.toPx()
        val tabWidthPx = ((innerWidthPx - gapPx * (count - 1)) / count).coerceAtLeast(1f)
        val targetXPx = selectedIndex * (tabWidthPx + gapPx)

        val animatedXPx by animateFloatAsState(
            targetValue = targetXPx,
            animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessLow),
            label = "navDropletXPx"
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(animatedXPx.roundToInt(), 0) }
                .width(tabWidthPx.toDp())
                .fillMaxHeight()
                .graphicsLayer {
                    scaleX = dropletStretchX
                    scaleY = dropletSquashY
                }
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            androidx.compose.ui.graphics.Color.White.copy(alpha = (bubbleGlow * shineFactor).coerceAtMost(0.7f)),
                            palette.blue.copy(alpha = 0.46f),
                            palette.blueAccent.copy(alpha = 0.16f)
                        ),
                        radius = (tabWidthPx * 0.72f).coerceAtLeast(64f)
                    )
                )
                .border(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(
                            androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f),
                            androidx.compose.ui.graphics.Color.White.copy(alpha = 0.22f),
                            palette.blueAccent.copy(alpha = 0.55f)
                        )
                    ),
                    RoundedCornerShape(24.dp)
                )
        ) {
            // 柔和左上角水珠弧光（替代原本的细直线）
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 10.dp, top = 5.dp)
                    .width((tabWidthPx.toDp() * 0.34f).coerceAtLeast(22.dp))
                    .height(12.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color.White.copy(alpha = (0.48f * shineFactor).coerceAtMost(0.72f)),
                                androidx.compose.ui.graphics.Color.Transparent
                            )
                        )
                    )
            )
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { idx, title ->
                val isSelected = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            moveTick++
                            onSelect(idx)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        color = if (isSelected) androidx.compose.ui.graphics.Color.White else palette.text,
                        fontSize = (13.5 * fontScale).sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { idx, label ->
                val isSelected = idx == selectedIndex
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) androidx.compose.ui.graphics.Color.White else palette.text,
                    label = "chipTextColor"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            pulseTrigger++
                            onSelect(idx)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = textColor,
                        fontSize = (11.5 * fontScale).sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * 底部动态滑动水滴导航栏：
 * 水滴高亮块在“排班 / 库存 / 设置”之间连续滑动、晃动并带动态光泽。
 */
@Composable
private fun GlassDropletBottomBar(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    palette: LiquidPalette,
    opacity: Float,
    fontScale: Float,
    dropletStrength: Float,
    modifier: Modifier = Modifier
) {
    val barBg = if (palette.isDark) {
        Brush.verticalGradient(
            listOf(
                androidx.compose.ui.graphics.Color(0xFF1E293B).copy(alpha = 0.84f),
                androidx.compose.ui.graphics.Color(0xFF0F172A).copy(alpha = 0.90f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                androidx.compose.ui.graphics.Color.White.copy(alpha = 0.90f),
                androidx.compose.ui.graphics.Color(0xFFE2E8F0).copy(alpha = 0.86f)
            )
        )
    }

    val shineFactor = dropletStrength.coerceIn(0.2f, 1.5f)
    var bounceTick by remember { mutableIntStateOf(0) }

    val dropletBounce by animateFloatAsState(
        targetValue = if (bounceTick % 2 == 1) 1.08f else 1.02f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium),
        label = "navDropletBounce"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "navSheenFlow")
    val sheenX by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "navSheenX"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .shadow(12.dp, RoundedCornerShape(29.dp), clip = false)
            .clip(RoundedCornerShape(29.dp))
            .background(barBg)
            .border(1.dp, palette.surfaceBorder, RoundedCornerShape(29.dp))
            .graphicsLayer { alpha = opacity }
            .padding(5.dp)
    ) {
        val count = tabs.size.coerceAtLeast(1)
        val gapPx = 6.dp.toPx()
        val innerWidthPx = constraints.maxWidth.toFloat() - 10.dp.toPx()
        val tabWidthPx = ((innerWidthPx - gapPx * (count - 1)) / count).coerceAtLeast(1f)
        val targetXPx = selectedIndex * (tabWidthPx + gapPx)

        val animatedXPx by animateFloatAsState(
            targetValue = targetXPx,
            animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow),
            label = "navDropletX"
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(animatedXPx.roundToInt(), 0) }
                .width(tabWidthPx.toDp())
                .fillMaxHeight()
                .graphicsLayer {
                    scaleX = dropletBounce
                    scaleY = 1f + (dropletBounce - 1f) * 0.6f
                }
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            androidx.compose.ui.graphics.Color.White.copy(alpha = (0.45f * shineFactor).coerceAtMost(0.68f)),
                            palette.blue.copy(alpha = 0.52f),
                            palette.blueAccent.copy(alpha = 0.22f)
                        ),
                        center = Offset(tabWidthPx * sheenX, 48.dp.toPx() * 0.3f),
                        radius = (tabWidthPx * 0.9f).coerceAtLeast(70f)
                    )
                )
                .border(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(
                            androidx.compose.ui.graphics.Color.White.copy(alpha = 0.95f),
                            palette.blueAccent.copy(alpha = 0.35f)
                        )
                    ),
                    RoundedCornerShape(24.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp)
                    .fillMaxWidth(0.55f)
                    .height(5.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color.Transparent,
                                androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f),
                                androidx.compose.ui.graphics.Color.Transparent
                            )
                        )
                    )
            )
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { idx, title ->
                val isSelected = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            bounceTick++
                            onSelect(idx)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        color = if (isSelected) androidx.compose.ui.graphics.Color.White else palette.text,
                        fontSize = (13.5 * fontScale).sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassCard(
    palette: LiquidPalette,
    opacity: Float,
    sheenStrength: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val sheenAlpha = (0.14f * sheenStrength.coerceIn(0f, 1.5f)).coerceIn(0f, 0.28f)
    val baseGlass = if (palette.isDark) {
        androidx.compose.ui.graphics.Color(0xFF0F172A).copy(alpha = 0.72f)
    } else {
        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.78f)
    }
    val topSheen = if (palette.isDark) {
        androidx.compose.ui.graphics.Color.White.copy(alpha = sheenAlpha)
    } else {
        androidx.compose.ui.graphics.Color.White.copy(alpha = (0.45f + sheenAlpha).coerceAtMost(0.85f))
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = baseGlass,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, palette.surfaceBorder, RoundedCornerShape(22.dp))
            .graphicsLayer { alpha = opacity }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            topSheen,
                            androidx.compose.ui.graphics.Color.Transparent
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun GlassActionButton(
    text: String,
    palette: LiquidPalette,
    opacity: Float,
    fontScale: Float,
    sheenStrength: Float = 1f,
    emphasized: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val sheenAlpha = (0.18f * sheenStrength.coerceIn(0f, 1.5f)).coerceIn(0f, 0.32f)
    val bgBrush = if (emphasized) {
        Brush.verticalGradient(
            listOf(
                palette.blueAccent.copy(alpha = 0.92f),
                palette.blue.copy(alpha = 0.88f)
            )
        )
    } else if (palette.isDark) {
        Brush.verticalGradient(
            listOf(
                androidx.compose.ui.graphics.Color(0xFF334155).copy(alpha = 0.78f + sheenAlpha * 0.4f),
                androidx.compose.ui.graphics.Color(0xFF1E293B).copy(alpha = 0.72f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                androidx.compose.ui.graphics.Color.White.copy(alpha = 0.92f),
                androidx.compose.ui.graphics.Color(0xFFE2E8F0).copy(alpha = 0.82f)
            )
        )
    }
    val fgColor = if (emphasized || palette.isDark) {
        androidx.compose.ui.graphics.Color.White
    } else {
        palette.text
    }

    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgBrush)
            .border(1.dp, if (emphasized) palette.blueAccent else palette.surfaceBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .graphicsLayer { alpha = opacity }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = (13 * fontScale).sp,
            fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Medium,
            color = fgColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun LiquidInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    palette: LiquidPalette
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, fontSize = 13.sp, color = palette.muted) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = palette.text,
            unfocusedTextColor = palette.text,
            focusedContainerColor = palette.inputBg,
            unfocusedContainerColor = palette.inputBg,
            focusedBorderColor = palette.blueAccent,
            unfocusedBorderColor = palette.surfaceBorder,
            cursorColor = palette.blue
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun VivoLiquidGlassApp(
    onDownloadAndInstallApk: (String, (String) -> Unit, (Boolean, String) -> Unit) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }

    var lastCrashLog by remember { mutableStateOf(prefs.getString(KEY_LAST_CRASH, "") ?: "") }
    var isDark by remember { mutableStateOf(prefs.getBoolean("is_dark", true)) }
    val palette = getLiquidPalette(isDark)

    var lang by remember { mutableStateOf(prefs.getString("app_lang", "zh") ?: "zh") }
    val ui = getUiStrings(lang)
    var btnOpacity by remember { mutableFloatStateOf(prefs.getFloat("btn_opacity", 1f)) }
    var tabOpacity by remember { mutableFloatStateOf(prefs.getFloat("tab_opacity", 0.96f)) }
    var fontScale by remember { mutableFloatStateOf(prefs.getFloat("font_scale", 1f)) }
    var dropletStrength by remember { mutableFloatStateOf(prefs.getFloat("droplet_strength", 1f)) }
    var autoSyncCloud by remember { mutableStateOf(prefs.getBoolean("auto_sync_cloud", true)) }

    var currentTab by remember { mutableIntStateOf(0) }
    var showReleaseNotes by remember { mutableStateOf(false) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }

    var sheetUrl by remember { mutableStateOf(prefs.getString("sheet_url", "") ?: "") }
    var stockSyncMsg by remember {
        mutableStateOf(
            if ((prefs.getString("sheet_url", "") ?: "").isNotEmpty())
                "已绑定 Google Sheets"
            else
                "未配置 Google Apps Script URL（当前仅本地保存）"
        )
    }

    var apkQrUrl by remember {
        mutableStateOf(sanitizeApkUrl(prefs.getString("apk_qr_url", DEFAULT_APK_URL) ?: DEFAULT_APK_URL))
    }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }

    var updateStatusText by remember { mutableStateOf(String.format(ui.latestVersionFmt, LOCAL_VERSION_NAME)) }
    var availableUpdate by remember { mutableStateOf<RemoteUpdateInfo?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    var shopTitle by remember {
        mutableStateOf(prefs.getString("shop_title", "Vivo The Waterfront Shop") ?: "Vivo The Waterfront Shop")
    }
    var accountName by remember {
        mutableStateOf(prefs.getString("acc_name", "Alvis") ?: "Alvis")
    }
    var accountEmail by remember {
        mutableStateOf(prefs.getString("acc_email", "manager@vivostore.com") ?: "manager@vivostore.com")
    }

    val staffNames = remember {
        mutableStateMapOf(
            0 to (prefs.getString("staff_0", "Alvis") ?: "Alvis"),
            1 to (prefs.getString("staff_1", "Kabi") ?: "Kabi"),
            2 to (prefs.getString("staff_2", "员工 2") ?: "员工 2"),
            3 to (prefs.getString("staff_3", "员工 3") ?: "员工 3")
        )
    }

    var activeStaff by remember { mutableIntStateOf(0) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }

    val shifts = remember {
        mutableStateMapOf<String, String>().apply {
            prefs.all.forEach { (k, v) ->
                if (k.startsWith("shift_") && v is String) {
                    put(k.removePrefix("shift_"), v)
                }
            }
        }
    }

    val stocks = remember {
        mutableStateListOf<StoreStockItem>().apply {
            addAll(loadStocks(prefs.getString("stocks_json", null)))
        }
    }

    var stockSearch by remember { mutableStateOf("") }
    var stockCatFilter by remember { mutableStateOf("ALL") }
    var newModel by remember { mutableStateOf("") }
    var newColor by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("Phone") }
    var rosterHint by remember { mutableStateOf("已就绪 · 可复制周表或生成排班图片") }
    var isPullingFromSheet by remember { mutableStateOf(false) }

    fun openApkDownload(targetUrl: String) {
        val safeUrl = sanitizeApkUrl(targetUrl)
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "下载安装包"))
        } catch (_: Exception) {
            Toast.makeText(context, "无法打开浏览器下载链接", Toast.LENGTH_SHORT).show()
        }
    }

    fun startInAppUpdate(info: RemoteUpdateInfo) {
        if (isDownloadingUpdate) return
        isDownloadingUpdate = true
        showUpdateDialog = false
        updateStatusText = "准备下载 ${info.versionName}..."
        onDownloadAndInstallApk(
            info.apkUrl,
            { progressMsg -> updateStatusText = progressMsg },
            { ok, msg ->
                isDownloadingUpdate = false
                updateStatusText = msg
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                if (!ok) {
                    openApkDownload(info.apkUrl)
                }
            }
        )
    }

    fun triggerCheckUpdate(showToastIfLatest: Boolean) {
        fetchRemoteUpdate { info, err ->
            if (err != null || info == null) {
                updateStatusText = err ?: "检查更新失败"
                showUpdateDialog = false
                if (showToastIfLatest) {
                    Toast.makeText(context, updateStatusText, Toast.LENGTH_SHORT).show()
                }
                return@fetchRemoteUpdate
            }

            val cleanApkUrl = sanitizeApkUrl(info.apkUrl)
            val hasRealNewVersion = info.versionCode > LOCAL_VERSION_CODE && cleanApkUrl.isNotEmpty()

            if (hasRealNewVersion) {
                availableUpdate = info.copy(apkUrl = cleanApkUrl)
                showUpdateDialog = true
                updateStatusText = "发现新版本 ${info.versionName} (code ${info.versionCode})"
            } else {
                availableUpdate = null
                showUpdateDialog = false
                updateStatusText = String.format(getUiStrings(lang).latestVersionFmt, LOCAL_VERSION_NAME)
                if (showToastIfLatest) {
                    Toast.makeText(context, updateStatusText, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun saveStocksOnly() {
        prefs.edit().putString("stocks_json", saveStocksJson(stocks)).apply()
    }

    fun persistAll(pushCloud: Boolean = false) {
        prefs.edit().apply {
            putBoolean("is_dark", isDark)
            putString("app_lang", lang)
            putFloat("btn_opacity", btnOpacity)
            putFloat("tab_opacity", tabOpacity)
            putFloat("font_scale", fontScale)
            putFloat("droplet_strength", dropletStrength)
            putBoolean("auto_sync_cloud", autoSyncCloud)
            putString("sheet_url", sheetUrl.trim())
            putString("apk_qr_url", sanitizeApkUrl(apkQrUrl))
            putString("shop_title", shopTitle)
            putString("acc_name", accountName)
            putString("acc_email", accountEmail)
            for (i in 0..3) putString("staff_$i", staffNames[i] ?: "")
            shifts.forEach { (k, v) -> putString("shift_$k", v) }
            putString("stocks_json", saveStocksJson(stocks))
            apply()
        }
        if (pushCloud && autoSyncCloud && sheetUrl.trim().isNotEmpty()) {
            stockSyncMsg = "正在同步到 Google Sheets..."
            pushGoogleSheetData(sheetUrl, stocks, shifts, staffNames) { _, msg ->
                stockSyncMsg = msg
            }
        }
    }

    fun pullFromSheetNow() {
        if (isPullingFromSheet) return
        val targetUrl = sheetUrl.trim()
        if (targetUrl.isEmpty()) {
            stockSyncMsg = "请先输入并保存 Google Apps Script URL"
            Toast.makeText(context, stockSyncMsg, Toast.LENGTH_SHORT).show()
            return
        }

        isPullingFromSheet = true
        stockSyncMsg = "正在从 Google Sheets 拉取..."

        pullGoogleSheetData(targetUrl) { remoteStocks, remoteShifts, remoteNames, err ->
            isPullingFromSheet = false
            if (err != null) {
                stockSyncMsg = err
                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                return@pullGoogleSheetData
            }

            if (remoteStocks != null) {
                stocks.clear()
                stocks.addAll(remoteStocks)
            }
            if (remoteShifts != null) {
                shifts.clear()
                shifts.putAll(remoteShifts)
            }
            if (remoteNames != null) {
                remoteNames.forEach { (idx, name) ->
                    staffNames[idx] = name
                }
            }

            persistAll(pushCloud = false)
            stockSyncMsg = "拉取成功 · 库存 ${stocks.size} 项已同步"
            Toast.makeText(context, "已从 Google Sheets 同步最新数据", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(apkQrUrl, currentTab) {
        if (currentTab == 2 && qrBitmap == null) {
            fetchQrBitmap(apkQrUrl) { bmp -> qrBitmap = bmp }
        }
    }

    fun setShift(code: String) {
        val key = "${activeStaff}_${selectedDate}"
        if (code.isBlank()) {
            shifts.remove(key)
            prefs.edit().remove("shift_$key").apply()
        } else {
            shifts[key] = code
            prefs.edit().putString("shift_$key", code).apply()
        }
        if (autoSyncCloud && sheetUrl.trim().isNotEmpty()) {
            pushGoogleSheetData(sheetUrl, stocks, shifts, staffNames) { _, msg ->
                stockSyncMsg = msg
            }
        }
    }

    fun assignRandomForDate(date: LocalDate) {
        val activePool = (0..3)
            .map { idx -> idx to (staffNames[idx]?.trim() ?: "") }
            .filter { (_, name) ->
                name.isNotEmpty() && !name.matches(Regex("^(员工|Staff)\\s*[1-9]\\d*$", RegexOption.IGNORE_CASE))
            }
        val candidates = if (activePool.isNotEmpty()) {
            activePool
        } else {
            (0..3).map { idx -> idx to (staffNames[idx]?.trim().takeUnless { it.isNullOrEmpty() } ?: "员工 $idx") }
        }
        val codes = listOf("full day", "早班", "晚班", "offday")
        val editor = prefs.edit()
        candidates.forEachIndexed { i, (idx, _) ->
            val picked = codes[(i + date.dayOfMonth) % codes.size]
            val key = "${idx}_$date"
            shifts[key] = picked
            editor.putString("shift_$key", picked)
        }
        editor.apply()
        rosterHint = "已为 $date 自动分配排班"
        if (autoSyncCloud && sheetUrl.trim().isNotEmpty()) {
            pushGoogleSheetData(sheetUrl, stocks, shifts, staffNames) { _, msg ->
                stockSyncMsg = msg
            }
        }
    }

    val colorScheme = remember(isDark, palette) {
        if (isDark) {
            darkColorScheme(
                primary = palette.blue,
                background = palette.pageBg,
                surface = palette.pageBg,
                onPrimary = androidx.compose.ui.graphics.Color.White,
                onBackground = palette.text,
                onSurface = palette.text
            )
        } else {
            lightColorScheme(
                primary = palette.blue,
                background = palette.pageBg,
                surface = palette.pageBg,
                onPrimary = androidx.compose.ui.graphics.Color.White,
                onBackground = palette.text,
                onSurface = palette.text
            )
        }
    }

    val monthMeta = remember(currentMonth) {
        val daysInMonth = currentMonth.lengthOfMonth()
        val firstDayOffset = (currentMonth.atDay(1).dayOfWeek.value - 1).coerceIn(0, 6)
        val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7
        Triple(daysInMonth, firstDayOffset, totalCells)
    }

    val shiftsSnapshot = shifts.toMap()
    val namesSnapshot = staffNames.toMap()

    val weekSummaries = remember(selectedDate, namesSnapshot, shiftsSnapshot) {
        buildWeekRosterSummaries(selectedDate, namesSnapshot, shiftsSnapshot)
    }

    val monthlyStats = remember(currentMonth, namesSnapshot, shiftsSnapshot) {
        (0..3).map { idx ->
            val name = namesSnapshot[idx]?.ifBlank { "Staff $idx" } ?: "Staff $idx"
            var workDays = 0
            var offDays = 0
            for (d in 1..currentMonth.lengthOfMonth()) {
                when (shiftsSnapshot["${idx}_${currentMonth.atDay(d)}"]) {
                    "早班", "晚班", "full day", "FULL", "M", "N", "training" -> workDays++
                    "offday", "OFF", "annual leave", "unpaid leave" -> offDays++
                }
            }
            Triple(name, workDays, offDays)
        }
    }

    val filteredStocks = remember(stocks.toList(), stockCatFilter, stockSearch) {
        val q = stockSearch.trim()
        stocks.filter { item ->
            val matchCat = stockCatFilter == "ALL" || item.category.equals(stockCatFilter, ignoreCase = true)
            val matchQ = q.isEmpty() || item.model.contains(q, true) || item.color.contains(q, true)
            matchCat && matchQ
        }
    }

    MaterialTheme(colorScheme = colorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = palette.pageBg
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                if (isDark) {
                                    listOf(
                                        androidx.compose.ui.graphics.Color(0xFF0A1428),
                                        androidx.compose.ui.graphics.Color(0xFF1E3A8A).copy(alpha = 0.42f),
                                        androidx.compose.ui.graphics.Color(0xFF05070C)
                                    )
                                } else {
                                    listOf(
                                        androidx.compose.ui.graphics.Color(0xFFBFDBFE),
                                        androidx.compose.ui.graphics.Color(0xFFF8FAFC),
                                        androidx.compose.ui.graphics.Color(0xFFDBEAFE)
                                    )
                                }
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = shopTitle,
                                    color = palette.text,
                                    fontSize = (17 * fontScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$accountName · ${ui.badgeRole} · $LOCAL_VERSION_NAME" +
                                        if (lastCrashLog.isNotBlank()) " · 有崩溃记录" else "",
                                    color = if (lastCrashLog.isNotBlank()) palette.blueAccent else palette.muted,
                                    fontSize = (11 * fontScale).sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                GlassActionButton(
                                    text = if (isDownloadingUpdate) "下载中" else ui.checkUpdateBtn,
                                    palette = palette,
                                    opacity = btnOpacity,
                                    fontScale = fontScale,
                                    sheenStrength = dropletStrength
                                ) {
                                    triggerCheckUpdate(showToastIfLatest = true)
                                }
                                GlassActionButton(
                                    text = if (isDark) ui.lightBtn else ui.darkBtn,
                                    palette = palette,
                                    opacity = btnOpacity,
                                    fontScale = fontScale,
                                    sheenStrength = dropletStrength
                                ) {
                                    isDark = !isDark
                                    persistAll(pushCloud = false)
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(
                                start = 14.dp,
                                end = 14.dp,
                                top = 4.dp,
                                bottom = 96.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (currentTab == 0) {
                                item(key = "roster_calendar") {
                                    val (daysInMonth, firstDayOffset, totalCells) = monthMeta
                                    GlassCard(palette, btnOpacity, dropletStrength) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${currentMonth.year}年 ${currentMonth.monthValue}月",
                                                color = palette.text,
                                                fontSize = (16 * fontScale).sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                GlassActionButton("上一月", palette, btnOpacity, fontScale, dropletStrength) {
                                                    currentMonth = currentMonth.minusMonths(1)
                                                }
                                                GlassActionButton("下一月", palette, btnOpacity, fontScale, dropletStrength) {
                                                    currentMonth = currentMonth.plusMonths(1)
                                                }
                                            }
                                        }

                                        Spacer(Modifier.height(8.dp))
                                        val staffLabels = (0..3).map { idx ->
                                            staffNames[idx]?.takeIf { it.isNotBlank() } ?: "员工 $idx"
                                        }
                                        SlidingDropletSelectorRow(
                                            items = staffLabels,
                                            selectedIndex = activeStaff,
                                            onSelect = { activeStaff = it },
                                            palette = palette,
                                            fontScale = fontScale,
                                            dropletStrength = dropletStrength,
                                            heightDp = 38
                                        )

                                        Spacer(Modifier.height(10.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            for (week in 0 until (totalCells / 7)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    for (dow in 0..6) {
                                                        val cellIdx = week * 7 + dow
                                                        val dayNum = cellIdx - firstDayOffset + 1
                                                        if (dayNum in 1..daysInMonth) {
                                                            val date = currentMonth.atDay(dayNum)
                                                            val code = shifts["${activeStaff}_$date"] ?: ""
                                                            val isPicked = date == selectedDate
                                                            val (badgeBg, badgeFg, badgeText) = shiftBadgeStyle(code)
                                                            Box(
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .height(46.dp)
                                                                    .clip(RoundedCornerShape(10.dp))
                                                                    .background(
                                                                        if (isPicked) {
                                                                            Brush.verticalGradient(
                                                                                listOf(
                                                                                    androidx.compose.ui.graphics.Color.White.copy(alpha = 0.24f),
                                                                                    palette.blue.copy(alpha = 0.35f)
                                                                                )
                                                                            )
                                                                        } else {
                                                                            Brush.verticalGradient(
                                                                                listOf(palette.surfaceSoft, palette.surfaceSoft)
                                                                            )
                                                                        }
                                                                    )
                                                                    .border(
                                                                        1.dp,
                                                                        if (isPicked) androidx.compose.ui.graphics.Color.White.copy(alpha = 0.75f) else palette.surfaceBorder,
                                                                        RoundedCornerShape(10.dp)
                                                                    )
                                                                    .clickable { selectedDate = date },
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                                    Text(
                                                                        text = "$dayNum",
                                                                        color = palette.text,
                                                                        fontSize = (12 * fontScale).sp,
                                                                        fontWeight = FontWeight.Bold
                                                                    )
                                                                    if (code.isNotEmpty()) {
                                                                        Box(
                                                                            modifier = Modifier
                                                                                .clip(RoundedCornerShape(5.dp))
                                                                                .background(badgeBg)
                                                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                                                        ) {
                                                                            Text(
                                                                                text = badgeText,
                                                                                color = badgeFg,
                                                                                fontSize = (8.5 * fontScale).sp,
                                                                                fontWeight = FontWeight.Bold,
                                                                                maxLines = 1
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        } else {
                                                            Spacer(modifier = Modifier.weight(1f).height(46.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(Modifier.height(10.dp))
                                        val curShift = shifts["${activeStaff}_$selectedDate"] ?: "未排班"
                                        Text(
                                            text = "选中日期: $selectedDate · 当前班次: $curShift",
                                            color = palette.muted,
                                            fontSize = (12 * fontScale).sp
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        val shiftOptions = listOf("full day" to "全天", "早班" to "早班", "晚班" to "晚班", "offday" to "休息")
                                        val selectedShiftIdx = shiftOptions.indexOfFirst { it.first == curShift }.coerceAtLeast(0)
                                        SlidingDropletSelectorRow(
                                            items = shiftOptions.map { it.second },
                                            selectedIndex = if (curShift == "未排班") -1 else selectedShiftIdx,
                                            onSelect = { idx -> setShift(shiftOptions[idx].first) },
                                            palette = palette,
                                            fontScale = fontScale,
                                            dropletStrength = dropletStrength,
                                            heightDp = 36
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            GlassActionButton(
                                                text = "清除当天",
                                                palette = palette,
                                                opacity = btnOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                modifier = Modifier.weight(1f)
                                            ) { setShift("") }
                                            GlassActionButton(
                                                text = "一键排班",
                                                palette = palette,
                                                opacity = btnOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                emphasized = true,
                                                modifier = Modifier.weight(1f)
                                            ) { assignRandomForDate(selectedDate) }
                                        }
                                    }
                                }

                                item(key = "roster_week_summary") {
                                    GlassCard(palette, btnOpacity, dropletStrength) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "周排班总览",
                                                    color = palette.text,
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    GlassActionButton("复制周表", palette, btnOpacity, fontScale, dropletStrength) {
                                                        val txt = formatWeekRosterText(shopTitle, weekSummaries)
                                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                        cm.setPrimaryClip(ClipData.newPlainText("周排班", txt))
                                                        rosterHint = "已复制周排班表到剪贴板"
                                                        Toast.makeText(context, rosterHint, Toast.LENGTH_SHORT).show()
                                                    }
                                                    GlassActionButton("制作时间表", palette, btnOpacity, fontScale, dropletStrength, emphasized = true) {
                                                        Thread {
                                                            try {
                                                                val uri = createRosterBitmapAndGetUri(context, shopTitle, weekSummaries)
                                                                Handler(Looper.getMainLooper()).post {
                                                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                                        type = "image/png"
                                                                        putExtra(Intent.EXTRA_STREAM, uri)
                                                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                                    }
                                                                    rosterHint = "已生成本周时间表图片"
                                                                    context.startActivity(Intent.createChooser(shareIntent, "分享时间表图片"))
                                                                }
                                                            } catch (_: Exception) {
                                                                Handler(Looper.getMainLooper()).post {
                                                                    Toast.makeText(context, "生成图片失败", Toast.LENGTH_SHORT).show()
                                                                }
                                                            }
                                                        }.start()
                                                    }
                                                }
                                            }
                                            Text(
                                                text = rosterHint,
                                                color = palette.muted,
                                                fontSize = (11.5 * fontScale).sp
                                            )
                                            weekSummaries.forEach { day ->
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(palette.surfaceSoft)
                                                        .border(1.dp, palette.surfaceBorder, RoundedCornerShape(12.dp))
                                                        .padding(10.dp)
                                                ) {
                                                    Text(
                                                        text = "${day.dayLabel} (${day.shortDate})",
                                                        color = palette.blueAccent,
                                                        fontSize = (12 * fontScale).sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "全天: ${if (day.fullDay.isEmpty()) "-" else day.fullDay.joinToString(", ")} | 早: ${if (day.morning.isEmpty()) "-" else day.morning.joinToString(", ")} | 晚: ${if (day.night.isEmpty()) "-" else day.night.joinToString(", ")}",
                                                        color = palette.text,
                                                        fontSize = (11 * fontScale).sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                item(key = "roster_month_stats") {
                                    GlassCard(palette, btnOpacity, dropletStrength) {
                                        Text(
                                            text = "每月排班统计 ($currentMonth)",
                                            fontSize = (15 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            for (row in 0..1) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                    for (col in 0..1) {
                                                        val (name, workDays, offDays) = monthlyStats[row * 2 + col]
                                                        Column(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .background(palette.surfaceSoft)
                                                                .border(1.dp, palette.surfaceBorder, RoundedCornerShape(14.dp))
                                                                .padding(10.dp)
                                                        ) {
                                                            Text(
                                                                text = name,
                                                                fontSize = (13.5 * fontScale).sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = palette.text
                                                            )
                                                            Spacer(modifier = Modifier.height(4.dp))
                                                            Text(
                                                                text = "上班: $workDays 天 · 休息/假: $offDays 天",
                                                                fontSize = (12 * fontScale).sp,
                                                                color = palette.muted
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else if (currentTab == 1) {
                                item(key = "stock_sync_card") {
                                    GlassCard(palette, btnOpacity, dropletStrength) {
                                        Text(
                                            text = "Google Sheets 同步",
                                            fontSize = (15 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.weight(1f)) {
                                                LiquidInput(
                                                    value = sheetUrl,
                                                    onValueChange = { sheetUrl = it },
                                                    placeholder = "Google Apps Script URL (https://script.google.com/...)",
                                                    palette = palette
                                                )
                                            }
                                            GlassActionButton("保存", palette, btnOpacity, fontScale, dropletStrength, emphasized = true) {
                                                persistAll(pushCloud = false)
                                                stockSyncMsg = if (sheetUrl.trim().isNotEmpty())
                                                    "已保存 Google Sheets 链接"
                                                else
                                                    "已清空链接"
                                                Toast.makeText(context, stockSyncMsg, Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            GlassActionButton(
                                                text = "拉取库存与排班",
                                                palette = palette,
                                                opacity = btnOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                pullFromSheetNow()
                                            }
                                            GlassActionButton(
                                                text = "立即推送上传",
                                                palette = palette,
                                                opacity = btnOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                emphasized = true,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                if (sheetUrl.trim().isEmpty()) {
                                                    stockSyncMsg = "请先填写 Google Apps Script URL"
                                                    Toast.makeText(context, stockSyncMsg, Toast.LENGTH_SHORT).show()
                                                } else {
                                                    persistAll(pushCloud = true)
                                                }
                                            }
                                        }
                                        Text(
                                            text = stockSyncMsg,
                                            fontSize = (12 * fontScale).sp,
                                            color = palette.blueAccent,
                                            modifier = Modifier.padding(top = 8.dp)
                                        )
                                    }
                                }

                                item(key = "stock_filter_add_card") {
                                    GlassCard(palette, btnOpacity, dropletStrength) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "库存 (${stocks.size})",
                                                fontSize = (14.5 * fontScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.text,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            val catTabs = listOf("ALL" to "全部", "Phone" to "手机", "Accessory" to "配件")
                                            val catIdx = catTabs.indexOfFirst { it.first == stockCatFilter }.coerceAtLeast(0)
                                            SlidingDropletSelectorRow(
                                                items = catTabs.map { it.second },
                                                selectedIndex = catIdx,
                                                onSelect = { idx -> stockCatFilter = catTabs[idx].first },
                                                palette = palette,
                                                fontScale = (fontScale * 0.92f).coerceAtLeast(0.8f),
                                                dropletStrength = dropletStrength,
                                                heightDp = 34,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        LiquidInput(
                                            value = stockSearch,
                                            onValueChange = { stockSearch = it },
                                            placeholder = "型号 / 颜色...",
                                            palette = palette
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.weight(1.2f)) {
                                                LiquidInput(
                                                    value = newModel,
                                                    onValueChange = { newModel = it },
                                                    placeholder = "新增型号",
                                                    palette = palette
                                                )
                                            }
                                            Box(modifier = Modifier.weight(0.9f)) {
                                                LiquidInput(
                                                    value = newColor,
                                                    onValueChange = { newColor = it },
                                                    placeholder = "颜色",
                                                    palette = palette
                                                )
                                            }
                                            GlassActionButton("新增", palette, btnOpacity, fontScale, dropletStrength, emphasized = true) {
                                                if (newModel.isNotBlank()) {
                                                    stocks.add(
                                                        0,
                                                        StoreStockItem(
                                                            id = System.currentTimeMillis().toString(),
                                                            model = newModel.trim(),
                                                            color = newColor.trim().ifEmpty { "Standard" },
                                                            category = newCategory,
                                                            stock = 1,
                                                            sold = 0
                                                        )
                                                    )
                                                    newModel = ""
                                                    newColor = ""
                                                    saveStocksOnly()
                                                    if (autoSyncCloud && sheetUrl.trim().isNotEmpty()) {
                                                        pushGoogleSheetData(sheetUrl, stocks, shifts, staffNames) { _, msg ->
                                                            stockSyncMsg = msg
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        val addCatOptions = listOf("Phone" to "手机", "Accessory" to "配件")
                                        SlidingDropletSelectorRow(
                                            items = addCatOptions.map { it.second },
                                            selectedIndex = if (newCategory == "Phone") 0 else 1,
                                            onSelect = { idx -> newCategory = addCatOptions[idx].first },
                                            palette = palette,
                                            fontScale = fontScale,
                                            dropletStrength = dropletStrength,
                                            heightDp = 36
                                        )
                                    }
                                }

                                items(filteredStocks, key = { it.id }) { item ->
                                    GlassCard(palette, btnOpacity, dropletStrength) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = item.model,
                                                    fontSize = (15.5 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.text
                                                )
                                                Text(
                                                    text = "${item.color} · ${item.category}",
                                                    fontSize = (12 * fontScale).sp,
                                                    color = palette.muted
                                                )
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(androidx.compose.ui.graphics.Color(0x2E3B82F6))
                                                        .border(1.dp, androidx.compose.ui.graphics.Color(0x6693C5FD), RoundedCornerShape(14.dp))
                                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                                ) {
                                                    Text("库存", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = palette.blueAccent)
                                                    Text("${item.stock}", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = palette.text)
                                                }
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(palette.inputBg)
                                                        .border(1.dp, palette.surfaceBorder, RoundedCornerShape(14.dp))
                                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                                ) {
                                                    Text("已售", fontSize = 10.sp, fontWeight = FontWeight.Medium, color = palette.muted)
                                                    Text("${item.sold}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.blueAccent)
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            fun updateStockItem(updated: StoreStockItem) {
                                                val idx = stocks.indexOfFirst { it.id == item.id }
                                                if (idx >= 0) {
                                                    stocks[idx] = updated
                                                    saveStocksOnly()
                                                    if (autoSyncCloud && sheetUrl.trim().isNotEmpty()) {
                                                        pushGoogleSheetData(sheetUrl, stocks, shifts, staffNames) { _, msg ->
                                                            stockSyncMsg = msg
                                                        }
                                                    }
                                                }
                                            }
                                            GlassActionButton(
                                                text = "退货",
                                                palette = palette,
                                                opacity = btnOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                updateStockItem(
                                                    item.copy(
                                                        stock = item.stock + 1,
                                                        sold = (item.sold - 1).coerceAtLeast(0)
                                                    )
                                                )
                                            }
                                            GlassActionButton(
                                                text = "加1",
                                                palette = palette,
                                                opacity = btnOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                emphasized = true,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                updateStockItem(item.copy(stock = item.stock + 1))
                                            }
                                            GlassActionButton(
                                                text = "减1",
                                                palette = palette,
                                                opacity = btnOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                if (item.stock > 0) {
                                                    updateStockItem(
                                                        item.copy(
                                                            stock = item.stock - 1,
                                                            sold = item.sold + 1
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                item(key = "settings_crash_log_card") {
                                    GlassCard(palette, btnOpacity, dropletStrength) {
                                        Text(
                                            text = "上次崩溃诊断日志",
                                            fontSize = (15 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = lastCrashLog.ifBlank { "暂无崩溃记录。如果之前发生过闪退，可复制或清理。" },
                                            fontSize = (11.5 * fontScale).sp,
                                            color = if (lastCrashLog.isNotBlank()) palette.blueAccent else palette.muted
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            GlassActionButton(
                                                text = "复制日志",
                                                palette = palette,
                                                opacity = btnOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                cm.setPrimaryClip(ClipData.newPlainText("崩溃日志", lastCrashLog.ifBlank { "无记录" }))
                                                Toast.makeText(context, "已复制崩溃日志", Toast.LENGTH_SHORT).show()
                                            }
                                            GlassActionButton(
                                                text = "清除记录",
                                                palette = palette,
                                                opacity = btnOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                lastCrashLog = ""
                                                prefs.edit().remove(KEY_LAST_CRASH).apply()
                                                Toast.makeText(context, "已清除崩溃记录", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                }

                                item(key = "settings_qr_card") {
                                    GlassCard(palette, btnOpacity, dropletStrength) {
                                        Text(
                                            text = "App 下载二维码",
                                            fontSize = (15 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.weight(1f)) {
                                                LiquidInput(
                                                    value = apkQrUrl,
                                                    onValueChange = { apkQrUrl = it },
                                                    placeholder = "输入 .apk 下载链接",
                                                    palette = palette
                                                )
                                            }
                                            GlassActionButton("生成二维码", palette, btnOpacity, fontScale, dropletStrength, emphasized = true) {
                                                apkQrUrl = sanitizeApkUrl(apkQrUrl)
                                                persistAll(pushCloud = false)
                                                fetchQrBitmap(apkQrUrl) { bmp ->
                                                    qrBitmap = bmp
                                                    if (bmp == null) {
                                                        Toast.makeText(context, "二维码生成失败，请检查网络", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        GlassActionButton(
                                            text = "直接下载当前 APK",
                                            palette = palette,
                                            opacity = btnOpacity,
                                            fontScale = fontScale,
                                            sheenStrength = dropletStrength,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            openApkDownload(apkQrUrl)
                                        }
                                        if (qrBitmap != null) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .background(androidx.compose.ui.graphics.Color.White)
                                                    .padding(14.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Image(
                                                    bitmap = qrBitmap!!.asImageBitmap(),
                                                    contentDescription = "Download QR",
                                                    modifier = Modifier.size(170.dp)
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = apkQrUrl,
                                                    fontSize = 11.sp,
                                                    color = androidx.compose.ui.graphics.Color(0xFF0F172A),
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }

                                item(key = "settings_account_card") {
                                    GlassCard(palette, btnOpacity, dropletStrength) {
                                        Text(
                                            text = ui.accountTitle,
                                            fontSize = (15 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        LiquidInput(
                                            value = shopTitle,
                                            onValueChange = { shopTitle = it },
                                            placeholder = "门店名称",
                                            palette = palette
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        LiquidInput(
                                            value = accountName,
                                            onValueChange = { accountName = it },
                                            placeholder = ui.displayNameHint,
                                            palette = palette
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        LiquidInput(
                                            value = accountEmail,
                                            onValueChange = { accountEmail = it },
                                            placeholder = ui.emailHint,
                                            palette = palette
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            (0..3).forEach { idx ->
                                                Box(modifier = Modifier.weight(1f)) {
                                                    LiquidInput(
                                                        value = staffNames[idx] ?: "",
                                                        onValueChange = { staffNames[idx] = it },
                                                        placeholder = "员工 $idx",
                                                        palette = palette
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        GlassActionButton(
                                            text = ui.saveAccount,
                                            palette = palette,
                                            opacity = btnOpacity,
                                            fontScale = fontScale,
                                            sheenStrength = dropletStrength,
                                            emphasized = true,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            persistAll(pushCloud = true)
                                            Toast.makeText(context, "账号信息已保存", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }

                                item(key = "settings_visual_card") {
                                    GlassCard(palette, btnOpacity, dropletStrength) {
                                        Text(
                                            text = ui.a11yTitle,
                                            fontSize = (15 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "操作后自动同步云端",
                                                    fontSize = (13.5 * fontScale).sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = palette.text
                                                )
                                                Text(
                                                    text = "修改排班或库存时自动推送到 Google Sheets",
                                                    fontSize = (11.5 * fontScale).sp,
                                                    color = palette.muted
                                                )
                                            }
                                            Switch(
                                                checked = autoSyncCloud,
                                                onCheckedChange = {
                                                    autoSyncCloud = it
                                                    persistAll(pushCloud = false)
                                                }
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("${ui.btnOpacityLabel}: ${(btnOpacity * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.text)
                                        Slider(
                                            value = btnOpacity,
                                            onValueChange = { btnOpacity = it },
                                            onValueChangeFinished = { persistAll() },
                                            valueRange = 0.35f..1f
                                        )

                                        Text("${ui.tabOpacityLabel}: ${(tabOpacity * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.text)
                                        Slider(
                                            value = tabOpacity,
                                            onValueChange = { tabOpacity = it },
                                            onValueChangeFinished = { persistAll() },
                                            valueRange = 0.4f..1f
                                        )

                                        Text("${ui.dropletScaleLabel}: ${(dropletStrength * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.text)
                                        Slider(
                                            value = dropletStrength,
                                            onValueChange = { dropletStrength = it },
                                            onValueChangeFinished = { persistAll() },
                                            valueRange = 0.2f..1.5f
                                        )

                                        Text("${ui.fontScaleLabel}: ${(fontScale * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.text)
                                        Slider(
                                            value = fontScale,
                                            onValueChange = { fontScale = it },
                                            onValueChangeFinished = { persistAll() },
                                            valueRange = 0.85f..1.25f
                                        )
                                    }
                                }

                                item(key = "settings_lang_update_card") {
                                    GlassCard(palette, btnOpacity, dropletStrength) {
                                        Text(
                                            text = ui.langUpdateTitle,
                                            fontSize = (15 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        val langOptions = listOf("zh" to "简体中文", "en" to "English", "ms" to "Bahasa Melayu")
                                        val langIdx = langOptions.indexOfFirst { it.first == lang }.coerceAtLeast(0)
                                        SlidingDropletSelectorRow(
                                            items = langOptions.map { it.second },
                                            selectedIndex = langIdx,
                                            onSelect = { idx ->
                                                val code = langOptions[idx].first
                                                lang = code
                                                updateStatusText = String.format(getUiStrings(code).latestVersionFmt, LOCAL_VERSION_NAME)
                                                persistAll(pushCloud = false)
                                            },
                                            palette = palette,
                                            fontScale = fontScale,
                                            dropletStrength = dropletStrength,
                                            heightDp = 38
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = updateStatusText,
                                            fontSize = (12 * fontScale).sp,
                                            color = palette.muted
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            GlassActionButton(
                                                text = ui.checkUpdateBtn,
                                                palette = palette,
                                                opacity = btnOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                emphasized = true,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                triggerCheckUpdate(showToastIfLatest = true)
                                            }
                                            GlassActionButton(
                                                text = ui.releaseNotesBtn,
                                                palette = palette,
                                                opacity = btnOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                showReleaseNotes = true
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            GlassActionButton(
                                                text = "清理缓存文件",
                                                palette = palette,
                                                opacity = btnOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                var deletedCount = 0
                                                listOf(
                                                    File(context.cacheDir, "updates"),
                                                    File(context.cacheDir, "shared_schedule.png")
                                                ).forEach { target ->
                                                    if (target.exists()) {
                                                        if (target.deleteRecursively()) deletedCount++
                                                    }
                                                }
                                                qrBitmap = null
                                                Toast.makeText(context, "已清理 $deletedCount 项缓存", Toast.LENGTH_SHORT).show()
                                            }
                                            GlassActionButton(
                                                text = "恢复默认库存",
                                                palette = palette,
                                                opacity = btnOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                stocks.clear()
                                                stocks.addAll(defaultStocks())
                                                saveStocksOnly()
                                                Toast.makeText(context, "已恢复默认库存清单", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                GlassDropletBottomBar(
                    tabs = listOf("排班", "库存", "设置"),
                    selectedIndex = currentTab,
                    onSelect = { currentTab = it },
                    palette = palette,
                    opacity = tabOpacity,
                    fontScale = fontScale,
                    dropletStrength = dropletStrength,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                )

                if (showUpdateDialog && availableUpdate != null) {
                    val info = availableUpdate!!
                    AlertDialog(
                        onDismissRequest = { showUpdateDialog = false },
                        title = { Text("发现新版本 ${info.versionName}") },
                        text = {
                            Text(info.notes.ifBlank { "包含最新功能与修复，是否立即在 App 内下载并安装？" })
                        },
                        confirmButton = {
                            Button(
                                onClick = { startInAppUpdate(info) },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.blue)
                            ) {
                                Text("立即更新", color = androidx.compose.ui.graphics.Color.White)
                            }
                        },
                        dismissButton = {
                            OutlinedButton(onClick = { showUpdateDialog = false }) {
                                Text("稍后")
                            }
                        }
                    )
                }

                if (showReleaseNotes) {
                    AlertDialog(
                        onDismissRequest = { showReleaseNotes = false },
                        title = { Text(ui.releaseNotesBtn) },
                        text = {
                            Text(
                                availableUpdate?.notes?.takeIf { it.isNotBlank() }
                                    ?: "当前版本: $LOCAL_VERSION_NAME ($LOCAL_VERSION_CODE)\n支持周排班、生成时间表图片、Google Sheets 同步与 App 内自动下载安装。"
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = { showReleaseNotes = false }) {
                                Text("确定")
                            }
                        }
                    )
                }
            }
        }
    }
}
