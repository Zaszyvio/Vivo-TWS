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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import kotlinx.coroutines.launch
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

private const val LOCAL_VERSION_CODE = 16
private const val LOCAL_VERSION_NAME = "v1.10.0"
private const val VERSION_JSON_URL = "https://raw.githubusercontent.com/Zaszyvio/Vivo-TWS/main/version.json"
private const val DEFAULT_APK_URL = "https://github.com/Zaszyvio/Vivo-TWS/raw/refs/heads/main/vivo-store-latest.apk"
private const val DEFAULT_SCRIPT_URL = "https://script.google.com/macros/s/AKfycbzm0PSWzj1I8WopXx026Ttcv1ZZUVKJnbrX4hxxuYOXLpltMjv78iKwNiaKPVprmVZg/exec"
private const val PREFS_NAME = "vivo_liquid_store_v1"
private const val KEY_LAST_CRASH = "last_crash_log"

enum class UserRole(val code: String, val zhLabel: String, val enLabel: String, val msLabel: String) {
    MANAGER("MANAGER", "店长空间", "Manager Space", "Ruang Pengurus"),
    STAFF("STAFF", "员工空间", "Staff Space", "Ruang Staf");

    fun label(lang: String): String = when (lang) {
        "en" -> enLabel
        "ms" -> msLabel
        else -> zhLabel
    }

    companion object {
        fun fromCode(raw: String?): UserRole =
            if (raw.equals("STAFF", true)) STAFF else MANAGER
    }
}

enum class StockPageMode {
    PHONES,
    ACCESSORIES
}

data class StoreBranch(
    val id: String,
    val displayName: String,
    val shortTag: String
)

private val ALLOWED_STORES = listOf(
    StoreBranch("vivo_tws", "Vivo TWS", "TWS"),
    StoreBranch("vivo_queensbay", "Vivo Queensbay Mall", "Queensbay"),
    StoreBranch("vivo_alma", "Vivo Alma Aeon", "Alma Aeon"),
    StoreBranch("vivo_kangar", "Vivo Kangar Mall", "Kangar"),
    StoreBranch("vivo_gurney", "Vivo Gurney Plaza", "Gurney")
)

private fun findStoreById(id: String?): StoreBranch =
    ALLOWED_STORES.firstOrNull { it.id == id } ?: ALLOWED_STORES.first()

private val WEEK_SHORT_NAMES = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

data class DayRosterSummary(
    val shortDay: String,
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
    val sold: Int,
    val itemType: String = "ACCESSORY"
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
    val inputBg: androidx.compose.ui.graphics.Color
)

private fun getLiquidPalette(isDark: Boolean): LiquidPalette = if (isDark) {
    LiquidPalette(
        isDark = true,
        pageBg = androidx.compose.ui.graphics.Color(0xFF000000),
        text = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
        muted = androidx.compose.ui.graphics.Color(0xFFA1A1AA),
        blue = androidx.compose.ui.graphics.Color(0xFF3B82F6),
        blueAccent = androidx.compose.ui.graphics.Color(0xFF93C5FD),
        surfaceSoft = androidx.compose.ui.graphics.Color(0x08FFFFFF),
        surfaceBorder = androidx.compose.ui.graphics.Color(0x33FFFFFF),
        inputBg = androidx.compose.ui.graphics.Color(0x0AFFFFFF)
    )
} else {
    LiquidPalette(
        isDark = false,
        pageBg = androidx.compose.ui.graphics.Color(0xFFF8FAFC),
        text = androidx.compose.ui.graphics.Color(0xFF09090B),
        muted = androidx.compose.ui.graphics.Color(0xFF64748B),
        blue = androidx.compose.ui.graphics.Color(0xFF2563EB),
        blueAccent = androidx.compose.ui.graphics.Color(0xFF1D4ED8),
        surfaceSoft = androidx.compose.ui.graphics.Color(0x100F172A),
        surfaceBorder = androidx.compose.ui.graphics.Color(0x2B0F172A),
        inputBg = androidx.compose.ui.graphics.Color(0x14FFFFFF)
    )
}

private data class UiStrings(
    val tabRoster: String,
    val tabStock: String,
    val tabSettings: String,
    val phonePageTab: String,
    val accPageTab: String,
    val darkBtn: String,
    val lightBtn: String,
    val themeModeTitle: String,
    val staffTitle: String,
    val saveStaff: String,
    val a11yTitle: String,
    val glassOpacityLabel: String,
    val fontScaleLabel: String,
    val dropletScaleLabel: String,
    val releaseNotesBtn: String,
    val checkUpdateBtn: String,
    val latestVersionFmt: String,
    val prevMonth: String,
    val nextMonth: String,
    val selectedDateFmt: String,
    val unassigned: String,
    val shiftFull: String,
    val shiftMorning: String,
    val shiftNight: String,
    val shiftOff: String,
    val shiftMc: String,
    val shiftAl: String,
    val shiftUl: String,
    val clearLabel: String,
    val autoScheduleLabel: String,
    val scopeDay: String,
    val scopeWeek: String,
    val scopeMonth: String,
    val offModeVaried: String,
    val offModeFixed: String,
    val weekOverviewTitle: String,
    val copyWeekBtn: String,
    val makeScheduleImgBtn: String,
    val modifyScheduleBtn: String,
    val fullDayLabel: String,
    val morningLabel: String,
    val nightLabel: String,
    val monthStatsTitle: String,
    val monthWorkOffFmt: String,
    val sheetSyncTitle: String,
    val sheetPlaceholder: String,
    val saveBtn: String,
    val pullCloudBtn: String,
    val pullingBtn: String,
    val pushCloudBtn: String,
    val phoneStockHeaderFmt: String,
    val accStockHeaderFmt: String,
    val addPhoneHeader: String,
    val addAccHeader: String,
    val catAll: String,
    val catX: String,
    val catV: String,
    val catY: String,
    val catIqoo: String,
    val searchPlaceholder: String,
    val newPhoneModelPlaceholder: String,
    val newAccModelPlaceholder: String,
    val newColorPlaceholder: String,
    val newItemTypePlaceholder: String,
    val addBtn: String,
    val deleteBtn: String,
    val stockLabel: String,
    val soldLabel: String,
    val returnBtn: String,
    val plusOneBtn: String,
    val minusOneBtn: String,
    val clearCacheBtn: String,
    val resetStockBtn: String,
    val qrTitle: String,
    val apkUrlPlaceholder: String,
    val genQrBtn: String,
    val directDownloadBtn: String,
    val crashLogTitle: String,
    val crashLogEmpty: String,
    val copyLogBtn: String,
    val clearLogBtn: String,
    val openAdjustBtn: String,
    val openLinkQrBtn: String,
    val confirmBtn: String,
    val googleLoginTitle: String,
    val googleLoginDesc: String,
    val googleEmailPlaceholder: String,
    val googleNamePlaceholder: String,
    val selectStoreLabel: String,
    val selectRoleLabel: String,
    val googleSignInBtn: String,
    val switchAccountBtn: String,
    val staffReadOnlyHint: String
)

private fun getUiStrings(lang: String): UiStrings = when (lang) {
    "en" -> UiStrings(
        tabRoster = "Roster",
        tabStock = "Stock",
        tabSettings = "Settings",
        phonePageTab = "Phone Page",
        accPageTab = "Accessory Page",
        darkBtn = "Dark",
        lightBtn = "Light",
        themeModeTitle = "Theme",
        staffTitle = "Store Staff",
        saveStaff = "Save",
        a11yTitle = "Display & Glass",
        glassOpacityLabel = "Glass",
        fontScaleLabel = "Font",
        dropletScaleLabel = "Droplet",
        releaseNotesBtn = "Notes",
        checkUpdateBtn = "Update",
        latestVersionFmt = "Latest (%s)",
        prevMonth = "Prev",
        nextMonth = "Next",
        selectedDateFmt = "%s · %s",
        unassigned = "-",
        shiftFull = "Full",
        shiftMorning = "Morning",
        shiftNight = "Night",
        shiftOff = "Off",
        shiftMc = "MC",
        shiftAl = "AL",
        shiftUl = "UL",
        clearLabel = "Clear",
        autoScheduleLabel = "Auto",
        scopeDay = "Day",
        scopeWeek = "Week",
        scopeMonth = "Month",
        offModeVaried = "Pick Off",
        offModeFixed = "Fixed Off",
        weekOverviewTitle = "Weekly Roster",
        copyWeekBtn = "Copy",
        makeScheduleImgBtn = "Image",
        modifyScheduleBtn = "Change",
        fullDayLabel = "Full day",
        morningLabel = "Morning",
        nightLabel = "Night",
        monthStatsTitle = "Monthly (%s)",
        monthWorkOffFmt = "Work %d · Off %d",
        sheetSyncTitle = "Google Sheets",
        sheetPlaceholder = "Apps Script URL",
        saveBtn = "Save",
        pullCloudBtn = "Pull",
        pullingBtn = "...",
        pushCloudBtn = "Push",
        phoneStockHeaderFmt = "Phone Stock (%d)",
        accStockHeaderFmt = "Accessory Stock (%d)",
        addPhoneHeader = "Add Phone",
        addAccHeader = "Add Accessory",
        catAll = "All",
        catX = "X",
        catV = "V",
        catY = "Y",
        catIqoo = "iQOO",
        searchPlaceholder = "Model / color...",
        newPhoneModelPlaceholder = "Phone model",
        newAccModelPlaceholder = "Accessory model",
        newColorPlaceholder = "Color",
        newItemTypePlaceholder = "Type (e.g. EARPHONE)",
        addBtn = "Add",
        deleteBtn = "Del",
        stockLabel = "Stock",
        soldLabel = "Sold",
        returnBtn = "Return",
        plusOneBtn = "+1",
        minusOneBtn = "-1",
        clearCacheBtn = "Clear Cache",
        resetStockBtn = "Reset Stock",
        qrTitle = "Link & QR",
        apkUrlPlaceholder = ".apk URL",
        genQrBtn = "QR",
        directDownloadBtn = "Download APK",
        crashLogTitle = "Crash Log",
        crashLogEmpty = "No crash log.",
        copyLogBtn = "Copy",
        clearLogBtn = "Clear",
        openAdjustBtn = "Adjust",
        openLinkQrBtn = "Link & QR",
        confirmBtn = "OK",
        googleLoginTitle = "Google Sign-In & Store",
        googleLoginDesc = "Sign in with Google, pick your store, and enter Manager or Staff space.",
        googleEmailPlaceholder = "Google Email (e.g. store@gmail.com)",
        googleNamePlaceholder = "Your Name",
        selectStoreLabel = "Store",
        selectRoleLabel = "Space Role",
        googleSignInBtn = "Continue with Google",
        switchAccountBtn = "Account / Store",
        staffReadOnlyHint = "Staff space: view & stock return/sale only"
    )
    "ms" -> UiStrings(
        tabRoster = "Jadual",
        tabStock = "Stok",
        tabSettings = "Tetapan",
        phonePageTab = "Halaman Telefon",
        accPageTab = "Halaman Aksesori",
        darkBtn = "Gelap",
        lightBtn = "Cerah",
        themeModeTitle = "Tema",
        staffTitle = "Staf Cawangan",
        saveStaff = "Simpan",
        a11yTitle = "Paparan & Kaca",
        glassOpacityLabel = "Kaca",
        fontScaleLabel = "Fon",
        dropletScaleLabel = "Titisan",
        releaseNotesBtn = "Nota",
        checkUpdateBtn = "Kemas Kini",
        latestVersionFmt = "Terkini (%s)",
        prevMonth = "Lalu",
        nextMonth = "Depan",
        selectedDateFmt = "%s · %s",
        unassigned = "-",
        shiftFull = "Penuh",
        shiftMorning = "Pagi",
        shiftNight = "Malam",
        shiftOff = "Off",
        shiftMc = "MC",
        shiftAl = "AL",
        shiftUl = "UL",
        clearLabel = "Padam",
        autoScheduleLabel = "Auto",
        scopeDay = "Hari",
        scopeWeek = "Minggu",
        scopeMonth = "Bulan",
        offModeVaried = "Pilih Off",
        offModeFixed = "Off Tetap",
        weekOverviewTitle = "Jadual Minggu",
        copyWeekBtn = "Salin",
        makeScheduleImgBtn = "Imej",
        modifyScheduleBtn = "Tukar",
        fullDayLabel = "Full day",
        morningLabel = "Morning",
        nightLabel = "Night",
        monthStatsTitle = "Bulanan (%s)",
        monthWorkOffFmt = "Kerja %d · Off %d",
        sheetSyncTitle = "Google Sheets",
        sheetPlaceholder = "URL Apps Script",
        saveBtn = "Simpan",
        pullCloudBtn = "Tarik",
        pullingBtn = "...",
        pushCloudBtn = "Hantar",
        phoneStockHeaderFmt = "Stok Telefon (%d)",
        accStockHeaderFmt = "Stok Aksesori (%d)",
        addPhoneHeader = "Tambah Telefon",
        addAccHeader = "Tambah Aksesori",
        catAll = "Semua",
        catX = "X",
        catV = "V",
        catY = "Y",
        catIqoo = "iQOO",
        searchPlaceholder = "Model / warna...",
        newPhoneModelPlaceholder = "Model telefon",
        newAccModelPlaceholder = "Model aksesori",
        newColorPlaceholder = "Warna",
        newItemTypePlaceholder = "Jenis (cth. EARPHONE)",
        addBtn = "Tambah",
        deleteBtn = "Padam",
        stockLabel = "Stok",
        soldLabel = "Terjual",
        returnBtn = "Pulang",
        plusOneBtn = "+1",
        minusOneBtn = "-1",
        clearCacheBtn = "Padam Cache",
        resetStockBtn = "Set Semula",
        qrTitle = "Pautan & QR",
        apkUrlPlaceholder = "Pautan .apk",
        genQrBtn = "QR",
        directDownloadBtn = "Muat Turun APK",
        crashLogTitle = "Log Ralat",
        crashLogEmpty = "Tiada log ralat.",
        copyLogBtn = "Salin",
        clearLogBtn = "Padam",
        openAdjustBtn = "Laraskan",
        openLinkQrBtn = "Pautan & QR",
        confirmBtn = "OK",
        googleLoginTitle = "Log Masuk Google & Cawangan",
        googleLoginDesc = "Log masuk Google, pilih cawangan dan masuk ruang Pengurus atau Staf.",
        googleEmailPlaceholder = "Emel Google (cth. kedai@gmail.com)",
        googleNamePlaceholder = "Nama Anda",
        selectStoreLabel = "Cawangan",
        selectRoleLabel = "Peranan Ruang",
        googleSignInBtn = "Teruskan dengan Google",
        switchAccountBtn = "Akaun / Cawangan",
        staffReadOnlyHint = "Ruang Staf: lihat jadual & kemas kini stok"
    )
    else -> UiStrings(
        tabRoster = "排班",
        tabStock = "库存",
        tabSettings = "设置",
        phonePageTab = "手机页",
        accPageTab = "配件页",
        darkBtn = "暗黑",
        lightBtn = "浅色",
        themeModeTitle = "外观主题",
        staffTitle = "本店人员名单",
        saveStaff = "保存",
        a11yTitle = "显示与玻璃",
        glassOpacityLabel = "玻璃透明度",
        fontScaleLabel = "字体大小",
        dropletScaleLabel = "水滴光泽",
        releaseNotesBtn = "日志",
        checkUpdateBtn = "检查更新",
        latestVersionFmt = "已是最新 (%s)",
        prevMonth = "上一月",
        nextMonth = "下一月",
        selectedDateFmt = "%s · %s",
        unassigned = "未排班",
        shiftFull = "全天",
        shiftMorning = "早班",
        shiftNight = "晚班",
        shiftOff = "休息",
        shiftMc = "MC",
        shiftAl = "AL",
        shiftUl = "UL",
        clearLabel = "清除",
        autoScheduleLabel = "一键排班",
        scopeDay = "日",
        scopeWeek = "周",
        scopeMonth = "月",
        offModeVaried = "自选Off",
        offModeFixed = "固定Off",
        weekOverviewTitle = "周排班表",
        copyWeekBtn = "复制",
        makeScheduleImgBtn = "生成图片",
        modifyScheduleBtn = "更改",
        fullDayLabel = "全天",
        morningLabel = "早班",
        nightLabel = "晚班",
        monthStatsTitle = "月度统计 (%s)",
        monthWorkOffFmt = "上班 %d 天 · 休假 %d 天",
        sheetSyncTitle = "Google Sheets",
        sheetPlaceholder = "Google Apps Script URL",
        saveBtn = "保存",
        pullCloudBtn = "拉取",
        pullingBtn = "拉取中...",
        pushCloudBtn = "推送",
        phoneStockHeaderFmt = "手机库存 (%d)",
        accStockHeaderFmt = "配件库存 (%d)",
        addPhoneHeader = "新增手机库存",
        addAccHeader = "新增配件库存",
        catAll = "全部",
        catX = "X系列",
        catV = "V系列",
        catY = "Y系列",
        catIqoo = "iQOO",
        searchPlaceholder = "搜索型号 / 颜色...",
        newPhoneModelPlaceholder = "手机型号（如 Y05(4+64)）",
        newAccModelPlaceholder = "配件名称（如 VIVO BUDS AIR 3）",
        newColorPlaceholder = "颜色",
        newItemTypePlaceholder = "类型（如 EARPHONE）",
        addBtn = "新增",
        deleteBtn = "删除",
        stockLabel = "库存",
        soldLabel = "已售",
        returnBtn = "退货",
        plusOneBtn = "+1",
        minusOneBtn = "-1",
        clearCacheBtn = "清理缓存",
        resetStockBtn = "恢复默认",
        qrTitle = "下载链接与二维码",
        apkUrlPlaceholder = ".apk 下载链接",
        genQrBtn = "生成二维码",
        directDownloadBtn = "下载 APK",
        crashLogTitle = "崩溃诊断日志",
        crashLogEmpty = "暂无崩溃记录",
        copyLogBtn = "复制",
        clearLogBtn = "清除",
        openAdjustBtn = "调节大小与效果",
        openLinkQrBtn = "链接与下载二维码",
        confirmBtn = "确定",
        googleLoginTitle = "Google 登录与门店空间",
        googleLoginDesc = "使用 Google 账号登录并选择所属门店，不同门店与店长/员工空间相互独立。",
        googleEmailPlaceholder = "Google 账号邮箱（如 store@gmail.com）",
        googleNamePlaceholder = "你的名字（如 Alvis）",
        selectStoreLabel = "选择门店",
        selectRoleLabel = "选择空间身份",
        googleSignInBtn = "使用 Google 登录",
        switchAccountBtn = "切换账号 / 门店",
        staffReadOnlyHint = "员工空间：可查看排班与办理库存增减/退货，排班与名单由店长管理"
    )
}

