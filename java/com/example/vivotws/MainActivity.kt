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
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

private const val LOCAL_VERSION_CODE = 3
private const val LOCAL_VERSION_NAME = "v1.1.0"
private const val VERSION_JSON_URL = "https://zaszyvio.github.io/Vivo-TWS/version.json"
private const val DEFAULT_APK_URL = "https://github.com/Zaszyvio/Vivo-TWS/raw/refs/heads/main/vivo-store-latest.apk"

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
    val glassStart: androidx.compose.ui.graphics.Color,
    val glassEnd: androidx.compose.ui.graphics.Color,
    val glassBorder: androidx.compose.ui.graphics.Color,
    val surfaceSoft: androidx.compose.ui.graphics.Color,
    val surfaceBorder: androidx.compose.ui.graphics.Color,
    val inputBg: androidx.compose.ui.graphics.Color,
    val tabBarStart: androidx.compose.ui.graphics.Color,
    val tabBarEnd: androidx.compose.ui.graphics.Color,
    val tabBarBorder: androidx.compose.ui.graphics.Color,
    val indicatorStart: androidx.compose.ui.graphics.Color,
    val indicatorEnd: androidx.compose.ui.graphics.Color,
    val indicatorBorder: androidx.compose.ui.graphics.Color,
    val tabText: androidx.compose.ui.graphics.Color,
    val tabActiveText: androidx.compose.ui.graphics.Color
)

private fun getLiquidPalette(isDark: Boolean): LiquidPalette = if (isDark) {
    LiquidPalette(
        isDark = true,
        pageBg = androidx.compose.ui.graphics.Color(0xFF000000),
        text = androidx.compose.ui.graphics.Color(0xFFF8FAFC),
        muted = androidx.compose.ui.graphics.Color(0xFFCBD5E1),
        blue = androidx.compose.ui.graphics.Color(0xFF2563EB),
        blueAccent = androidx.compose.ui.graphics.Color(0xFF93C5FD),
        glassStart = androidx.compose.ui.graphics.Color(0x24FFFFFF),
        glassEnd = androidx.compose.ui.graphics.Color(0x0DFFFFFF),
        glassBorder = androidx.compose.ui.graphics.Color(0x38FFFFFF),
        surfaceSoft = androidx.compose.ui.graphics.Color(0x14FFFFFF),
        surfaceBorder = androidx.compose.ui.graphics.Color(0x33FFFFFF),
        inputBg = androidx.compose.ui.graphics.Color(0x1CFFFFFF),
        tabBarStart = androidx.compose.ui.graphics.Color(0xEB1E293B),
        tabBarEnd = androidx.compose.ui.graphics.Color(0xF50F172A),
        tabBarBorder = androidx.compose.ui.graphics.Color(0x47FFFFFF),
        indicatorStart = androidx.compose.ui.graphics.Color(0x7A3B82F6),
        indicatorEnd = androidx.compose.ui.graphics.Color(0x6B1D4ED8),
        indicatorBorder = androidx.compose.ui.graphics.Color(0xA6FFFFFF),
        tabText = androidx.compose.ui.graphics.Color(0xB8FFFFFF),
        tabActiveText = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    )
} else {
    LiquidPalette(
        isDark = false,
        pageBg = androidx.compose.ui.graphics.Color(0xFFF8FAFC),
        text = androidx.compose.ui.graphics.Color(0xFF0F172A),
        muted = androidx.compose.ui.graphics.Color(0xFF475569),
        blue = androidx.compose.ui.graphics.Color(0xFF2563EB),
        blueAccent = androidx.compose.ui.graphics.Color(0xFF1D4ED8),
        glassStart = androidx.compose.ui.graphics.Color(0xE6FFFFFF),
        glassEnd = androidx.compose.ui.graphics.Color(0xD1EFF6FF),
        glassBorder = androidx.compose.ui.graphics.Color(0x332563EB),
        surfaceSoft = androidx.compose.ui.graphics.Color(0x102563EB),
        surfaceBorder = androidx.compose.ui.graphics.Color(0x2E2563EB),
        inputBg = androidx.compose.ui.graphics.Color(0xEBFFFFFF),
        tabBarStart = androidx.compose.ui.graphics.Color(0xF2FFFFFF),
        tabBarEnd = androidx.compose.ui.graphics.Color(0xEBEFF6FF),
        tabBarBorder = androidx.compose.ui.graphics.Color(0x472563EB),
        indicatorStart = androidx.compose.ui.graphics.Color(0x382563EB),
        indicatorEnd = androidx.compose.ui.graphics.Color(0x4D93C5FD),
        indicatorBorder = androidx.compose.ui.graphics.Color(0x8C2563EB),
        tabText = androidx.compose.ui.graphics.Color(0xA60F172A),
        tabActiveText = androidx.compose.ui.graphics.Color(0xFF1D4ED8)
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
        accountTitle = "Account Settings",
        displayNameHint = "Display Name",
        emailHint = "Email (name@gmail.com)",
        saveAccount = "Save Account",
        a11yTitle = "Accessibility",
        btnOpacityLabel = "Button Opacity",
        tabOpacityLabel = "Bottom Bar Opacity",
        fontScaleLabel = "Font Size",
        langUpdateTitle = "Language & Updates",
        releaseNotesBtn = "Release Notes",
        checkUpdateBtn = "Check Update",
        latestVersionFmt = "Up to date (%s)"
    )
    "ms" -> UiStrings(
        badgeRole = "Pengurus",
        darkBtn = "Gelap",
        lightBtn = "Cerah",
        accountTitle = "Tetapan Akaun",
        displayNameHint = "Nama Paparan",
        emailHint = "Emel (name@gmail.com)",
        saveAccount = "Simpan Akaun",
        a11yTitle = "Kebolehcapaian",
        btnOpacityLabel = "Kelegapan Butang",
        tabOpacityLabel = "Kelegapan Bar Bawah",
        fontScaleLabel = "Saiz Fon",
        langUpdateTitle = "Bahasa & Kemas Kini",
        releaseNotesBtn = "Nota Keluaran",
        checkUpdateBtn = "Semak Kemas Kini",
        latestVersionFmt = "Versi terkini (%s)"
    )
    else -> UiStrings(
        badgeRole = "店长端",
        darkBtn = "暗黑",
        lightBtn = "浅色",
        accountTitle = "账号设置",
        displayNameHint = "显示名称",
        emailHint = "邮箱 (name@gmail.com)",
        saveAccount = "保存账号",
        a11yTitle = "无障碍设置",
        btnOpacityLabel = "按键透明度",
        tabOpacityLabel = "底部选择栏透明度",
        fontScaleLabel = "字体大小",
        langUpdateTitle = "语言与更新",
        releaseNotesBtn = "更新日志",
        checkUpdateBtn = "检查更新",
        latestVersionFmt = "已是最新版本 (%s)"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VivoLiquidGlassApp()
        }
    }
}