private fun isAccessoryItem(category: String, model: String): Boolean {
    val c = category.trim().lowercase(Locale.ROOT)
    val m = model.trim().lowercase(Locale.ROOT)
    return c == "accessory" ||
        c == "acc" ||
        c == "ass" ||
        c.contains("配件") ||
        c.contains("earphone") ||
        c.contains("cable") ||
        c.contains("charger") ||
        c.contains("watch") ||
        c.contains("case") ||
        c.contains("film") ||
        c.contains("power bank") ||
        c.contains("fan") ||
        c.contains("headphones") ||
        c.contains("camera kit") ||
        Regex("\\btws\\b|buds|earbud|watch|charger|cable|case|film|power\\s*bank|fan|headphones|camera\\s*kit", RegexOption.IGNORE_CASE).containsMatchIn(m)
}

private fun normalizePhoneCategory(rawCat: String?, modelName: String = ""): String {
    val c = rawCat?.trim().orEmpty()
    val mLower = modelName.trim().lowercase(Locale.ROOT)
    return when {
        c.equals("iQOO", true) || mLower.contains("iqoo") -> "iQOO"
        c.equals("X", true) || c.contains("X系列", true) -> "X"
        c.equals("V", true) || c.contains("V系列", true) -> "V"
        c.equals("Y", true) || c.contains("Y系列", true) -> "Y"
        mLower.contains("x fold") || mLower.contains("xflip") || mLower.contains("x flip") ||
            Regex("(^|[\\s/_-])x\\s*\\d*", RegexOption.IGNORE_CASE).containsMatchIn(mLower) -> "X"
        Regex("(^|[\\s/_-])v\\s*\\d+", RegexOption.IGNORE_CASE).containsMatchIn(mLower) -> "V"
        Regex("(^|[\\s/_-])y\\s*\\d+", RegexOption.IGNORE_CASE).containsMatchIn(mLower) -> "Y"
        else -> "V"
    }
}

@Composable
private fun Modifier.jellyDropletPress(
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scaleX by animateFloatAsState(
        targetValue = if (isPressed && enabled) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "jellyScaleX"
    )
    val scaleY by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "jellyScaleY"
    )

    return this
        .graphicsLayer {
            this.scaleX = scaleX
            this.scaleY = scaleY
        }
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
            } else {
                Modifier
            }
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
            Toast.makeText(this, "调起安装失败: ${e.localizedMessage ?: "未知错误"}", Toast.LENGTH_SHORT).show()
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

private fun defaultPhoneStocks(): List<StoreStockItem> = listOf(
    StoreStockItem("p_1", "Y05(4+64)", "BLACK", "V", 1, 0),
    StoreStockItem("p_2", "Vivo X Fold 5", "Titanium Grey", "X", 3, 1),
    StoreStockItem("p_3", "Vivo V40 5G", "Stellar Silver", "V", 5, 2),
    StoreStockItem("p_4", "iQOO 13", "Legend White", "iQOO", 4, 1)
)

private fun defaultAccessoryStocks(): List<StoreStockItem> = listOf(
    StoreStockItem("a_1", "VIVO BUDS AIR 3", "BLUE", "Accessory", 8, 0, "EARPHONE"),
    StoreStockItem("a_2", "VIVO BUDS PRO", "WHITE", "Accessory", 5, 0, "EARPHONE"),
    StoreStockItem("a_3", "CS-44W FLASH CHARGER", "BLACK", "Accessory", 10, 0, "CHARGER"),
    StoreStockItem("a_4", "VIVO WATCH GT 2", "BLACK", "Accessory", 4, 0, "WATCH")
)

private fun loadStockList(
    raw: String?,
    forceAccessory: Boolean,
    fallback: () -> List<StoreStockItem>
): List<StoreStockItem> {
    if (raw.isNullOrBlank()) return fallback()
    return try {
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val model = o.optString("model", "").trim()
            if (model.isEmpty()) return@mapNotNull null
            val rawCat = o.optString("category", "")
            val cat = if (forceAccessory) "Accessory" else normalizePhoneCategory(rawCat, model)
            StoreStockItem(
                id = o.optString("id", "${if (forceAccessory) "a" else "p"}_$i"),
                model = model,
                color = o.optString("color", "Standard").ifBlank { "Standard" },
                category = cat,
                stock = o.optInt("stock", 0).coerceAtLeast(0),
                sold = o.optInt("sold", 0).coerceAtLeast(0),
                itemType = o.optString("itemType", "ACCESSORY").ifBlank { "ACCESSORY" }
            )
        }
    } catch (_: Exception) {
        fallback()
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
                put("itemType", item.itemType)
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
        val rawCat = o.optString("category", o.optString("Category", o.optString("Item Type", ""))).trim()
        val isAcc = isAccessoryItem(rawCat, model)
        val rowNum = o.optInt("row", i + 1)
        result.add(
            StoreStockItem(
                id = o.optString("id", "${if (isAcc) "a" else "p"}_${rowNum}_$i"),
                model = model,
                color = o.optString("color", o.optString("Color", "Standard")).trim().ifEmpty { "Standard" },
                category = if (isAcc) "Accessory" else normalizePhoneCategory(rawCat, model),
                stock = o.optInt("stock", o.optInt("Stock", 0)).coerceAtLeast(0),
                sold = o.optInt("sold", o.optInt("Sold", 0)).coerceAtLeast(0),
                itemType = o.optString("itemType", rawCat.ifBlank { "ACCESSORY" })
            )
        )
    }
    return result
}

private fun pullGoogleSheetData(
    scriptUrl: String,
    storeId: String,
    onResult: (List<StoreStockItem>?, List<StoreStockItem>?, Map<String, String>?, Map<Int, String>?, String?) -> Unit
) {
    val cleanUrl = scriptUrl.trim()
    if (cleanUrl.isEmpty()) {
        onResult(null, null, null, null, "请先填写 Google Apps Script URL")
        return
    }
    Thread {
        try {
            val sep = if (cleanUrl.contains("?")) "&" else "?"
            val encodedStore = URLEncoder.encode(storeId, "UTF-8")
            val reqUrl = URL("${cleanUrl}${sep}action=pull&storeId=$encodedStore&t=${System.currentTimeMillis()}")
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
                Handler(Looper.getMainLooper()).post { onResult(null, null, null, null, "拉取失败 (HTTP $code)") }
                return@Thread
            }

            val token = JSONTokener(body).nextValue()
            var parsedPhones: List<StoreStockItem>? = null
            var parsedAccessories: List<StoreStockItem>? = null
            val parsedShifts = mutableMapOf<String, String>()
            val parsedNames = mutableMapOf<Int, String>()

            when (token) {
                is JSONArray -> {
                    val allItems = parseStockArray(token)
                    if (allItems.isNotEmpty()) {
                        parsedAccessories = allItems.filter { isAccessoryItem(it.category, it.model) }
                            .map { it.copy(category = "Accessory") }
                        parsedPhones = allItems.filter { !isAccessoryItem(it.category, it.model) }
                    }
                }
                is JSONObject -> {
                    val targetObj = token.optJSONObject("stores")?.optJSONObject(storeId) ?: token
                    val combinedArr = targetObj.optJSONArray("stocks")
                        ?: targetObj.optJSONArray("inventory")
                        ?: targetObj.optJSONArray("data")
                        ?: targetObj.optJSONArray("items")
                    if (combinedArr != null) {
                        val allItems = parseStockArray(combinedArr)
                        parsedPhones = allItems.filter { !isAccessoryItem(it.category, it.model) }
                        parsedAccessories = allItems.filter { isAccessoryItem(it.category, it.model) }
                            .map { it.copy(category = "Accessory") }
                    }

                    val shiftObj = targetObj.optJSONObject("shifts") ?: targetObj.optJSONObject("schedule")
                    if (shiftObj != null) {
                        val keys = shiftObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            val v = shiftObj.optString(k, "")
                            if (v.isNotEmpty()) parsedShifts[k] = v
                        }
                    }

                    val namesArr = targetObj.optJSONArray("staffNames") ?: targetObj.optJSONArray("names")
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
                    parsedPhones,
                    parsedAccessories,
                    parsedShifts.ifEmpty { null },
                    parsedNames.ifEmpty { null },
                    null
                )
            }
        } catch (e: Exception) {
            Handler(Looper.getMainLooper()).post {
                onResult(null, null, null, null, "同步出错: ${e.localizedMessage ?: "请检查链接或权限"}")
            }
        }
    }.start()
}