private fun generateBlackWhiteSplitIcon(context: Context): File {
    val size = 1024
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    canvas.drawColor(Color.parseColor("#09090B"))

    val topWhiteCut = Path().apply {
        moveTo(size * 0.42f, 0f)
        lineTo(size.toFloat(), 0f)
        lineTo(size.toFloat(), size * 0.58f)
        close()
    }
    canvas.drawPath(topWhiteCut, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    })

    val bottomCut = Path().apply {
        moveTo(0f, size * 0.62f)
        lineTo(size * 0.38f, size.toFloat())
        lineTo(0f, size.toFloat())
        close()
    }
    canvas.drawPath(bottomCut, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#27272A")
        style = Paint.Style.FILL
    })

    val frameRect = RectF(150f, 150f, size - 150f, size - 150f)
    canvas.drawRoundRect(
        frameRect,
        180f,
        180f,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#71717A")
            style = Paint.Style.STROKE
            strokeWidth = 10f
        }
    )

    val leftHalfClip = Path().apply {
        addRect(0f, 0f, size * 0.5f, size.toFloat(), Path.Direction.CW)
    }
    val rightHalfClip = Path().apply {
        addRect(size * 0.5f, 0f, size.toFloat(), size.toFloat(), Path.Direction.CW)
    }

    val mPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 430f
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
    }
    val mY = size * 0.64f

    canvas.save()
    canvas.clipPath(leftHalfClip)
    mPaint.color = Color.WHITE
    canvas.drawText("M", size / 2f, mY, mPaint)
    canvas.restore()

    canvas.save()
    canvas.clipPath(rightHalfClip)
    mPaint.color = Color.parseColor("#09090B")
    canvas.drawText("M", size / 2f, mY, mPaint)
    canvas.restore()

    canvas.save()
    canvas.clipPath(rightHalfClip)
    val mStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 430f
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 14f
    }
    canvas.drawText("M", size / 2f, mY, mStrokePaint)
    canvas.restore()

    val outFile = File(context.cacheDir, "manage_bw_icon.png")
    FileOutputStream(outFile).use { fos ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
    }
    return outFile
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
                    apkUrl = sanitizeApkUrl(json.optString("apkUrl", DEFAULT_APK_URL)),
                    notes = json.optString("notes", "")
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