private fun pushGoogleSheetData(
    scriptUrl: String,
    store: StoreBranch,
    phoneStocks: List<StoreStockItem>,
    accessoryStocks: List<StoreStockItem>,
    onDone: (Boolean, String) -> Unit
) {
    val cleanUrl = scriptUrl.trim()
    if (cleanUrl.isEmpty()) return

    val combined = JSONArray()
    phoneStocks.forEach { item ->
        combined.put(
            JSONObject().apply {
                put("sheet", "Daily Sales-Phone")
                put("category", normalizePhoneCategory(item.category, item.model))
                put("model", item.model)
                put("color", item.color)
                put("stock", item.stock)
                put("sold", item.sold)
            }
        )
    }
    accessoryStocks.forEach { item ->
        combined.put(
            JSONObject().apply {
                put("sheet", "Daily Sales-ACC")
                put("category", "Accessory")
                put("itemType", item.itemType.ifBlank { "ACCESSORY" })
                put("model", item.model)
                put("color", item.color)
                put("stock", item.stock)
                put("sold", item.sold)
            }
        )
    }

    val payload = JSONObject().apply {
        put("storeId", store.id)
        put("storeName", store.displayName)
        put("stocks", combined)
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
                    onDone(true, "${store.shortTag} OK (${phoneStocks.size}P / ${accessoryStocks.size}A)")
                } else {
                    onDone(false, "HTTP $code")
                }
            }
        } catch (e: Exception) {
            Handler(Looper.getMainLooper()).post {
                onDone(false, e.localizedMessage ?: "Error")
            }
        }
    }.start()
}

private fun deleteGoogleSheetItem(
    scriptUrl: String,
    store: StoreBranch,
    item: StoreStockItem,
    isAccessory: Boolean,
    onDone: (Boolean, String) -> Unit
) {
    val cleanUrl = scriptUrl.trim()
    if (cleanUrl.isEmpty()) return

    val payload = JSONObject().apply {
        put("action", "delete")
        put("storeId", store.id)
        put("storeName", store.displayName)
        put("sheet", if (isAccessory) "Daily Sales-ACC" else "Daily Sales-Phone")
        put("category", if (isAccessory) "Accessory" else normalizePhoneCategory(item.category, item.model))
        put("model", item.model)
        put("color", item.color)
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
                    onDone(true, "Deleted")
                } else {
                    onDone(false, "HTTP $code")
                }
            }
        } catch (e: Exception) {
            Handler(Looper.getMainLooper()).post {
                onDone(false, e.localizedMessage ?: "Error")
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
            val name = staffNames[i]?.trim().takeUnless { it.isNullOrEmpty() } ?: "Staff $i"
            when (code) {
                "FULL", "早晚", "全天", "full day" -> fullDay.add(name)
                "M", "早", "早班", "Morning" -> morning.add(name)
                "N", "晚", "晚班", "Night" -> night.add(name)
            }
        }

        DayRosterSummary(
            shortDay = WEEK_SHORT_NAMES[offset],
            dayLabel = dayNames[offset],
            dateStr = d.toString(),
            shortDate = d.format(fmt),
            fullDay = fullDay,
            morning = morning,
            night = night
        )
    }
}

private fun formatWeekRosterText(shopHeader: String, summaries: List<DayRosterSummary>): String {
    val sb = StringBuilder()
    sb.append(shopHeader.ifBlank { ALLOWED_STORES.first().displayName })
    sb.append("\n")
    summaries.forEach { day ->
        sb.append("\n${day.shortDay}-\n")
        if (day.fullDay.isNotEmpty()) {
            sb.append("Full day: ${day.fullDay.joinToString(", ")}\n")
        }
        if (day.morning.isNotEmpty() || day.fullDay.isEmpty()) {
            sb.append("Morning: ${if (day.morning.isEmpty()) "" else day.morning.joinToString(", ")}\n")
        }
        if (day.night.isNotEmpty() || day.fullDay.isEmpty()) {
            sb.append("Night: ${if (day.night.isEmpty()) "" else day.night.joinToString(", ")}\n")
        }
    }
    return sb.toString().trimEnd()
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
                Color.parseColor("#000000"),
                Color.parseColor("#090D16"),
                Color.parseColor("#172554")
            ),
            null,
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 30f
        isFakeBoldText = true
    }
    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#93C5FD")
        textSize = 20f
    }
    canvas.drawText(title.ifBlank { ALLOWED_STORES.first().displayName }, 40f, 62f, titlePaint)
    canvas.drawText("Weekly Schedule (${days.first().shortDate} - ${days.last().shortDate})", 40f, 96f, subPaint)

    val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#14FFFFFF") }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#38FFFFFF")
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#882563EB") }
    val dayTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 22f
        isFakeBoldText = true
    }
    val dateTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DBEAFE")
        textSize = 15f
    }
    val lineTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F8FAFC")
        textSize = 20f
    }

    days.forEachIndexed { i, d ->
        val top = (headerH + i * rowH).toFloat()
        val rect = RectF(36f, top, width - 36f, top + rowH - 14f)
        canvas.drawRoundRect(rect, 20f, 20f, cardPaint)
        canvas.drawRoundRect(rect, 20f, 20f, borderPaint)

        val badgeRect = RectF(54f, top + 18f, 150f, top + 80f)
        canvas.drawRoundRect(badgeRect, 14f, 14f, badgePaint)
        canvas.drawText(d.shortDay, 72f, top + 48f, dayTextPaint)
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
        "MC" -> Triple(androidx.compose.ui.graphics.Color(0x4DF59E0B), androidx.compose.ui.graphics.Color.White, "MC")
        "AL" -> Triple(androidx.compose.ui.graphics.Color(0x4D10B981), androidx.compose.ui.graphics.Color.White, "AL")
        "UL" -> Triple(androidx.compose.ui.graphics.Color(0x4D8B5CF6), androidx.compose.ui.graphics.Color.White, "UL")
        else -> Triple(androidx.compose.ui.graphics.Color(0x4D3B82F6), androidx.compose.ui.graphics.Color.White, code)
    }
}

@Composable
private fun FrostedGlassModal(
    title: String,
    palette: LiquidPalette,
    glassOpacity: Float,
    fontScale: Float,
    dropletStrength: Float,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit = onDismiss,
    dismissText: String? = null,
    onDismissAction: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val gAlpha = glassOpacity.coerceIn(0.35f, 1f)
    val sheen = dropletStrength.coerceIn(0.2f, 1.5f)
    val modalBg = if (palette.isDark) {
        Brush.verticalGradient(
            listOf(
                androidx.compose.ui.graphics.Color(0xFF1A202C).copy(alpha = (0.76f * gAlpha).coerceIn(0.35f, 0.88f)),
                androidx.compose.ui.graphics.Color(0xFF0B0E14).copy(alpha = (0.82f * gAlpha).coerceIn(0.40f, 0.92f))
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                androidx.compose.ui.graphics.Color.White.copy(alpha = (0.82f * gAlpha).coerceIn(0.45f, 0.92f)),
                androidx.compose.ui.graphics.Color(0xFFE2E8F0).copy(alpha = (0.76f * gAlpha).coerceIn(0.40f, 0.88f))
            )
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(modalBg)
                .border(
                    1.2.dp,
                    Brush.verticalGradient(
                        listOf(
                            androidx.compose.ui.graphics.Color.White.copy(alpha = (0.52f * sheen * gAlpha).coerceIn(0.18f, 0.72f)),
                            palette.surfaceBorder.copy(alpha = (0.45f * gAlpha).coerceIn(0.15f, 0.70f))
                        )
                    ),
                    RoundedCornerShape(24.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color.White.copy(alpha = (0.09f * sheen * gAlpha).coerceIn(0.02f, 0.16f)),
                                androidx.compose.ui.graphics.Color.Transparent
                            )
                        )
                    )
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = title,
                    color = palette.text,
                    fontSize = (17 * fontScale).sp,
                    fontWeight = FontWeight.Bold
                )
                content()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissText != null && onDismissAction != null) {
                        TextButton(onClick = onDismissAction) {
                            Text(dismissText, color = palette.muted, fontSize = (13.5 * fontScale).sp)
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                    GlassActionButton(
                        text = confirmText,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        sheenStrength = dropletStrength,
                        emphasized = true,
                        compact = true,
                        onClick = onConfirm
                    )
                }
            }
        }
    }
}