@Composable
fun VivoLiquidGlassApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("vivo_liquid_store_v1", Context.MODE_PRIVATE) }

    var isDark by remember { mutableStateOf(prefs.getBoolean("is_dark", true)) }
    val palette = getLiquidPalette(isDark)

    var lang by remember { mutableStateOf(prefs.getString("app_lang", "zh") ?: "zh") }
    val ui = getUiStrings(lang)
    var btnOpacity by remember { mutableFloatStateOf(prefs.getFloat("btn_opacity", 1f)) }
    var tabOpacity by remember { mutableFloatStateOf(prefs.getFloat("tab_opacity", 0.94f)) }
    var fontScale by remember { mutableFloatStateOf(prefs.getFloat("font_scale", 1f)) }

    var currentTab by remember { mutableIntStateOf(0) }
    var showReleaseNotes by remember { mutableStateOf(false) }

    var sheetUrl by remember { mutableStateOf(prefs.getString("sheet_url", "") ?: "") }
    var stockSyncMsg by remember {
        mutableStateOf(
            if ((prefs.getString("sheet_url", "") ?: "").isNotEmpty())
                "已绑定 Google Sheets，修改库存将自动同步"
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
    val newCategory by remember { mutableStateOf("Phone") }
    var rosterHint by remember { mutableStateOf("已就绪 · 可直接复制或生成周排班图片") }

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

            val cleanApkUrl = info.apkUrl.trim()
            val hasRealNewVersion = info.versionCode > LOCAL_VERSION_CODE && cleanApkUrl.isNotEmpty()

            if (hasRealNewVersion) {
                availableUpdate = info.copy(apkUrl = cleanApkUrl)
                showUpdateDialog = true
                updateStatusText = "发现新版本 ${info.versionName}"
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

    fun persistAll(pushCloud: Boolean = false) {
        prefs.edit().apply {
            putBoolean("is_dark", isDark)
            putString("app_lang", lang)
            putFloat("btn_opacity", btnOpacity)
            putFloat("tab_opacity", tabOpacity)
            putFloat("font_scale", fontScale)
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
        if (pushCloud && sheetUrl.trim().isNotEmpty()) {
            stockSyncMsg = "正在同步到 Google Sheets..."
            pushGoogleSheetData(sheetUrl, stocks, shifts, staffNames) { _, msg ->
                stockSyncMsg = msg
            }
        }
    }

    fun pullFromSheetNow() {
        if (sheetUrl.trim().isEmpty()) {
            stockSyncMsg = "请先输入并保存 Google Apps Script URL"
            Toast.makeText(context, stockSyncMsg, Toast.LENGTH_SHORT).show()
            return
        }
        stockSyncMsg = "正在从 Google Sheets 拉取..."
        pullGoogleSheetData(sheetUrl) { remoteStocks, remoteShifts, remoteNames, err ->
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
                remoteNames.forEach { (idx, name) -> staffNames[idx] = name }
            }
            persistAll(pushCloud = false)
            stockSyncMsg = "拉取成功 · 库存 ${stocks.size} 项已同步"
            Toast.makeText(context, "已从 Google Sheets 同步最新数据", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        Thread {
            try {
                generateBlackWhiteSplitIcon(context)
            } catch (_: Exception) {
            }
        }.start()
        triggerCheckUpdate(showToastIfLatest = false)
        if (sheetUrl.trim().isNotEmpty()) {
            pullFromSheetNow()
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
        persistAll(pushCloud = true)
    }

    fun assignRandomForDate(date: LocalDate) {
        val activePool = (0..3)
            .map { idx -> idx to (staffNames[idx]?.trim() ?: "") }
            .filter { (_, name) ->
                name.isNotEmpty() && !name.matches(Regex("^(员工|Staff)\\s*[1-3]$", RegexOption.IGNORE_CASE))
            }
        val pool = if (activePool.size >= 2) activePool else (0..3).map { it to (staffNames[it] ?: "Staff $it") }
        val shuffled = pool.shuffled()
        val dow = date.dayOfWeek
        val keyPrefix = date.toString()

        if (shuffled.size == 1) {
            shifts["${shuffled[0].first}_$keyPrefix"] =
                if (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY) "full day" else "早班"
            return
        }
        if (shuffled.size == 2) {
            if (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY) {
                shifts["${shuffled[0].first}_$keyPrefix"] = "full day"
                shifts["${shuffled[1].first}_$keyPrefix"] = "full day"
            } else {
                val pair = listOf(
                    "早班" to "晚班",
                    "晚班" to "早班",
                    "full day" to "offday",
                    "offday" to "full day"
                ).random()
                shifts["${shuffled[0].first}_$keyPrefix"] = pair.first
                shifts["${shuffled[1].first}_$keyPrefix"] = pair.second
            }
            return
        }
        val extras = listOf("早班", "晚班", "full day", "offday")
        shuffled.forEachIndexed { index, (idx, _) ->
            shifts["${idx}_$keyPrefix"] = when (index) {
                0 -> "早班"
                1 -> "晚班"
                else -> extras.random()
            }
        }
    }

    fun buildWeekSummaries(anchor: LocalDate): List<DayRosterSummary> {
        val monday = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val shortFmt = DateTimeFormatter.ofPattern("MM/dd")
        return (0..6).map { offset ->
            val d = monday.plusDays(offset.toLong())
            val full = mutableListOf<String>()
            val morning = mutableListOf<String>()
            val night = mutableListOf<String>()
            for (idx in 0..3) {
                val name = staffNames[idx]?.trim() ?: ""
                if (name.isEmpty()) continue
                when (shifts["${idx}_$d"]) {
                    "full day" -> full.add(name)
                    "早班" -> morning.add(name)
                    "晚班" -> night.add(name)
                }
            }
            DayRosterSummary(
                dayLabel = labels[offset],
                dateStr = d.toString(),
                shortDate = d.format(shortFmt),
                fullDay = full,
                morning = morning,
                night = night
            )
        }
    }

    fun buildRosterText(summaries: List<DayRosterSummary>): String {
        val sb = StringBuilder()
        sb.appendLine(shopTitle.trim().ifEmpty { "Vivo The Waterfront Shop" })
        summaries.forEach { day ->
            sb.appendLine("${day.dayLabel}-")
            if (day.fullDay.isNotEmpty()) sb.appendLine("Full day: ${day.fullDay.joinToString(", ")}")
            if (day.morning.isNotEmpty()) sb.appendLine("Morning: ${day.morning.joinToString(", ")}")
            if (day.night.isNotEmpty()) sb.appendLine("Night: ${day.night.joinToString(", ")}")
            if (day.fullDay.isEmpty() && day.morning.isEmpty() && day.night.isEmpty()) sb.appendLine("-")
            sb.appendLine()
        }
        return sb.toString().trim()
    }

    val weekSummaries = buildWeekSummaries(selectedDate)
    val rosterText = buildRosterText(weekSummaries)

    val navLabels = when (lang) {
        "en" -> listOf("Schedule", "Stock", "Settings")
        "ms" -> listOf("Jadual", "Stock", "Tetapan")
        else -> listOf("时间表", "Stock", "设置")
    }

    MaterialTheme(
        colorScheme = if (isDark) darkColorScheme(primary = palette.blue, background = palette.pageBg)
        else lightColorScheme(primary = palette.blue, background = palette.pageBg)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = palette.pageBg) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.pageBg)
                    .statusBarsPadding()
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                            .background(palette.pageBg)
                            .border(
                                width = 1.dp,
                                color = palette.surfaceBorder,
                                shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Manage",
                                fontSize = (17 * fontScale).sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.text
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(androidx.compose.ui.graphics.Color(0x402563EB))
                                    .border(1.dp, palette.blueAccent, RoundedCornerShape(999.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = ui.badgeRole,
                                    fontSize = (11 * fontScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.blueAccent
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .alpha(btnOpacity)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.inputBg)
                                .border(1.dp, palette.surfaceBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    isDark = !isDark
                                    persistAll()
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = if (isDark) ui.darkBtn else ui.lightBtn,
                                fontSize = (13 * fontScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.text
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 115.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (currentTab == 0) {
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                                    for (i in 0..3) {
                                        val isSel = activeStaff == i
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .alpha(btnOpacity)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(
                                                    if (isSel) Brush.linearGradient(
                                                        listOf(
                                                            androidx.compose.ui.graphics.Color(0xFF3B82F6),
                                                            androidx.compose.ui.graphics.Color(0xFF1D4ED8)
                                                        )
                                                    ) else Brush.linearGradient(
                                                        listOf(palette.surfaceSoft, palette.surfaceSoft)
                                                    )
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isSel) androidx.compose.ui.graphics.Color(0xA6FFFFFF) else palette.surfaceBorder,
                                                    RoundedCornerShape(14.dp)
                                                )
                                                .clickable { activeStaff = i }
                                                .padding(vertical = 9.dp, horizontal = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = staffNames[i]?.ifBlank { "Staff $i" } ?: "Staff $i",
                                                fontSize = (12.5 * fontScale).sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isSel) androidx.compose.ui.graphics.Color.White else palette.muted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                LiquidCard(palette) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        GlassNavBtn("‹", palette, btnOpacity) { currentMonth = currentMonth.minusMonths(1) }
                                        Text(
                                            text = currentMonth.toString(),
                                            fontSize = (15 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        GlassNavBtn("›", palette, btnOpacity) { currentMonth = currentMonth.plusMonths(1) }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    val weekdays = listOf("日", "一", "二", "三", "四", "五", "六")
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                                        weekdays.forEach { w ->
                                            Text(
                                                text = w,
                                                modifier = Modifier.weight(1f),
                                                textAlign = TextAlign.Center,
                                                fontSize = (11.5 * fontScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.blueAccent
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    val daysInMonth = currentMonth.lengthOfMonth()
                                    val firstDayOffset = currentMonth.atDay(1).dayOfWeek.value % 7
                                    val totalCells = firstDayOffset + daysInMonth
                                    val rows = (totalCells + 6) / 7
                                    val today = LocalDate.now()

                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        for (r in 0 until rows) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                                                for (c in 0..6) {
                                                    val idx = r * 7 + c
                                                    val dayNum = idx - firstDayOffset + 1
                                                    if (dayNum in 1..daysInMonth) {
                                                        val dObj = currentMonth.atDay(dayNum)
                                                        val isSel = dObj == selectedDate
                                                        val isToday = dObj == today
                                                        val shiftCode = shifts["${activeStaff}_$dObj"] ?: ""

                                                        Box(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .height(48.dp)
                                                                .alpha(btnOpacity)
                                                                .clip(RoundedCornerShape(12.dp))
                                                                .background(
                                                                    if (isSel) androidx.compose.ui.graphics.Color(0x3D2563EB)
                                                                    else palette.surfaceSoft
                                                                )
                                                                .border(
                                                                    width = if (isSel) 1.5.dp else 1.dp,
                                                                    color = when {
                                                                        isSel -> androidx.compose.ui.graphics.Color(0xFF3B82F6)
                                                                        isToday -> palette.blueAccent
                                                                        else -> palette.surfaceBorder
                                                                    },
                                                                    shape = RoundedCornerShape(12.dp)
                                                                )
                                                                .clickable { selectedDate = dObj }
                                                                .padding(2.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                                Text(
                                                                    text = "$dayNum",
                                                                    fontSize = (13 * fontScale).sp,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    color = palette.text
                                                                )
                                                                if (shiftCode.isNotEmpty()) {
                                                                    val (badgeBg, badgeFg, shortLabel) = shiftBadgeStyle(shiftCode)
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .padding(top = 2.dp)
                                                                            .clip(RoundedCornerShape(6.dp))
                                                                            .background(badgeBg)
                                                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                                                    ) {
                                                                        Text(
                                                                            text = shortLabel,
                                                                            fontSize = 9.sp,
                                                                            fontWeight = FontWeight.Bold,
                                                                            color = badgeFg,
                                                                            maxLines = 1
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    } else {
                                                        Spacer(modifier = Modifier.weight(1f).height(48.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    val curShift = shifts["${activeStaff}_$selectedDate"]?.ifEmpty { "未排班" } ?: "未排班"
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${staffNames[activeStaff]} · $selectedDate ($curShift)",
                                            fontSize = (12 * fontScale).sp,
                                            color = palette.muted,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .alpha(btnOpacity)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(palette.inputBg)
                                                .border(1.dp, palette.surfaceBorder, RoundedCornerShape(10.dp))
                                                .clickable { pullFromSheetNow() }
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                        ) {
                                            Text("同步排班", fontSize = (11.5 * fontScale).sp, color = palette.text)
                                        }
                                    }
                                }
                            }

                            item {
                                LiquidCard(palette) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "人员名字设置",
                                            fontSize = (15 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        PrimaryGlassBtn("保存", btnOpacity, fontScale) {
                                            persistAll(pushCloud = true)
                                            Toast.makeText(context, "人员名字已保存", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    val labels = listOf("店长", "员工 1", "员工 2", "员工 3")
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        for (row in 0..1) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                for (col in 0..1) {
                                                    val idx = row * 2 + col
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = labels[idx],
                                                            fontSize = (11.5 * fontScale).sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = palette.blueAccent
                                                        )
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        LiquidInput(
                                                            value = staffNames[idx] ?: "",
                                                            onValueChange = { staffNames[idx] = it },
                                                            placeholder = labels[idx],
                                                            palette = palette
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                LiquidCard(palette) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "选择班次",
                                            fontSize = (15 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        Box(
                                            modifier = Modifier
                                                .alpha(btnOpacity)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(palette.inputBg)
                                                .border(1.dp, palette.surfaceBorder, RoundedCornerShape(10.dp))
                                                .clickable { setShift("") }
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                        ) {
                                            Text("清除", fontSize = (12 * fontScale).sp, color = palette.text)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    val shiftItems = listOf(
                                        Triple("早班", "早班", androidx.compose.ui.graphics.Color(0xFF2563EB)),
                                        Triple("晚班", "晚班", androidx.compose.ui.graphics.Color(0xFF1E3A8A)),
                                        Triple("full day", "Full day", androidx.compose.ui.graphics.Color(0xFF0284C7)),
                                        Triple("offday", "Offday", androidx.compose.ui.graphics.Color(0xFF64748B)),
                                        Triple("unpaid leave", "无薪假", androidx.compose.ui.graphics.Color(0xFF93C5FD)),
                                        Triple("annual leave", "年假", androidx.compose.ui.graphics.Color(0xFFFFFFFF)),
                                        Triple("training", "培训", androidx.compose.ui.graphics.Color(0xFF38BDF8))
                                    )

                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        shiftItems.chunked(3).forEach { rowItems ->
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                rowItems.forEach { (code, label, dot) ->
                                                    Row(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .alpha(btnOpacity)
                                                            .clip(RoundedCornerShape(14.dp))
                                                            .background(palette.surfaceSoft)
                                                            .border(1.dp, palette.surfaceBorder, RoundedCornerShape(14.dp))
                                                            .clickable { setShift(code) }
                                                            .padding(vertical = 10.dp, horizontal = 6.dp),
                                                        horizontalArrangement = Arrangement.Center,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(8.dp)
                                                                .clip(CircleShape)
                                                                .background(dot)
                                                        )
                                                        Spacer(modifier = Modifier.width(5.dp))
                                                        Text(
                                                            text = label,
                                                            fontSize = (12 * fontScale).sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = palette.text,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                                repeat(3 - rowItems.size) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        PrimaryGlassBtn(
                                            text = "随机安排时间表 (本周)",
                                            btnOpacity = btnOpacity,
                                            fontScale = fontScale,
                                            modifier = Modifier.weight(1.2f)
                                        ) {
                                            weekSummaries.forEach { d -> assignRandomForDate(LocalDate.parse(d.dateStr)) }
                                            persistAll(pushCloud = true)
                                            rosterHint = "已为当前所选周随机安排班次"
                                        }
                                        SecondaryGlassBtn(
                                            text = "随机整月",
                                            btnOpacity = btnOpacity,
                                            fontScale = fontScale,
                                            modifier = Modifier.weight(0.8f)
                                        ) {
                                            for (d in 1..currentMonth.lengthOfMonth()) {
                                                assignRandomForDate(currentMonth.atDay(d))
                                            }
                                            persistAll(pushCloud = true)
                                            rosterHint = "已为当前月份随机安排班次"
                                        }
                                    }
                                }
                            }

                            item {
                                LiquidCard(palette) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "周排班分享 (Mon - Sun)",
                                            fontSize = (15 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        Text(
                                            text = "${weekSummaries.first().shortDate} - ${weekSummaries.last().shortDate}",
                                            fontSize = (11.5 * fontScale).sp,
                                            color = palette.muted
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    LiquidInput(
                                        value = shopTitle,
                                        onValueChange = {
                                            shopTitle = it
                                            persistAll(pushCloud = false)
                                        },
                                        placeholder = "门店名称 (例如 Vivo The Waterfront Shop)",
                                        palette = palette
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(palette.inputBg)
                                            .border(1.dp, palette.surfaceBorder, RoundedCornerShape(12.dp))
                                            .padding(11.dp)
                                    ) {
                                        Text(
                                            text = rosterText,
                                            fontSize = (12.5 * fontScale).sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = palette.text
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        SecondaryGlassBtn(
                                            text = "Copy Text",
                                            btnOpacity = btnOpacity,
                                            fontScale = fontScale,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("Vivo Schedule", rosterText))
                                            rosterHint = "已复制排班文本，可直接粘贴到 WhatsApp 发送给同事"
                                            Toast.makeText(context, "已复制排班文本", Toast.LENGTH_SHORT).show()
                                        }
                                        PrimaryGlassBtn(
                                            text = "制作时间表",
                                            btnOpacity = btnOpacity,
                                            fontScale = fontScale,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            val uri = createRosterBitmapAndGetUri(context, shopTitle, weekSummaries)
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "image/png"
                                                putExtra(Intent.EXTRA_STREAM, uri)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            rosterHint = "已生成本周时间表图片，可直接发送给同事"
                                            context.startActivity(Intent.createChooser(shareIntent, "分享时间表图片"))
                                        }
                                    }
                                    Text(
                                        text = rosterHint,
                                        fontSize = (12 * fontScale).sp,
                                        color = palette.muted,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            }

                            item {
                                LiquidCard(palette) {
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
                                                    val idx = row * 2 + col
                                                    val name = staffNames[idx]?.ifBlank { "Staff $idx" } ?: "Staff $idx"
                                                    var workDays = 0
                                                    var offDays = 0
                                                    for (d in 1..currentMonth.lengthOfMonth()) {
                                                        when (shifts["${idx}_${currentMonth.atDay(d)}"]) {
                                                            "早班", "晚班", "full day", "training" -> workDays++
                                                            "offday", "annual leave", "unpaid leave" -> offDays++
                                                        }
                                                    }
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
                            item {
                                LiquidCard(palette) {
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
                                        PrimaryGlassBtn("保存", btnOpacity, fontScale) {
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
                                        SecondaryGlassBtn(
                                            text = "拉取库存与排班",
                                            btnOpacity = btnOpacity,
                                            fontScale = fontScale,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            pullFromSheetNow()
                                        }
                                        PrimaryGlassBtn(
                                            text = "立即推送上传",
                                            btnOpacity = btnOpacity,
                                            fontScale = fontScale,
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

                            item {
                                LiquidCard(palette) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "库存清单 (${stocks.size})",
                                            fontSize = (15 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            listOf("ALL" to "全部", "Phone" to "Phone", "Accessory" to "Accessory").forEach { (cat, label) ->
                                                val sel = stockCatFilter == cat
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(if (sel) palette.blue else palette.surfaceSoft)
                                                        .border(1.dp, palette.surfaceBorder, RoundedCornerShape(10.dp))
                                                        .clickable { stockCatFilter = cat }
                                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                                ) {
                                                    Text(
                                                        text = label,
                                                        fontSize = (11.5 * fontScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (sel) androidx.compose.ui.graphics.Color.White else palette.text
                                                    )
                                                }
                                            }
                                        }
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
                                        PrimaryGlassBtn("新增", btnOpacity, fontScale) {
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
                                                persistAll(pushCloud = true)
                                            }
                                        }
                                    }
                                }
                            }

                            val filteredStocks = stocks.filter { item ->
                                val matchCat = stockCatFilter == "ALL" || item.category.equals(stockCatFilter, ignoreCase = true)
                                val q = stockSearch.trim()
                                val matchQ = q.isEmpty() || item.model.contains(q, true) || item.color.contains(q, true)
                                matchCat && matchQ
                            }

                            items(filteredStocks.size) { idx ->
                                val item = filteredStocks[idx]
                                val realIndex = stocks.indexOfFirst { it.id == item.id }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(palette.surfaceSoft)
                                        .border(1.dp, palette.surfaceBorder, RoundedCornerShape(18.dp))
                                        .padding(14.dp)
                                ) {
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
                                                    .background(androidx.compose.ui.graphics.Color(0x382563EB))
                                                    .border(1.dp, androidx.compose.ui.graphics.Color(0x8C93C5FD), RoundedCornerShape(14.dp))
                                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text("库存", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = palette.blueAccent)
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
                                                Text("已售", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = palette.muted)
                                                Text("${item.sold}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = palette.blueAccent)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        StockActionBtn(
                                            label = "退货",
                                            bg = androidx.compose.ui.graphics.Color(0x2993C5FD),
                                            border = androidx.compose.ui.graphics.Color(0x7393C5FD),
                                            textColor = palette.text,
                                            opacity = btnOpacity,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            if (realIndex >= 0) {
                                                stocks[realIndex] = item.copy(
                                                    stock = item.stock + 1,
                                                    sold = (item.sold - 1).coerceAtLeast(0)
                                                )
                                                persistAll(pushCloud = true)
                                            }
                                        }
                                        StockActionBtn(
                                            label = "加1",
                                            bg = androidx.compose.ui.graphics.Color(0x523B82F6),
                                            border = androidx.compose.ui.graphics.Color(0xA63B82F6),
                                            textColor = palette.text,
                                            opacity = btnOpacity,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            if (realIndex >= 0) {
                                                stocks[realIndex] = item.copy(stock = item.stock + 1)
                                                persistAll(pushCloud = true)
                                            }
                                        }
                                        StockActionBtn(
                                            label = "减1",
                                            bg = palette.inputBg,
                                            border = palette.surfaceBorder,
                                            textColor = palette.text,
                                            opacity = btnOpacity,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            if (realIndex >= 0 && item.stock > 0) {
                                                stocks[realIndex] = item.copy(
                                                    stock = item.stock - 1,
                                                    sold = item.sold + 1
                                                )
                                                persistAll(pushCloud = true)
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            item {
                                LiquidCard(palette) {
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
                                        PrimaryGlassBtn("生成二维码", btnOpacity, fontScale) {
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
                                    SecondaryGlassBtn(
                                        text = "直接下载当前 APK",
                                        btnOpacity = btnOpacity,
                                        fontScale = fontScale,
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

                            item {
                                LiquidCard(palette) {
                                    Text(
                                        text = ui.accountTitle,
                                        fontSize = (15 * fontScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.text
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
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
                                    Spacer(modifier = Modifier.height(10.dp))
                                    PrimaryGlassBtn(ui.saveAccount, btnOpacity, fontScale, Modifier.fillMaxWidth()) {
                                        persistAll()
                                        Toast.makeText(context, "账号信息已保存", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }

                            item {
                                LiquidCard(palette) {
                                    Text(
                                        text = ui.a11yTitle,
                                        fontSize = (15 * fontScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.text
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text("${ui.btnOpacityLabel}: ${(btnOpacity * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.text)
                                    Slider(
                                        value = btnOpacity,
                                        onValueChange = { btnOpacity = it },
                                        onValueChangeFinished = { persistAll() },
                                        valueRange = 0.35f..1f
                                    )

                                    Text("${ui.tabOpacityLabel}: ${(tabOpacity * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.text)
                                    Slider(
                                        value = tabOpacity,
                                        onValueChange = { tabOpacity = it },
                                        onValueChangeFinished = { persistAll() },
                                        valueRange = 0.4f..1f
                                    )

                                    Text("${ui.fontScaleLabel}: ${(fontScale * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.text)
                                    Slider(
                                        value = fontScale,
                                        onValueChange = { fontScale = it },
                                        onValueChangeFinished = { persistAll() },
                                        valueRange = 0.85f..1.25f
                                    )
                                }
                            }

                            item {
                                LiquidCard(palette) {
                                    Text(
                                        text = ui.langUpdateTitle,
                                        fontSize = (15 * fontScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.text
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        listOf("zh" to "简体中文", "en" to "English", "ms" to "Bahasa Melayu").forEach { (code, label) ->
                                            val sel = lang == code
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (sel) palette.blue else palette.surfaceSoft)
                                                    .border(1.dp, palette.surfaceBorder, RoundedCornerShape(12.dp))
                                                    .clickable {
                                                        lang = code
                                                        updateStatusText = String.format(getUiStrings(code).latestVersionFmt, LOCAL_VERSION_NAME)
                                                        persistAll()
                                                    }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (sel) androidx.compose.ui.graphics.Color.White else palette.text
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = updateStatusText,
                                        fontSize = 12.sp,
                                        color = palette.blueAccent
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        SecondaryGlassBtn(ui.releaseNotesBtn, btnOpacity, fontScale, Modifier.weight(1f)) {
                                            showReleaseNotes = true
                                        }
                                        PrimaryGlassBtn(ui.checkUpdateBtn, btnOpacity, fontScale, Modifier.weight(1f)) {
                                            triggerCheckUpdate(showToastIfLatest = true)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 18.dp)
                        .alpha(tabOpacity)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(palette.tabBarStart, palette.tabBarEnd)
                                )
                            )
                            .border(1.dp, palette.tabBarBorder, RoundedCornerShape(999.dp))
                            .padding(7.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        navLabels.forEachIndexed { idx, title ->
                            val active = currentTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        if (active) Brush.linearGradient(
                                            listOf(palette.indicatorStart, palette.indicatorEnd)
                                        ) else Brush.linearGradient(
                                            listOf(
                                                androidx.compose.ui.graphics.Color.Transparent,
                                                androidx.compose.ui.graphics.Color.Transparent
                                            )
                                        )
                                    )
                                    .border(
                                        1.dp,
                                        if (active) palette.indicatorBorder else androidx.compose.ui.graphics.Color.Transparent,
                                        RoundedCornerShape(999.dp)
                                    )
                                    .clickable { currentTab = idx }
                                    .padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    fontSize = (13.5 * fontScale).sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (active) palette.tabActiveText else palette.tabText
                                )
                            }
                        }
                    }
                }

                if (showUpdateDialog && availableUpdate != null) {
                    val info = availableUpdate!!
                    AlertDialog(
                        onDismissRequest = { showUpdateDialog = false },
                        title = { Text("发现新版本 ${info.versionName}") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("当前版本：$LOCAL_VERSION_NAME")
                                if (info.notes.isNotBlank()) {
                                    Text("更新内容：${info.notes}")
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    showUpdateDialog = false
                                    openApkDownload(info.apkUrl)
                                }
                            ) {
                                Text("立即下载")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showUpdateDialog = false }) {
                                Text("稍后")
                            }
                        }
                    )
                }

                if (showReleaseNotes) {
                    AlertDialog(
                        onDismissRequest = { showReleaseNotes = false },
                        title = { Text("Manage Release Notes") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("$LOCAL_VERSION_NAME - Manage B&W Split", fontWeight = FontWeight.Bold)
                                Text("• 兼容 Google Sheets 数组与对象结构拉取库存。")
                                Text("• 补齐多语言界面文案切换。")
                                Text("• 支持生成黑白切分图标资产导出。")
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showReleaseNotes = false }) {
                                Text("Close")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LiquidCard(palette: LiquidPalette, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(palette.glassStart, palette.glassEnd)))
            .border(1.dp, palette.glassBorder, RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        content()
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
            focusedBorderColor = palette.blue,
            unfocusedBorderColor = palette.surfaceBorder,
            cursorColor = palette.blue
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun GlassNavBtn(text: String, palette: LiquidPalette, opacity: Float, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .alpha(opacity)
            .clip(RoundedCornerShape(11.dp))
            .background(palette.surfaceSoft)
            .border(1.dp, palette.surfaceBorder, RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 6.dp)
    ) {
        Text(text, fontWeight = FontWeight.Bold, color = palette.text)
    }
}

@Composable
private fun PrimaryGlassBtn(
    text: String,
    btnOpacity: Float,
    fontScale: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = androidx.compose.ui.graphics.Color(0xFF2563EB),
            contentColor = androidx.compose.ui.graphics.Color.White
        ),
        modifier = modifier
            .alpha(btnOpacity)
            .border(1.dp, androidx.compose.ui.graphics.Color(0x73FFFFFF), RoundedCornerShape(12.dp))
    ) {
        Text(text, fontSize = (13 * fontScale).sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun SecondaryGlassBtn(
    text: String,
    btnOpacity: Float,
    fontScale: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.alpha(btnOpacity)
    ) {
        Text(text, fontSize = (13 * fontScale).sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun StockActionBtn(
    label: String,
    bg: androidx.compose.ui.graphics.Color,
    border: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color,
    opacity: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .alpha(opacity)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = textColor)
    }
}

private fun shiftBadgeStyle(code: String): Triple<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color, String> {
    return when (code) {
        "早班" -> Triple(androidx.compose.ui.graphics.Color(0xFF2563EB), androidx.compose.ui.graphics.Color.White, "早班")
        "晚班" -> Triple(androidx.compose.ui.graphics.Color(0xFF1E3A8A), androidx.compose.ui.graphics.Color(0xFFDBEAFE), "晚班")
        "full day" -> Triple(androidx.compose.ui.graphics.Color(0xFF0284C7), androidx.compose.ui.graphics.Color.White, "Full")
        "offday" -> Triple(androidx.compose.ui.graphics.Color(0xFF64748B), androidx.compose.ui.graphics.Color.White, "Off")
        "unpaid leave" -> Triple(androidx.compose.ui.graphics.Color(0xFF0F172A), androidx.compose.ui.graphics.Color(0xFF93C5FD), "无薪")
        "annual leave" -> Triple(androidx.compose.ui.graphics.Color.White, androidx.compose.ui.graphics.Color(0xFF0F172A), "年假")
        "training" -> Triple(androidx.compose.ui.graphics.Color(0xFF38BDF8), androidx.compose.ui.graphics.Color(0xFF050811), "培训")
        else -> Triple(androidx.compose.ui.graphics.Color(0xFF2563EB), androidx.compose.ui.graphics.Color.White, code)
    }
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