@Composable
private fun SlidingDropletSelectorRow(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    palette: LiquidPalette,
    glassOpacity: Float,
    fontScale: Float,
    dropletStrength: Float,
    heightDp: Int = 36,
    cornerRadiusDp: Int = 13,
    capsuleRadiusDp: Int = 10,
    distortTextOnSelect: Boolean = false,
    disabledIndices: Set<Int> = emptySet(),
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val shineFactor = dropletStrength.coerceIn(0.2f, 1.5f)
    val stretchX = remember { Animatable(1f) }
    val squashY = remember { Animatable(1f) }
    val settleOffsetPx = remember { Animatable(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var dragPosPx by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(RoundedCornerShape(cornerRadiusDp.dp))
            .background(palette.surfaceSoft.copy(alpha = (0.14f * glassOpacity).coerceIn(0.04f, 0.36f)))
            .border(
                1.dp,
                palette.surfaceBorder.copy(alpha = (0.38f * glassOpacity).coerceIn(0.14f, 0.68f)),
                RoundedCornerShape(cornerRadiusDp.dp)
            )
            .padding(3.dp)
    ) {
        val count = items.size.coerceAtLeast(1)
        val (spacingPx, innerPadPx) = with(density) {
            Pair(4.dp.toPx(), 6.dp.toPx())
        }
        val totalInnerWidthPx = (constraints.maxWidth.toFloat() - innerPadPx).coerceAtLeast(1f)
        val itemWidthPx = ((totalInnerWidthPx - spacingPx * (count - 1)) / count).coerceAtLeast(1f)
        val itemWidthDp = with(density) { itemWidthPx.toDp() }
        val stepPx = (itemWidthPx + spacingPx).coerceAtLeast(1f)
        val maxOffsetPx = ((count - 1) * stepPx).coerceAtLeast(0f)
        val safeSelected = selectedIndex.coerceIn(-1, count - 1)
        val targetOffsetPx = if (safeSelected >= 0) safeSelected * stepPx else 0f

        LaunchedEffect(safeSelected, targetOffsetPx) {
            if (!isDragging) {
                settleOffsetPx.snapTo(targetOffsetPx)
                stretchX.snapTo(1.12f)
                squashY.snapTo(0.90f)
                stretchX.animateTo(
                    1f,
                    animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow)
                )
                squashY.animateTo(
                    1f,
                    animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow)
                )
            }
        }

        val renderedOffsetPx = if (isDragging) {
            dragPosPx.coerceIn(0f, maxOffsetPx)
        } else {
            settleOffsetPx.value.coerceIn(0f, maxOffsetPx)
        }

        val hoverIdx = if (count > 1) {
            (renderedOffsetPx / stepPx).roundToInt().coerceIn(0, count - 1)
        } else {
            0
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(count, stepPx, maxOffsetPx, safeSelected, disabledIndices) {
                    if (count <= 1) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDragging = true
                            val startX = if (safeSelected >= 0) safeSelected * stepPx else 0f
                            dragPosPx = startX
                            scope.launch {
                                settleOffsetPx.snapTo(startX)
                                stretchX.animateTo(
                                    1.18f,
                                    animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow)
                                )
                                squashY.animateTo(
                                    0.85f,
                                    animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow)
                                )
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            dragPosPx = (dragPosPx + dragAmount).coerceIn(0f, maxOffsetPx)
                        },
                        onDragEnd = {
                            val finalPos = dragPosPx.coerceIn(0f, maxOffsetPx)
                            var snappedIdx = (finalPos / stepPx).roundToInt().coerceIn(0, count - 1)
                            if (snappedIdx in disabledIndices) {
                                snappedIdx = (0 until count).firstOrNull { it !in disabledIndices } ?: snappedIdx
                            }
                            val snappedPos = snappedIdx * stepPx
                            isDragging = false
                            scope.launch {
                                settleOffsetPx.snapTo(snappedPos)
                                stretchX.animateTo(
                                    1f,
                                    animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow)
                                )
                                squashY.animateTo(
                                    1f,
                                    animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow)
                                )
                            }
                            if (snappedIdx !in disabledIndices && snappedIdx != safeSelected) {
                                onSelect(snappedIdx)
                            }
                        },
                        onDragCancel = {
                            val curPos = dragPosPx.coerceIn(0f, maxOffsetPx)
                            var snappedIdx = (curPos / stepPx).roundToInt().coerceIn(0, count - 1)
                            if (snappedIdx in disabledIndices) {
                                snappedIdx = (0 until count).firstOrNull { it !in disabledIndices } ?: snappedIdx
                            }
                            isDragging = false
                            scope.launch {
                                settleOffsetPx.snapTo(snappedIdx * stepPx)
                                stretchX.animateTo(1f)
                                squashY.animateTo(1f)
                            }
                            if (snappedIdx !in disabledIndices && snappedIdx != safeSelected) {
                                onSelect(snappedIdx)
                            }
                        }
                    )
                }
        ) {
            if (safeSelected >= 0 || isDragging) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(renderedOffsetPx.roundToInt(), 0) }
                        .width(itemWidthDp)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = stretchX.value
                            scaleY = squashY.value
                        }
                        .clip(RoundedCornerShape(capsuleRadiusDp.dp))
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    androidx.compose.ui.graphics.Color.White.copy(
                                        alpha = (0.24f * shineFactor * glassOpacity).coerceIn(0.06f, 0.44f)
                                    ),
                                    palette.blue.copy(alpha = (0.36f * glassOpacity).coerceIn(0.10f, 0.56f)),
                                    palette.blueAccent.copy(alpha = (0.14f * glassOpacity).coerceIn(0.04f, 0.26f))
                                ),
                                radius = (itemWidthPx * 0.65f).coerceAtLeast(48f)
                            )
                        )
                        .border(
                            1.1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    androidx.compose.ui.graphics.Color.White.copy(
                                        alpha = (0.86f * shineFactor * glassOpacity).coerceIn(0.22f, 0.96f)
                                    ),
                                    androidx.compose.ui.graphics.Color.White.copy(
                                        alpha = (0.22f * glassOpacity).coerceIn(0.05f, 0.45f)
                                    ),
                                    palette.blueAccent.copy(
                                        alpha = (0.52f * glassOpacity).coerceIn(0.14f, 0.78f)
                                    )
                                )
                            ),
                            RoundedCornerShape(capsuleRadiusDp.dp)
                        )
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { idx, label ->
                    val isDisabled = idx in disabledIndices
                    val isHighlighted = !isDisabled && if (isDragging) idx == hoverIdx else idx == safeSelected
                    val textColor by animateColorAsState(
                        targetValue = when {
                            isDisabled -> palette.muted.copy(alpha = 0.35f)
                            isHighlighted -> androidx.compose.ui.graphics.Color.White
                            else -> palette.text
                        },
                        label = "chipLabelColor"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(capsuleRadiusDp.dp))
                            .jellyDropletPress(enabled = !isDisabled) {
                                scope.launch {
                                    settleOffsetPx.snapTo(idx * stepPx)
                                }
                                onSelect(idx)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = textColor,
                            fontSize = (11.5 * fontScale).sp,
                            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.graphicsLayer {
                                if (distortTextOnSelect && isHighlighted) {
                                    scaleX = 1.07f
                                    scaleY = 0.95f
                                }
                            }
                        )
                    }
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
    glassOpacity: Float,
    fontScale: Float,
    dropletStrength: Float,
    modifier: Modifier = Modifier
) {
    val barBg = if (palette.isDark) {
        Brush.verticalGradient(
            listOf(
                androidx.compose.ui.graphics.Color(0xFF141414).copy(alpha = (0.76f * glassOpacity).coerceIn(0.20f, 0.94f)),
                androidx.compose.ui.graphics.Color(0xFF060606).copy(alpha = (0.88f * glassOpacity).coerceIn(0.24f, 0.98f))
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                androidx.compose.ui.graphics.Color.White.copy(alpha = (0.84f * glassOpacity).coerceIn(0.24f, 0.96f)),
                androidx.compose.ui.graphics.Color(0xFFE2E8F0).copy(alpha = (0.78f * glassOpacity).coerceIn(0.20f, 0.92f))
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(barBg)
            .border(
                1.dp,
                palette.surfaceBorder.copy(alpha = (0.45f * glassOpacity).coerceIn(0.15f, 0.80f)),
                RoundedCornerShape(30.dp)
            )
            .padding(2.dp)
    ) {
        SlidingDropletSelectorRow(
            items = tabs,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            palette = palette,
            glassOpacity = glassOpacity,
            fontScale = (fontScale * 1.12f).coerceIn(0.95f, 1.45f),
            dropletStrength = dropletStrength,
            heightDp = 56,
            cornerRadiusDp = 28,
            capsuleRadiusDp = 25,
            distortTextOnSelect = true,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun GlassCard(
    palette: LiquidPalette,
    glassOpacity: Float,
    sheenStrength: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val gAlpha = glassOpacity.coerceIn(0.25f, 1f)
    val sheenAlpha = (0.08f * sheenStrength.coerceIn(0f, 1.5f) * gAlpha).coerceIn(0f, 0.16f)
    val baseGlass = if (palette.isDark) {
        androidx.compose.ui.graphics.Color(0xFF0E0E0E).copy(alpha = (0.62f * gAlpha).coerceIn(0.15f, 0.85f))
    } else {
        androidx.compose.ui.graphics.Color.White.copy(alpha = (0.55f * gAlpha).coerceIn(0.15f, 0.82f))
    }
    val topSheen = if (palette.isDark) {
        androidx.compose.ui.graphics.Color.White.copy(alpha = sheenAlpha)
    } else {
        androidx.compose.ui.graphics.Color.White.copy(alpha = ((0.25f + sheenAlpha) * gAlpha).coerceIn(0.06f, 0.50f))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(baseGlass)
            .border(
                1.dp,
                palette.surfaceBorder.copy(alpha = (0.42f * gAlpha).coerceIn(0.12f, 0.72f)),
                RoundedCornerShape(22.dp)
            )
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
    glassOpacity: Float,
    fontScale: Float,
    sheenStrength: Float = 1f,
    emphasized: Boolean = false,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val gAlpha = glassOpacity.coerceIn(0.25f, 1f)
    val sheenAlpha = (0.10f * sheenStrength.coerceIn(0f, 1.5f) * gAlpha).coerceIn(0f, 0.18f)
    val bgBrush = if (emphasized) {
        Brush.verticalGradient(
            listOf(
                palette.blueAccent.copy(alpha = (0.50f * gAlpha).coerceIn(0.16f, 0.68f)),
                palette.blue.copy(alpha = (0.36f * gAlpha).coerceIn(0.12f, 0.52f))
            )
        )
    } else if (palette.isDark) {
        Brush.verticalGradient(
            listOf(
                androidx.compose.ui.graphics.Color.White.copy(alpha = ((0.07f + sheenAlpha * 0.4f) * gAlpha).coerceIn(0.03f, 0.22f)),
                androidx.compose.ui.graphics.Color.White.copy(alpha = (0.03f * gAlpha).coerceIn(0.01f, 0.10f))
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                androidx.compose.ui.graphics.Color.White.copy(alpha = (0.62f * gAlpha).coerceIn(0.18f, 0.82f)),
                androidx.compose.ui.graphics.Color.White.copy(alpha = (0.30f * gAlpha).coerceIn(0.08f, 0.52f))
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
            .height(if (compact) 34.dp else 40.dp)
            .clip(RoundedCornerShape(if (compact) 11.dp else 14.dp))
            .background(bgBrush)
            .border(
                1.dp,
                if (emphasized) {
                    palette.blueAccent.copy(alpha = (0.85f * gAlpha).coerceIn(0.25f, 0.95f))
                } else {
                    palette.surfaceBorder.copy(alpha = (0.42f * gAlpha).coerceIn(0.12f, 0.72f))
                },
                RoundedCornerShape(if (compact) 11.dp else 14.dp)
            )
            .jellyDropletPress(onClick = onClick)
            .padding(horizontal = if (compact) 8.dp else 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = ((if (compact) 12.0 else 13.0) * fontScale).sp,
            fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Medium,
            color = fgColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LiquidInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    palette: LiquidPalette,
    fontScale: Float = 1f
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, fontSize = (13 * fontScale).sp, color = palette.muted, maxLines = 1) },
        textStyle = androidx.compose.ui.text.TextStyle(fontSize = (13.5 * fontScale).sp, color = palette.text),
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
    var glassOpacity by remember { mutableFloatStateOf(prefs.getFloat("btn_opacity", 1f)) }
    var fontScale by remember { mutableFloatStateOf(prefs.getFloat("font_scale", 1f)) }
    var dropletStrength by remember { mutableFloatStateOf(prefs.getFloat("droplet_strength", 1f)) }
    var autoSyncCloud by remember { mutableStateOf(prefs.getBoolean("auto_sync_cloud", true)) }

    var googleLoggedIn by remember { mutableStateOf(prefs.getBoolean("google_logged_in", false)) }
    var showLoginDialog by remember { mutableStateOf(!googleLoggedIn) }
    var googleEmail by remember { mutableStateOf(prefs.getString("google_email", "") ?: "") }
    var googleDisplayName by remember { mutableStateOf(prefs.getString("google_name", "Alvis") ?: "Alvis") }
    var currentStore by remember {
        mutableStateOf(findStoreById(prefs.getString("active_store_id", ALLOWED_STORES.first().id)))
    }
    var currentRole by remember {
        mutableStateOf(UserRole.fromCode(prefs.getString("active_role", UserRole.MANAGER.code)))
    }

    var currentTab by remember { mutableIntStateOf(0) }
    var stockPageMode by remember { mutableStateOf(StockPageMode.PHONES) }
    var showReleaseNotes by remember { mutableStateOf(false) }
    var showAdjustDialog by remember { mutableStateOf(false) }
    var showLinkQrDialog by remember { mutableStateOf(false) }
    var showCrashDialog by remember { mutableStateOf(false) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }

    var sheetUrl by remember {
        mutableStateOf(prefs.getString("sheet_url", DEFAULT_SCRIPT_URL)?.ifBlank { DEFAULT_SCRIPT_URL } ?: DEFAULT_SCRIPT_URL)
    }
    var stockSyncMsg by remember { mutableStateOf("") }

    var apkQrUrl by remember {
        mutableStateOf(sanitizeApkUrl(prefs.getString("apk_qr_url", DEFAULT_APK_URL) ?: DEFAULT_APK_URL))
    }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }

    var updateStatusText by remember { mutableStateOf(String.format(ui.latestVersionFmt, LOCAL_VERSION_NAME)) }
    var availableUpdate by remember { mutableStateOf<RemoteUpdateInfo?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    val staffNames = remember { mutableStateMapOf<Int, String>() }
    val customOffDays = remember { mutableStateMapOf<Int, Int>() }
    val fixedOffDays = remember { mutableStateMapOf<Int, Int>() }
    val shifts = remember { mutableStateMapOf<String, String>() }

    val phoneStocks = remember { mutableStateListOf<StoreStockItem>() }
    val accessoryStocks = remember { mutableStateListOf<StoreStockItem>() }

    var activeStaff by remember { mutableIntStateOf(0) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var autoScheduleScope by remember { mutableIntStateOf(1) }
    var offSelectionMode by remember { mutableIntStateOf(0) }
    var showOffPickerDialog by remember { mutableStateOf(false) }
    var clearScope by remember { mutableIntStateOf(0) }
    var editingSummary by remember { mutableStateOf<DayRosterSummary?>(null) }

    var phoneSearch by remember { mutableStateOf("") }
    var phoneCatFilter by remember { mutableStateOf("ALL") }
    var newPhoneModel by remember { mutableStateOf("") }
    var newPhoneColor by remember { mutableStateOf("") }
    var newPhoneCat by remember { mutableStateOf("V") }

    var accSearch by remember { mutableStateOf("") }
    var newAccModel by remember { mutableStateOf("") }
    var newAccColor by remember { mutableStateOf("") }
    var newAccType by remember { mutableStateOf("EARPHONE") }

    var rosterHint by remember { mutableStateOf("") }
    var isPullingFromSheet by remember { mutableStateOf(false) }

    fun storePrefix(storeId: String): String = "store_${storeId}_"

    fun loadStoreSpaceData(storeId: String) {
        val p = storePrefix(storeId)
        val defaultStaffs = if (storeId == "vivo_tws") {
            listOf("Alvis", "Kabi", "Staff 2", "Staff 3")
        } else {
            listOf("Staff 1", "Staff 2", "Staff 3", "Staff 4")
        }
        for (i in 0..3) {
            staffNames[i] = prefs.getString("${p}staff_$i", defaultStaffs[i]) ?: defaultStaffs[i]
            customOffDays[i] = prefs.getInt("${p}custom_off_$i", (i * 2) % 7)
            fixedOffDays[i] = prefs.getInt("${p}fixed_off_$i", if (i == 0) 3 else if (i == 1) 5 else -1)
        }
        shifts.clear()
        prefs.all.forEach { (k, v) ->
            val shiftKeyPrefix = "${p}shift_"
            if (k.startsWith(shiftKeyPrefix) && v is String) {
                shifts[k.removePrefix(shiftKeyPrefix)] = v
            }
        }
        phoneStocks.clear()
        phoneStocks.addAll(
            loadStockList(
                raw = prefs.getString("${p}phone_stocks_json", null) ?: prefs.getString("${p}stocks_json", null),
                forceAccessory = false,
                fallback = ::defaultPhoneStocks
            ).filter { !isAccessoryItem(it.category, it.model) }
        )
        accessoryStocks.clear()
        accessoryStocks.addAll(
            loadStockList(
                raw = prefs.getString("${p}acc_stocks_json", null),
                forceAccessory = true,
                fallback = ::defaultAccessoryStocks
            )
        )
        activeStaff = 0
        rosterHint = ""
    }

    fun saveStoreSpaceData(storeId: String) {
        val p = storePrefix(storeId)
        val editor = prefs.edit()
        for (i in 0..3) {
            editor.putString("${p}staff_$i", staffNames[i] ?: "")
            editor.putInt("${p}custom_off_$i", customOffDays[i] ?: ((i * 2) % 7))
            editor.putInt("${p}fixed_off_$i", fixedOffDays[i] ?: -1)
        }
        val toRemove = prefs.all.keys.filter { it.startsWith("${p}shift_") }
        toRemove.forEach { editor.remove(it) }
        shifts.forEach { (k, v) -> editor.putString("${p}shift_$k", v) }
        editor.putString("${p}phone_stocks_json", saveStocksJson(phoneStocks))
        editor.putString("${p}acc_stocks_json", saveStocksJson(accessoryStocks))
        editor.apply()
    }

    LaunchedEffect(currentStore.id) {
        loadStoreSpaceData(currentStore.id)
    }

    fun triggerSyncPush() {
        saveStoreSpaceData(currentStore.id)
        if (autoSyncCloud && sheetUrl.trim().isNotEmpty()) {
            pushGoogleSheetData(sheetUrl, currentStore, phoneStocks.toList(), accessoryStocks.toList()) { _, msg ->
                stockSyncMsg = msg
            }
        }
    }

    fun deleteStockItem(item: StoreStockItem, isAccessory: Boolean) {
        if (isAccessory) {
            accessoryStocks.removeAll { it.id == item.id }
        } else {
            phoneStocks.removeAll { it.id == item.id }
        }
        saveStoreSpaceData(currentStore.id)
        Toast.makeText(context, "${ui.deleteBtn}: ${item.model}", Toast.LENGTH_SHORT).show()
        if (autoSyncCloud && sheetUrl.trim().isNotEmpty()) {
            deleteGoogleSheetItem(sheetUrl, currentStore, item, isAccessory) { _, msg ->
                stockSyncMsg = "${item.model} · $msg"
            }
        }
    }

    fun openApkDownload(targetUrl: String) {
        val safeUrl = sanitizeApkUrl(targetUrl)
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "APK"))
        } catch (_: Exception) {
            Toast.makeText(context, "URL", Toast.LENGTH_SHORT).show()
        }
    }

    fun startInAppUpdate(info: RemoteUpdateInfo) {
        if (isDownloadingUpdate) return
        isDownloadingUpdate = true
        showUpdateDialog = false
        updateStatusText = "${info.versionName}..."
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
                updateStatusText = err ?: "Error"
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
                updateStatusText = "${info.versionName} (${info.versionCode})"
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
        saveStoreSpaceData(currentStore.id)
        prefs.edit().apply {
            putBoolean("is_dark", isDark)
            putString("app_lang", lang)
            putFloat("btn_opacity", glassOpacity)
            putFloat("tab_opacity", glassOpacity)
            putFloat("font_scale", fontScale)
            putFloat("droplet_strength", dropletStrength)
            putBoolean("auto_sync_cloud", autoSyncCloud)
            putString("sheet_url", sheetUrl.trim())
            putString("apk_qr_url", sanitizeApkUrl(apkQrUrl))
            putBoolean("google_logged_in", googleLoggedIn)
            putString("google_email", googleEmail.trim())
            putString("google_name", googleDisplayName.trim())
            putString("active_store_id", currentStore.id)
            putString("active_role", currentRole.code)
            apply()
        }
        if (pushCloud && autoSyncCloud && sheetUrl.trim().isNotEmpty()) {
            pushGoogleSheetData(sheetUrl, currentStore, phoneStocks.toList(), accessoryStocks.toList()) { _, msg ->
                stockSyncMsg = msg
            }
        }
    }

    fun applyGoogleSignIn(emailInput: String, nameInput: String, chosenStore: StoreBranch, chosenRole: UserRole) {
        val cleanEmail = emailInput.trim().ifEmpty { "${chosenStore.id}@gmail.com" }
        val cleanName = nameInput.trim().ifEmpty {
            cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase(Locale.ROOT) }
        }
        val storeChanged = chosenStore.id != currentStore.id
        if (!storeChanged) {
            saveStoreSpaceData(currentStore.id)
        }
        googleEmail = cleanEmail
        googleDisplayName = cleanName
        currentStore = chosenStore
        currentRole = chosenRole
        googleLoggedIn = true
        showLoginDialog = false
        if (storeChanged) {
            loadStoreSpaceData(chosenStore.id)
        }
        prefs.edit().apply {
            putBoolean("google_logged_in", true)
            putString("google_email", cleanEmail)
            putString("google_name", cleanName)
            putString("active_store_id", chosenStore.id)
            putString("active_role", chosenRole.code)
            apply()
        }
        Toast.makeText(
            context,
            "${chosenStore.displayName} · ${chosenRole.label(lang)}",
            Toast.LENGTH_SHORT
        ).show()
    }

    fun pullFromSheetNow() {
        if (isPullingFromSheet) return
        val targetUrl = sheetUrl.trim()
        if (targetUrl.isEmpty()) {
            Toast.makeText(context, ui.sheetPlaceholder, Toast.LENGTH_SHORT).show()
            return
        }

        isPullingFromSheet = true
        pullGoogleSheetData(targetUrl, currentStore.id) { remotePhones, remoteAcc, remoteShifts, remoteNames, err ->
            isPullingFromSheet = false
            if (err != null) {
                stockSyncMsg = err
                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                return@pullGoogleSheetData
            }

            if (remotePhones != null) {
                phoneStocks.clear()
                phoneStocks.addAll(remotePhones)
            }
            if (remoteAcc != null) {
                accessoryStocks.clear()
                accessoryStocks.addAll(remoteAcc)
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
            stockSyncMsg = "${currentStore.shortTag}: ${phoneStocks.size}P / ${accessoryStocks.size}A"
            Toast.makeText(context, "OK", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(apkQrUrl, showLinkQrDialog) {
        if (showLinkQrDialog && qrBitmap == null) {
            fetchQrBitmap(apkQrUrl) { bmp -> qrBitmap = bmp }
        }
    }

    fun setShiftOnDate(staffIdx: Int, date: LocalDate, code: String) {
        val key = "${staffIdx}_$date"
        if (code.isBlank()) {
            shifts.remove(key)
        } else {
            shifts[key] = code
        }
        saveStoreSpaceData(currentStore.id)
    }

    fun setShift(code: String) {
        setShiftOnDate(activeStaff, selectedDate, code)
    }

    fun clearShiftsByScope(scopeIdx: Int, anchor: LocalDate) {
        val targetDates: List<LocalDate> = when (scopeIdx) {
            0 -> listOf(anchor)
            2 -> {
                val ym = YearMonth.from(anchor)
                (1..ym.lengthOfMonth()).map { day -> ym.atDay(day) }
            }
            else -> {
                val monday = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                (0..6).map { offset -> monday.plusDays(offset.toLong()) }
            }
        }
        targetDates.forEach { d ->
            for (staffIdx in 0..3) {
                shifts.remove("${staffIdx}_$d")
            }
        }
        saveStoreSpaceData(currentStore.id)
        val scopeName = when (scopeIdx) {
            0 -> ui.scopeDay
            2 -> ui.scopeMonth
            else -> ui.scopeWeek
        }
        rosterHint = "${ui.clearLabel} · $scopeName"
        Toast.makeText(context, rosterHint, Toast.LENGTH_SHORT).show()
    }

    fun assignAutoSchedule(scopeIdx: Int, anchor: LocalDate) {
        val activePool = (0..3)
            .map { idx -> idx to (staffNames[idx]?.trim() ?: "") }
            .filter { (_, name) ->
                name.isNotEmpty() && !name.matches(Regex("^(员工|Staff|Staf)\\s*[1-9]\\d*$", RegexOption.IGNORE_CASE))
            }
        val candidates = if (activePool.isNotEmpty()) {
            activePool
        } else {
            listOf(
                0 to (staffNames[0]?.trim().takeUnless { it.isNullOrEmpty() } ?: "Staff 0"),
                1 to (staffNames[1]?.trim().takeUnless { it.isNullOrEmpty() } ?: "Staff 1")
            )
        }

        val targetDates: List<LocalDate> = when (scopeIdx) {
            0 -> listOf(anchor)
            2 -> {
                val ym = YearMonth.from(anchor)
                (1..ym.lengthOfMonth()).map { day -> ym.atDay(day) }
            }
            else -> {
                val monday = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                (0..6).map { offset -> monday.plusDays(offset.toLong()) }
            }
        }

        val staffCount = candidates.size

        targetDates.forEachIndexed { dIdx, d ->
            val dowOffset = (d.dayOfWeek.value - 1).coerceIn(0, 6)
            val weekSeed = ((d.toEpochDay() / 7L) % 7L).toInt().coerceIn(0, 6)

            val dayAssignments = mutableListOf<Pair<Int, String>>()
            candidates.forEachIndexed { cIdx, (staffIdx, _) ->
                val configuredOff = if (offSelectionMode == 1) {
                    fixedOffDays[staffIdx] ?: -1
                } else {
                    customOffDays[staffIdx] ?: ((cIdx * 2 + weekSeed) % 7)
                }

                val isOff = (configuredOff in 0..6 && dowOffset == configuredOff) ||
                    (configuredOff !in 0..6 && (cIdx + dIdx + weekSeed) % 7 == 0)

                val code = if (isOff) {
                    "offday"
                } else if (staffCount <= 2) {
                    if ((cIdx + dIdx) % 2 == 0) "早班" else "晚班"
                } else {
                    val slot = (cIdx + dIdx + weekSeed) % 3
                    if (slot == 0) "早班" else "晚班"
                }
                dayAssignments.add(staffIdx to code)
            }

            if (staffCount == 2) {
                val firstOff = dayAssignments[0].second == "offday"
                val secondOff = dayAssignments[1].second == "offday"
                if (firstOff && !secondOff) {
                    dayAssignments[1] = dayAssignments[1].first to "full day"
                } else if (secondOff && !firstOff) {
                    dayAssignments[0] = dayAssignments[0].first to "full day"
                } else if (dayAssignments[0].second == dayAssignments[1].second) {
                    dayAssignments[1] = dayAssignments[1].first to if (dayAssignments[0].second == "早班") "晚班" else "早班"
                }
            }

            dayAssignments.forEach { (staffIdx, code) ->
                shifts["${staffIdx}_$d"] = code
            }
        }
        saveStoreSpaceData(currentStore.id)

        val scopeName = when (scopeIdx) {
            0 -> ui.scopeDay
            2 -> ui.scopeMonth
            else -> ui.scopeWeek
        }
        rosterHint = "${ui.autoScheduleLabel} · $scopeName"
        Toast.makeText(context, rosterHint, Toast.LENGTH_SHORT).show()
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
            var offOrLeaveDays = 0
            for (d in 1..currentMonth.lengthOfMonth()) {
                when (shiftsSnapshot["${idx}_${currentMonth.atDay(d)}"]) {
                    "早班", "晚班", "full day", "FULL", "M", "N", "training" -> workDays++
                    "offday", "OFF", "MC", "AL", "UL", "annual leave", "unpaid leave" -> offOrLeaveDays++
                }
            }
            Triple(name, workDays, offOrLeaveDays)
        }
    }

    val filteredPhones = remember(phoneStocks.toList(), phoneCatFilter, phoneSearch) {
        val q = phoneSearch.trim()
        phoneStocks.filter { item ->
            val normCat = normalizePhoneCategory(item.category, item.model)
            val matchCat = phoneCatFilter == "ALL" || normCat.equals(phoneCatFilter, ignoreCase = true)
            val matchQ = q.isEmpty() || item.model.contains(q, true) || item.color.contains(q, true)
            matchCat && matchQ
        }
    }

    val filteredAccessories = remember(accessoryStocks.toList(), accSearch) {
        val q = accSearch.trim()
        accessoryStocks.filter { item ->
            q.isEmpty() ||
                item.model.contains(q, true) ||
                item.color.contains(q, true) ||
                item.itemType.contains(q, true)
        }
    }

    val isManager = currentRole == UserRole.MANAGER
    val headerTitle = when (currentTab) {
        0 -> "${currentStore.displayName} · ${ui.tabRoster}"
        1 -> if (stockPageMode == StockPageMode.PHONES) {
            "${currentStore.displayName} · ${ui.phonePageTab}"
        } else {
            "${currentStore.displayName} · ${ui.accPageTab}"
        }
        else -> "${currentStore.displayName} · ${ui.tabSettings}"
    }

    MaterialTheme(colorScheme = colorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = palette.pageBg
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.pageBg)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = headerTitle,
                                color = palette.text,
                                fontSize = (18.5 * fontScale).sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${currentRole.label(lang)} · ${if (googleEmail.isNotBlank()) googleEmail else "Guest"}",
                                color = palette.blueAccent,
                                fontSize = (11 * fontScale).sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        GlassActionButton(
                            text = ui.switchAccountBtn,
                            palette = palette,
                            glassOpacity = glassOpacity,
                            fontScale = fontScale,
                            sheenStrength = dropletStrength,
                            compact = true
                        ) {
                            showLoginDialog = true
                        }
                    }

                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            val dir = if (targetState > initialState) 1 else -1
                            (slideInHorizontally(
                                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                            ) { fullWidth -> dir * (fullWidth / 14) } + fadeIn(
                                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
                            )).togetherWith(
                                slideOutHorizontally(
                                    animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                                ) { fullWidth -> -dir * (fullWidth / 18) } + fadeOut(
                                    animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
                                )
                            )
                        },
                        label = "tabSmoothTransition",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) { targetTab ->
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 14.dp,
                                end = 14.dp,
                                top = 2.dp,
                                bottom = 96.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (targetTab == 0) {
                                item(key = "roster_calendar") {
                                    val (daysInMonth, firstDayOffset, totalCells) = monthMeta
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${currentMonth.year} / ${currentMonth.monthValue}",
                                                color = palette.text,
                                                fontSize = (16 * fontScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                GlassActionButton(ui.prevMonth, palette, glassOpacity, fontScale, dropletStrength, compact = true) {
                                                    currentMonth = currentMonth.minusMonths(1)
                                                }
                                                GlassActionButton(ui.nextMonth, palette, glassOpacity, fontScale, dropletStrength, compact = true) {
                                                    currentMonth = currentMonth.plusMonths(1)
                                                }
                                            }
                                        }

                                        Spacer(Modifier.height(8.dp))
                                        val staffLabels = (0..3).map { idx ->
                                            staffNames[idx]?.takeIf { it.isNotBlank() } ?: "Staff $idx"
                                        }
                                        SlidingDropletSelectorRow(
                                            items = staffLabels,
                                            selectedIndex = activeStaff,
                                            onSelect = { activeStaff = it },
                                            palette = palette,
                                            glassOpacity = glassOpacity,
                                            fontScale = fontScale,
                                            dropletStrength = dropletStrength,
                                            heightDp = 36,
                                            distortTextOnSelect = true
                                        )

                                        Spacer(Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            WEEK_SHORT_NAMES.forEach { wkName ->
                                                Box(
                                                    modifier = Modifier.weight(1f),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = wkName,
                                                        color = palette.muted,
                                                        fontSize = (11 * fontScale).sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(Modifier.height(4.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                            for (week in 0 until (totalCells / 7)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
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
                                                                    .height(44.dp)
                                                                    .clip(RoundedCornerShape(10.dp))
                                                                    .background(
                                                                        if (isPicked) {
                                                                            Brush.verticalGradient(
                                                                                listOf(
                                                                                    androidx.compose.ui.graphics.Color.White.copy(alpha = (0.18f * glassOpacity).coerceIn(0.05f, 0.32f)),
                                                                                    palette.blue.copy(alpha = (0.28f * glassOpacity).coerceIn(0.08f, 0.45f))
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
                                                                        if (isPicked) androidx.compose.ui.graphics.Color.White.copy(alpha = 0.72f) else palette.surfaceBorder,
                                                                        RoundedCornerShape(10.dp)
                                                                    )
                                                                    .jellyDropletPress { selectedDate = date },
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
                                                            Spacer(modifier = Modifier.weight(1f).height(44.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(Modifier.height(10.dp))
                                        val curShift = shifts["${activeStaff}_$selectedDate"] ?: ui.unassigned
                                        Text(
                                            text = String.format(ui.selectedDateFmt, selectedDate.toString(), curShift),
                                            color = palette.muted,
                                            fontSize = (12 * fontScale).sp
                                        )

                                        if (isManager) {
                                            Spacer(Modifier.height(6.dp))
                                            val mainShiftOptions = listOf(
                                                "full day" to ui.shiftFull,
                                                "早班" to ui.shiftMorning,
                                                "晚班" to ui.shiftNight,
                                                "offday" to ui.shiftOff
                                            )
                                            val mainSelectedIdx = mainShiftOptions.indexOfFirst { it.first == curShift }
                                            SlidingDropletSelectorRow(
                                                items = mainShiftOptions.map { it.second },
                                                selectedIndex = mainSelectedIdx,
                                                onSelect = { idx -> setShift(mainShiftOptions[idx].first) },
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                dropletStrength = dropletStrength,
                                                heightDp = 34,
                                                distortTextOnSelect = true
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            val leaveOptions = listOf(
                                                "MC" to ui.shiftMc,
                                                "AL" to ui.shiftAl,
                                                "UL" to ui.shiftUl
                                            )
                                            val leaveSelectedIdx = leaveOptions.indexOfFirst { it.first == curShift }
                                            SlidingDropletSelectorRow(
                                                items = leaveOptions.map { it.second },
                                                selectedIndex = leaveSelectedIdx,
                                                onSelect = { idx -> setShift(leaveOptions[idx].first) },
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                dropletStrength = dropletStrength,
                                                heightDp = 34,
                                                distortTextOnSelect = true
                                            )

                                            Spacer(Modifier.height(12.dp))
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(palette.surfaceSoft)
                                                    .border(1.dp, palette.surfaceBorder, RoundedCornerShape(14.dp))
                                                    .padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    SlidingDropletSelectorRow(
                                                        items = listOf(ui.scopeDay, ui.scopeWeek, ui.scopeMonth),
                                                        selectedIndex = autoScheduleScope,
                                                        onSelect = { autoScheduleScope = it },
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        dropletStrength = dropletStrength,
                                                        heightDp = 34,
                                                        distortTextOnSelect = true,
                                                        modifier = Modifier.weight(1.15f)
                                                    )
                                                    GlassActionButton(
                                                        text = ui.autoScheduleLabel,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        emphasized = true,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) { assignAutoSchedule(autoScheduleScope, selectedDate) }
                                                }

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    GlassActionButton(
                                                        text = ui.offModeVaried,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        emphasized = offSelectionMode == 0,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        offSelectionMode = 0
                                                        showOffPickerDialog = true
                                                    }
                                                    GlassActionButton(
                                                        text = ui.offModeFixed,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        emphasized = offSelectionMode == 1,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        offSelectionMode = 1
                                                        showOffPickerDialog = true
                                                    }
                                                }
                                            }

                                            Spacer(Modifier.height(8.dp))
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(palette.surfaceSoft)
                                                    .border(1.dp, palette.surfaceBorder, RoundedCornerShape(14.dp))
                                                    .padding(10.dp),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                SlidingDropletSelectorRow(
                                                    items = listOf(ui.scopeDay, ui.scopeWeek, ui.scopeMonth),
                                                    selectedIndex = clearScope,
                                                    onSelect = { clearScope = it },
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    dropletStrength = dropletStrength,
                                                    heightDp = 34,
                                                    distortTextOnSelect = true,
                                                    modifier = Modifier.weight(1.15f)
                                                )
                                                GlassActionButton(
                                                    text = ui.clearLabel,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) { clearShiftsByScope(clearScope, selectedDate) }
                                            }
                                        } else {
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = ui.staffReadOnlyHint,
                                                color = palette.muted,
                                                fontSize = (11.5 * fontScale).sp
                                            )
                                        }
                                    }
                                }

                                item(key = "roster_week_summary") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = ui.weekOverviewTitle,
                                                    color = palette.text,
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    GlassActionButton(
                                                        text = ui.copyWeekBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true
                                                    ) {
                                                        val txt = formatWeekRosterText(currentStore.displayName, weekSummaries)
                                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                        cm.setPrimaryClip(ClipData.newPlainText(currentStore.displayName, txt))
                                                        rosterHint = txt.lines().firstOrNull() ?: ui.copyWeekBtn
                                                        Toast.makeText(context, ui.copyWeekBtn, Toast.LENGTH_SHORT).show()
                                                    }
                                                    GlassActionButton(
                                                        text = ui.makeScheduleImgBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        emphasized = true,
                                                        compact = true
                                                    ) {
                                                        Thread {
                                                            try {
                                                                val uri = createRosterBitmapAndGetUri(context, currentStore.displayName, weekSummaries)
                                                                Handler(Looper.getMainLooper()).post {
                                                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                                        type = "image/png"
                                                                        putExtra(Intent.EXTRA_STREAM, uri)
                                                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                                    }
                                                                    context.startActivity(Intent.createChooser(shareIntent, ui.makeScheduleImgBtn))
                                                                }
                                                            } catch (_: Exception) {
                                                                Handler(Looper.getMainLooper()).post {
                                                                    Toast.makeText(context, "PNG", Toast.LENGTH_SHORT).show()
                                                                }
                                                            }
                                                        }.start()
                                                    }
                                                }
                                            }

                                            if (rosterHint.isNotBlank()) {
                                                Text(
                                                    text = rosterHint,
                                                    color = palette.muted,
                                                    fontSize = (11.5 * fontScale).sp
                                                )
                                            }

                                            weekSummaries.forEach { day ->
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(palette.surfaceSoft)
                                                        .border(1.dp, palette.surfaceBorder, RoundedCornerShape(12.dp))
                                                        .padding(10.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "${day.shortDay} (${day.shortDate})",
                                                            color = palette.blueAccent,
                                                            fontSize = (12.5 * fontScale).sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        if (isManager) {
                                                            GlassActionButton(
                                                                text = ui.modifyScheduleBtn,
                                                                palette = palette,
                                                                glassOpacity = glassOpacity,
                                                                fontScale = fontScale,
                                                                sheenStrength = dropletStrength,
                                                                compact = true
                                                            ) {
                                                                editingSummary = day
                                                            }
                                                        }
                                                    }
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(
                                                        text = "${ui.fullDayLabel}: ${if (day.fullDay.isEmpty()) "-" else day.fullDay.joinToString(", ")} | ${ui.morningLabel}: ${if (day.morning.isEmpty()) "-" else day.morning.joinToString(", ")} | ${ui.nightLabel}: ${if (day.night.isEmpty()) "-" else day.night.joinToString(", ")}",
                                                        color = palette.text,
                                                        fontSize = (11.5 * fontScale).sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                item(key = "roster_month_stats") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Text(
                                            text = String.format(ui.monthStatsTitle, currentMonth.toString()),
                                            fontSize = (15 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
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
                                                                text = String.format(ui.monthWorkOffFmt, workDays, offDays),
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
                            } else if (targetTab == 1) {
                                item(key = "stock_mode_switcher") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        SlidingDropletSelectorRow(
                                            items = listOf(ui.phonePageTab, ui.accPageTab),
                                            selectedIndex = if (stockPageMode == StockPageMode.PHONES) 0 else 1,
                                            onSelect = { idx ->
                                                stockPageMode = if (idx == 0) StockPageMode.PHONES else StockPageMode.ACCESSORIES
                                            },
                                            palette = palette,
                                            glassOpacity = glassOpacity,
                                            fontScale = fontScale,
                                            dropletStrength = dropletStrength,
                                            heightDp = 38,
                                            distortTextOnSelect = true
                                        )
                                    }
                                }

                                if (stockPageMode == StockPageMode.PHONES) {
                                    if (isManager) {
                                        item(key = "phone_add_card") {
                                            GlassCard(palette, glassOpacity, dropletStrength) {
                                                Text(
                                                    text = ui.addPhoneHeader,
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.text
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                val phoneCatOptions = listOf(
                                                    "X" to ui.catX,
                                                    "V" to ui.catV,
                                                    "Y" to ui.catY,
                                                    "iQOO" to ui.catIqoo
                                                )
                                                val catIdx = phoneCatOptions.indexOfFirst { it.first == newPhoneCat }.coerceAtLeast(0)
                                                SlidingDropletSelectorRow(
                                                    items = phoneCatOptions.map { it.second },
                                                    selectedIndex = catIdx,
                                                    onSelect = { idx -> newPhoneCat = phoneCatOptions[idx].first },
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = (fontScale * 0.88f).coerceAtLeast(0.78f),
                                                    dropletStrength = dropletStrength,
                                                    heightDp = 34,
                                                    distortTextOnSelect = true
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Box(modifier = Modifier.weight(1.25f)) {
                                                        LiquidInput(
                                                            value = newPhoneModel,
                                                            onValueChange = {
                                                                newPhoneModel = it
                                                                if (it.isNotBlank()) {
                                                                    newPhoneCat = normalizePhoneCategory("", it)
                                                                }
                                                            },
                                                            placeholder = ui.newPhoneModelPlaceholder,
                                                            palette = palette,
                                                            fontScale = fontScale
                                                        )
                                                    }
                                                    Box(modifier = Modifier.weight(0.85f)) {
                                                        LiquidInput(
                                                            value = newPhoneColor,
                                                            onValueChange = { newPhoneColor = it },
                                                            placeholder = ui.newColorPlaceholder,
                                                            palette = palette,
                                                            fontScale = fontScale
                                                        )
                                                    }
                                                    GlassActionButton(ui.addBtn, palette, glassOpacity, fontScale, dropletStrength, emphasized = true) {
                                                        if (newPhoneModel.isNotBlank()) {
                                                            val finalCat = normalizePhoneCategory(newPhoneCat, newPhoneModel)
                                                            phoneStocks.add(
                                                                0,
                                                                StoreStockItem(
                                                                    id = "p_${System.currentTimeMillis()}",
                                                                    model = newPhoneModel.trim(),
                                                                    color = newPhoneColor.trim().ifEmpty { "Standard" },
                                                                    category = finalCat,
                                                                    stock = 1,
                                                                    sold = 0
                                                                )
                                                            )
                                                            newPhoneModel = ""
                                                            newPhoneColor = ""
                                                            triggerSyncPush()
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item(key = "phone_filter_card") {
                                        GlassCard(palette, glassOpacity, dropletStrength) {
                                            Text(
                                                text = String.format(ui.phoneStockHeaderFmt, filteredPhones.size),
                                                fontSize = (15 * fontScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.text
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            val catTabs = listOf(
                                                "ALL" to ui.catAll,
                                                "X" to ui.catX,
                                                "V" to ui.catV,
                                                "Y" to ui.catY,
                                                "iQOO" to ui.catIqoo
                                            )
                                            val catIdx = catTabs.indexOfFirst { it.first == phoneCatFilter }.coerceAtLeast(0)
                                            SlidingDropletSelectorRow(
                                                items = catTabs.map { it.second },
                                                selectedIndex = catIdx,
                                                onSelect = { idx -> phoneCatFilter = catTabs[idx].first },
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = (fontScale * 0.85f).coerceAtLeast(0.76f),
                                                dropletStrength = dropletStrength,
                                                heightDp = 34,
                                                distortTextOnSelect = true
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            LiquidInput(
                                                value = phoneSearch,
                                                onValueChange = { phoneSearch = it },
                                                placeholder = ui.searchPlaceholder,
                                                palette = palette,
                                                fontScale = fontScale
                                            )
                                        }
                                    }

                                    items(filteredPhones, key = { it.id }) { item ->
                                        val displayCat = normalizePhoneCategory(item.category, item.model)
                                        GlassCard(palette, glassOpacity, dropletStrength) {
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
                                                        text = "${item.color} · $displayCat",
                                                        fontSize = (12 * fontScale).sp,
                                                        color = palette.muted
                                                    )
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(14.dp))
                                                            .background(androidx.compose.ui.graphics.Color(0x243B82F6))
                                                            .border(1.dp, androidx.compose.ui.graphics.Color(0x5593C5FD), RoundedCornerShape(14.dp))
                                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                                    ) {
                                                        Text(ui.stockLabel, fontSize = (10 * fontScale).sp, fontWeight = FontWeight.SemiBold, color = palette.blueAccent)
                                                        Text("${item.stock}", fontSize = (20 * fontScale).sp, fontWeight = FontWeight.ExtraBold, color = palette.text)
                                                    }
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(14.dp))
                                                            .background(palette.inputBg)
                                                            .border(1.dp, palette.surfaceBorder, RoundedCornerShape(14.dp))
                                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                                    ) {
                                                        Text(ui.soldLabel, fontSize = (10 * fontScale).sp, fontWeight = FontWeight.Medium, color = palette.muted)
                                                        Text("${item.sold}", fontSize = (16 * fontScale).sp, fontWeight = FontWeight.Bold, color = palette.blueAccent)
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                                fun updatePhone(updated: StoreStockItem) {
                                                    val idx = phoneStocks.indexOfFirst { it.id == item.id }
                                                    if (idx >= 0) {
                                                        phoneStocks[idx] = updated
                                                        triggerSyncPush()
                                                    }
                                                }
                                                GlassActionButton(
                                                    text = ui.returnBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    updatePhone(item.copy(stock = (item.stock - 1).coerceAtLeast(0)))
                                                }
                                                GlassActionButton(
                                                    text = ui.plusOneBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    emphasized = true,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    updatePhone(item.copy(stock = item.stock + 1))
                                                }
                                                GlassActionButton(
                                                    text = ui.minusOneBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    if (item.stock > 0) {
                                                        updatePhone(
                                                            item.copy(
                                                                stock = item.stock - 1,
                                                                sold = item.sold + 1
                                                            )
                                                        )
                                                    }
                                                }
                                                if (isManager) {
                                                    GlassActionButton(
                                                        text = ui.deleteBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(0.85f)
                                                    ) {
                                                        deleteStockItem(item, isAccessory = false)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    if (isManager) {
                                        item(key = "acc_add_card") {
                                            GlassCard(palette, glassOpacity, dropletStrength) {
                                                Text(
                                                    text = ui.addAccHeader,
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.text
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Box(modifier = Modifier.weight(1.3f)) {
                                                        LiquidInput(
                                                            value = newAccModel,
                                                            onValueChange = { newAccModel = it },
                                                            placeholder = ui.newAccModelPlaceholder,
                                                            palette = palette,
                                                            fontScale = fontScale
                                                        )
                                                    }
                                                    Box(modifier = Modifier.weight(0.8f)) {
                                                        LiquidInput(
                                                            value = newAccColor,
                                                            onValueChange = { newAccColor = it },
                                                            placeholder = ui.newColorPlaceholder,
                                                            palette = palette,
                                                            fontScale = fontScale
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Box(modifier = Modifier.weight(1f)) {
                                                        LiquidInput(
                                                            value = newAccType,
                                                            onValueChange = { newAccType = it },
                                                            placeholder = ui.newItemTypePlaceholder,
                                                            palette = palette,
                                                            fontScale = fontScale
                                                        )
                                                    }
                                                    GlassActionButton(ui.addBtn, palette, glassOpacity, fontScale, dropletStrength, emphasized = true) {
                                                        if (newAccModel.isNotBlank()) {
                                                            accessoryStocks.add(
                                                                0,
                                                                StoreStockItem(
                                                                    id = "a_${System.currentTimeMillis()}",
                                                                    model = newAccModel.trim(),
                                                                    color = newAccColor.trim().ifEmpty { "Standard" },
                                                                    category = "Accessory",
                                                                    stock = 1,
                                                                    sold = 0,
                                                                    itemType = newAccType.trim().ifEmpty { "ACCESSORY" }
                                                                )
                                                            )
                                                            newAccModel = ""
                                                            newAccColor = ""
                                                            triggerSyncPush()
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item(key = "acc_filter_card") {
                                        GlassCard(palette, glassOpacity, dropletStrength) {
                                            Text(
                                                text = String.format(ui.accStockHeaderFmt, filteredAccessories.size),
                                                fontSize = (15 * fontScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.text
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            LiquidInput(
                                                value = accSearch,
                                                onValueChange = { accSearch = it },
                                                placeholder = ui.searchPlaceholder,
                                                palette = palette,
                                                fontScale = fontScale
                                            )
                                        }
                                    }

                                    items(filteredAccessories, key = { it.id }) { item ->
                                        GlassCard(palette, glassOpacity, dropletStrength) {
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
                                                        text = "${item.color} · ${item.itemType}",
                                                        fontSize = (12 * fontScale).sp,
                                                        color = palette.muted
                                                    )
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(14.dp))
                                                            .background(androidx.compose.ui.graphics.Color(0x243B82F6))
                                                            .border(1.dp, androidx.compose.ui.graphics.Color(0x5593C5FD), RoundedCornerShape(14.dp))
                                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                                    ) {
                                                        Text(ui.stockLabel, fontSize = (10 * fontScale).sp, fontWeight = FontWeight.SemiBold, color = palette.blueAccent)
                                                        Text("${item.stock}", fontSize = (20 * fontScale).sp, fontWeight = FontWeight.ExtraBold, color = palette.text)
                                                    }
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(14.dp))
                                                            .background(palette.inputBg)
                                                            .border(1.dp, palette.surfaceBorder, RoundedCornerShape(14.dp))
                                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                                    ) {
                                                        Text(ui.soldLabel, fontSize = (10 * fontScale).sp, fontWeight = FontWeight.Medium, color = palette.muted)
                                                        Text("${item.sold}", fontSize = (16 * fontScale).sp, fontWeight = FontWeight.Bold, color = palette.blueAccent)
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                                fun updateAcc(updated: StoreStockItem) {
                                                    val idx = accessoryStocks.indexOfFirst { it.id == item.id }
                                                    if (idx >= 0) {
                                                        accessoryStocks[idx] = updated
                                                        triggerSyncPush()
                                                    }
                                                }
                                                GlassActionButton(
                                                    text = ui.returnBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    updateAcc(item.copy(stock = (item.stock - 1).coerceAtLeast(0)))
                                                }
                                                GlassActionButton(
                                                    text = ui.plusOneBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    emphasized = true,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    updateAcc(item.copy(stock = item.stock + 1))
                                                }
                                                GlassActionButton(
                                                    text = ui.minusOneBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    if (item.stock > 0) {
                                                        updateAcc(
                                                            item.copy(
                                                                stock = item.stock - 1,
                                                                sold = item.sold + 1
                                                            )
                                                        )
                                                    }
                                                }
                                                if (isManager) {
                                                    GlassActionButton(
                                                        text = ui.deleteBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(0.85f)
                                                    ) {
                                                        deleteStockItem(item, isAccessory = true)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                item(key = "settings_account_card") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Text(
                                            text = ui.googleLoginTitle,
                                            fontSize = (15 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "${currentStore.displayName} · ${currentRole.label(lang)}",
                                            fontSize = (12.5 * fontScale).sp,
                                            color = palette.blueAccent,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (googleEmail.isNotBlank()) {
                                            Text(
                                                text = "$googleDisplayName ($googleEmail)",
                                                fontSize = (12 * fontScale).sp,
                                                color = palette.muted
                                            )
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        GlassActionButton(
                                            text = ui.switchAccountBtn,
                                            palette = palette,
                                            glassOpacity = glassOpacity,
                                            fontScale = fontScale,
                                            sheenStrength = dropletStrength,
                                            emphasized = true,
                                            compact = true,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            showLoginDialog = true
                                        }
                                    }
                                }

                                item(key = "settings_theme_lang_card") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Text(
                                            text = ui.themeModeTitle,
                                            fontSize = (15 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        SlidingDropletSelectorRow(
                                            items = listOf(ui.lightBtn, ui.darkBtn),
                                            selectedIndex = if (isDark) 1 else 0,
                                            onSelect = { idx ->
                                                isDark = idx == 1
                                                persistAll(pushCloud = false)
                                            },
                                            palette = palette,
                                            glassOpacity = glassOpacity,
                                            fontScale = fontScale,
                                            dropletStrength = dropletStrength,
                                            heightDp = 36,
                                            distortTextOnSelect = true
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
                                            glassOpacity = glassOpacity,
                                            fontScale = fontScale,
                                            dropletStrength = dropletStrength,
                                            heightDp = 36,
                                            distortTextOnSelect = true
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        GlassActionButton(
                                            text = ui.openAdjustBtn,
                                            palette = palette,
                                            glassOpacity = glassOpacity,
                                            fontScale = fontScale,
                                            sheenStrength = dropletStrength,
                                            compact = true,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            showAdjustDialog = true
                                        }
                                    }
                                }

                                if (isManager) {
                                    item(key = "settings_staff_card") {
                                        GlassCard(palette, glassOpacity, dropletStrength) {
                                            Text(
                                                text = "${currentStore.displayName} · ${ui.staffTitle}",
                                                fontSize = (15 * fontScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.text
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                (0..3).forEach { idx ->
                                                    Box(modifier = Modifier.weight(1f)) {
                                                        LiquidInput(
                                                            value = staffNames[idx] ?: "",
                                                            onValueChange = { staffNames[idx] = it },
                                                            placeholder = "Staff $idx",
                                                            palette = palette,
                                                            fontScale = fontScale
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            GlassActionButton(
                                                text = ui.saveStaff,
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                emphasized = true,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                persistAll(pushCloud = false)
                                                Toast.makeText(context, ui.saveStaff, Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }

                                    item(key = "settings_sheet_card") {
                                        GlassCard(palette, glassOpacity, dropletStrength) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = ui.sheetSyncTitle,
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.text
                                                )
                                                Switch(
                                                    checked = autoSyncCloud,
                                                    onCheckedChange = {
                                                        autoSyncCloud = it
                                                        persistAll(pushCloud = false)
                                                    }
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Box(modifier = Modifier.weight(1f)) {
                                                    LiquidInput(
                                                        value = sheetUrl,
                                                        onValueChange = { sheetUrl = it },
                                                        placeholder = ui.sheetPlaceholder,
                                                        palette = palette,
                                                        fontScale = fontScale
                                                    )
                                                }
                                                GlassActionButton(ui.saveBtn, palette, glassOpacity, fontScale, dropletStrength, emphasized = true) {
                                                    persistAll(pushCloud = false)
                                                    stockSyncMsg = if (sheetUrl.trim().isNotEmpty()) "OK" else "-"
                                                    Toast.makeText(context, ui.saveBtn, Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                GlassActionButton(
                                                    text = if (isPullingFromSheet) ui.pullingBtn else ui.pullCloudBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) { pullFromSheetNow() }
                                                GlassActionButton(
                                                    text = ui.pushCloudBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    persistAll(pushCloud = false)
                                                    if (sheetUrl.trim().isEmpty()) {
                                                        Toast.makeText(context, ui.sheetPlaceholder, Toast.LENGTH_SHORT).show()
                                                    } else {
                                                        pushGoogleSheetData(sheetUrl, currentStore, phoneStocks.toList(), accessoryStocks.toList()) { _, msg ->
                                                            stockSyncMsg = msg
                                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                }
                                            }
                                            if (stockSyncMsg.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = stockSyncMsg,
                                                    fontSize = (11.5 * fontScale).sp,
                                                    color = palette.muted
                                                )
                                            }
                                        }
                                    }
                                }

                                item(key = "settings_tools_card") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Text(
                                            text = updateStatusText,
                                            fontSize = (12 * fontScale).sp,
                                            color = palette.muted
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            GlassActionButton(
                                                text = if (isDownloadingUpdate) "..." else ui.checkUpdateBtn,
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                emphasized = true,
                                                compact = true,
                                                modifier = Modifier.weight(1f)
                                            ) { triggerCheckUpdate(showToastIfLatest = true) }
                                            GlassActionButton(
                                                text = ui.releaseNotesBtn,
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                compact = true,
                                                modifier = Modifier.weight(1f)
                                            ) { showReleaseNotes = true }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            GlassActionButton(
                                                text = ui.openLinkQrBtn,
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                compact = true,
                                                modifier = Modifier.weight(1f)
                                            ) { showLinkQrDialog = true }
                                            GlassActionButton(
                                                text = ui.crashLogTitle,
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                compact = true,
                                                modifier = Modifier.weight(1f)
                                            ) { showCrashDialog = true }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            GlassActionButton(
                                                text = ui.clearCacheBtn,
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                compact = true,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                var deletedCount = 0
                                                listOf(
                                                    File(context.cacheDir, "updates"),
                                                    File(context.cacheDir, "shared_schedule.png")
                                                ).forEach { target ->
                                                    if (target.exists() && target.deleteRecursively()) deletedCount++
                                                }
                                                qrBitmap = null
                                                Toast.makeText(context, "$deletedCount", Toast.LENGTH_SHORT).show()
                                            }
                                            if (isManager) {
                                                GlassActionButton(
                                                    text = ui.resetStockBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    if (stockPageMode == StockPageMode.PHONES) {
                                                        phoneStocks.clear()
                                                        phoneStocks.addAll(defaultPhoneStocks())
                                                    } else {
                                                        accessoryStocks.clear()
                                                        accessoryStocks.addAll(defaultAccessoryStocks())
                                                    }
                                                    saveStoreSpaceData(currentStore.id)
                                                    Toast.makeText(context, ui.resetStockBtn, Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                GlassDropletBottomBar(
                    tabs = listOf(ui.tabRoster, ui.tabStock, ui.tabSettings),
                    selectedIndex = currentTab,
                    onSelect = { currentTab = it },
                    palette = palette,
                    glassOpacity = glassOpacity,
                    fontScale = fontScale,
                    dropletStrength = dropletStrength,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                )

                if (showLoginDialog) {
                    var draftEmail by remember(googleEmail) { mutableStateOf(googleEmail) }
                    var draftName by remember(googleDisplayName) { mutableStateOf(googleDisplayName) }
                    var draftStore by remember(currentStore.id) { mutableStateOf(currentStore) }
                    var draftRole by remember(currentRole) { mutableStateOf(currentRole) }

                    FrostedGlassModal(
                        title = ui.googleLoginTitle,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.googleSignInBtn,
                        onDismiss = {
                            if (googleLoggedIn) showLoginDialog = false
                        },
                        onConfirm = {
                            applyGoogleSignIn(draftEmail, draftName, draftStore, draftRole)
                        }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = ui.googleLoginDesc,
                                fontSize = (12 * fontScale).sp,
                                color = palette.muted
                            )
                            LiquidInput(
                                value = draftEmail,
                                onValueChange = { draftEmail = it },
                                placeholder = ui.googleEmailPlaceholder,
                                palette = palette,
                                fontScale = fontScale
                            )
                            LiquidInput(
                                value = draftName,
                                onValueChange = { draftName = it },
                                placeholder = ui.googleNamePlaceholder,
                                palette = palette,
                                fontScale = fontScale
                            )
                            Text(
                                text = ui.selectStoreLabel,
                                fontSize = (12.5 * fontScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.text
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ALLOWED_STORES.forEach { st ->
                                    val isChosen = st.id == draftStore.id
                                    GlassActionButton(
                                        text = if (isChosen) "✓ ${st.displayName}" else st.displayName,
                                        palette = palette,
                                        glassOpacity = glassOpacity,
                                        fontScale = (fontScale * 0.92f).coerceAtLeast(0.82f),
                                        sheenStrength = dropletStrength,
                                        emphasized = isChosen,
                                        compact = true,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        draftStore = st
                                    }
                                }
                            }
                            Text(
                                text = ui.selectRoleLabel,
                                fontSize = (12.5 * fontScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.text
                            )
                            SlidingDropletSelectorRow(
                                items = listOf(
                                    UserRole.MANAGER.label(lang),
                                    UserRole.STAFF.label(lang)
                                ),
                                selectedIndex = if (draftRole == UserRole.MANAGER) 0 else 1,
                                onSelect = { idx ->
                                    draftRole = if (idx == 0) UserRole.MANAGER else UserRole.STAFF
                                },
                                palette = palette,
                                glassOpacity = glassOpacity,
                                fontScale = fontScale,
                                dropletStrength = dropletStrength,
                                heightDp = 34,
                                distortTextOnSelect = true
                            )
                        }
                    }
                }

                if (showAdjustDialog) {
                    FrostedGlassModal(
                        title = ui.a11yTitle,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showAdjustDialog = false }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${ui.glassOpacityLabel}: ${(glassOpacity * 100).toInt()}%", fontSize = 13.sp, color = palette.text)
                            Slider(
                                value = glassOpacity,
                                onValueChange = { glassOpacity = it },
                                onValueChangeFinished = { persistAll() },
                                valueRange = 0.25f..1f
                            )
                            Text("${ui.dropletScaleLabel}: ${(dropletStrength * 100).toInt()}%", fontSize = 13.sp, color = palette.text)
                            Slider(
                                value = dropletStrength,
                                onValueChange = { dropletStrength = it },
                                onValueChangeFinished = { persistAll() },
                                valueRange = 0.2f..1.5f
                            )
                            Text("${ui.fontScaleLabel}: ${(fontScale * 100).toInt()}%", fontSize = 13.sp, color = palette.text)
                            Slider(
                                value = fontScale,
                                onValueChange = { fontScale = it },
                                onValueChangeFinished = { persistAll() },
                                valueRange = 0.85f..1.25f
                            )
                        }
                    }
                }

                if (showLinkQrDialog) {
                    FrostedGlassModal(
                        title = ui.qrTitle,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showLinkQrDialog = false }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LiquidInput(
                                value = apkQrUrl,
                                onValueChange = { apkQrUrl = it },
                                placeholder = ui.apkUrlPlaceholder,
                                palette = palette,
                                fontScale = 1f
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                GlassActionButton(
                                    text = ui.genQrBtn,
                                    palette = palette,
                                    glassOpacity = glassOpacity,
                                    fontScale = 1f,
                                    sheenStrength = dropletStrength,
                                    emphasized = true,
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    apkQrUrl = sanitizeApkUrl(apkQrUrl)
                                    persistAll(pushCloud = false)
                                    fetchQrBitmap(apkQrUrl) { bmp -> qrBitmap = bmp }
                                }
                                GlassActionButton(
                                    text = ui.directDownloadBtn,
                                    palette = palette,
                                    glassOpacity = glassOpacity,
                                    fontScale = 1f,
                                    sheenStrength = dropletStrength,
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                ) { openApkDownload(apkQrUrl) }
                            }
                            if (qrBitmap != null) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(androidx.compose.ui.graphics.Color.White)
                                        .padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(
                                        bitmap = qrBitmap!!.asImageBitmap(),
                                        contentDescription = "QR",
                                        modifier = Modifier.size(150.dp)
                                    )
                                    Text(
                                        text = apkQrUrl,
                                        fontSize = 10.sp,
                                        color = androidx.compose.ui.graphics.Color(0xFF0F172A),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                if (showCrashDialog) {
                    FrostedGlassModal(
                        title = ui.crashLogTitle,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.copyLogBtn,
                        onDismiss = { showCrashDialog = false },
                        onConfirm = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText(ui.crashLogTitle, lastCrashLog.ifBlank { "-" }))
                            Toast.makeText(context, ui.copyLogBtn, Toast.LENGTH_SHORT).show()
                        },
                        dismissText = ui.clearLogBtn,
                        onDismissAction = {
                            lastCrashLog = ""
                            prefs.edit().remove(KEY_LAST_CRASH).apply()
                            showCrashDialog = false
                        }
                    ) {
                        Text(
                            text = lastCrashLog.ifBlank { ui.crashLogEmpty },
                            fontSize = 12.sp,
                            color = palette.text
                        )
                    }
                }

                if (showOffPickerDialog && isManager) {
                    val isFixedMode = offSelectionMode == 1
                    FrostedGlassModal(
                        title = if (isFixedMode) ui.offModeFixed else ui.offModeVaried,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showOffPickerDialog = false }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            (0..3).forEach { sIdx ->
                                val sName = staffNames[sIdx]?.trim().takeUnless { it.isNullOrEmpty() } ?: "Staff $sIdx"
                                val chosenIdx = if (isFixedMode) {
                                    fixedOffDays[sIdx] ?: -1
                                } else {
                                    customOffDays[sIdx] ?: ((sIdx * 2) % 7)
                                }
                                val takenByOthers = if (isFixedMode) {
                                    (0..3).filter { other -> other != sIdx }.mapNotNull { other ->
                                        val d = fixedOffDays[other] ?: -1
                                        if (d in 0..6) d else null
                                    }.toSet()
                                } else {
                                    emptySet()
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "$sName: ${if (chosenIdx in 0..6) WEEK_SHORT_NAMES[chosenIdx] else ui.unassigned}",
                                        fontSize = (12.5 * fontScale).sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.text
                                    )
                                    SlidingDropletSelectorRow(
                                        items = WEEK_SHORT_NAMES,
                                        selectedIndex = chosenIdx,
                                        onSelect = { dayIdx ->
                                            if (isFixedMode) {
                                                if (dayIdx !in takenByOthers) {
                                                    fixedOffDays[sIdx] = if (fixedOffDays[sIdx] == dayIdx) -1 else dayIdx
                                                    saveStoreSpaceData(currentStore.id)
                                                }
                                            } else {
                                                customOffDays[sIdx] = dayIdx
                                                saveStoreSpaceData(currentStore.id)
                                            }
                                        },
                                        palette = palette,
                                        glassOpacity = glassOpacity,
                                        fontScale = (fontScale * 0.88f).coerceAtLeast(0.78f),
                                        dropletStrength = dropletStrength,
                                        heightDp = 32,
                                        distortTextOnSelect = true,
                                        disabledIndices = takenByOthers
                                    )
                                }
                            }
                        }
                    }
                }

                val dayToEdit = editingSummary
                if (dayToEdit != null && isManager) {
                    val targetDateObj = LocalDate.parse(dayToEdit.dateStr)
                    FrostedGlassModal(
                        title = "${ui.modifyScheduleBtn} · ${dayToEdit.shortDay} (${dayToEdit.shortDate})",
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { editingSummary = null }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            (0..3).forEach { sIdx ->
                                val sName = staffNames[sIdx]?.trim().takeUnless { it.isNullOrEmpty() } ?: "Staff $sIdx"
                                val curVal = shifts["${sIdx}_$targetDateObj"] ?: ""
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "$sName: ${curVal.ifBlank { ui.unassigned }}",
                                        fontSize = (12.5 * fontScale).sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.text
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        val quickShifts = listOf(
                                            "full day" to ui.shiftFull,
                                            "早班" to ui.shiftMorning,
                                            "晚班" to ui.shiftNight,
                                            "offday" to ui.shiftOff,
                                            "MC" to ui.shiftMc,
                                            "AL" to ui.shiftAl,
                                            "UL" to ui.shiftUl,
                                            "" to "-"
                                        )
                                        quickShifts.forEach { (codeVal, shortTxt) ->
                                            val isActive = curVal == codeVal
                                            GlassActionButton(
                                                text = shortTxt,
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = (fontScale * 0.85f).coerceAtLeast(0.78f),
                                                sheenStrength = dropletStrength,
                                                emphasized = isActive,
                                                compact = true,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                setShiftOnDate(sIdx, targetDateObj, codeVal)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showUpdateDialog && availableUpdate != null) {
                    val info = availableUpdate!!
                    FrostedGlassModal(
                        title = info.versionName,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.checkUpdateBtn,
                        onDismiss = { showUpdateDialog = false },
                        onConfirm = { startInAppUpdate(info) },
                        dismissText = ui.confirmBtn,
                        onDismissAction = { showUpdateDialog = false }
                    ) {
                        Text(
                            info.notes.ifBlank { "${info.versionName} (${info.versionCode})" },
                            color = palette.text
                        )
                    }
                }

                if (showReleaseNotes) {
                    FrostedGlassModal(
                        title = ui.releaseNotesBtn,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showReleaseNotes = false }
                    ) {
                        Text(
                            availableUpdate?.notes?.takeIf { it.isNotBlank() }
                                ?: "$LOCAL_VERSION_NAME ($LOCAL_VERSION_CODE)",
                            color = palette.text
                        )
                    }
                }
            }
        }
    }
}
