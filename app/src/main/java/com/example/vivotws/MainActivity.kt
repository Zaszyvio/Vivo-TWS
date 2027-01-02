package com.example.vivotws

import android.provider.OpenableColumns
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import kotlinx.coroutines.delay
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.runtime.State
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.CornerRadius
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import androidx.compose.runtime.produceState
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private const val PREFS_NAME = "vivo_liquid_store_v1"
private const val KEY_LAST_CRASH = "last_crash_log"
private const val LOCAL_VERSION_CODE = 62
private const val LOCAL_VERSION_NAME = "v2.3.0"
private const val ADMIN_UNLOCK_PASSWORD = "888888"
private const val WEB_CLIENT_ID = "281992057610-o1koq7vorbau2vsmathogrld0rfsbhcd.apps.googleusercontent.com"
private const val VERSION_JSON_URL = "https://raw.githubusercontent.com/Zaszyvio/Vivo-TWS/main/version.json"
private const val DEFAULT_APK_URL = "https://raw.githubusercontent.com/Zaszyvio/Vivo-TWS/main/vivo-store-latest.apk"
private const val DEFAULT_SCRIPT_URL =
    "https://script.google.com/macros/s/AKfycbzf4tn3iSQLU5JzInsCf0TQ2v0FMelOHHndnJME08yw2o-clH4TiBGm4GlzYZaiTTvD/exec"
private const val LOCAL_MUTATION_GRACE_MS = 12_000L
// 卖出手机后，选"是"时跳转的表单链接（想换链接只改这一行）
private const val INSTALLMENT_FORM_URL =
    "https://docs.google.com/forms/d/1fJBce1N0qAamcwVJwJNCYG_6qwCh0T2KoCaWVj6sB5c/viewform"

// ===== 信用卡分期优惠（显示在"温馨提醒"里）=====
// 想新增 / 修改优惠，只改下面这个列表。过了结束日期会自动隐藏，不用手动删。
private data class CreditCardPromo(
    val series: String,
    val rebate: String,
    val periodText: String,
    val start: LocalDate,
    val end: LocalDate,
    val banks: String,
    val benefitLabel: String = "Rebate",
    val note: String = ""
)

private const val PROMO_BANKS =
    "Hong Leong, Public Bank, OCBC, UOB, MayBank, Am Bank, Alliance Bank, Affin Bank"

private val CREDIT_CARD_PROMOS = listOf(
    CreditCardPromo(
        series = "XFold6",
        rebate = "RM200",
        periodText = "31/10 - 28/2/27",
        start = LocalDate.of(2026, 10, 31),
        end = LocalDate.of(2027, 2, 28),
        banks = PROMO_BANKS
    ),
    CreditCardPromo(
        series = "X500 Series",
        rebate = "RM100",
        periodText = "31/10 - 28/2/27",
        start = LocalDate.of(2026, 10, 31),
        end = LocalDate.of(2027, 2, 28),
        banks = PROMO_BANKS
    ),
    CreditCardPromo(
        series = "V80",
        rebate = "RM100",
        periodText = "28/11 - 28/2/27",
        start = LocalDate.of(2026, 11, 28),
        end = LocalDate.of(2027, 2, 28),
        banks = PROMO_BANKS
    ),
    CreditCardPromo(
        series = "V80 FE",
        rebate = "RM100",
        periodText = "12/12 - 28/2/27",
        start = LocalDate.of(2026, 12, 12),
        end = LocalDate.of(2027, 2, 28),
        banks = PROMO_BANKS
    )
)

private const val HISTORICAL_CHANGELOG = """
- v2.3.0:
  - 高光和折射跟着手机倾斜移动
  - 手指按到哪，光晕亮到哪
  - 边缘高光和折射更明显，流动的光更柔和

- v2.2.0:
  - 设置里可直接调玻璃：清透 / 标准 / 厚实，模糊、透明度、光效
  - 浅色 / 深色玻璃现在看得出分别，也可以自动
  - 玻璃边缘折射更接近 iOS；壁纸调整收进折叠栏

- v2.1.2:
  - iOS 风格磨砂液态玻璃：模糊照片、折射、高光、流光
  - 去掉文字阴影；照片不再压暗；按照片明暗自动用深字或白字
  - 日历班次标签改为透明玻璃

- v2.1.1:
  - 背景照片上的玻璃改回透明，去掉黑框；文字加阴影，任何背景都看得清

- v2.1.0:
  - 有背景照片时自动加深玻璃底、文字改亮，看得清楚
  - 排班页、库存页改成大玻璃卡片；手机库存按型号合并

- v2.0.0:
  - 液态玻璃界面：流动背景、玻璃高光、按钮呼吸光晕
  - 设置改到右上角齿轮，底部只剩排班 / 库存 / 每日
  - 拍销售单、拍出库单并排放在库存页；New Model、本周总览、欠货记录默认收起
  - 手机库存改成简洁行；开关店现金左右并排；去掉界面 emoji

- v1.22.0:
  - 新增欠货清单：按出库单备注自动记录，货到自动扣掉

- v1.21.0:
  - 新增来货拍单：拍出库单自动分手机和配件、核对 IMEI、加库存
  - 排班页收起不常用按钮

- v1.20.0:
  - 新增对货表：导入业务的 Excel，打钩或扫条码，打好钩的原表直接发回

- v1.19.0:
  - 新增每日页：开店盘点、9:30 提醒、开关店现金
  - 盘点和现金自动上传表格，店长随时可看最近 14 天

- v1.18.2:
  - 扫过的单会直接提示；颜色分开读到也能认

- v1.18.1:
  - 拍单认手机更稳，弹窗改清楚，可手动加货品

- v1.18.0:
  - 拍单自动扣手机、配件与贴膜库存

- v1.17.0:
  - 新增拍单记录贴膜 (SCREENPCT)
  - 店长可一键复制本周排班
  - 配件页改为简洁列表

- v1.16.6:
  - 新增 V80 FE 分期银行折扣 RM100 (12/12/26 - 28/2/27)

- v1.16.5:
  - 修复库存按钮只能加一次的问题
  - 手机与 Google Sheet 同步改为只上传增减数量，不再覆盖表格手动修改

 v1.16.3:
  - 版本号更新至 45 (v1.16.4)
  - Exclusive of Concept Store Promotion Policy
XFold6 Credit Card 信用卡分期优惠 Rebate RM200
Date：31/10-28/2/27
Bank：Hong Leong，Public Bank，OCBC，UOB，MayBank，Am Bank，Alliance bank，Affin Bank

X500 Series Credit Card 信用卡分期优惠 Rebate RM100
Date：31/10-28/2/27
Bank：Hong Leong，Public Bank，OCBC，UOB，MayBank，Am Bank，Alliance bank，Affin Bank

V80 Credit Card 信用卡分期优惠 Rebate RM100
Date：28/11-28/2/27
Bank：Hong Leong，Public Bank，OCBC，UOB，MayBank，Am Bank，Alliance bank，Affin Bank

 v1.16.3:
- 手机库存减货（-1）后新增分期付款（Grab / Atome）温馨提醒弹窗，支持一键跳转登记表单

- v1.16.2:
  - 版本号更新至 43 (v1.16.2)
  - 优化liquid glass 效果

- v1.16.0:
  - 版本号更新至 41 (v1.16.0)
  - 统一默认 Apps Script Web App URL 至最新部署，解决店员端因无 URL 输入框无法同步的问题

- v1.15.9:
  - 版本号更新至 40 (v1.15.9)
  - 将登录/锁定校验请求超时由 7s 调整至 10s，并增加 errorStream 判空保护
  - 优化 tapPressFeedback 按压守卫与弹簧回弹手感（放大倍率提升至 1.15f，降低阻尼）
  - 优化液态玻璃滑块缩放比例与切档回弹阻尼，提升按压与拖动交互反差

- v1.15.8:
  - 版本号更新至 39 (v1.15.8)
  - 同步更新远端版本信息与更新日志

- v1.15.7:
  - 版本号更新至 38 (v1.15.7)
  - 增强 pullGoogleSheetData 与 applyRemoteSnapshot 对 shifts、roster、schedules 及 staffNames 数组/对象的兼容
  - 排班周汇总忽略大小写与空格，修复店长端名单/排班同步到店员端后显示 0S 或默认名的问题
  - 修复 Apps Script doPost 空排班/空名单覆盖旧数据的逻辑

- v1.15.6:
  - 版本号更新至 37 (v1.15.6)
  - 完善配件与手机新增数量输入，支持批量录入库存
  - 强化配件页切页刷新与跨端数据同步防回弹

- v1.15.5:
  - 版本号更新至 36 (v1.15.5)
  - 支持新增手机与配件时自定义入库数量，不再局限于 1 件
  - 修复配件页跨端同步与切页刷新逻辑
  - 修复退货回弹与删除闪回，支持一次退多个货
  - 员工进入店员空间后锁定门店与身份，禁止切换其他门店或店长页
"""
private val WEEK_SHORT_NAMES = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

private data class StoreBranch(
    val id: String,
    val displayName: String,
    val shortTag: String
)

private val ALLOWED_STORES = listOf(
    StoreBranch("vivo_tws", "Vivo TWS", "TWS"),
    StoreBranch("vivo_queensbay", "Vivo Queensbay Mall", "Queensbay"),
    StoreBranch("vivo_alma", "Vivo Alma Aeon", "Alma"),
    StoreBranch("vivo_kangar", "Vivo Kangar Mall", "Kangar"),
    StoreBranch("vivo_gurney", "Vivo Gurney Plaza", "Gurney")
)

private enum class UserRole(val code: String) {
    MANAGER("MANAGER"),
    STAFF("STAFF");

    fun label(lang: String): String = when (this) {
        MANAGER -> when (lang) {
            "en" -> "Manager"
            "ms" -> "Pengurus"
            else -> "店长"
       }
        STAFF -> when (lang) {
            "en" -> "Staff"
            "ms" -> "Staf"
            else -> "店员"
       }
   }

    companion object {
        fun fromCode(code: String?): UserRole =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MANAGER
   }
}

private enum class StockPageMode {
    PHONES,
    ACCESSORIES
}

private fun glassModeLabel(opacity: Float, lang: String): String {
    val pct = (opacity.coerceIn(0f, 1f) * 100).roundToInt()
    return when (lang) {
        "en" -> "Glass $pct%"
        "ms" -> "Kaca $pct%"
        else -> "玻璃通透度 $pct%"
   }
}

private fun findStoreById(id: String?): StoreBranch =
    ALLOWED_STORES.firstOrNull { it.id == id } ?: ALLOWED_STORES.first()

private fun readableTextStyle(
    baseSizeSp: Float,
    color: Color,
    fontWeight: FontWeight = FontWeight.Normal,
    hasCustomBg: Boolean,
    dimAlpha: Float,
    isDark: Boolean
): TextStyle {
    val needShadow = hasCustomBg && dimAlpha < 0.35f
    val shadowColor = if (isDark) Color.Black.copy(alpha = 0.80f) else Color.White.copy(alpha = 0.78f)
    return TextStyle(
        fontSize = baseSizeSp.sp,
        fontWeight = fontWeight,
        color = color,
        shadow = if (needShadow) {
            Shadow(color = shadowColor, offset = Offset(0f, 1.5f), blurRadius = 4f)
        } else {
            null
       }
    )
}

private data class UiStrings(
    val tabRoster: String,
    val tabStock: String,
    val tabSettings: String,
    val prevMonth: String,
    val nextMonth: String,
    val selectedDateFmt: String,
    val shiftFull: String,
    val shiftMorning: String,
    val shiftNight: String,
    val shiftOff: String,
    val shiftMc: String,
    val shiftAl: String,
    val shiftUl: String,
    val unassigned: String,
    val weekOverviewTitle: String,
    val copyWeekBtn: String,
    val makeScheduleImgBtn: String,
    val modifyScheduleBtn: String,
    val fullDayLabel: String,
    val morningLabel: String,
    val nightLabel: String,
    val monthStatsTitle: String,
    val monthWorkOffFmt: String,
    val phonePageTab: String,
    val accPageTab: String,
    val addPhoneHeader: String,
    val addAccHeader: String,
    val phoneStockHeaderFmt: String,
    val accStockHeaderFmt: String,
    val catAll: String,
    val catX: String,
    val catV: String,
    val catY: String,
    val catIqoo: String,
    val newPhoneModelPlaceholder: String,
    val newAccModelPlaceholder: String,
    val newColorPlaceholder: String,
    val newItemTypePlaceholder: String,
    val addBtn: String,
    val searchPlaceholder: String,
    val stockLabel: String,
    val soldLabel: String,
    val returnBtn: String,
    val plusOneBtn: String,
    val minusOneBtn: String,
    val installmentTitle: String,
    val installmentQuestion: String,
    val installmentYes: String,
    val installmentNo: String,
    val deleteBtn: String,
    val themeModeTitle: String,
    val lightBtn: String,
    val darkBtn: String,
    val openAdjustBtn: String,
    val staffTitle: String,
    val saveStaff: String,
    val sheetSyncTitle: String,
    val sheetPlaceholder: String,
    val saveBtn: String,
    val pullCloudBtn: String,
    val pullingBtn: String,
    val pushCloudBtn: String,
    val checkUpdateBtn: String,
    val releaseNotesBtn: String,
    val latestVersionFmt: String,
    val openLinkQrBtn: String,
    val clearCacheBtn: String,
    val resetStockBtn: String,
    val confirmBtn: String,
    val a11yTitle: String,
    val glassOpacityLabel: String,
    val dropletScaleLabel: String,
    val fontScaleLabel: String,
    val qrTitle: String,
    val apkUrlPlaceholder: String,
    val genQrBtn: String,
    val directDownloadBtn: String,
    val crashLogTitle: String,
    val crashLogEmpty: String,
    val copyLogBtn: String,
    val clearLogBtn: String,
    val autoScheduleLabel: String,
    val offModeVaried: String,
    val offModeFixed: String,
    val scopeDay: String,
    val scopeWeek: String,
    val scopeMonth: String,
    val clearLabel: String,
    val googleLoginTitle: String,
    val googleLoginDesc: String,
    val googleNamePlaceholder: String,
    val selectStoreLabel: String,
    val selectRoleLabel: String,
    val googleSignInBtn: String,
    val switchAccountBtn: String,
    val signOutBtn: String,
    val deleteAccountBtn: String,
    val staffReadOnlyHint: String
)

private fun getUiStrings(lang: String): UiStrings = when (lang) {
    "en" -> UiStrings(
        tabRoster = "Roster",
        tabStock = "Stock",
        tabSettings = "Settings",
        prevMonth = "Prev",
        nextMonth = "Next",
        selectedDateFmt = "%s · %s",
        shiftFull = "Full day",
        shiftMorning = "Morning",
        shiftNight = "Night",
        shiftOff = "Off",
        shiftMc = "MC",
        shiftAl = "AL",
        shiftUl = "UL",
        unassigned = "Unassigned",
        weekOverviewTitle = "Weekly Roster",
        copyWeekBtn = "Copy",
        makeScheduleImgBtn = "Share PNG",
        modifyScheduleBtn = "Edit",
        fullDayLabel = "Full day",
        morningLabel = "Morning",
        nightLabel = "Night",
        monthStatsTitle = "%s Monthly Summary",
        monthWorkOffFmt = "Work %dd · Off/Leave %dd",
        phonePageTab = "Phones",
        accPageTab = "Accessories",
        addPhoneHeader = "Add Phone",
        addAccHeader = "Add Accessory",
        phoneStockHeaderFmt = "Phones (%d)",
        accStockHeaderFmt = "Accessories (%d)",
        catAll = "All",
        catX = "X",
        catV = "V",
        catY = "Y",
        catIqoo = "iQOO",
        newPhoneModelPlaceholder = "Model",
        newAccModelPlaceholder = "Accessory",
        newColorPlaceholder = "Color",
        newItemTypePlaceholder = "Type",
        addBtn = "Add",
        searchPlaceholder = "Search...",
        stockLabel = "STOCK",
        soldLabel = "SOLD",
        returnBtn = "Return",
        plusOneBtn = "+1",
        minusOneBtn = "-1",
        installmentTitle = "Friendly Reminder",
        installmentQuestion = "Did the customer pay by instalment, Grab or Atome?",
        installmentYes = "Yes",
        installmentNo = "No",
        deleteBtn = "Delete",
        themeModeTitle = "Theme & Wallpaper",
        lightBtn = "Light",
        darkBtn = "Pure Black",
        openAdjustBtn = "Glass Slider",
        staffTitle = "Staff (4)",
        saveStaff = "Save Staff",
        sheetSyncTitle = "Google Sheet Sync",
        sheetPlaceholder = "Apps Script Web App URL",
        saveBtn = "Save",
        pullCloudBtn = "Refresh Sheet",
        pullingBtn = "Refreshing...",
        pushCloudBtn = "Push Sheet",
        checkUpdateBtn = "Check Update",
        releaseNotesBtn = "Release Notes",
        latestVersionFmt = "Latest: %s",
        openLinkQrBtn = "QR & Link",
        clearCacheBtn = "Clear Cache",
        resetStockBtn = "Reset Stock",
        confirmBtn = "OK",
        a11yTitle = "Glass & Font Slider",
        glassOpacityLabel = "Glass Clarity",
        dropletScaleLabel = "Edge Highlight",
        fontScaleLabel = "Font Scale",
        qrTitle = "APK QR & Link",
        apkUrlPlaceholder = "APK URL",
        genQrBtn = "QR Code",
        directDownloadBtn = "Open Link",
        crashLogTitle = "Crash Log",
        crashLogEmpty = "No crash log",
        copyLogBtn = "Copy Log",
        clearLogBtn = "Clear Log",
        autoScheduleLabel = "Auto Roster",
        offModeVaried = "Varied Off",
        offModeFixed = "Fixed Off",
        scopeDay = "Day",
        scopeWeek = "Week",
        scopeMonth = "Month",
        clearLabel = "Clear",
        googleLoginTitle = "Store Sign-In",
        googleLoginDesc = "Staff are locked to their assigned store & role once signed in.",
        googleNamePlaceholder = "Display Name",
        selectStoreLabel = "Store",
        selectRoleLabel = "Role",
        googleSignInBtn = "Enter",
        switchAccountBtn = "Store / Role",
        signOutBtn = "Sign Out",
        deleteAccountBtn = "Delete Account",
        staffReadOnlyHint = "Staff mode locked to assigned store: auto-syncs stock & roster."
    )
    "ms" -> UiStrings(
        tabRoster = "Jadual",
        tabStock = "Stok",
        tabSettings = "Tetapan",
        prevMonth = "Sblm",
        nextMonth = "Slps",
        selectedDateFmt = "%s · %s",
        shiftFull = "Penuh",
        shiftMorning = "Pagi",
        shiftNight = "Malam",
        shiftOff = "Cuti",
        shiftMc = "MC",
        shiftAl = "AL",
        shiftUl = "UL",
        unassigned = "Belum set",
        weekOverviewTitle = "Jadual Mingguan",
        copyWeekBtn = "Salin",
        makeScheduleImgBtn = "Kongsi PNG",
        modifyScheduleBtn = "Ubah",
        fullDayLabel = "Penuh",
        morningLabel = "Pagi",
        nightLabel = "Malam",
        monthStatsTitle = "Ringkasan %s",
        monthWorkOffFmt = "Kerja %dh · Cuti %dh",
        phonePageTab = "Telefon",
        accPageTab = "Aksesori",
        addPhoneHeader = "Tambah Telefon",
        addAccHeader = "Tambah Aksesori",
        phoneStockHeaderFmt = "Telefon (%d)",
        accStockHeaderFmt = "Aksesori (%d)",
        catAll = "Semua",
        catX = "X",
        catV = "V",
        catY = "Y",
        catIqoo = "iQOO",
        newPhoneModelPlaceholder = "Model",
        newAccModelPlaceholder = "Aksesori",
        newColorPlaceholder = "Warna",
        newItemTypePlaceholder = "Jenis",
        addBtn = "Tambah",
        searchPlaceholder = "Cari...",
        stockLabel = "STOK",
        soldLabel = "TERJUAL",
        returnBtn = "Pulang",
        plusOneBtn = "+1",
        minusOneBtn = "-1",
        installmentTitle = "Peringatan Mesra",
        installmentQuestion = "Adakah pelanggan membayar secara ansuran, Grab atau Atome?",
        installmentYes = "Ya",
        installmentNo = "Tidak",
        deleteBtn = "Padam",
        themeModeTitle = "Tema & Kertas Dinding",
        lightBtn = "Cerah",
        darkBtn = "Hitam Tulen",
        openAdjustBtn = "Pelaras Kaca",
        staffTitle = "Staf (4)",
        saveStaff = "Simpan Staf",
        sheetSyncTitle = "Segerak Google Sheet",
        sheetPlaceholder = "URL Apps Script",
        saveBtn = "Simpan",
        pullCloudBtn = "Segar Semula",
        pullingBtn = "Menyegarkan...",
        pushCloudBtn = "Hantar Sheet",
        checkUpdateBtn = "Semak Kemas Kini",
        releaseNotesBtn = "Nota Versi",
        latestVersionFmt = "Terkini: %s",
        openLinkQrBtn = "QR & Pautan",
        clearCacheBtn = "Bersih Cache",
        resetStockBtn = "Reset Stok",
        confirmBtn = "OK",
        a11yTitle = "Pelaras Kaca & Fon",
        glassOpacityLabel = "Kejernihan Kaca",
        dropletScaleLabel = "Kilauan Tepi",
        fontScaleLabel = "Saiz Fon",
        qrTitle = "QR & Pautan APK",
        apkUrlPlaceholder = "URL APK",
        genQrBtn = "Kod QR",
        directDownloadBtn = "Buka Pautan",
        crashLogTitle = "Log Ralat",
        crashLogEmpty = "Tiada log ralat",
        copyLogBtn = "Salin Log",
        clearLogBtn = "Padam Log",
        autoScheduleLabel = "Jadual Auto",
        offModeVaried = "Cuti Bergilir",
        offModeFixed = "Cuti Tetap",
        scopeDay = "Hari",
        scopeWeek = "Minggu",
        scopeMonth = "Bulan",
        clearLabel = "Padam",
        googleLoginTitle = "Log Masuk Kedai",
        googleLoginDesc = "Staf dikunci ke cawangan & peranan selepas masuk.",
        googleNamePlaceholder = "Nama",
        selectStoreLabel = "Cawangan",
        selectRoleLabel = "Peranan",
        googleSignInBtn = "Masuk",
        switchAccountBtn = "Kedai / Peranan",
        signOutBtn = "Log Keluar",
        deleteAccountBtn = "Padam Akaun",
        staffReadOnlyHint = "Mod staf terkunci ke cawangan: stok & jadual disegerak automatik."
    )
    else -> UiStrings(
        tabRoster = "排班",
        tabStock = "库存",
        tabSettings = "设置",
        prevMonth = "上月",
        nextMonth = "下月",
        selectedDateFmt = "%s · %s",
        shiftFull = "全天",
        shiftMorning = "早班",
        shiftNight = "晚班",
        shiftOff = "休息",
        shiftMc = "MC",
        shiftAl = "AL",
        shiftUl = "UL",
        unassigned = "未排班",
        weekOverviewTitle = "本周排班总览",
        copyWeekBtn = "复制",
        makeScheduleImgBtn = "生成图片",
        modifyScheduleBtn = "修改",
        fullDayLabel = "全天",
        morningLabel = "早班",
        nightLabel = "晚班",
        monthStatsTitle = "%s 月度统计",
        monthWorkOffFmt = "上班 %d天 · 休/假 %d天",
        phonePageTab = "手机页",
        accPageTab = "配件页",
        addPhoneHeader = "新增手机型号",
        addAccHeader = "新增配件",
        phoneStockHeaderFmt = "手机库存 (%d)",
        accStockHeaderFmt = "配件库存 (%d)",
        catAll = "全部",
        catX = "X系列",
        catV = "V系列",
        catY = "Y系列",
        catIqoo = "iQOO",
        newPhoneModelPlaceholder = "型号",
        newAccModelPlaceholder = "配件名称",
        newColorPlaceholder = "颜色",
        newItemTypePlaceholder = "类别",
        addBtn = "新增",
        searchPlaceholder = "搜索型号或颜色...",
        stockLabel = "库存",
        soldLabel = "已售",
        returnBtn = "退货",
        plusOneBtn = "+1",
        minusOneBtn = "-1",
        installmentTitle = "温馨提醒",
        installmentQuestion = "这部手机是否使用分期付款，或 Grab / Atome 付款？",
        installmentYes = "是",
        installmentNo = "不是",
        deleteBtn = "删除",
        themeModeTitle = "主题与壁纸调节",
        lightBtn = "浅色",
        darkBtn = "纯黑",
        openAdjustBtn = "玻璃效果调节",
        staffTitle = "店员名单（4人）",
        saveStaff = "保存店员",
        sheetSyncTitle = "Google Sheet 同步",
        sheetPlaceholder = "Apps Script Web App URL",
        saveBtn = "保存",
        pullCloudBtn = "立即刷新表格",
        pullingBtn = "刷新中...",
        pushCloudBtn = "推送表格",
        checkUpdateBtn = "检查更新",
        releaseNotesBtn = "更新日志",
        latestVersionFmt = "已是最新版本: %s",
        openLinkQrBtn = "链接与二维码",
        clearCacheBtn = "清理缓存",
        resetStockBtn = "重置库存",
        confirmBtn = "确定",
        a11yTitle = "玻璃与字体调节",
        glassOpacityLabel = "玻璃通透度",
        dropletScaleLabel = "玻璃边缘高光",
        fontScaleLabel = "字体大小",
        qrTitle = "APK 下载链接与二维码",
        apkUrlPlaceholder = "APK 下载链接",
        genQrBtn = "生成二维码",
        directDownloadBtn = "浏览器打开",
        crashLogTitle = "崩溃日志",
        crashLogEmpty = "暂无崩溃日志",
        copyLogBtn = "复制日志",
        clearLogBtn = "清空日志",
        autoScheduleLabel = "一键排班",
        offModeVaried = "轮休模式",
        offModeFixed = "固定休息",
        scopeDay = "当日",
        scopeWeek = "本周",
        scopeMonth = "整月",
        clearLabel = "清除",
        googleLoginTitle = "门店与账号登录",
        googleLoginDesc = "每店仅限 1 位店长；员工进入店员空间后锁定门店与身份，不可切换其他门店或店长页。",
        googleNamePlaceholder = "显示名称",
        selectStoreLabel = "选择门店",
        selectRoleLabel = "选择身份",
        googleSignInBtn = "进入系统",
        switchAccountBtn = "切换门店/身份",
        signOutBtn = "Sign Out",
        deleteAccountBtn = "Delete Account",
        staffReadOnlyHint = "店员空间已锁定当前门店与店员身份，自动同步库存与排班。"
    )
}

private data class LiquidPalette(
    val isDark: Boolean,
    val pageBg: Color,
    val glassFill: Color,
    val glassSubFill: Color,
    val glassBorder: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val accentSoft: Color,
    val inputBg: Color,
    val onPhoto: Boolean = false,
    val shine: Float = 1f
)

private fun getLiquidPalette(isDark: Boolean): LiquidPalette = if (isDark) {
    LiquidPalette(
        isDark = true,
        pageBg = Color(0xFF000000),
        glassFill = Color(0xFFFFFFFF),
        glassSubFill = Color(0xFFFFFFFF),
        glassBorder = Color(0xFFFFFFFF),
        text = Color(0xFFFFFFFF),
        muted = Color(0xFF9CA3AF),
        accent = Color(0xFF0A84FF),
        accentSoft = Color(0xFF1C3A5E),
        inputBg = Color(0xFF0E1116)
    )
} else {
    LiquidPalette(
        isDark = false,
        pageBg = Color(0xFFF2F2F7),
        glassFill = Color(0xFFFFFFFF),
        glassSubFill = Color(0xFFFFFFFF),
        glassBorder = Color(0xFF000000),
        text = Color(0xFF111827),
        muted = Color(0xFF6B7280),
        accent = Color(0xFF007AFF),
        accentSoft = Color(0xFFDCEBFF),
        inputBg = Color(0xFFFFFFFF)
    )
}

private fun importCustomBackgroundToAppStorage(context: Context, sourceUri: Uri): String? {
    return try {
        val outFile = File(context.filesDir, "custom_bg_photo.jpg")
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output)
           }
        } ?: return null
        if (outFile.exists() && outFile.length() > 0L) outFile.absolutePath else null
    } catch (_: Exception) {
        null
   }
}

/** 把背景照片缩小后做模糊，玻璃卡片里画它，就是 iOS 那种磨砂效果（所有安卓版本都能用） */
private fun makeFrostBitmap(src: Bitmap, strength: Float): Bitmap {
    val w = (420f - 330f * strength.coerceIn(0f, 1f)).roundToInt()
    val h = (src.height * (w.toFloat() / src.width)).roundToInt().coerceAtLeast(1)
    val small = Bitmap.createScaledBitmap(src, w, h, true)
    var pixels = IntArray(w * h)
    small.getPixels(pixels, 0, w, 0, 0, w, h)
    val radius = 3
    repeat(3) {
        for (horizontal in listOf(true, false)) {
            val out = IntArray(w * h)
            for (y in 0 until h) {
                for (x in 0 until w) {
                    var r = 0
                    var g = 0
                    var b = 0
                    for (d in -radius..radius) {
                        val sx = if (horizontal) (x + d).coerceIn(0, w - 1) else x
                        val sy = if (horizontal) y else (y + d).coerceIn(0, h - 1)
                        val c = pixels[sy * w + sx]
                        r += (c shr 16) and 0xFF
                        g += (c shr 8) and 0xFF
                        b += c and 0xFF
                    }
                    val n = radius * 2 + 1
                    out[y * w + x] = (0xFF shl 24) or ((r / n) shl 16) or ((g / n) shl 8) or (b / n)
                }
            }
            pixels = out
        }
    }
    val blurred = Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    val target = maxOf(360, w)
    return Bitmap.createScaledBitmap(blurred, target, h * target / w, true)
}

/** 照片平均亮度 0..1：亮照片用深字，暗照片用白字 */
private fun photoLuminance(src: Bitmap): Float {
    var sum = 0f
    val steps = 24
    for (ix in 0 until steps) {
        for (iy in 0 until steps) {
            val c = src.getPixel(
                (src.width * (ix + 0.5f) / steps).toInt().coerceIn(0, src.width - 1),
                (src.height * (iy + 0.5f) / steps).toInt().coerceIn(0, src.height - 1)
            )
            sum += (0.299f * ((c shr 16) and 0xFF) + 0.587f * ((c shr 8) and 0xFF) + 0.114f * (c and 0xFF)) / 255f
        }
    }
    return sum / (steps * steps)
}

/** 背景照片在屏幕上的实际位置，玻璃要对齐它 */
private data class FrostInfo(
    val blurred: ImageBitmap,
    val sharp: ImageBitmap,
    val blurAmount: Float,
    val shine: Float,
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float
)

private val LocalFrost = compositionLocalOf<FrostInfo?> { null }

private val LocalTilt = compositionLocalOf<State<Offset>> { mutableStateOf(Offset.Zero) }

/** 手机倾斜方向，-1..1。不需要权限；拿着不动时会慢慢回到中间 */
@Composable
private fun rememberTilt(): State<Offset> {
    val context = LocalContext.current
    val tilt = remember { mutableStateOf(Offset.Zero) }
    DisposableEffect(context) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? android.hardware.SensorManager
        val sensor = manager?.getDefaultSensor(android.hardware.Sensor.TYPE_ACCELEROMETER)
        val listener = object : android.hardware.SensorEventListener {
            private var started = false
            private var baseX = 0f
            private var baseY = 0f
            override fun onSensorChanged(event: android.hardware.SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                if (!started) {
                    started = true
                    baseX = x
                    baseY = y
                }
                baseX += (x - baseX) * 0.01f
                baseY += (y - baseY) * 0.01f
                val targetX = (-(x - baseX) / 3f).coerceIn(-1f, 1f)
                val targetY = ((y - baseY) / 3f).coerceIn(-1f, 1f)
                val old = tilt.value
                val next = Offset(old.x + (targetX - old.x) * 0.15f, old.y + (targetY - old.y) * 0.15f)
                // 变化很小就不重画，省电
                if (abs(next.x - old.x) > 0.004f || abs(next.y - old.y) > 0.004f) tilt.value = next
            }

            override fun onAccuracyChanged(sensor: android.hardware.Sensor?, accuracy: Int) {}
        }
        if (sensor != null) {
            manager.registerListener(listener, sensor, android.hardware.SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { manager?.unregisterListener(listener) }
    }
    return tilt
}

/** 手指按到哪，光晕亮到哪。只观察触摸，不抢点击和滑动 */
private fun Modifier.touchGlow(): Modifier = composed {
    var touch by remember { mutableStateOf(Offset.Zero) }
    var pressed by remember { mutableStateOf(false) }
    val glow = animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = tween(durationMillis = if (pressed) 120 else 550, easing = FastOutSlowInEasing),
        label = "touchGlow"
    )
    this
        .pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                touch = down.position
                pressed = true
                try {
                    do {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        event.changes.firstOrNull()?.let { touch = it.position }
                    } while (event.changes.any { it.pressed })
                } finally {
                    pressed = false
                }
            }
        }
        .drawWithContent {
            drawContent()
            val g = glow.value
            if (g > 0.01f) {
                val radius = (size.maxDimension * 0.25f).coerceIn(60.dp.toPx(), 140.dp.toPx()) * (0.6f + 0.4f * g)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.42f * g), Color(0xFF9AD7FF).copy(alpha = 0.16f * g), Color.Transparent),
                        center = touch,
                        radius = radius
                    ),
                    radius = radius,
                    center = touch
                )
            }
        }
}

/** 玻璃边缘的高光，方向跟着手机倾斜转，带一点点彩色折射 */
private fun Modifier.liquidEdge(cornerDp: Int, shine: Float): Modifier = composed {
    val tilt = LocalTilt.current
    drawWithContent {
        drawContent()
        val fx = shine.coerceIn(0.3f, 1.5f)
        val t = tilt.value
        val width = 1.6.dp.toPx()
        val radius = (cornerDp.dp.toPx().coerceAtMost(size.minDimension / 2f) - width / 2f).coerceAtLeast(0f)
        val from = Offset(size.width * (0.15f + 0.55f * t.x), size.height * (0.0f + 0.55f * t.y))
        val to = Offset(size.width - from.x, size.height - from.y)
        fun edge(brush: Brush, shift: Float, stroke: Float) {
            drawRoundRect(
                brush = brush,
                topLeft = Offset(width / 2f + shift, width / 2f + shift),
                size = Size(size.width - width, size.height - width),
                cornerRadius = CornerRadius(radius, radius),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
            )
        }
        // 彩色散射：一边偏蓝，一边偏粉
        edge(
            Brush.linearGradient(
                colors = listOf(Color(0xFF6FD3FF).copy(alpha = (0.40f * fx).coerceAtMost(0.6f)), Color.Transparent, Color(0xFFFF9AD5).copy(alpha = (0.34f * fx).coerceAtMost(0.5f))),
                start = from,
                end = to
            ),
            1.2.dp.toPx(),
            width * 1.6f
        )
        edge(
            Brush.linearGradient(
                0.00f to Color.White.copy(alpha = (0.55f + 0.45f * fx).coerceAtMost(1f)),
                0.28f to Color.White.copy(alpha = 0.18f),
                0.52f to Color.White.copy(alpha = 0.05f),
                0.76f to Color.White.copy(alpha = 0.18f),
                1.00f to Color.White.copy(alpha = (0.45f + 0.45f * fx).coerceAtMost(0.98f)),
                start = from,
                end = to
            ),
            0f,
            width
        )
    }
}

/** 液态玻璃：中间按设置磨砂（可以完全清透），边缘放大折射，加一道流动反光。要放在 clip 之后 */
private fun Modifier.liquidFrost(cornerDp: Int): Modifier = composed {
    val frost = LocalFrost.current ?: return@composed this
    var position by remember { mutableStateOf(Offset.Zero) }
    val tilt = LocalTilt.current
    val transition = rememberInfiniteTransition(label = "sheen")
    val sweep = transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "sheenSweep"
    )
    val vivid = remember { ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1.6f) }) }
    this
        .onGloballyPositioned { position = it.positionInRoot() }
        .drawBehind {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val lean = tilt.value
            fun photo(image: ImageBitmap, lens: Float, shift: Offset = Offset.Zero) {
                drawImage(
                    image = image,
                    dstOffset = IntOffset(
                        (cx + (frost.left - position.x - cx) * lens + shift.x).roundToInt(),
                        (cy + (frost.top - position.y - cy) * lens + shift.y).roundToInt()
                    ),
                    dstSize = IntSize((frost.width * lens).roundToInt(), (frost.height * lens).roundToInt()),
                    colorFilter = vivid
                )
            }
            val clear = frost.blurAmount < 0.04f
            if (!clear) photo(frost.blurred, 1f + 0.05f * frost.shine)

            // 边缘一圈放大得更多，像 iOS 玻璃边缘把后面的画面弯进来
            val edge = 14.dp.toPx()
            if (size.minDimension > edge * 3f) {
                val radius = cornerDp.dp.toPx().coerceAtMost(size.minDimension / 2f)
                val inner = (radius - edge).coerceAtLeast(0f)
                val ring = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(radius, radius)))
                    addRoundRect(RoundRect(edge, edge, size.width - edge, size.height - edge, CornerRadius(inner, inner)))
                }
                clipPath(ring) {
                    photo(
                        if (clear) frost.sharp else frost.blurred,
                        1f + 0.30f * frost.shine,
                        Offset(lean.x, lean.y) * (16.dp.toPx() * frost.shine)
                    )
                }
            }

            if (frost.shine > 0.35f) {
                // 柔光团：跟着倾斜走，静止时也慢慢漂
                val glowCenter = Offset(
                    size.width * (0.5f + 0.55f * lean.x + 0.25f * kotlin.math.sin(sweep.value)),
                    size.height * (0.12f + 0.45f * lean.y + 0.10f * kotlin.math.cos(sweep.value))
                )
                val glowRadius = size.width * 0.65f
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = (0.17f * frost.shine).coerceAtMost(0.26f)), Color.Transparent),
                        center = glowCenter,
                        radius = glowRadius
                    )
                )
            }
        }
}

private fun loadCustomBackgroundBitmap(path: String?): Bitmap? {
    if (path.isNullOrBlank()) return null
    return try {
        val f = File(path)
        if (!f.exists()) return null
        BitmapFactory.decodeFile(f.absolutePath)
    } catch (_: Exception) {
        null
   }
}

private data class StoreStockItem(
    val id: String,
    val model: String,
    val color: String,
    val category: String,
    val stock: Int,
    val sold: Int,
    val itemType: String = "PHONE"
)

// 一次库存操作"加了/减了多少"。云端按这个在表格现有数字上加减，不会用手机旧数字覆盖表格。
private data class StockChange(
    val model: String,
    val color: String,
    val stockDelta: Int,
    val soldDelta: Int
)

private fun buildStockDedupKey(category: String, model: String, color: String, isAccessory: Boolean): String {
    val group = if (isAccessory) "ACC" else "PHONE"
    val m = model.trim().lowercase(Locale.ROOT)
    val c = color.trim().ifEmpty { "Standard" }.lowercase(Locale.ROOT)
    val cat = if (isAccessory) "accessory" else normalizePhoneCategory(category, model).lowercase(Locale.ROOT)
    return "$group|$cat|$m|$c"
}

private data class RemoteUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val notes: String
)

private data class DayRosterSummary(
    val dateStr: String,
    val shortDay: String,
    val shortDate: String,
    val fullDay: List<String>,
    val morning: List<String>,
    val night: List<String>,
    val offDay: List<String>
)

private fun isAccessoryItem(category: String, model: String, itemType: String = ""): Boolean {
    val c = category.trim().lowercase(Locale.ROOT)
    val m = model.trim().lowercase(Locale.ROOT)
    val t = itemType.trim().lowercase(Locale.ROOT)
    if (c in setOf("accessory", "accessories", "acc", "ass", "配件", "daily sales-acc", "sales-acc")) return true
    if (t in setOf("accessory", "accessories", "acc", "earphone", "charger", "cable", "case", "powerbank", "watch", "配件")) return true
    return Regex("""\b(tws|buds|earbud|earphone|headset|watch|band|charger|adapter|cable|powerbank|case|cover|film|glass|acc)\b|耳机|充电器|数据线|保护壳|钢化膜|手表|配件""")
        .containsMatchIn(m)
}

private fun normalizePhoneCategory(category: String, model: String): String {
    val c = category.trim().uppercase(Locale.ROOT)
    val m = model.trim().uppercase(Locale.ROOT)
    if (c == "X" || c == "V" || c == "Y" || c == "IQOO") return if (c == "IQOO") "iQOO" else c
    return when {
        m.contains("IQOO") -> "iQOO"
        m.startsWith("X") -> "X"
        m.startsWith("Y") -> "Y"
        else -> "V"
   }
}

private fun defaultPhoneStocks(): List<StoreStockItem> = listOf(
    StoreStockItem("p1", "Vivo V40 Pro", "Titanium Grey", "V", 6, 2, "PHONE"),
    StoreStockItem("p2", "Vivo V40", "Lotus Purple", "V", 8, 3, "PHONE"),
    StoreStockItem("p3", "Vivo Y28", "Agate Green", "Y", 10, 4, "PHONE"),
    StoreStockItem("p4", "Vivo X100 Pro", "Asteroid Black", "X", 4, 1, "PHONE"),
    StoreStockItem("p5", "iQOO 12", "Legend White", "iQOO", 5, 2, "PHONE")
)

private fun defaultAccessoryStocks(): List<StoreStockItem> = listOf(
    StoreStockItem("a1", "Vivo TWS 3e", "White", "Accessory", 9, 3, "EARPHONE"),
    StoreStockItem("a2", "Vivo 80W FlashCharge", "White", "Accessory", 12, 5, "CHARGER"),
    StoreStockItem("a3", "Vivo V40 Case", "Clear", "Accessory", 15, 6, "CASE")
)

private fun saveStocksJson(items: List<StoreStockItem>): String {
    val arr = JSONArray()
    items.forEach { item ->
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

private fun loadStockList(
    raw: String?,
    forceAccessory: Boolean,
    fallback: () -> List<StoreStockItem>
): List<StoreStockItem> {
    if (raw.isNullOrBlank()) return fallback()
    return try {
        val arr = JSONArray(raw)
        val result = mutableListOf<StoreStockItem>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val model = obj.optString("model").trim()
            if (model.isEmpty()) continue
            val color = obj.optString("color").trim().ifEmpty { "Standard" }
            val rawCat = obj.optString("category").trim()
            val itemType = obj.optString("itemType").trim()
            val isAcc = forceAccessory || isAccessoryItem(rawCat, model, itemType)
            val cat = if (isAcc) "Accessory" else normalizePhoneCategory(rawCat, model)
            result.add(
                StoreStockItem(
                    id = obj.optString("id").ifBlank { "${if (isAcc) "a" else "p"}_${i}_$model" },
                    model = model,
                    color = color,
                    category = cat,
                    stock = obj.optInt("stock", 0).coerceAtLeast(0),
                    sold = obj.optInt("sold", 0).coerceAtLeast(0),
                    itemType = itemType.ifBlank { if (isAcc) "ACCESSORY" else "PHONE" }
                )
            )
       }
        if (result.isEmpty()) fallback() else result
    } catch (_: Exception) {
        fallback()
   }
}

private fun sanitizeApkUrl(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return DEFAULT_APK_URL
    if (trimmed.startsWith("https://") || trimmed.startsWith("http://")) return trimmed
    return DEFAULT_APK_URL
}

private fun shiftBadgeStyle(code: String): Triple<Color, Color, String> = when (code) {
    "full day", "FULL", "全天", "早晚" -> Triple(Color(0x330A84FF), Color(0xFF70B5FF), "FULL")
    "早班", "M", "Morning" -> Triple(Color(0x3310B981), Color(0xFF6EE7B7), "M")
    "晚班", "N", "Night" -> Triple(Color(0x338B5CF6), Color(0xFFC4B5FD), "N")
    "offday", "OFF", "休息" -> Triple(Color(0x33EF4444), Color(0xFFFCA5A5), "OFF")
    "MC" -> Triple(Color(0x33F59E0B), Color(0xFFFCD34D), "MC")
    "AL" -> Triple(Color(0x3306B6D4), Color(0xFF67E8F9), "AL")
    "UL" -> Triple(Color(0x33EC4899), Color(0xFFF9A8D4), "UL")
    else -> Triple(Color.Transparent, Color.Transparent, "")
}

private fun buildWeekRosterSummaries(
    selectedDate: LocalDate,
    staffNames: Map<Int, String>,
    shifts: Map<String, String>
): List<DayRosterSummary> {
    val monday = selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val shortFormatter = DateTimeFormatter.ofPattern("MM/dd")
    return (0..6).map { offset ->
        val d = monday.plusDays(offset.toLong())
        val full = mutableListOf<String>()
        val morning = mutableListOf<String>()
        val night = mutableListOf<String>()
        val off = mutableListOf<String>()
        for (i in 0..3) {
            val sName = staffNames[i]?.trim().takeUnless { it.isNullOrEmpty() } ?: "Staff ${i + 1}"
            val rawCode = (shifts["${i}_$d"] ?: "").trim()
            when (rawCode.lowercase(Locale.ROOT)) {
                "full day", "full", "全天", "早晚" -> full.add(sName)
                "早班", "m", "morning" -> morning.add(sName)
                "晚班", "n", "night" -> night.add(sName)
                "offday", "off", "休息", "mc", "al", "ul", "annual leave", "unpaid leave" -> off.add(sName)
           }
       }
        DayRosterSummary(
            dateStr = d.toString(),
            shortDay = WEEK_SHORT_NAMES[offset],
            shortDate = d.format(shortFormatter),
            fullDay = full,
            morning = morning,
            night = night,
            offDay = off
        )
   }
}

private fun fetchRemoteUpdate(onResult: (RemoteUpdateInfo?, String?) -> Unit) {
    Thread {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL("$VERSION_JSON_URL?t=${System.currentTimeMillis()}").openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                requestMethod = "GET"
           }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() } }.orEmpty()
            if (code !in 200..299) {
                Handler(Looper.getMainLooper()).post { onResult(null, "HTTP $code") }
                return@Thread
           }
            val obj = JSONObject(text)
            val info = RemoteUpdateInfo(
                versionCode = obj.optInt("versionCode", LOCAL_VERSION_CODE),
                versionName = obj.optString("versionName", LOCAL_VERSION_NAME),
                apkUrl = obj.optString("apkUrl", DEFAULT_APK_URL),
                notes = obj.optString("notes", HISTORICAL_CHANGELOG.trim())
            )
            Handler(Looper.getMainLooper()).post { onResult(info, null) }
        } catch (e: Exception) {
            Handler(Looper.getMainLooper()).post { onResult(null, e.message ?: "Network error") }
        } finally {
            try {
                conn?.disconnect()
            } catch (_: Exception) {
           }
       }
    }.start()
}
fun startInAppSilentDownload(
    context: Context,
    apkUrl: String,
    onProgress: (Int) -> Unit,
    onDone: (Boolean, String?) -> Unit
) {
    Thread {
        try {
            val updateDir = File(context.cacheDir, "updates").apply {
                if (exists()) {
                    listFiles()?.forEach { it.deleteRecursively() }
                } else {
                    mkdirs()
               }
           }
            val apkFile = File(updateDir, "vivo_update_latest.apk")

            val conn = (URL("${sanitizeApkUrl(apkUrl)}?t=${System.currentTimeMillis()}").openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 25000
                instanceFollowRedirects = true
           }
            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                Handler(Looper.getMainLooper()).post { onDone(false, "HTTP $code") }
                return@Thread
           }

            val totalBytes = conn.contentLengthLong
            var downloaded = 0L
            BufferedInputStream(conn.inputStream).use { input ->
                FileOutputStream(apkFile).use { output ->
                    val buf = ByteArray(8192)
                    while (true) {
                        val bytesRead = input.read(buf)
                        if (bytesRead <= 0) break
                        output.write(buf, 0, bytesRead)
                        downloaded += bytesRead
                        if (totalBytes > 0L) {
                            val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            Handler(Looper.getMainLooper()).post { onProgress(pct) }
                        } else {
                            val approxPct = ((downloaded / (1024L * 1024L)).coerceAtMost(15L) * 6).toInt().coerceIn(1, 95)
                            Handler(Looper.getMainLooper()).post { onProgress(approxPct) }
                       }
                   }
                    output.flush()
               }
           }
            conn.disconnect()

            if (!apkFile.exists() || apkFile.length() < 1024L * 100L) {
                Handler(Looper.getMainLooper()).post {
                    onDone(false, "下载的安装包不完整")
               }
                return@Thread
           }

            Handler(Looper.getMainLooper()).post {
                onProgress(100)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
                    onDone(false, "NEED_PERMISSION")
                    val permIntent = Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:${context.packageName}")
                    ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    context.startActivity(permIntent)
                    return@post
               }

                val contentUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    apkFile
                )
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(contentUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
               }
                context.startActivity(installIntent)
                onDone(true, null)
           }
        } catch (e: Exception) {
            Handler(Looper.getMainLooper()).post {
                onDone(false, e.message ?: "Update failed")
           }
       }
    }.start()
}

private const val GOOGLE_AUTH_TAG = "VivoGoogleAuth"

private suspend fun launchRealGoogleSignIn(context: Context): Result<Triple<String, String, String>> {
    val credentialManager = CredentialManager.create(context)

    fun buildGoogleIdRequest(): GetCredentialRequest {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(WEB_CLIENT_ID)
            .setAutoSelectEnabled(false)
            .build()

        return GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
   }

    fun buildSignInWithGoogleRequest(): GetCredentialRequest {
        val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(WEB_CLIENT_ID).build()
        return GetCredentialRequest.Builder()
            .addCredentialOption(signInWithGoogleOption)
            .build()
   }

    val result = try {
        credentialManager.getCredential(request = buildGoogleIdRequest(), context = context)
    } catch (e: Exception) {
        val errText = e.message ?: e.toString()
        android.util.Log.w(
            GOOGLE_AUTH_TAG,
            "GetGoogleIdOption failed (${e.javaClass.simpleName}): $errText, retrying SignInWithGoogle"
        )
        delay(250L)
        try {
            credentialManager.getCredential(request = buildSignInWithGoogleRequest(), context = context)
        } catch (fallbackEx: Exception) {
            val fallbackText = fallbackEx.message ?: fallbackEx.toString()
            android.util.Log.e(
                GOOGLE_AUTH_TAG,
                "GetSignInWithGoogleOption failed (${fallbackEx.javaClass.simpleName}): $fallbackText"
            )
            return Result.failure(Exception("$errText | Fallback: $fallbackText", fallbackEx))
       }
   }

    val credential = result.credential
    return if (credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
        try {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val email = googleIdTokenCredential.id
            val displayName = googleIdTokenCredential.displayName ?: email.substringBefore("@")
            val photoUrl = googleIdTokenCredential.profilePictureUri?.toString().orEmpty()
            Result.success(Triple(email, displayName, photoUrl))
        } catch (e: Exception) {
            Result.failure(Exception("Parse failed: ${e.message ?: e.toString()}", e))
       }
    } else {
        Result.failure(Exception("Unsupported credential type"))
   }
}

private suspend fun clearGoogleCredentialState(context: Context) {
    try {
        val credentialManager = CredentialManager.create(context)
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
    } catch (e: Exception) {
        android.util.Log.w(GOOGLE_AUTH_TAG, "clearCredentialState warning: ${e.message}")
   }
}

private fun fetchQrBitmap(targetUrl: String, onResult: (Bitmap?) -> Unit) {
    Thread {
        try {
            val encoded = URLEncoder.encode(sanitizeApkUrl(targetUrl), "UTF-8")
            val qrApi = "https://api.qrserver.com/v1/create-qr-code/?size=300x300&data=$encoded"
            val conn = (URL(qrApi).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6000
                readTimeout = 6000
           }
            val bmp = conn.inputStream.use { BitmapFactory.decodeStream(it) }
            conn.disconnect()
            Handler(Looper.getMainLooper()).post { onResult(bmp) }
        } catch (_: Exception) {
            Handler(Looper.getMainLooper()).post { onResult(null) }
       }
    }.start()
}

private fun syncManagerLockRemote(
    rawUrl: String,
    store: StoreBranch,
    email: String,
    action: String,
    onResult: (locked: Boolean, managerEmail: String, allowed: Boolean, message: String) -> Unit
) {
    Thread {
        var conn: HttpURLConnection? = null
        try {
            val cleanUrl = rawUrl.trim().ifBlank { DEFAULT_SCRIPT_URL }
            val sep = if (cleanUrl.contains("?")) "&" else "?"
            val fullUrl = "$cleanUrl${sep}action=$action" +
                "&storeId=${URLEncoder.encode(store.id, "UTF-8")}" +
                "&storeName=${URLEncoder.encode(store.displayName, "UTF-8")}" +
                "&email=${URLEncoder.encode(email.trim().lowercase(Locale.ROOT), "UTF-8")}" +
                "&t=${System.currentTimeMillis()}"
            conn = (URL(fullUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 15_000
                instanceFollowRedirects = true
           }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() } }.orEmpty()
            if (code !in 200..299) {
                Handler(Looper.getMainLooper()).post { onResult(false, "", true, "HTTP $code") }
                return@Thread
           }
            val trimmed = text.trim()
            if (!trimmed.startsWith("{")) {
                Handler(Looper.getMainLooper()).post { onResult(false, "", true, "") }
                return@Thread
           }
            val obj = JSONObject(trimmed)
            val locked = obj.optBoolean("locked", false)
            val mgrEmail = obj.optString("managerEmail", "").trim()
            val allowed = obj.optBoolean("allowed", true)
            val msg = obj.optString("message", "")
            Handler(Looper.getMainLooper()).post { onResult(locked, mgrEmail, allowed, msg) }
        } catch (e: Exception) {
            Handler(Looper.getMainLooper()).post { onResult(false, "", true, e.message ?: "") }
        } finally {
            try {
                conn?.disconnect()
            } catch (_: Exception) {
           }
       }
    }.start()
}
private fun pushGoogleSheetData(
    rawUrl: String,
    store: StoreBranch,
    phones: List<StoreStockItem>,
    accessories: List<StoreStockItem>,
    shiftsMap: Map<String, String>,
    staffNamesMap: Map<Int, String>,
    changes: List<StockChange>,
    onResult: (Boolean, String) -> Unit
) {
    Thread {
        try {
            val cleanUrl = rawUrl.trim().ifBlank { DEFAULT_SCRIPT_URL }
            val payload = JSONObject().apply {
                put("action", "push")
                put("storeId", store.id)
                put("storeName", store.displayName)
                put("clientTs", System.currentTimeMillis())
                val arr = JSONArray()
                phones.forEach { p ->
                    arr.put(
                        JSONObject().apply {
                            put("id", p.id)
                            put("storeId", store.id)
                            put("sheet", "Daily Sales-Phone")
                            put("category", normalizePhoneCategory(p.category, p.model))
                            put("model", p.model)
                            put("color", p.color)
                            put("stock", p.stock)
                            put("sold", p.sold)
                            put("itemType", "PHONE")
                       }
                    )
               }
                accessories.forEach { a ->
                    arr.put(
                        JSONObject().apply {
                            put("id", a.id)
                            put("storeId", store.id)
                            put("sheet", "Daily Sales-ACC")
                            put("category", "Accessory")
                            put("model", a.model)
                            put("color", a.color)
                            put("stock", a.stock)
                            put("sold", a.sold)
                            put("itemType", a.itemType.ifBlank { "ACCESSORY" })
                       }
                    )
               }
                put("stocks", arr)
                val changeArr = JSONArray()
                changes.forEach { c ->
                    changeArr.put(
                        JSONObject().apply {
                            put("model", c.model)
                            put("color", c.color)
                            put("stockDelta", c.stockDelta)
                            put("soldDelta", c.soldDelta)
                       }
                    )
               }
                put("changes", changeArr)
                put("shifts", JSONObject(shiftsMap))
                val namesArr = JSONArray()
                for (i in 0..3) {
                    namesArr.put(staffNamesMap[i] ?: "Staff ${i + 1}")
               }
                put("staffNames", namesArr)
           }

      val conn = (URL(cleanUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 30_000
                doOutput = true
                instanceFollowRedirects = true
                setRequestProperty("Content-Type", "text/plain; charset=utf-8")
           }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
           }
            val code = conn.responseCode
            val respText = BufferedReader(InputStreamReader(if (code in 200..299) conn.inputStream else conn.errorStream)).use { it.readText() }
            conn.disconnect()
            var ok = code in 200..299
            var rosterSynced = false
            var shiftsCount = 0
            if (ok && respText.trim().startsWith("{")) {
                val respJson = JSONObject(respText.trim())
                if (respJson.has("ok") && !respJson.optBoolean("ok", true)) {
                    ok = false
               }
                rosterSynced = respJson.optBoolean("rosterSynced", false)
                shiftsCount = respJson.optInt("shiftsKeysCount", shiftsMap.size)
           }
            Handler(Looper.getMainLooper()).post {
                if (ok) onResult(true, "Synced (${store.shortTag}) · S:$rosterSynced ($shiftsCount)")
                else onResult(false, "HTTP $code")
           }
        } catch (e: Exception) {
            Handler(Looper.getMainLooper()).post { onResult(false, e.message ?: "Push failed") }
       }
    }.start()
}

private fun deleteGoogleSheetItem(
    rawUrl: String,
    store: StoreBranch,
    item: StoreStockItem,
    isAccessory: Boolean,
    onResult: (Boolean, String) -> Unit
) {
    Thread {
        try {
            val cleanUrl = rawUrl.trim().ifBlank { DEFAULT_SCRIPT_URL }
            val payload = JSONObject().apply {
                put("action", "delete")
                put("storeId", store.id)
                put("storeName", store.displayName)
                put("sheet", if (isAccessory) "Daily Sales-ACC" else "Daily Sales-Phone")
                put("category", if (isAccessory) "Accessory" else normalizePhoneCategory(item.category, item.model))
                put("model", item.model)
                put("color", item.color)
           }
            val conn = (URL(cleanUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 8000
                doOutput = true
                instanceFollowRedirects = true
                setRequestProperty("Content-Type", "text/plain; charset=utf-8")
           }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
           }
            val code = conn.responseCode
            conn.disconnect()
            Handler(Looper.getMainLooper()).post {
                if (code in 200..299) onResult(true, "Deleted")
                else onResult(false, "HTTP $code")
           }
        } catch (e: Exception) {
            Handler(Looper.getMainLooper()).post { onResult(false, e.message ?: "Delete failed") }
       }
    }.start()
}

private fun parseStockArrayIntoLists(
    list: JSONArray?,
    forceAccHint: Boolean,
    phones: MutableList<StoreStockItem>,
    accs: MutableList<StoreStockItem>,
    idPrefix: String
) {
    list ?: return
    for (i in 0 until list.length()) {
        val obj = list.optJSONObject(i) ?: continue
        val model = obj.optString("model")
            .ifBlank { obj.optString("Model") }
            .ifBlank { obj.optString("name") }
            .ifBlank { obj.optString("Name") }
            .trim()
        if (model.isEmpty()) continue
        val color = obj.optString("color")
            .ifBlank { obj.optString("Color") }
            .trim()
            .ifEmpty { "Standard" }
        val rawCat = obj.optString("category")
            .ifBlank { obj.optString("Category") }
            .ifBlank { obj.optString("sheet") }
            .ifBlank { obj.optString("Sheet") }
            .trim()
        val itemType = obj.optString("itemType")
            .ifBlank { obj.optString("type") }
            .ifBlank { obj.optString("Type") }
            .trim()
        val stock = obj.optInt("stock", obj.optInt("Stock", obj.optInt("qty", 0))).coerceAtLeast(0)
        val sold = obj.optInt("sold", obj.optInt("Sold", 0)).coerceAtLeast(0)
        val isAcc = forceAccHint || isAccessoryItem(rawCat, model, itemType)
        val row = StoreStockItem(
            id = "${idPrefix}_${i}_${model}_${color}",
            model = model,
            color = color,
            category = if (isAcc) "Accessory" else normalizePhoneCategory(rawCat, model),
            stock = stock,
            sold = sold,
            itemType = itemType.ifBlank { if (isAcc) "ACCESSORY" else "PHONE" }
        )
        if (isAcc) accs.add(row) else phones.add(row)
   }
}

private fun pullGoogleSheetData(
    rawUrl: String,
    storeId: String,
    onResult: (List<StoreStockItem>?, List<StoreStockItem>?, Map<String, String>?, Map<Int, String>?, String?) -> Unit
) {
    Thread {
        try {
            val cleanUrl = rawUrl.trim().ifBlank { DEFAULT_SCRIPT_URL }
            val sep = if (cleanUrl.contains("?")) "&" else "?"
            val fullUrl = "$cleanUrl${sep}action=pull&storeId=${URLEncoder.encode(storeId, "UTF-8")}&t=${System.currentTimeMillis()}"
            val conn = (URL(fullUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 15_000
                instanceFollowRedirects = true
           }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() } }.orEmpty()
            conn.disconnect()
            if (code !in 200..299) {
                Handler(Looper.getMainLooper()).post { onResult(null, null, null, null, "HTTP $code") }
                return@Thread
           }

            val phones = mutableListOf<StoreStockItem>()
            val accs = mutableListOf<StoreStockItem>()
            val shiftsMap = mutableMapOf<String, String>()
            val namesMap = mutableMapOf<Int, String>()

            val trimmed = body.trim()
            when {
                trimmed.startsWith("[") -> {
                    parseStockArrayIntoLists(JSONArray(trimmed), false, phones, accs, "s")
               }
                trimmed.startsWith("{") -> {
                    val root = JSONObject(trimmed)
                    if (root.has("ok") && !root.optBoolean("ok", true)) {
                        val errMsg = root.optString("error").ifBlank { "Backend returned ok=false" }
                        Handler(Looper.getMainLooper()).post { onResult(null, null, null, null, errMsg) }
                        return@Thread
                   }

                    val mainArr = root.optJSONArray("stocks")
                        ?: root.optJSONArray("data")
                        ?: root.optJSONArray("items")
                    parseStockArrayIntoLists(mainArr, false, phones, accs, "s")

                    val accArr = root.optJSONArray("accessories")
                        ?: root.optJSONArray("accessory")
                        ?: root.optJSONArray("acc")
                        ?: root.optJSONArray("accStocks")
                    parseStockArrayIntoLists(accArr, true, phones, accs, "acc")

                    val phoneArr = root.optJSONArray("phones") ?: root.optJSONArray("phoneStocks")
                    if (phoneArr != null && phones.isEmpty()) {
                        parseStockArrayIntoLists(phoneArr, false, phones, accs, "ph")
                   }

                    val shiftsObj = root.optJSONObject("shifts")
                        ?: root.optJSONObject("roster")
                        ?: root.optJSONObject("schedules")
                    shiftsObj?.let { sh ->
                        val keys = sh.keys()
                        while (keys.hasNext()) {
                            val rawKey = keys.next()
                            val k = rawKey.trim()
                            val v = sh.optString(rawKey).trim()
                            if (k.isNotEmpty() && v.isNotEmpty()) shiftsMap[k] = v
                       }
                   }
                    val staffArr = root.optJSONArray("staffNames")
                        ?: root.optJSONArray("staff")
                        ?: root.optJSONArray("staff_names")
                    if (staffArr != null) {
                        for (i in 0 until minOf(4, staffArr.length())) {
                            val v = staffArr.optString(i).trim()
                            if (v.isNotEmpty()) namesMap[i] = v
                       }
                    } else {
                        val staffObj = root.optJSONObject("staffNames")
                            ?: root.optJSONObject("staff")
                            ?: root.optJSONObject("staff_names")
                        staffObj?.let { obj ->
                            for (i in 0..3) {
                                val v = obj.optString("$i").trim().ifEmpty { obj.optString("staff_$i").trim() }
                                if (v.isNotEmpty()) namesMap[i] = v
                           }
                       }
                   }
               }
           }
            Handler(Looper.getMainLooper()).post {
                onResult(phones, accs, shiftsMap.ifEmpty { null }, namesMap.ifEmpty { null }, null)
           }
        } catch (e: Exception) {
            Handler(Looper.getMainLooper()).post {
                onResult(null, null, null, null, e.message ?: "Pull failed")
           }
       }
    }.start()
}
// ====================== 拍单识别（贴膜 SCREENPCT） ======================
private val FILM_PRICES = listOf(59, 79, 99)

// PARSER-BEGIN
private data class OcrWord(val text: String, val left: Float, val cx: Float, val cy: Float)

private data class OcrLine(
    val text: String,
    val left: Float,
    val cx: Float,
    val cy: Float,
    val height: Float,
    val slope: Float,
    val right: Float
)

private data class ReceiptItem(val desc: String, val qty: Int)

// prices 里的 0 = 找到了膜，但价钱读不清，要手动选
private data class ReceiptScan(
    val invoiceNo: String,
    val date: String,
    val prices: List<Int>,
    val items: List<ReceiptItem> = emptyList()
)

private fun isFilmText(text: String): Boolean {
    val key = text.uppercase().filter { it.isLetterOrDigit() }
    return key.contains("ROCKSPACE") && key.contains("HD") ||
        key.contains("SELFHEALING") || key.contains("180CNMX")
}

private val MONEY_REGEX = Regex("""^-?\d{1,3}(,?\d{3})*\.\d{2}$""")

private fun wordsOnRow(line: OcrLine, words: List<OcrWord>): List<OcrWord> =
    words.filter { w ->
        w.left > line.right &&
            kotlin.math.abs(w.cy - (line.cy + line.slope * (w.cx - line.cx))) <= line.height * 0.65f
    }.sortedBy { it.cx }

// 货品行 = 右边有至少两个金额（U/Price、Amount）。付款那几行只有一个，礼物行没有
private fun parseItems(lines: List<OcrLine>, words: List<OcrWord>): List<ReceiptItem> {
    fun moneyCount(l: OcrLine) = wordsOnRow(l, words).count { MONEY_REGEX.matches(it.text.replace(" ", "")) }
    val used = mutableSetOf<OcrWord>()
    val items = mutableListOf<ReceiptItem>()
    lines.sortedWith(compareBy<OcrLine> { it.cy }.thenBy { it.left }).forEach { line ->
        if (line.text.count { it.isLetter() } < 6) return@forEach
        val upper = line.text.uppercase()
        if (listOf("TOTAL", "ROUNDING", "CHANGE", "PAYMENT", "DESCRIPTION").any { upper.contains(it) }) return@forEach
        val row = wordsOnRow(line, words).filter { it !in used }
        val money = row.filter { MONEY_REGEX.matches(it.text.replace(" ", "")) }
        if (money.size < 2) return@forEach
        used.addAll(money)

        // 第二行文字（名字太长换行）
        val next = lines.filter {
            it.cy > line.cy + line.height * 0.6f && it.cy <= line.cy + line.height * 1.8f &&
                kotlin.math.abs(it.left - line.left) <= line.height * 2f &&
                it.text.count { c -> c.isLetter() } >= 3 &&
                !it.text.uppercase().startsWith("FREE") &&
                moneyCount(it) == 0
        }.minByOrNull { it.cy }
        val desc = if (next == null) line.text else "${line.text} ${next.text}"
        if (isFilmText(desc)) return@forEach

        val qty = row.firstOrNull { it.text.matches(Regex("""^\d{1,2}$""")) && it.cx < money.first().cx }
            ?.text?.toInt()?.coerceAtLeast(1) ?: 1
        items.add(ReceiptItem(desc.replace(Regex("""^\s*\d{1,2}\.\s*"""), "").trim(), qty))
   }
    // 金额没读到（照片歪、被切掉）时，只要有 S/PHONE 字样也列出来
    val phoneLine = Regex("""PH[O0]NE|V[I1L]V[O0].*\(?\d{1,2}\s*\+\s*\d{3}""")
lines.sortedBy { it.cy }.forEach { line ->
    val upper = line.text.uppercase()
    if (!phoneLine.containsMatchIn(upper)) return@forEach
    if (upper.contains("EARPHONE") || upper.contains("HEADPHONE")) return@forEach
    val text = line.text.replace(Regex("""^\s*\d{1,2}\.\s*"""), "").trim()
    if (items.none { it.desc.contains(text) }) items.add(ReceiptItem(text, 1))
}
    // 颜色常被单独读成一段：把同一行右边的颜色补回名字后面
    return items.map { item ->
        val line = lines.firstOrNull { l ->
            item.desc.startsWith(l.text.replace(Regex("""^\s*\d{1,2}\.\s*"""), "").trim()) &&
                l.text.count { it.isLetter() } >= 6
        } ?: return@map item
        val have = item.desc.uppercase()
        val colors = wordsOnRow(line, words)
            .map { it.text.uppercase().filter { c -> c.isLetter() } }
            .filter { (it in COLOR_WORDS || it == "GRAY") && !have.contains(it) }
        if (colors.isEmpty()) item else item.copy(desc = "${item.desc} ${colors.joinToString(" ")}")
   }
}

private val COLOR_WORDS = setOf(
    "BLACK", "WHITE", "BLUE", "PURPLE", "SILVER", "PINK", "GREEN", "GREY", "GOLD", "ORANGE", "BROWN"
)

private fun phoneKey(text: String): String =
    text.uppercase()
        .replace("GRAY", "GREY")
        .replace("S/PHONE", " ")
        .replace("SMARTPHONE", " ")
        .replace(Regex("""\bCS\b"""), " ")
        .replace("VIVO", " ")
        .replace(Regex("""\b[45]G\b"""), " ")
        // 拍屏幕时 (8+256) 常被读成 (8256) 或 (8t256)，所以两边都不比加号
        .replace(Regex("""(?<=\d)T(?=\d)"""), "")
        .filter { it.isLetterOrDigit() }

private fun nameTokens(text: String): Set<String> =
    text.uppercase()
        .replace("GRAY", "GREY")
        .split(Regex("""[^A-Z0-9.]+"""))
        .map { it.trim('.') }
        .filter { it.isNotEmpty() && it != "CS" && it != "VIVO" }
        .toSet()

// 认不准（没有或不止一个）就回 null，让人手动选
private fun matchPhone(desc: String, phones: List<StoreStockItem>): StoreStockItem? {
    val key = phoneKey(desc)
    val hits = phones.filter {
        val model = phoneKey(it.model)
        val color = phoneKey(it.color)
        model.isNotEmpty() && color.isNotEmpty() && key.contains(model) && key.contains(color)
   }
    val longest = hits.maxOfOrNull { phoneKey(it.model).length } ?: return null
    return hits.filter { phoneKey(it.model).length == longest }.singleOrNull()
}

private fun matchAccessory(desc: String, accessories: List<StoreStockItem>): StoreStockItem? {
    val tokens = nameTokens(desc)
    val descColors = tokens.intersect(COLOR_WORDS)
    val hits = accessories.filter {
        val model = nameTokens(it.model)
        val colors = nameTokens(it.color).intersect(COLOR_WORDS)
        model.isNotEmpty() && tokens.containsAll(model) &&
            (colors.isEmpty() || descColors.isEmpty() || colors.any { c -> c in descColors })
   }
    val most = hits.maxOfOrNull { nameTokens(it.model).size } ?: return null
    return hits.filter { nameTokens(it.model).size == most }.singleOrNull()
}

private fun splitFilmAmount(amount: Int): List<Int> {
    if (amount in FILM_PRICES) return listOf(amount)
    // 同一行 Qty 2 或 3
    for (qty in 2..3) {
        for (p in FILM_PRICES) if (p * qty == amount) return List(qty) { p }
   }
    return listOf(0)
}

private fun parseReceipt(fullText: String, lines: List<OcrLine>, words: List<OcrWord>): ReceiptScan {
    val invoice = Regex("""\b([A-Z]{1,3}C[S5])\s*[-–—]\s*([0-9OIl]{4})\s*[-–—]\s*([0-9OIl]{4})""")
        .find(fullText)
        ?.let { m ->
            fun digits(v: String) = v.replace('O', '0').replace('I', '1').replace('l', '1')
            "${m.groupValues[1].replace('5', 'S')}-${digits(m.groupValues[2])}-${digits(m.groupValues[3])}"
        }.orEmpty()

    val date = Regex("""\b(\d{2})/(\d{2})/(20\d{2})\b""").find(fullText)?.value.orEmpty()

    val money = Regex("""^-?\d{1,3}(,?\d{3})*\.\d{2}$""")
    val prices = mutableListOf<Int>()
    var filmSeen = false
    val used = mutableSetOf<OcrWord>()

    lines.sortedBy { it.cy }.forEach { line ->
        val key = line.text.uppercase().filter { it.isLetterOrDigit() }
        val isFilm = key.contains("ROCKSPACE") || key.contains("SELFHEALING") || key.contains("180CNMX")
        if (!isFilm) return@forEach
        filmSeen = true

        // 找和这行同一水平线、在右边的金额（照片歪一点也按斜率修正）
        val row = words.filter { w ->
            w.left > line.cx && w !in used &&
                kotlin.math.abs(w.cy - (line.cy + line.slope * (w.cx - line.cx))) <= line.height * 0.65f &&
                money.matches(w.text.replace(" ", ""))
        }.sortedBy { it.cx }
        if (row.isEmpty()) return@forEach
        used.addAll(row)

        val values = row.map { it.text.replace(",", "").replace(" ", "").toDouble() }
        // 最右边是 Amount（折扣后的价钱）
        var found = splitFilmAmount(values.last().roundToInt())
        val disc = values.firstOrNull { it < 0 }
        if (found == listOf(0) && disc != null) {
            found = splitFilmAmount((values.first() + disc).roundToInt())
       }
        prices.addAll(found)
   }
    if (filmSeen && prices.isEmpty()) prices.add(0)
    return ReceiptScan(invoice, date, prices, parseItems(lines, words))
}
// PARSER-END

// RECEIVE-BEGIN
// ===================== 来货出库单 =====================

private data class DeliveryItem(
    val name: String,
    val qty: Int,           // 0 = 数量读不到
    val isPhone: Boolean,
    val imeis: List<String>
)

private data class DeliveryNote(
    val docNo: String,
    val items: List<DeliveryItem>,
    val total: Int,         // 单上的"合计"，0 = 读不到
    val remark: String,
    val warnings: List<String>
)

// IMEI 最后一位是校验码，读错一个数字就对不上
private fun isValidImei(code: String): Boolean {
    if (code.length != 15 || !code.all { it.isDigit() }) return false
    var sum = 0
    code.reversed().forEachIndexed { i, c ->
        val d = (c - '0') * (if (i % 2 == 1) 2 else 1)
        sum += if (d > 9) d - 9 else d
   }
    return sum % 10 == 0
}

private fun parseDelivery(fullText: String, lines: List<OcrLine>, words: List<OcrWord>): DeliveryNote {
    val docNo = (Regex("""[S5]GMY\d{8,18}""").find(fullText)
        ?: Regex("""SNMY\d{8,18}""").find(fullText)
        ?: Regex("""NPLMY\d{8,18}""").find(fullText))
        ?.value?.let { if (it.startsWith("5GMY")) "S" + it.drop(1) else it }.orEmpty()

    // 拍歪了：用各行斜度的中位数拉平
    val slope = lines.map { it.slope }.sorted().let { if (it.isEmpty()) 0f else it[it.size / 2] }
    val height = lines.map { it.height }.sorted().let { if (it.isEmpty()) 12f else it[it.size / 2] }
    fun level(w: OcrWord) = w.cy - slope * w.cx

    val warnings = mutableListOf<String>()
    val digits = words.mapNotNull { w ->
        Regex("""(?<!\d)\d{15}(?!\d)""").find(w.text)?.value?.let { it to level(w) }
    }.sortedBy { it.second }.distinctBy { it.first }
    val imeis = digits.map { it.first }.filter { isValidImei(it) }
    digits.map { it.first }.filter { !isValidImei(it) }.forEach { warnings.add("号码可能读错：$it") }

    // 每一行货品以 8 位 SKU 编码开头
    val codes = words.filter { Regex("""^\d{8}$""").matches(it.text) }.sortedBy { level(it) }
    val rows = codes.mapNotNull { code ->
        val row = words
            .filter { it.left > code.left && it !== code && kotlin.math.abs(level(it) - level(code)) <= height * 0.7f }
            .sortedBy { it.cx }
            .map { it.text }
        val unit = row.indexOfLast { it.equals("pcs", true) }
        val qty = row.drop(unit + 1).lastOrNull { Regex("""^\d{1,3}$""").matches(it) }?.toInt()
            ?: row.lastOrNull { Regex("""^\d{1,3}$""").matches(it) }?.toInt() ?: 0
        val nameWords = row.takeWhile { !it.equals("pcs", true) && !Regex("""\d{15}""").containsMatchIn(it) }
        // 中文一个个字分开认，接回去时不加空格
        val name = nameWords.fold("") { acc, t ->
            val cjk = acc.isNotEmpty() && (acc.last().code > 0x2E80 || t.first().code > 0x2E80)
            if (acc.isEmpty()) t else if (cjk) acc + t else "$acc $t"
        }.trim()
        if (name.count { it.isLetter() } < 2) null else name to qty
   }

    var next = 0
    val items = rows.map { (name, qty) ->
        val isPhone = Regex("""[(（]\s*\d{1,2}\s*[+t]?\s*(64|128|256|512|1\s*TB)""", RegexOption.IGNORE_CASE)
            .containsMatchIn(name)
        val mine = if (isPhone) imeis.drop(next).take(if (qty > 0) qty else 1) else emptyList()
        next += mine.size
        DeliveryItem(name, if (qty > 0) qty else mine.size, isPhone, mine)
   }

    val total = Regex("""合\s*计\s*[:：]?\s*(\d{1,4})""").find(fullText)?.groupValues?.get(1)?.toInt() ?: 0
    val remark = Regex("""备\s*注\s*[:：]\s*(.+)""").find(fullText)?.groupValues?.get(1)?.trim().orEmpty()
    val phoneQty = items.filter { it.isPhone }.sumOf { it.qty }
    if (phoneQty != imeis.size) warnings.add("手机 $phoneQty 台，但读到 ${imeis.size} 个 IMEI，请对一下单")
    val sum = items.sumOf { it.qty }
    if (total > 0 && sum != total) warnings.add("单上合计 $total，读到 $sum，可能漏了一行，建议重拍")
    return DeliveryNote(docNo, items, total, remark, warnings)
}

// 单上写 "V80 Lite 5G(6+256G)_EX Black"，整理成库存的写法再配对
private fun deliveryMatchText(name: String): String =
    name.replace("_EX", " ", ignoreCase = true)
        .replace('（', '(').replace('）', ')')
        .replace(Regex("""(\d)\s*G[B]?\s*\)""", RegexOption.IGNORE_CASE), "$1)")
        .replace(Regex("""(?i)([45]G)\("""), "$1 (")
// RECEIVE-END

private fun <T : Any> scanImage(
    context: Context,
    uri: Uri,
    recognizer: TextRecognizer,
    parse: (String, List<OcrLine>, List<OcrWord>) -> T,
    onResult: (T?, String?) -> Unit
) {
    try {
        val image = InputImage.fromFilePath(context, uri)
        recognizer.process(image)
            .addOnSuccessListener { result ->
                val lines = mutableListOf<OcrLine>()
                val words = mutableListOf<OcrWord>()
                result.textBlocks.forEach { block ->
                    block.lines.forEach lineLoop@{ line ->
                        val box = line.boundingBox ?: return@lineLoop
                        val pts = line.cornerPoints
                        val slope = if (pts != null && pts.size >= 2 && pts[1].x != pts[0].x) {
                            (pts[1].y - pts[0].y).toFloat() / (pts[1].x - pts[0].x).toFloat()
                        } else {
                            0f
                       }
                        val h = if (pts != null && pts.size >= 4) {
                            abs(pts[3].y - pts[0].y).toFloat()
                        } else {
                            box.height().toFloat()
                       }
                        lines.add(
                            OcrLine(line.text, box.left.toFloat(), box.exactCenterX(), box.exactCenterY(), h, slope, box.right.toFloat())
                        )
                        line.elements.forEach wordLoop@{ el ->
                            val b = el.boundingBox ?: return@wordLoop
                            words.add(OcrWord(el.text, b.left.toFloat(), b.exactCenterX(), b.exactCenterY()))
                       }
                   }
               }
                recognizer.close()
                onResult(parse(result.text, lines, words), null)
           }
            .addOnFailureListener { e ->
                recognizer.close()
                onResult(null, e.message ?: "识别失败")
           }
    } catch (e: Exception) {
        onResult(null, e.message ?: "读取照片失败")
   }
}

private fun scanReceiptImage(context: Context, uri: Uri, onResult: (ReceiptScan?, String?) -> Unit) {
    scanImage(
        context, uri, TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS),
        { text, lines, words -> parseReceipt(text, lines, words) }, onResult
    )
}

// 出库单上有中文（礼盒之类），用中文识别
private fun scanDeliveryImage(context: Context, uri: Uri, onResult: (DeliveryNote?, String?) -> Unit) {
    scanImage(
        context, uri, TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build()),
        { text, lines, words -> parseDelivery(text, lines, words) }, onResult
    )
}

// 放在 updates 文件夹：FileProvider 已经允许访问这里
private fun receiptPhotoUri(context: Context): Uri {
    val dir = File(context.cacheDir, "updates").apply { mkdirs() }
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        File(dir, "receipt_photo.jpg")
    )
}

private data class ReceiveLine(val item: DeliveryItem, val model: String, val color: String)

// 确认画面里的一项货品。model 空 = 还没认出来
private data class SaleLine(
    val desc: String,
    val qty: Int,
    val isAcc: Boolean,
    val model: String,
    val color: String,
    val include: Boolean = true
)

// 回传 "" = 没扫过（或查不到）
private fun checkInvoiceScanned(rawUrl: String, invoiceNo: String, onResult: (String) -> Unit) {
    Thread {
        var info = ""
        try {
            val base = rawUrl.trim().ifBlank { DEFAULT_SCRIPT_URL }
            val sep = if (base.contains("?")) "&" else "?"
            val url = "$base${sep}action=check_invoice&invoiceNo=${URLEncoder.encode(invoiceNo, "UTF-8")}&t=${System.currentTimeMillis()}"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 15_000
           }
            val text = conn.inputStream.use { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).readText() }
            conn.disconnect()
            val json = JSONObject(text)
            if (json.optBoolean("scanned", false)) {
                info = listOf(json.optString("by"), json.optString("at")).filter { it.isNotBlank() }
                    .joinToString(" · ").ifBlank { "-" }
           }
        } catch (_: Exception) {
            // 查不到就照常，保存时脚本还会再挡一次
       }
        Handler(Looper.getMainLooper()).post { onResult(info) }
    }.start()
}

private fun saveDelivery(rawUrl: String, payload: String, onResult: (Boolean, String) -> Unit) {
    Thread {
        var ok = false
        var message = "网络问题，没有存到"
        try {
            val conn = (URL(rawUrl.trim().ifBlank { DEFAULT_SCRIPT_URL }).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 45_000
                doOutput = true
                instanceFollowRedirects = true
                setRequestProperty("Content-Type", "text/plain; charset=utf-8")
           }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(payload) }
            val text = conn.inputStream.use { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).readText() }
            conn.disconnect()
            val o = JSONObject(text)
            ok = o.optBoolean("receiveSaved", false)
            message = o.optString("message", if (ok) "" else "Apps Script 还没更新部署")
        } catch (_: Exception) {
       }
        Handler(Looper.getMainLooper()).post { onResult(ok, message) }
    }.start()
}

private fun saveReceiptSale(
    rawUrl: String,
    storeId: String,
    invoiceNo: String,
    date: String,
    prices: List<Int>,
    dtp: String,
    promoter: String,
    items: List<SaleLine>,
    onResult: (Boolean, String) -> Unit
) {
    Thread {
        try {
            val payload = JSONObject().apply {
                put("action", "receipt_sale")
                put("storeId", storeId)
                put("invoiceNo", invoiceNo)
                put("date", date)
                put("prices", JSONArray(prices))
                put("dtp", dtp)
                put("promoter", promoter)
                val itemArr = JSONArray()
                items.forEach {
                    itemArr.put(
                        JSONObject().apply {
                            put("model", it.model)
                            put("color", it.color)
                            put("qty", it.qty)
                            put("isAcc", it.isAcc)
                       }
                    )
               }
                put("items", itemArr)
           }
            val conn = (URL(rawUrl.trim().ifBlank { DEFAULT_SCRIPT_URL }).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 30_000
                doOutput = true
                instanceFollowRedirects = true
                setRequestProperty("Content-Type", "text/plain; charset=utf-8")
           }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(payload.toString()) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() } }.orEmpty().trim()
            conn.disconnect()

            val json = if (code in 200..299 && text.startsWith("{")) JSONObject(text) else null
            // 旧脚本也会回 ok=true，所以一定要看 saved 数量
            val ok = json != null && json.optBoolean("ok", false) && json.optBoolean("saleSaved", false)
            val msg = when {
                ok -> "已记录 $invoiceNo"
                json == null -> "HTTP $code"
                json.optString("message").isNotBlank() -> json.optString("message")
                else -> "Apps Script 还没更新部署"
           }
            Handler(Looper.getMainLooper()).post { onResult(ok, msg) }
        } catch (e: Exception) {
            // 超时时表格可能已经写进去了
            Handler(Looper.getMainLooper()).post { onResult(false, "网络问题，请先看表格有没有记录：${e.message}") }
       }
    }.start()
}

// 复制用的排班文字
private fun buildRosterShareText(storeName: String, week: List<DayRosterSummary>): String {
    val days = week.joinToString("\n\n") { day ->
        val rows = mutableListOf("${day.shortDay}-")
        if (day.fullDay.isNotEmpty()) rows.add("Full day: ${day.fullDay.joinToString(", ")}")
        if (day.morning.isNotEmpty()) rows.add("Morning: ${day.morning.joinToString(", ")}")
        if (day.night.isNotEmpty()) rows.add("Night: ${day.night.joinToString(", ")}")
        rows.joinToString("\n")
   }
    return "$storeName\n$days"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prevHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val stack = throwable.stackTraceToString().take(4000)
                getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_LAST_CRASH, "${thread.name}: ${throwable.message}\n$stack")
                    .apply()
            } catch (_: Exception) {
           }
            prevHandler?.uncaughtException(thread, throwable)
       }

        setContent {
            VivoLiquidGlassApp()
       }
   }
}

private fun Modifier.tapPressFeedback(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    if (!enabled) return@composed this
    // pointerInput 不会跟着重组重启，必须这样拿最新的 onClick，否则一直用第一次的旧库存
    val currentOnClick by rememberUpdatedState(onClick)
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "cleanPressScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
       }
        .pointerInput(enabled) {
            detectTapGestures(
                onPress = {
                    if (!enabled) return@detectTapGestures
                    pressed = true
                    try {
                        tryAwaitRelease()
                    } finally {
                        pressed = false
                   }
                },
                onTap = {
                    if (enabled) currentOnClick()
               }
            )
       }
}

@Composable
private fun SegmentedDotSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    palette: LiquidPalette,
    segments: Int = 2,
    modifier: Modifier = Modifier
) {
    val start = valueRange.start
    val end = valueRange.endInclusive
    val span = (end - start).takeIf { it > 0f } ?: 1f
    val fraction = ((value - start) / span).coerceIn(0f, 1f)
    val activeColor = palette.accent
    val trackColor = if (palette.isDark) Color.White.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.20f)
    val dotColor = if (palette.isDark) Color.White.copy(alpha = 0.68f) else Color.Black.copy(alpha = 0.55f)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        val totalWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val thumbRadiusPx = with(LocalDensity.current) { 7.dp.toPx() }
        val usableWidthPx = (totalWidthPx - thumbRadiusPx * 2f).coerceAtLeast(1f)

        ComposeCanvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(start, end, span, totalWidthPx) {
                    detectTapGestures { offset ->
                        val nextFrac = ((offset.x - thumbRadiusPx) / usableWidthPx).coerceIn(0f, 1f)
                        onValueChange(start + nextFrac * span)
                        onValueChangeFinished()
                   }
               }
                .pointerInput(start, end, span, totalWidthPx) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val nextFrac = ((change.position.x - thumbRadiusPx) / usableWidthPx).coerceIn(0f, 1f)
                            onValueChange(start + nextFrac * span)
                        },
                        onDragEnd = { onValueChangeFinished() },
                        onDragCancel = { onValueChangeFinished() }
                    )
               }
        ) {
            val cy = size.height / 2f
            val leftX = thumbRadiusPx
            val rightX = size.width - thumbRadiusPx
            val thumbX = leftX + fraction * (rightX - leftX)

            drawLine(
                color = trackColor,
                start = Offset(leftX, cy),
                end = Offset(rightX, cy),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = activeColor,
                start = Offset(leftX, cy),
                end = Offset(thumbX, cy),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            val safeSegments = segments.coerceAtLeast(1)
            for (i in 0..safeSegments) {
                val segFrac = i.toFloat() / safeSegments.toFloat()
                val dotX = leftX + segFrac * (rightX - leftX)
                drawCircle(
                    color = if (dotX <= thumbX + 1f) activeColor else dotColor,
                    radius = 3.2.dp.toPx(),
                    center = Offset(dotX, cy)
                )
           }
            drawCircle(
                color = Color.White,
                radius = thumbRadiusPx,
                center = Offset(thumbX, cy)
            )
            drawCircle(
                color = activeColor,
                radius = thumbRadiusPx * 0.58f,
                center = Offset(thumbX, cy)
            )
       }
   }
}

@Composable
private fun CleanGlassSurface(
    palette: LiquidPalette,
    glassOpacity: Float,
    edgeHighlight: Float,
    cornerRadiusDp: Int,
    contentPaddingDp: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadiusDp.dp)
    val transparency = glassOpacity.coerceIn(0f, 1f)
    val fillAlpha = if (palette.isDark) {
        (0.42f - transparency * 0.28f).coerceIn(0.10f, 0.48f)
    } else {
        (0.56f - transparency * 0.30f).coerceIn(0.18f, 0.62f)
   }
    val baseFillColor = if (palette.isDark) {
        Color(0xFF16161A).copy(alpha = fillAlpha)
    } else {
        Color(0xFFFFFFFF).copy(alpha = fillAlpha)
   }
    val borderAlpha = ((if (palette.isDark) 0.11f else 0.09f) * edgeHighlight.coerceIn(0.3f, 1.3f))
        .coerceIn(0.04f, 0.22f)
    val borderColor = if (palette.isDark) {
        Color.White.copy(alpha = borderAlpha)
    } else {
        Color(0xFF0F172A).copy(alpha = borderAlpha)
   }

    // 液态玻璃：上亮下透的玻璃面 + 左上高光、右下彩色折射边
    val sheen = Brush.verticalGradient(
        0.00f to Color.White.copy(alpha = if (palette.onPhoto) (0.20f * palette.shine).coerceAtMost(0.30f) else if (palette.isDark) 0.13f else 0.45f),
        0.38f to Color.White.copy(alpha = if (palette.isDark) 0.025f else 0.08f),
        1.00f to Color.White.copy(alpha = if (palette.isDark) 0.055f else 0.18f)
    )
    val rim = Brush.linearGradient(
        0.00f to Color.White.copy(alpha = if (palette.isDark && !palette.onPhoto) (borderAlpha * 4f).coerceAtMost(0.60f) else 0.95f),
        0.45f to if (palette.onPhoto) Color.White.copy(alpha = 0.25f) else borderColor,
        1.00f to if (palette.onPhoto) Color.White.copy(alpha = 0.80f) else palette.accent.copy(alpha = (borderAlpha * 3f).coerceAtMost(0.50f))
    )

    val shine = palette.shine.coerceIn(0.3f, 1.5f)

    val cardFill = if (palette.onPhoto) {
        if (palette.isDark) {
            Color(0xFF0B0F1A).copy(alpha = 0.04f + 0.56f * (1f - transparency))
        } else {
            Color.White.copy(alpha = 0.04f + 0.54f * (1f - transparency))
        }
    } else {
        baseFillColor
   }

    Box(
        modifier = modifier
            .clip(shape)
            .then(if (palette.onPhoto) Modifier.liquidFrost(cornerRadiusDp) else Modifier)
            .background(cardFill)
            .background(sheen)
            .then(if (palette.onPhoto) Modifier.border(3.dp, Color.White.copy(alpha = 0.12f * shine), shape) else Modifier)
            .liquidEdge(cornerRadiusDp, palette.shine)
            .touchGlow()
            .padding(contentPaddingDp.dp)
    ) {
        content()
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
    onConfirm: (() -> Unit)? = null,
    dismissText: String? = null,
    onDismissAction: (() -> Unit)? = null,
    solid: Boolean = false,
    content: @Composable () -> Unit
) {
    val solidColor = if (palette.isDark) Color(0xFF1C1C1E) else Color.White
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x88000000))
                .padding(horizontal = 18.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            CleanGlassSurface(
                palette = palette,
                glassOpacity = glassOpacity,
                edgeHighlight = dropletStrength,
                cornerRadiusDp = 24,
                contentPaddingDp = 18,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 580.dp)
                    .then(
                        if (solid) Modifier.background(solidColor, RoundedCornerShape(24.dp)) else Modifier
                    )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = (17 * fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.text
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        content()
                   }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (dismissText != null && onDismissAction != null) {
                            GlassActionButton(
                                text = dismissText,
                                palette = palette,
                                glassOpacity = glassOpacity,
                                fontScale = fontScale,
                                sheenStrength = dropletStrength,
                                compact = true,
                                onClick = onDismissAction
                            )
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
                            onClick = {
                                if (onConfirm != null) onConfirm() else onDismiss()
                           }
                        )
                   }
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
    cornerRadiusDp: Int = 16,
    capsuleRadiusDp: Int = 13,
    maxThumbScale: Float = 1.18f,
    disabledIndices: Set<Int> = emptySet(),
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val count = items.size
    val safeSelected = selectedIndex.coerceIn(0, count - 1)
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    var isDragging by remember { mutableStateOf(false) }
    var isPressed by remember { mutableStateOf(false) }
    var hoverIdx by remember { mutableIntStateOf(safeSelected) }

    val thumbScale by animateFloatAsState(
        targetValue = when {
            isDragging -> maxThumbScale
            isPressed -> (maxThumbScale - 0.04f).coerceAtLeast(1.0f)
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = 0.42f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glassThumbPopScale"
    )

    val trackBg = if (palette.onPhoto) {
        Color.White.copy(alpha = (if (palette.isDark) 0.125f else 0.35f) * (1f - glassOpacity.coerceIn(0f, 1f)))
    } else if (palette.isDark) {
        Color.White.copy(alpha = (0.12f - glassOpacity * 0.06f).coerceIn(0.05f, 0.16f))
    } else {
        Color.Black.copy(alpha = (0.08f - glassOpacity * 0.04f).coerceIn(0.04f, 0.12f))
   }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(RoundedCornerShape(cornerRadiusDp.dp))
            .background(trackBg)
            .padding(3.dp)
    ) {
        val innerWidthPx = with(density) { maxWidth.toPx() }
        val stepPx = (innerWidthPx / count).coerceAtLeast(1f)
        val settleOffsetPx = remember { Animatable(safeSelected * stepPx) }

        LaunchedEffect(safeSelected, stepPx, isDragging) {
            if (!isDragging) {
                settleOffsetPx.animateTo(
                    targetValue = safeSelected * stepPx,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = Spring.StiffnessMedium
                    )
                )
           }
       }

        val currentThumbPx = settleOffsetPx.value.coerceIn(0f, (count - 1) * stepPx)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(count, stepPx, disabledIndices) {
                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            isDragging = true
                            isPressed = true
                            val idx = (startOffset.x / stepPx).toInt().coerceIn(0, count - 1)
                            if (idx !in disabledIndices) hoverIdx = idx
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val nextPx = (settleOffsetPx.value + dragAmount).coerceIn(0f, (count - 1) * stepPx)
                            scope.launch { settleOffsetPx.snapTo(nextPx) }
                            val idx = ((nextPx + stepPx * 0.5f) / stepPx).toInt().coerceIn(0, count - 1)
                            if (idx !in disabledIndices) hoverIdx = idx
                        },
                        onDragEnd = {
                            isDragging = false
                            isPressed = false
                            val targetIdx = if (hoverIdx !in disabledIndices) hoverIdx else safeSelected
                            scope.launch {
                                settleOffsetPx.animateTo(
                                    targetValue = targetIdx * stepPx,
                                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)
                                )
                           }
                            if (targetIdx !in disabledIndices) onSelect(targetIdx)
                        },
                        onDragCancel = {
                            isDragging = false
                            isPressed = false
                            scope.launch {
                                settleOffsetPx.animateTo(safeSelected * stepPx)
                           }
                       }
                    )
               }
        ) {
            if (safeSelected !in disabledIndices || isDragging) {
                val thumbWidthDp = with(density) { (stepPx * 0.96f).toDp() }
                val thumbInsetPx = ((stepPx - with(density) { thumbWidthDp.toPx() }) * 0.5f).coerceAtLeast(0f)
                val glassThumbFill = if (palette.isDark) {
                    Color.White.copy(alpha = (0.18f + glassOpacity * 0.10f).coerceIn(0.14f, 0.30f))
                } else {
                    Color.White.copy(alpha = (0.68f + glassOpacity * 0.18f).coerceIn(0.50f, 0.86f))
               }
                val glassThumbBorder = if (palette.isDark) {
                    Color.White.copy(alpha = (0.45f * dropletStrength.coerceIn(0.5f, 1.3f)).coerceIn(0.22f, 0.75f))
                } else {
                    Color.White.copy(alpha = 0.92f)
               }
                Box(
                    modifier = Modifier
                        .offset { IntOffset((currentThumbPx + thumbInsetPx).roundToInt(), 0) }
                        .width(thumbWidthDp)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = thumbScale
                            scaleY = (thumbScale * 0.96f).coerceAtLeast(0.95f)
                       }
                        .clip(RoundedCornerShape(capsuleRadiusDp.dp))
                        .background(glassThumbFill)
                        .border(
                            1.dp,
                            glassThumbBorder,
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
                            isHighlighted -> if (palette.isDark) Color.White else palette.accent
                            else -> palette.muted
                        },
                        label = "chipLabelColor"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(capsuleRadiusDp.dp))
                            .pointerInput(idx, isDisabled, stepPx) {
                                if (!isDisabled) {
                                    detectTapGestures(
                                        onPress = {
                                            isPressed = true
                                            try {
                                                tryAwaitRelease()
                                            } finally {
                                                isPressed = false
                                           }
                                        },
                                        onTap = {
                                            scope.launch {
                                                settleOffsetPx.snapTo(idx * stepPx)
                                           }
                                            onSelect(idx)
                                       }
                                    )
                               }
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
                            overflow = TextOverflow.Ellipsis
                        )
                   }
               }
           }
       }
   }
}

// 底部栏的一排文字。会被画两次：一次是普通大小（底层），一次放大后放进"水滴"里（透镜层）。
@Composable
private fun LiquidTabLabelRow(
    tabs: List<String>,
    highlightedIdx: Int,
    palette: LiquidPalette,
    fontScale: Float,
    inLens: Boolean,
    labelAlpha: (Int) -> Float,
    itemModifier: (Int) -> Modifier,
    modifier: Modifier = Modifier
) {
    val isDark = palette.isDark
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { idx, label ->
            val isHi = idx == highlightedIdx
            val targetColor = when {
                isHi -> if (isDark) Color.White else palette.accent
                inLens -> if (isDark) Color.White.copy(alpha = 0.80f) else palette.text
                else -> palette.muted
           }
            val textColor by animateColorAsState(
                targetValue = targetColor,
                label = "liquidTabLabel"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(itemModifier(idx)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = textColor,
                    fontSize = (13f * fontScale).sp,
                    fontWeight = if (isHi) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.graphicsLayer { alpha = labelAlpha(idx) }
                )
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
    if (tabs.isEmpty()) return
    val count = tabs.size
    val safeSelected = selectedIndex.coerceIn(0, count - 1)
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val isDark = palette.isDark
    val clarity = glassOpacity.coerceIn(0f, 1f)
    val rim = dropletStrength.coerceIn(0.3f, 1.3f)
    val white = Color.White

    var isDragging by remember { mutableStateOf(false) }
    var isPressed by remember { mutableStateOf(false) }
    var hoverIdx by remember { mutableIntStateOf(safeSelected) }

    // 按下 / 拖动：玻璃水滴"鼓起来"，弹簧欠阻尼，所以会有明显的回弹
    val lift by animateFloatAsState(
        targetValue = if (isDragging || isPressed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = 380f),
        label = "liquidGlassLift"
    )

    val barShape = RoundedCornerShape(percent = 50)
    val thumbShape = RoundedCornerShape(percent = 50)

    // ---------- 外层玻璃条 ----------
    val barTint = if (palette.onPhoto) {
        if (isDark) Color(0xFF0B0F1A).copy(alpha = 0.50f * (1f - clarity)) else white.copy(alpha = 0.50f * (1f - clarity))
    } else if (isDark) {
        Color(0xFF0B0B10).copy(alpha = (0.34f - clarity * 0.22f).coerceIn(0.10f, 0.38f))
    } else {
        white.copy(alpha = (0.34f - clarity * 0.18f).coerceIn(0.14f, 0.40f))
   }
    val barSheen = Brush.verticalGradient(
        0.00f to white.copy(alpha = if (isDark) 0.22f else 0.55f),
        0.45f to white.copy(alpha = if (isDark) 0.03f else 0.08f),
        1.00f to white.copy(alpha = if (isDark) 0.10f else 0.26f)
    )
    val rimMid = if (isDark) white.copy(alpha = 0.10f) else Color(0xFF0F172A).copy(alpha = 0.10f)
    val barRim = Brush.linearGradient(
        0.00f to white.copy(alpha = (0.70f * rim).coerceIn(0.20f, 0.95f)),
        0.50f to rimMid,
        1.00f to white.copy(alpha = (0.45f * rim).coerceIn(0.15f, 0.80f))
    )
    val shadowColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.22f)

    // ---------- 玻璃水滴 ----------
    val thumbBody = white.copy(
        alpha = (if (isDark) 0.12f - lift * 0.06f else 0.40f - lift * 0.22f).coerceAtLeast(0.03f)
    )
    val thumbSheen = Brush.verticalGradient(
        0.00f to white.copy(alpha = if (isDark) 0.30f else 0.70f),
        0.50f to white.copy(alpha = 0.00f),
        1.00f to white.copy(alpha = if (isDark) 0.12f else 0.30f)
    )
    // 左右两端的亮边：模拟水滴边缘的折射
    val edgeAlpha = (if (isDark) 0.22f else 0.40f) * rim
    val thumbEdge = Brush.horizontalGradient(
        0.00f to white.copy(alpha = edgeAlpha),
        0.20f to white.copy(alpha = 0f),
        0.80f to white.copy(alpha = 0f),
        1.00f to white.copy(alpha = edgeAlpha)
    )
    val thumbRim = Brush.linearGradient(
        0.00f to white.copy(alpha = (0.95f * rim).coerceIn(0.30f, 1.00f)),
        0.50f to rimMid,
        1.00f to white.copy(alpha = (0.65f * rim).coerceIn(0.20f, 1.00f))
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        // 玻璃条本体（单独一层，这样水滴鼓起来时可以超出它的边缘）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = 16.dp,
                    shape = barShape,
                    clip = false,
                    ambientColor = shadowColor,
                    spotColor = shadowColor
                )
                .clip(barShape)
                .then(if (palette.onPhoto) Modifier.liquidFrost(32) else Modifier)
                .background(barTint)
                .background(barSheen)
                .border(1.dp, barRim, barShape)
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
        ) {
            val innerWidthPx = with(density) { maxWidth.toPx() }
            val stepPx = (innerWidthPx / count).coerceAtLeast(1f)
            val settleOffsetPx = remember { Animatable(safeSelected * stepPx) }

            LaunchedEffect(safeSelected, stepPx, isDragging) {
                if (!isDragging) {
                    settleOffsetPx.animateTo(
                        targetValue = safeSelected * stepPx,
                        animationSpec = spring(dampingRatio = 0.62f, stiffness = 700f)
                    )
               }
           }

            val currentThumbPx = settleOffsetPx.value.coerceIn(0f, (count - 1) * stepPx)
            val travel = if (isDragging) {
                0f
            } else {
                (abs(currentThumbPx - safeSelected * stepPx) / stepPx).coerceIn(0f, 1f)
           }
            val gapPx = with(density) { 3.dp.toPx() }
            val thumbLeftPx = currentThumbPx + gapPx / 2f
            val thumbWidthDp = with(density) { (stepPx - gapPx).coerceAtLeast(1f).toDp() }
            // 透镜放大倍数：平时 1.12 倍，按住时 1.42 倍
            val lensScale = 1.12f + 0.30f * lift
            val lensPivotX = ((currentThumbPx + stepPx / 2f) / innerWidthPx).coerceIn(0f, 1f)
            val nearestIdx = (currentThumbPx / stepPx).roundToInt().coerceIn(0, count - 1)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(count, stepPx) {
                        detectHorizontalDragGestures(
                            onDragStart = { startOffset ->
                                isDragging = true
                                isPressed = true
                                hoverIdx = (startOffset.x / stepPx).toInt().coerceIn(0, count - 1)
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                val nextPx = (settleOffsetPx.value + dragAmount)
                                    .coerceIn(0f, (count - 1) * stepPx)
                                scope.launch { settleOffsetPx.snapTo(nextPx) }
                                hoverIdx = ((nextPx + stepPx * 0.5f) / stepPx).toInt().coerceIn(0, count - 1)
                            },
                            onDragEnd = {
                                isDragging = false
                                isPressed = false
                                val targetIdx = hoverIdx
                                scope.launch {
                                    settleOffsetPx.animateTo(
                                        targetValue = targetIdx * stepPx,
                                        animationSpec = spring(dampingRatio = 0.62f, stiffness = 700f)
                                    )
                               }
                                onSelect(targetIdx)
                            },
                            onDragCancel = {
                                isDragging = false
                                isPressed = false
                                scope.launch { settleOffsetPx.animateTo(safeSelected * stepPx) }
                           }
                        )
                   }
            ) {
                // 底层文字：被水滴盖住的那部分会淡出，免得和透镜里的字重影
                LiquidTabLabelRow(
                    tabs = tabs,
                    highlightedIdx = nearestIdx,
                    palette = palette,
                    fontScale = fontScale,
                    inLens = false,
                    labelAlpha = { idx ->
                        val cover = (1f - abs(currentThumbPx - idx * stepPx) / stepPx).coerceIn(0f, 1f)
                        1f - cover
                    },
                    itemModifier = { idx ->
                        Modifier.pointerInput(idx, stepPx) {
                            detectTapGestures(
                                onPress = {
                                    isPressed = true
                                    try {
                                        tryAwaitRelease()
                                    } finally {
                                        isPressed = false
                                   }
                                },
                                onTap = { onSelect(idx) }
                            )
                       }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // 玻璃水滴
                Box(
                    modifier = Modifier
                        .offset { IntOffset(thumbLeftPx.roundToInt(), 0) }
                        .width(thumbWidthDp)
                        .fillMaxHeight()
                        .graphicsLayer {
                            // 按住时明显鼓起（横向 +20%，纵向 +26%，会略微超出玻璃条）
                            scaleX = 1f + 0.20f * lift + 0.10f * travel
                            scaleY = 1f + 0.26f * lift - 0.05f * travel
                       }
                        .shadow(
                            elevation = (3f + 13f * lift).dp,
                            shape = thumbShape,
                            clip = false,
                            ambientColor = shadowColor,
                            spotColor = shadowColor
                        )
                        .clip(thumbShape)
                        .background(thumbBody)
                ) {
                    // 透镜层：把同一排文字放大后，对齐到玻璃条上的原位置，只露出水滴范围内的部分
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .layout { measurable, constraints ->
                                val placeable = measurable.measure(
                                    Constraints.fixed(innerWidthPx.roundToInt(), constraints.maxHeight)
                                )
                                layout(constraints.maxWidth, constraints.maxHeight) {
                                    placeable.place(-thumbLeftPx.roundToInt(), 0)
                               }
                           }
                            .graphicsLayer {
                                scaleX = lensScale
                                scaleY = lensScale
                                transformOrigin = TransformOrigin(lensPivotX, 0.5f)
                           }
                    ) {
                        LiquidTabLabelRow(
                            tabs = tabs,
                            highlightedIdx = nearestIdx,
                            palette = palette,
                            fontScale = fontScale,
                            inLens = true,
                            labelAlpha = { 1f },
                            itemModifier = { Modifier },
                            modifier = Modifier.fillMaxSize()
                        )
                   }

                    // 光泽 / 边缘折射 / 高光 / 边缘光，盖在透镜文字上面
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(thumbSheen)
                            .background(thumbEdge)
                            .drawBehind {
                                val hlW = size.width * 0.60f
                                val hlTop = size.height * 0.07f
                                val hlH = size.height * 0.30f
                                drawOval(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = if (isDark) 0.34f else 0.70f),
                                            Color.Transparent
                                        ),
                                        startY = hlTop,
                                        endY = hlTop + hlH
                                    ),
                                    topLeft = Offset((size.width - hlW) / 2f, hlTop),
                                    size = Size(hlW, hlH)
                                )
                           }
                            .border(1.dp, thumbRim, thumbShape)
                    )
               }
           }
       }
   }
}

/** 呼吸光晕：只画在按钮外圈，不盖住字 */
private fun Modifier.liquidGlow(color: Color, cornerDp: Int): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "glow")
    val pulse = transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glowPulse"
    )
    drawBehind {
        val step = 1.6.dp.toPx()
        for (i in 0 until 5) {
            val grow = step * (i + 0.5f)
            val radius = cornerDp.dp.toPx() + grow
            drawRoundRect(
                color = color.copy(alpha = 0.26f * (1f - i / 5f) * pulse.value),
                topLeft = Offset(-grow, -grow),
                size = Size(size.width + grow * 2f, size.height + grow * 2f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = step)
            )
       }
   }
}

/** 背景里慢慢流动的彩色光团，玻璃卡片透出它的颜色 */
@Composable
private fun LiquidAuroraBackground(isDark: Boolean, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "aurora")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(26000, easing = LinearEasing), RepeatMode.Restart),
        label = "auroraPhase"
    )
    val strength = if (isDark) 0.34f else 0.26f
    ComposeCanvas(modifier = modifier) {
        val t = phase.value
        fun blob(color: Color, cx: Float, cy: Float, offset: Float, turns: Int, radius: Float) {
            val center = Offset(
                size.width * (cx + 0.22f * kotlin.math.sin(t * turns + offset)),
                size.height * (cy + 0.12f * kotlin.math.cos(t + offset))
            )
            val r = size.width * radius
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = strength), Color.Transparent),
                    center = center,
                    radius = r
                ),
                radius = r,
                center = center
            )
       }
        blob(Color(0xFF3B82F6), 0.15f, 0.14f, 0f, 1, 0.85f)
        blob(Color(0xFF8B5CF6), 0.88f, 0.34f, 2.1f, 2, 0.75f)
        blob(Color(0xFF06B6D4), 0.20f, 0.70f, 4.0f, 1, 0.70f)
        blob(Color(0xFFEC4899), 0.82f, 0.90f, 1.2f, 2, 0.80f)
   }
}

/** 右上角的齿轮（自己画，不用 emoji） */
@Composable
private fun GearButton(palette: LiquidPalette, active: Boolean, tint: Color, onClick: () -> Unit) {
    val turn by animateFloatAsState(
        targetValue = if (active) 90f else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 260f),
        label = "gearTurn"
    )
    Box(
        modifier = Modifier
            .size(42.dp)
            .then(if (active) Modifier.liquidGlow(palette.accent, 21) else Modifier)
            .clip(RoundedCornerShape(percent = 50))
            .then(if (palette.onPhoto) Modifier.liquidFrost(21) else Modifier)
            .background(Color.White.copy(alpha = if (palette.isDark) 0.12f else 0.55f))
            .border(1.dp, Color.White.copy(alpha = if (palette.isDark) 0.35f else 0.90f), RoundedCornerShape(percent = 50))
            .tapPressFeedback(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        ComposeCanvas(modifier = Modifier.size(22.dp).graphicsLayer { rotationZ = turn }) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val unit = size.width / 22f
            val color = if (active) palette.accent else tint
            for (i in 0 until 8) {
                val angle = i * (Math.PI / 4.0)
                val dx = kotlin.math.cos(angle).toFloat()
                val dy = kotlin.math.sin(angle).toFloat()
                drawLine(
                    color = color,
                    start = Offset(c.x + dx * 7f * unit, c.y + dy * 7f * unit),
                    end = Offset(c.x + dx * 10f * unit, c.y + dy * 10f * unit),
                    strokeWidth = 3.2f * unit,
                    cap = StrokeCap.Round
                )
           }
            drawCircle(color, radius = 5.6f * unit, center = c, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.6f * unit))
       }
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
    CleanGlassSurface(
        palette = palette,
        glassOpacity = glassOpacity,
        edgeHighlight = sheenStrength,
        cornerRadiusDp = 22,
        contentPaddingDp = 14,
        modifier = modifier.animateContentSize(),
        content = content
    )
}

@Composable
private fun AppleBlurOverlayRow(
    palette: LiquidPalette,
    glassOpacity: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val overlayAlpha = if (palette.isDark) {
        (0.24f - glassOpacity * 0.14f).coerceIn(0.06f, 0.28f)
    } else {
        (0.38f - glassOpacity * 0.18f).coerceIn(0.12f, 0.42f)
   }
    val softGrad = Brush.horizontalGradient(
        0.00f to Color.Transparent,
        0.10f to (if (palette.isDark) Color.White.copy(alpha = overlayAlpha * 0.45f) else Color.White.copy(alpha = overlayAlpha)),
        0.90f to (if (palette.isDark) Color.White.copy(alpha = overlayAlpha * 0.45f) else Color.White.copy(alpha = overlayAlpha)),
        1.00f to Color.Transparent
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(softGrad)
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        content()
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
    val bgColor = if (palette.onPhoto) {
        if (emphasized) palette.accent.copy(alpha = if (palette.isDark) 0.38f else 0.22f) else Color.White.copy(alpha = (if (palette.isDark) 0.15f else 0.45f) * (1f - glassOpacity.coerceIn(0f, 1f)))
    } else if (emphasized) {
        if (palette.isDark) Color.White.copy(alpha = 0.18f) else palette.accent.copy(alpha = 0.16f)
    } else if (palette.isDark) {
        Color.White.copy(alpha = (0.10f - glassOpacity * 0.05f).coerceIn(0.05f, 0.14f))
    } else {
        Color.White.copy(alpha = (0.58f - glassOpacity * 0.22f).coerceIn(0.28f, 0.66f))
   }

    val borderColor = if (palette.onPhoto) {
        Color.White.copy(alpha = if (emphasized) 0.95f else 0.65f)
    } else if (emphasized) {
        if (palette.isDark) Color.White.copy(alpha = 0.52f) else palette.accent.copy(alpha = 0.52f)
    } else if (palette.isDark) {
        Color.White.copy(alpha = (0.12f * sheenStrength.coerceIn(0.4f, 1.3f)).coerceAtMost(0.25f))
    } else {
        Color.Black.copy(alpha = 0.08f)
   }

    val fgColor = if (emphasized && !palette.isDark) palette.accent else palette.text

    Box(
        modifier = modifier
            .height(if (compact) 34.dp else 40.dp)
            .then(if (emphasized && !compact) Modifier.liquidGlow(palette.accent, 20) else Modifier)
            .clip(RoundedCornerShape(percent = 50))
            .background(bgColor)
            .border(0.75.dp, borderColor, RoundedCornerShape(percent = 50))
            .then(if (palette.onPhoto) Modifier.liquidEdge(20, sheenStrength) else Modifier)
            .touchGlow()
            .tapPressFeedback(onClick = onClick)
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
        textStyle = TextStyle(fontSize = (13.5 * fontScale).sp, color = palette.text),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = palette.text,
            unfocusedTextColor = palette.text,
            focusedContainerColor = if (palette.onPhoto) Color.White.copy(alpha = if (palette.isDark) 0.16f else 0.55f) else palette.inputBg.copy(alpha = 0.75f),
            unfocusedContainerColor = if (palette.onPhoto) Color.White.copy(alpha = if (palette.isDark) 0.10f else 0.40f) else palette.inputBg.copy(alpha = 0.55f),
            focusedBorderColor = palette.accent,
            unfocusedBorderColor = if (palette.isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.12f),
            cursorColor = palette.accent
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

// ===================== 每日记录上传（店长在哪都能看） =====================

private data class DailyRecord(
    val date: String,
    val type: String,   // check / open / close
    val by: String,
    val time: String,
    val total: Double,  // 现金合计；盘点则是不符项数
    val summary: String
)

private fun isSameDailySlot(a: String, b: String): Boolean =
    try {
        val x = JSONObject(a)
        val y = JSONObject(b)
        listOf("storeId", "date", "type").all { x.optString(it) == y.optString(it) }
    } catch (_: Exception) {
        false
   }

private fun postDailyLog(rawUrl: String, payload: String, onResult: (Boolean) -> Unit) {
    Thread {
        var ok = false
        try {
            val conn = (URL(rawUrl.trim().ifBlank { DEFAULT_SCRIPT_URL }).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 30_000
                doOutput = true
                instanceFollowRedirects = true
                setRequestProperty("Content-Type", "text/plain; charset=utf-8")
           }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(payload) }
            val text = conn.inputStream.use { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).readText() }
            conn.disconnect()
            // 旧脚本也会回 ok=true，所以要看 logSaved
            ok = JSONObject(text).optBoolean("logSaved", false)
        } catch (_: Exception) {
       }
        Handler(Looper.getMainLooper()).post { onResult(ok) }
    }.start()
}

// 回传 null = 读不到
private fun fetchDailyLog(rawUrl: String, storeId: String, onResult: (List<DailyRecord>?) -> Unit) {
    Thread {
        var result: List<DailyRecord>? = null
        try {
            val base = rawUrl.trim().ifBlank { DEFAULT_SCRIPT_URL }
            val sep = if (base.contains("?")) "&" else "?"
            val url = "$base${sep}action=daily_log&storeId=${URLEncoder.encode(storeId, "UTF-8")}&t=${System.currentTimeMillis()}"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 20_000
           }
            val text = conn.inputStream.use { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).readText() }
            conn.disconnect()
            val arr = JSONObject(text).optJSONArray("records")
            if (arr != null) {
                result = (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    DailyRecord(
                        o.optString("date"), o.optString("type"), o.optString("by"),
                        o.optString("time"), o.optDouble("total", 0.0), o.optString("summary")
                    )
               }
           }
        } catch (_: Exception) {
       }
        Handler(Looper.getMainLooper()).post { onResult(result) }
    }.start()
}

// ===================== 每日盘点 / 开关店现金 =====================

private fun trLang(lang: String, zh: String, en: String, ms: String): String =
    when (lang) {
        "en" -> en
        "ms" -> ms
        else -> zh
   }

// 每天提醒去盘点的时间（想改时间只改这一行）
private val DAILY_CHECK_TIME: LocalTime = LocalTime.of(9, 30)

// 底部栏显示顺序是 排班 / 库存 / 每日 / 设置，"每日"的页面编号是 3，这里换算成左右顺序
private fun phoneGroups(list: List<StoreStockItem>): List<Pair<String, List<StoreStockItem>>> =
    list.groupBy { it.model }.toList()

private fun tabVisualPos(tab: Int): Int = when (tab) {
    3 -> 2
    2 -> 3
    else -> tab
}

private fun checkItemKey(item: StoreStockItem, isAcc: Boolean): String =
    buildStockDedupKey(item.category, item.model, item.color, isAcc)

private fun formatRm(v: Double): String = "RM " + String.format(Locale.US, "%,.2f", v)

@Composable
private fun StockCheckRow(
    lang: String,
    palette: LiquidPalette,
    fontScale: Float,
    item: StoreStockItem,
    counted: Int?,
    expected: Int,      // 点货那一刻的系统数
    onToggle: () -> Unit,
    onMismatch: () -> Unit
) {
    val okColor = Color(0xFF22C55E)
    val badColor = Color(0xFFEF4444)
    val state = when {
        counted == null -> 0
        counted == expected -> 1
        else -> 2
   }
    val tint = when (state) {
        1 -> okColor.copy(alpha = 0.14f)
        2 -> badColor.copy(alpha = 0.16f)
        else -> if (palette.isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.04f)
   }
    val edge = when (state) {
        1 -> okColor.copy(alpha = 0.40f)
        2 -> badColor.copy(alpha = 0.45f)
        else -> if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.10f)
   }
    val rowShape = RoundedCornerShape(14.dp)
    val systemQty = if (counted == null) item.stock else expected
    val sysText = trLang(lang, "系统 $systemQty", "System $systemQty", "Sistem $systemQty")
    val subText = if (state == 2 && counted != null) {
        val diff = counted - expected
        val diffText = if (diff > 0) "+$diff" else "$diff"
        sysText + trLang(lang, " → 实点 $counted（$diffText）", " → counted $counted ($diffText)", " → dikira $counted ($diffText)")
    } else {
        sysText
   }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .background(tint)
            .border(1.dp, edge, rowShape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    when (state) {
                        1 -> okColor
                        2 -> badColor
                        else -> Color.Transparent
                   }
                )
                .border(
                    1.5.dp,
                    if (state == 0) palette.muted else Color.Transparent,
                    RoundedCornerShape(10.dp)
                )
                .clickable { onToggle() },
            contentAlignment = Alignment.Center
        ) {
            if (state != 0) {
                Text(
                    text = if (state == 1) "✓" else "!",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (18 * fontScale).sp
                )
           }
       }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = (item.model + " " + item.color).trim(),
                fontSize = (13.5 * fontScale).sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subText,
                fontSize = (11.5 * fontScale).sp,
                color = if (state == 2) badColor else palette.muted
            )
       }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, edge, RoundedCornerShape(10.dp))
                .clickable { onMismatch() }
                .padding(horizontal = 10.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = trLang(lang, "数量不符", "Mismatch", "Tak sepadan"),
                fontSize = (11.5 * fontScale).sp,
                color = if (state == 2) badColor else palette.muted
            )
       }
   }
}

@Composable
private fun DailyStockCheckScreen(
    lang: String,
    palette: LiquidPalette,
    glassOpacity: Float,
    fontScale: Float,
    dropletStrength: Float,
    phones: List<StoreStockItem>,
    accessories: List<StoreStockItem>,
    counted: Map<String, Int>,
    expected: Map<String, Int>,
    liteMode: Boolean,
    workingToday: Int,
    alreadyDone: String,
    onLiteChange: (Boolean) -> Unit,
    onSetCount: (String, Int?) -> Unit,
    onFinish: () -> Unit,
    onClose: () -> Unit
) {
    var showAcc by remember { mutableStateOf(false) }
    var onlyPending by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<Pair<String, StoreStockItem>?>(null) }
    var editInput by remember { mutableStateOf("") }

    val phoneRows = phones
        .sortedBy { (it.model + " " + it.color).lowercase(Locale.ROOT) }
        .map { checkItemKey(it, false) to it }
    val accRows = accessories
        .sortedBy { (it.model + " " + it.color).lowercase(Locale.ROOT) }
        .map { checkItemKey(it, true) to it }

    val phoneDone = phoneRows.count { counted.containsKey(it.first) }
    val accDone = accRows.count { counted.containsKey(it.first) }
    val diffCount = (phoneRows + accRows).count { row ->
        val c = counted[row.first]
        c != null && c != (expected[row.first] ?: row.second.stock)
   }
    val pendingRequired = (phoneRows.size - phoneDone) + (if (liteMode) 0 else accRows.size - accDone)
    val canFinish = pendingRequired <= 0
    val badColor = Color(0xFFEF4444)

    val shownRows = (if (showAcc) accRows else phoneRows)
        .filter { !onlyPending || counted[it.first] == null }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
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
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = trLang(lang, "开店盘点", "Opening stock check", "Semakan stok pembukaan"),
                        fontSize = (19 * fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.text
                    )
                    GlassActionButton(
                        text = trLang(lang, "关闭", "Close", "Tutup"),
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        sheenStrength = dropletStrength,
                        compact = true,
                        onClick = onClose
                    )
               }
                Spacer(modifier = Modifier.height(10.dp))

                GlassCard(palette, glassOpacity, dropletStrength, Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = trLang(
                                lang,
                                "手机 $phoneDone/${phoneRows.size}　配件 $accDone/${accRows.size}",
                                "Phones $phoneDone/${phoneRows.size}   Accessories $accDone/${accRows.size}",
                                "Telefon $phoneDone/${phoneRows.size}   Aksesori $accDone/${accRows.size}"
                            ),
                            fontSize = (14 * fontScale).sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.text
                        )
                        if (diffCount > 0) {
                            Text(
                                text = trLang(lang, "有 $diffCount 项数量不符", "$diffCount item(s) do not match", "$diffCount item tidak sepadan"),
                                fontSize = (12.5 * fontScale).sp,
                                color = badColor
                            )
                       }
                        Text(
                            text = trLang(
                                lang,
                                "今天上班 $workingToday 人。点勾 = 数量和系统一样；不一样就点\"数量不符\"输入实点数量。进度会自动保存，被客人打断回来接着点。",
                                "On shift today: $workingToday. Tick = matches the system; otherwise tap Mismatch and enter the counted qty. Progress is saved automatically.",
                                "Bertugas hari ini: $workingToday. Tanda = sepadan dengan sistem; jika tidak, tekan Tak sepadan dan masukkan kuantiti. Kemajuan disimpan automatik."
                            ),
                            fontSize = (11.5 * fontScale).sp,
                            color = palette.muted
                        )
                        if (alreadyDone.isNotBlank()) {
                            val parts = alreadyDone.split("|")
                            Text(
                                text = trLang(
                                    lang,
                                    "✓ 今天已完成（${parts.getOrElse(0) { "" }} ${parts.getOrElse(1) { "" }}），可以继续修改后重新完成。",
                                    "✓ Done today (${parts.getOrElse(0) { "" }} ${parts.getOrElse(1) { "" }}). You can edit and finish again.",
                                    "✓ Selesai hari ini (${parts.getOrElse(0) { "" }} ${parts.getOrElse(1) { "" }}). Boleh ubah dan selesai semula."
                                ),
                                fontSize = (11.5 * fontScale).sp,
                                color = Color(0xFF22C55E)
                            )
                       }
                   }
               }
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassActionButton(
                        text = trLang(lang, "手机", "Phones", "Telefon"),
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        sheenStrength = dropletStrength,
                        emphasized = !showAcc,
                        compact = true,
                        modifier = Modifier.weight(1f),
                        onClick = { showAcc = false }
                    )
                    GlassActionButton(
                        text = trLang(lang, "配件", "Accessories", "Aksesori"),
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        sheenStrength = dropletStrength,
                        emphasized = showAcc,
                        compact = true,
                        modifier = Modifier.weight(1f),
                        onClick = { showAcc = true }
                    )
                    GlassActionButton(
                        text = if (onlyPending) trLang(lang, "只看未点 ✓", "Pending only ✓", "Belum sahaja ✓")
                        else trLang(lang, "只看未点", "Pending only", "Belum sahaja"),
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        sheenStrength = dropletStrength,
                        emphasized = onlyPending,
                        compact = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onlyPending = !onlyPending }
                    )
               }
                Spacer(modifier = Modifier.height(6.dp))
                GlassActionButton(
                    text = if (liteMode) {
                        trLang(lang, "精简盘点：开（只必须点手机）", "Lite check: ON (phones required only)", "Semakan ringkas: ON (telefon sahaja)")
                    } else {
                        trLang(lang, "精简盘点：关（手机和配件都要点）", "Lite check: OFF (phones + accessories)", "Semakan ringkas: OFF (telefon + aksesori)")
                    },
                    palette = palette,
                    glassOpacity = glassOpacity,
                    fontScale = fontScale,
                    sheenStrength = dropletStrength,
                    compact = true,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onLiteChange(!liteMode) }
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(shownRows) { row ->
                        val rowKey = row.first
                        val rowItem = row.second
                        StockCheckRow(
                            lang = lang,
                            palette = palette,
                            fontScale = fontScale,
                            item = rowItem,
                            counted = counted[rowKey],
                            expected = expected[rowKey] ?: rowItem.stock,
                            onToggle = {
                                if (counted[rowKey] == null) onSetCount(rowKey, rowItem.stock)
                                else onSetCount(rowKey, null)
                            },
                            onMismatch = {
                                editInput = (counted[rowKey] ?: rowItem.stock).toString()
                                editTarget = rowKey to rowItem
                           }
                        )
                   }
                    item { Spacer(modifier = Modifier.height(4.dp)) }
               }

                Spacer(modifier = Modifier.height(8.dp))
                GlassActionButton(
                    text = if (canFinish) {
                        trLang(lang, "完成盘点", "Finish check", "Selesai semakan")
                    } else {
                        trLang(lang, "还有 $pendingRequired 项没点", "$pendingRequired item(s) left", "$pendingRequired item lagi")
                    },
                    palette = palette,
                    glassOpacity = glassOpacity,
                    fontScale = fontScale,
                    sheenStrength = dropletStrength,
                    emphasized = canFinish,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { if (canFinish) onFinish() }
                )
                Spacer(modifier = Modifier.height(10.dp))
           }

            editTarget?.let { target ->
                val targetKey = target.first
                val targetItem = target.second
                FrostedGlassModal(
                    title = trLang(lang, "实点数量", "Counted quantity", "Kuantiti dikira"),
                    palette = palette,
                    glassOpacity = glassOpacity,
                    fontScale = fontScale,
                    dropletStrength = dropletStrength,
                    confirmText = trLang(lang, "确定", "OK", "OK"),
                    onDismiss = { editTarget = null },
                    onConfirm = {
                        val q = editInput.toIntOrNull()
                        if (q != null) onSetCount(targetKey, q)
                        editTarget = null
                    },
                    dismissText = trLang(lang, "取消", "Cancel", "Batal"),
                    onDismissAction = { editTarget = null }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = (targetItem.model + " " + targetItem.color).trim() + "  ·  " +
                                trLang(lang, "系统 ${targetItem.stock}", "System ${targetItem.stock}", "Sistem ${targetItem.stock}"),
                            fontSize = (13.5 * fontScale).sp,
                            color = palette.text
                        )
                        LiquidInput(
                            value = editInput,
                            onValueChange = { s -> editInput = s.filter { ch -> ch.isDigit() }.take(4) },
                            placeholder = "0",
                            palette = palette,
                            fontScale = fontScale
                        )
                   }
               }
           }
       }
   }
}

@Composable
private fun CashCountDialog(
    lang: String,
    type: String,
    palette: LiquidPalette,
    glassOpacity: Float,
    fontScale: Float,
    dropletStrength: Float,
    existing: JSONObject?,
    openTotal: Double?,
    onSave: (JSONObject) -> Unit,
    onClose: () -> Unit
) {
    val denoms = listOf(100, 50, 20, 10, 5, 1)
    val counts = remember {
        val m = mutableStateMapOf<Int, String>()
        for (d in denoms) {
            val v = existing?.optInt("c$d", 0) ?: 0
            m[d] = if (v > 0) v.toString() else ""
       }
        m
   }
    var coinsText by remember {
        val c = existing?.optDouble("coins", 0.0) ?: 0.0
        mutableStateOf(if (c > 0.0) String.format(Locale.US, "%.2f", c) else "")
   }
    var noteText by remember { mutableStateOf(existing?.optString("note", "") ?: "") }

    var total = 0.0
    for (d in denoms) {
        total += d * (counts[d]?.toIntOrNull() ?: 0)
   }
    val coins = coinsText.toDoubleOrNull() ?: 0.0
    total += coins

    val isOpen = type == "open"
    FrostedGlassModal(
        title = if (isOpen) {
            trLang(lang, "开店现金", "Opening cash", "Tunai pembukaan")
        } else {
            trLang(lang, "关店现金", "Closing cash", "Tunai penutupan")
        },
        palette = palette,
        glassOpacity = glassOpacity,
        fontScale = fontScale,
        dropletStrength = dropletStrength,
        confirmText = trLang(lang, "保存", "Save", "Simpan"),
        onDismiss = onClose,
        onConfirm = {
            val obj = JSONObject()
            for (d in denoms) {
                obj.put("c$d", counts[d]?.toIntOrNull() ?: 0)
           }
            obj.put("coins", coins)
            obj.put("total", total)
            obj.put("note", noteText.trim())
            onSave(obj)
        },
        dismissText = trLang(lang, "取消", "Cancel", "Batal"),
        onDismissAction = onClose
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (d in denoms) {
                val n = counts[d]?.toIntOrNull() ?: 0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RM $d",
                        fontSize = (13.5 * fontScale).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.text,
                        modifier = Modifier.width(64.dp)
                    )
                    Box(modifier = Modifier.width(96.dp)) {
                        LiquidInput(
                            value = counts[d] ?: "",
                            onValueChange = { s -> counts[d] = s.filter { ch -> ch.isDigit() }.take(4) },
                            placeholder = "0",
                            palette = palette,
                            fontScale = fontScale
                        )
                   }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "= " + String.format(Locale.US, "%,d", d * n),
                        fontSize = (12 * fontScale).sp,
                        color = palette.muted
                    )
               }
           }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = trLang(lang, "硬币 RM", "Coins RM", "Syiling RM"),
                    fontSize = (13.5 * fontScale).sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.text,
                    modifier = Modifier.width(64.dp)
                )
                Box(modifier = Modifier.width(96.dp)) {
                    LiquidInput(
                        value = coinsText,
                        onValueChange = { s -> coinsText = s.filter { ch -> ch.isDigit() || ch == '.' }.take(7) },
                        placeholder = "0.00",
                        palette = palette,
                        fontScale = fontScale
                    )
               }
           }
            LiquidInput(
                value = noteText,
                onValueChange = { s -> noteText = s.take(80) },
                placeholder = trLang(lang, "备注（可不填）", "Note (optional)", "Nota (pilihan)"),
                palette = palette,
                fontScale = fontScale
            )
            Text(
                text = trLang(lang, "合计 ", "Total ", "Jumlah ") + formatRm(total),
                fontSize = (16 * fontScale).sp,
                fontWeight = FontWeight.Bold,
                color = palette.accent
            )
            if (!isOpen && openTotal != null) {
                val diff = total - openTotal
                val sign = if (diff >= 0) "+" else "-"
                Text(
                    text = trLang(lang, "开店 ", "Opening ", "Pembukaan ") + formatRm(openTotal) +
                        "　→　" + sign + formatRm(kotlin.math.abs(diff)),
                    fontSize = (12.5 * fontScale).sp,
                    color = palette.muted
                )
           }
       }
   }
}

// AUDIT-BEGIN
// ===================== 对货表（业务发来的 Excel） =====================

private const val XLSX_MIME = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

private data class AuditSerial(val row: Int, val code: String)
private data class AuditItem(val row: Int, val name: String, val qty: Int, val serials: List<AuditSerial>)
private data class AuditSheet(
    val items: List<AuditItem>,
    val printed: String,      // 表上的打印时间
    val headerRow: Int,
    val lastRow: Int,
    val markCol: String,      // 打钩写在哪一栏
    val sheetPath: String
)

private fun colIndex(col: String): Int = col.fold(0) { n, c -> n * 26 + (c - 'A' + 1) }

private fun colName(index: Int): String {
    var n = index
    var out = ""
    while (n > 0) {
        out = ('A' + (n - 1) % 26) + out
        n = (n - 1) / 26
   }
    return out
}

private fun unzipAll(bytes: ByteArray): LinkedHashMap<String, ByteArray> {
    val out = LinkedHashMap<String, ByteArray>()
    var total = 0
    ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
        var entry = zip.nextEntry
        while (entry != null) {
            val data = zip.readBytes()
            total += data.size
            require(total < 20_000_000) { "文件太大" }
            out[entry.name] = data
            entry = zip.nextEntry
       }
   }
    return out
}

private fun xmlRoot(bytes: ByteArray): Element =
    DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(ByteArrayInputStream(bytes)).documentElement

private fun Element.tags(name: String): List<Element> {
    val list = getElementsByTagName(name)
    return (0 until list.length).map { list.item(it) as Element }
}

private fun parseAuditSheet(bytes: ByteArray): AuditSheet {
    val files = unzipAll(bytes)
    val shared = files["xl/sharedStrings.xml"]?.let { data ->
        xmlRoot(data).tags("si").map { si -> si.tags("t").joinToString("") { it.textContent } }
    }.orEmpty()
    val sheetPath = files.keys.filter { it.startsWith("xl/worksheets/") && it.endsWith(".xml") }.minOrNull()
        ?: error("不是 Excel (.xlsx) 文件")
    val root = xmlRoot(files.getValue(sheetPath))
    val rows = root.tags("row").map { row ->
        val cells = row.tags("c").mapNotNull { c ->
            val col = c.getAttribute("r").takeWhile { it.isLetter() }
            val v = c.tags("v").firstOrNull()?.textContent
            val text = when (c.getAttribute("t")) {
                "s" -> v?.toIntOrNull()?.let { shared.getOrNull(it) }
                "inlineStr" -> c.tags("t").joinToString("") { it.textContent }
                "str" -> v
                else -> v?.toBigDecimalOrNull()?.stripTrailingZeros()?.toPlainString()
            }?.trim()
            if (text.isNullOrEmpty()) null else col to text
        }.toMap()
        row.getAttribute("r").toInt() to cells
   }

    val header = rows.firstOrNull { (_, cells) ->
        cells.values.any { it.equals("Item Code", true) } && cells.values.any { it.equals("Qty", true) }
    } ?: error("格式不认识（找不到 Item Code / Qty）")
    val nameCol = header.second.entries.first { it.value.equals("Item Code", true) }.key
    val qtyCol = header.second.entries.first { it.value.equals("Qty", true) }.key
    val printed = header.second.values.firstOrNull { it.startsWith("Printed", true) }?.substringAfter(" on ").orEmpty()

    val items = mutableListOf<AuditItem>()
    val serials = mutableListOf<AuditSerial>()
    var serialCol = ""
    var inSerials = false
    fun closeItem() {
        if (items.isNotEmpty() && serials.isNotEmpty()) {
            items[items.lastIndex] = items.last().copy(serials = serials.toList())
       }
        serials.clear()
   }
    for ((no, cells) in rows) {
        if (no <= header.first) continue
        val serialHeader = cells.entries.firstOrNull { it.value.equals("Serial No.", true) }
        if (serialHeader != null) {
            serialCol = serialHeader.key
            inSerials = true
            continue
       }
        val name = cells[nameCol]
        val qty = cells[qtyCol]?.toIntOrNull()
        if (name != null && qty != null) {
            closeItem()
            items.add(AuditItem(no, name, qty, emptyList()))
            inSerials = false
        } else if (name == null && inSerials) {
            cells[serialCol]?.let { serials.add(AuditSerial(no, it)) }
       }
   }
    closeItem()
    require(items.isNotEmpty()) { "表里没有货品" }

    // 打钩栏：数量右边第一个没被用到、也没被合并的栏
    val used = rows.filter { it.first > header.first }.flatMap { it.second.keys }.map { colIndex(it) }.toMutableSet()
    root.tags("mergeCell").forEach { m ->
        val ref = m.getAttribute("ref").split(":").map { part -> colIndex(part.takeWhile { it.isLetter() }) }
        if (ref.size == 2) used.addAll(ref[0]..ref[1])
   }
    var mark = colIndex(qtyCol) + 1
    while (mark in used) mark++
    return AuditSheet(items, printed, header.first, rows.maxOf { it.first }, colName(mark), sheetPath)
}

// 能确定是哪一台不见了才列出来
private fun missingSerials(item: AuditItem, ticked: Set<Int>, count: Int): List<String> =
    if (count < item.qty && item.serials.count { it.row in ticked } == count) {
        item.serials.filter { it.row !in ticked }.map { it.code }
    } else {
        emptyList()
   }

private fun auditDiffs(sheet: AuditSheet, ticked: Set<Int>, counts: Map<Int, Int>): List<String> =
    sheet.items.mapNotNull { item ->
        val n = counts[item.row] ?: return@mapNotNull null
        if (n == item.qty) return@mapNotNull null
        val missing = missingSerials(item, ticked, n)
        "${item.name}：表上 ${item.qty}，实点 $n" + if (missing.isEmpty()) "" else "，缺 ${missing.joinToString(" / ")}"
   }

private fun auditMarks(sheet: AuditSheet, ticked: Set<Int>, counts: Map<Int, Int>): Map<Int, String> {
    val marks = mutableMapOf(sheet.headerRow to "✓ 对货")
    sheet.items.forEach { item ->
        val n = counts[item.row]
        val missing = n?.let { missingSerials(item, ticked, it) }.orEmpty()
        marks[item.row] = when {
            n == null -> "未对"
            n == item.qty -> "✓"
            else -> "✗ 实点 $n" + if (missing.isEmpty()) "" else "（缺 ${missing.joinToString(" / ")}）"
       }
        item.serials.forEach { serial ->
            if (n == item.qty || serial.row in ticked) marks[serial.row] = "✓"
            else if (serial.code in missing) marks[serial.row] = "✗ 缺"
       }
   }
    return marks
}

private fun xmlText(text: String): String =
    text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

// 在原本的表格上多写一栏，其他内容原样保留
private fun writeAuditXlsx(
    original: ByteArray,
    sheet: AuditSheet,
    marks: Map<Int, String>,
    footer: List<String>
): ByteArray {
    val files = unzipAll(original)
    var xml = files.getValue(sheet.sheetPath).toString(Charsets.UTF_8)
    val mark = sheet.markCol
    val markIndex = colIndex(mark)
    val rowRegex = Regex("""<row\b[^>]*?(?:/>|>.*?</row>)""", RegexOption.DOT_MATCHES_ALL)
    val cellRegex = Regex("""<c\b[^>]*?(?:/>|>.*?</c>)""", RegexOption.DOT_MATCHES_ALL)
    val rowNumber = Regex("""\br="(\d+)"""")
    val cellColumn = Regex("""\br="([A-Z]+)\d+"""")
    val cellStyle = Regex("""\bs="(\d+)"""")
    fun columnOf(cell: String): String = cellColumn.find(cell.substringBefore('>'))?.groupValues?.get(1).orEmpty()
    fun textCell(ref: String, text: String, style: String): String {
        val s = if (style.isEmpty()) "" else " s=\"$style\""
        return """<c r="$ref"$s t="inlineStr"><is><t xml:space="preserve">${xmlText(text)}</t></is></c>"""
   }

    xml = rowRegex.replace(xml) { match ->
        val element = match.value
        val openTag = element.substringBefore('>')
        val no = rowNumber.find(openTag)?.groupValues?.get(1)?.toInt() ?: return@replace element
        val text = marks[no] ?: return@replace element
        val cells = cellRegex.findAll(element).map { it.value }.filter { columnOf(it) != mark }.toList()
        val style = cells.firstOrNull()?.let { cellStyle.find(it.substringBefore('>')) }?.groupValues?.get(1).orEmpty()
        openTag.removeSuffix("/") + ">" +
            cells.filter { colIndex(columnOf(it)) < markIndex }.joinToString("") +
            textCell("$mark$no", text, style) +
            cells.filter { colIndex(columnOf(it)) > markIndex }.joinToString("") +
            "</row>"
   }

    var next = sheet.lastRow + 2
    val extraRows = footer.joinToString("") { line ->
        val n = next++
        """<row r="$n">${textCell("A$n", line, "")}</row>"""
   }
    xml = xml.replace("</sheetData>", "$extraRows</sheetData>")

    // 打钩栏加宽
    val cols = Regex("""<col\b[^>]*/>""").findAll(xml).toList()
    fun attr(col: String, name: String): Int =
        Regex("""\b$name="(\d+)"""").find(col)?.groupValues?.get(1)?.toInt() ?: 0
    if (xml.contains("</cols>") && cols.none { markIndex in attr(it.value, "min")..attr(it.value, "max") }) {
        val width = """<col min="$markIndex" max="$markIndex" width="24" customWidth="1"/>"""
        val after = cols.firstOrNull { attr(it.value, "min") > markIndex }
        xml = if (after != null) {
            xml.substring(0, after.range.first) + width + xml.substring(after.range.first)
        } else {
            xml.replaceFirst("</cols>", "$width</cols>")
       }
   }

    files[sheet.sheetPath] = xml.toByteArray(Charsets.UTF_8)
    val out = ByteArrayOutputStream()
    ZipOutputStream(out).use { zip ->
        files.forEach { (name, data) ->
            zip.putNextEntry(ZipEntry(name))
            zip.write(data)
            zip.closeEntry()
       }
   }
    return out.toByteArray()
}
// AUDIT-END

private fun pickedFileName(context: Context, uri: Uri): String =
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { c -> if (c.moveToFirst()) c.getString(0) else null } ?: "stock.xlsx"

@Composable
private fun StockAuditScreen(
    palette: LiquidPalette,
    glassOpacity: Float,
    fontScale: Float,
    dropletStrength: Float,
    sheet: AuditSheet,
    fileName: String,
    ticked: Map<Int, Boolean>,
    counts: Map<Int, Int>,
    extra: List<String>,
    message: String,
    onToggleItem: (AuditItem) -> Unit,
    onToggleSerial: (AuditItem, AuditSerial) -> Unit,
    onSetCount: (AuditItem, Int) -> Unit,
    onRemoveExtra: (String) -> Unit,
    onScan: () -> Unit,
    onSend: () -> Unit,
    onClose: () -> Unit
) {
    var onlyPending by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(setOf<Int>()) }
    var editItem by remember { mutableStateOf<AuditItem?>(null) }
    var editInput by remember { mutableStateOf("") }

    val okColor = Color(0xFF22C55E)
    val badColor = Color(0xFFEF4444)
    val total = sheet.items.sumOf { it.qty }
    val counted = sheet.items.sumOf { counts[it.row] ?: 0 }
    val pending = sheet.items.count { !counts.containsKey(it.row) }
    val mismatch = sheet.items.count { counts[it.row]?.let { n -> n != it.qty } == true }
    val shown = sheet.items.filter { !onlyPending || !counts.containsKey(it.row) }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(palette.pageBg)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("对货表", fontSize = (19 * fontScale).sp, fontWeight = FontWeight.Bold, color = palette.text)
                    GlassActionButton(
                        text = "关闭",
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        sheenStrength = dropletStrength,
                        compact = true,
                        onClick = onClose
                    )
               }
                Spacer(modifier = Modifier.height(8.dp))
                GlassCard(palette, glassOpacity, dropletStrength, Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(fileName, fontSize = (12 * fontScale).sp, color = palette.muted)
                        if (sheet.printed.isNotBlank()) {
                            Text("打印时间 ${sheet.printed}", fontSize = (12 * fontScale).sp, color = palette.muted)
                       }
                        Text(
                            text = "实点 $counted / $total 件 · 还有 $pending 项没对",
                            fontSize = (15 * fontScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.text
                        )
                        if (mismatch > 0) {
                            Text("有 $mismatch 项数量不符", fontSize = (13 * fontScale).sp, color = badColor)
                       }
                        if (message.isNotBlank()) {
                            Text(
                                text = message,
                                fontSize = (13.5 * fontScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (message.startsWith("✓")) okColor else badColor
                            )
                       }
                   }
               }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassActionButton(
                        text = "扫条码打钩",
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        sheenStrength = dropletStrength,
                        emphasized = true,
                        modifier = Modifier.weight(1f),
                        onClick = onScan
                    )
                    GlassActionButton(
                        text = if (onlyPending) "只看未对 ✓" else "只看未对",
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        sheenStrength = dropletStrength,
                        emphasized = onlyPending,
                        modifier = Modifier.weight(1f),
                        onClick = { onlyPending = !onlyPending }
                    )
               }
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(shown, key = { it.row }) { item ->
                        val n = counts[item.row]
                        val state = when (n) {
                            null -> 0
                            item.qty -> 1
                            else -> 2
                       }
                        val scanned = item.serials.count { ticked.containsKey(it.row) }
                        val shape = RoundedCornerShape(14.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(
                                    when (state) {
                                        1 -> okColor.copy(alpha = 0.14f)
                                        2 -> badColor.copy(alpha = 0.16f)
                                        else -> if (palette.isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.04f)
                                   }
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (state == 1) okColor else if (state == 2) badColor else Color.Transparent)
                                        .border(1.5.dp, if (state == 0) palette.muted else Color.Transparent, RoundedCornerShape(10.dp))
                                        .clickable { onToggleItem(item) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (state != 0) {
                                        Text(
                                            text = if (state == 1) "✓" else "!",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (18 * fontScale).sp
                                        )
                                   }
                               }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            expanded = if (item.row in expanded) expanded - item.row else expanded + item.row
                                       }
                                ) {
                                    Text(
                                        text = item.name.removePrefix("CS-").trim(),
                                        fontSize = (13.5 * fontScale).sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.text
                                    )
                                    Text(
                                        text = "表上 ${item.qty}" +
                                            (if (n != null && n != item.qty) " → 实点 $n" else "") +
                                            (if (item.serials.isNotEmpty()) {
                                                " · 序号 $scanned/${item.serials.size} " + if (item.row in expanded) "▲" else "▼"
                                            } else ""),
                                        fontSize = (11.5 * fontScale).sp,
                                        color = if (state == 2) badColor else palette.muted
                                    )
                               }
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, palette.muted.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                        .clickable {
                                            editInput = (n ?: if (scanned > 0) scanned else item.qty).toString()
                                            editItem = item
                                       }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text("数量不符", fontSize = (11.5 * fontScale).sp, color = palette.muted)
                               }
                           }
                            if (item.row in expanded) {
                                item.serials.forEach { serial ->
                                    val on = ticked.containsKey(serial.row)
                                    Text(
                                        text = (if (on) "✓  " else "○  ") + serial.code,
                                        fontSize = (14 * fontScale).sp,
                                        color = if (on) okColor else palette.text,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onToggleSerial(item, serial) }
                                            .padding(start = 48.dp, top = 9.dp, bottom = 3.dp)
                                    )
                               }
                           }
                       }
                   }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (extra.isNotEmpty()) {
                                Text(
                                    "扫到但表里没有（手机盒有两个 IMEI，扫错的点一下删掉）",
                                    fontSize = (12 * fontScale).sp,
                                    color = badColor
                                )
                                extra.forEach { code ->
                                    Text(
                                        text = "✕  $code",
                                        fontSize = (13 * fontScale).sp,
                                        color = palette.text,
                                        modifier = Modifier.fillMaxWidth().clickable { onRemoveExtra(code) }.padding(vertical = 6.dp)
                                    )
                               }
                           }
                       }
                   }
               }

                Spacer(modifier = Modifier.height(8.dp))
                GlassActionButton(
                    text = if (pending == 0) "完成，发给业务" else "还有 $pending 项没对",
                    palette = palette,
                    glassOpacity = glassOpacity,
                    fontScale = fontScale,
                    sheenStrength = dropletStrength,
                    emphasized = pending == 0,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { if (pending == 0) onSend() }
                )
                Spacer(modifier = Modifier.height(10.dp))
           }

            editItem?.let { target ->
                FrostedGlassModal(
                    title = "实点数量",
                    palette = palette,
                    glassOpacity = glassOpacity,
                    fontScale = fontScale,
                    dropletStrength = dropletStrength,
                    confirmText = "确定",
                    onDismiss = { editItem = null },
                    onConfirm = {
                        editInput.toIntOrNull()?.let { onSetCount(target, it) }
                        editItem = null
                    },
                    dismissText = "取消",
                    onDismissAction = { editItem = null },
                    solid = true
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${target.name} · 表上 ${target.qty}", fontSize = (13.5 * fontScale).sp, color = palette.text)
                        if (target.serials.isNotEmpty()) {
                            Text("先把在场的序号打钩，就能知道缺哪一台", fontSize = (12 * fontScale).sp, color = palette.muted)
                       }
                        LiquidInput(
                            value = editInput,
                            onValueChange = { s -> editInput = s.filter { c -> c.isDigit() }.take(4) },
                            placeholder = "0",
                            palette = palette,
                            fontScale = fontScale
                        )
                   }
               }
           }
       }
   }
}

@Composable
fun VivoLiquidGlassApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    val appScope = rememberCoroutineScope()
    val timeFmt = remember { DateTimeFormatter.ofPattern("HH:mm:ss") }

    var lastCrashLog by remember { mutableStateOf(prefs.getString(KEY_LAST_CRASH, "") ?: "") }
    var isDark by remember { mutableStateOf(prefs.getBoolean("is_dark", true)) }

    var customBgPath by remember { mutableStateOf(prefs.getString("custom_bg_path", "") ?: "") }
    val customBgBitmap = remember(customBgPath) { loadCustomBackgroundBitmap(customBgPath) }
    var glassBlur by remember { mutableFloatStateOf(prefs.getFloat("glass_blur", 1f).coerceIn(0f, 1f)) }
    var themeMode by remember { mutableIntStateOf(prefs.getInt("glass_theme", 0).coerceIn(0, 2)) }
    var showGlassPanel by remember { mutableStateOf(false) }
    var showWallPanel by remember { mutableStateOf(false) }
    // 有背景照片时按照片亮度决定：亮照片 = 白色磨砂玻璃 + 深色字；暗照片 = 深色玻璃 + 白字
    val lightPhoto = remember(customBgBitmap) { customBgBitmap != null && photoLuminance(customBgBitmap) > 0.45f }
    val sharpImage = remember(customBgBitmap) { customBgBitmap?.asImageBitmap() }
    val frostImage by produceState<ImageBitmap?>(null, customBgBitmap, glassBlur) {
        val src = customBgBitmap
        value = if (src == null) {
            null
        } else {
            delay(80)
            withContext(Dispatchers.Default) { makeFrostBitmap(src, glassBlur).asImageBitmap() }
        }
    }
    val darkGlass = themeMode == 2 || (themeMode == 0 && !lightPhoto)
    val palette = when {
        customBgBitmap == null -> getLiquidPalette(isDark)
        !darkGlass -> getLiquidPalette(false).copy(
            text = Color(0xFF0B1220),
            muted = Color(0xFF1F2A3D),
            accent = Color(0xFF004FB3),
            onPhoto = true
        )
        else -> getLiquidPalette(true).copy(
            muted = Color(0xFFE5E7EB),
            accent = Color(0xFF7CC0FF),
            onPhoto = true
        )
    }
    var bgScale by remember { mutableFloatStateOf(prefs.getFloat("bg_scale", 1.0f).coerceIn(0.5f, 2.2f)) }
    var bgOffsetX by remember { mutableFloatStateOf(prefs.getFloat("bg_offset_x", 0f).coerceIn(-1f, 1f)) }
    var bgOffsetY by remember { mutableFloatStateOf(prefs.getFloat("bg_offset_y", 0f).coerceIn(-1f, 1f)) }
    var bgDimAlpha by remember { mutableFloatStateOf(prefs.getFloat("bg_dim_alpha", 0f).coerceIn(0f, 0.85f)) }
    var bgFitFull by remember { mutableStateOf(prefs.getBoolean("bg_fit_full", true)) }

    val bgPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = importCustomBackgroundToAppStorage(context, uri)
            if (!savedPath.isNullOrBlank()) {
                customBgPath = savedPath
                bgScale = 1.0f
                bgOffsetX = 0f
                bgOffsetY = 0f
                prefs.edit()
                    .putString("custom_bg_path", savedPath)
                    .putFloat("bg_scale", 1.0f)
                    .putFloat("bg_offset_x", 0f)
                    .putFloat("bg_offset_y", 0f)
                    .apply()
                Toast.makeText(context, "背景照片已设置，可在下方调节缩放与位置", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "读取照片失败", Toast.LENGTH_SHORT).show()
           }
       }
   }

    var lang by remember { mutableStateOf(prefs.getString("app_lang", "zh") ?: "zh") }
    val ui = getUiStrings(lang)
    var glassOpacity by remember { mutableFloatStateOf(prefs.getFloat("btn_opacity", 0.2f)) }
    var fontScale by remember { mutableFloatStateOf(prefs.getFloat("font_scale", 1f)) }
    var dropletStrength by remember { mutableFloatStateOf(prefs.getFloat("droplet_strength", 1f)) }
    val shinyPalette = palette.copy(shine = dropletStrength)
    var autoSyncCloud by remember { mutableStateOf(prefs.getBoolean("auto_sync_cloud", true)) }

    var googleLoggedIn by remember { mutableStateOf(prefs.getBoolean("google_logged_in", false)) }
    var showLoginDialog by remember { mutableStateOf(!googleLoggedIn) }
    var googleEmail by remember { mutableStateOf(prefs.getString("google_email", "") ?: "") }
    var googleDisplayName by remember { mutableStateOf(prefs.getString("google_name", "") ?: "") }
    var currentStore by remember {
        mutableStateOf(findStoreById(prefs.getString("active_store_id", ALLOWED_STORES.first().id)))
   }
    var currentRole by remember {
        mutableStateOf(UserRole.fromCode(prefs.getString("active_role", UserRole.MANAGER.code)))
   }
    val isManager = currentRole == UserRole.MANAGER
    val isStaffSpaceLocked = googleLoggedIn && !isManager

    val lockedManagerStores = remember { mutableStateMapOf<String, Boolean>() }
    val lockedManagerEmails = remember { mutableStateMapOf<String, String>() }

    var topRightTapCount by remember { mutableIntStateOf(0) }
    var lastTopRightTapMs by remember { mutableLongStateOf(0L) }
    var showAdminPasswordDialog by remember { mutableStateOf(false) }
    var adminPasswordInput by remember { mutableStateOf("") }
    var showAdminUnlockPage by remember { mutableStateOf(false) }
    var showDeleteAccountConfirm by remember { mutableStateOf(false) }

    var currentTab by remember { mutableIntStateOf(0) }
    var lastMainTab by remember { mutableIntStateOf(0) }
    var showRosterMore by remember { mutableStateOf(false) }
    var showAddPhone by remember { mutableStateOf(false) }
    var showRecords by remember { mutableStateOf(false) }
    var stockPageMode by remember { mutableStateOf(StockPageMode.PHONES) }
    var showReleaseNotes by remember { mutableStateOf(false) }
    var showLinkQrDialog by remember { mutableStateOf(false) }
    var showCrashDialog by remember { mutableStateOf(false) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }

    var returnTargetItem by remember { mutableStateOf<Pair<StoreStockItem, Boolean>?>(null) }
    var returnQty by remember { mutableIntStateOf(1) }
    var showInstallmentReminder by remember { mutableStateOf(false) }

    var sheetUrl by remember {
        mutableStateOf(prefs.getString("sheet_url", DEFAULT_SCRIPT_URL)?.ifBlank { DEFAULT_SCRIPT_URL } ?: DEFAULT_SCRIPT_URL)
   }
    fun effectiveSyncUrl(): String = if (isManager && sheetUrl.isNotBlank()) sheetUrl.trim() else DEFAULT_SCRIPT_URL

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

    // ===== 每日盘点 / 开关店现金 =====
    val todayStr = LocalDate.now().toString()
    val dailyCounted = remember { mutableStateMapOf<String, Int>() }
    val dailyExpected = remember { mutableStateMapOf<String, Int>() }
    var dailyDone by remember { mutableStateOf("") }               // "姓名|HH:mm"，空 = 今天还没完成
    var dailyCheckOpen by remember { mutableStateOf(false) }
    var cashDialogType by remember { mutableStateOf<String?>(null) } // "open" / "close"
    var showDailyPrompt by remember { mutableStateOf(false) }
    var dailySnoozeUntilMs by remember { mutableLongStateOf(0L) }
    var dailyRefresh by remember { mutableIntStateOf(0) }
    var liteOverride by remember { mutableStateOf<Boolean?>(null) }

    fun tr(zh: String, en: String, ms: String): String = trLang(lang, zh, en, ms)
    fun dcKey(suffix: String) = "dc_${currentStore.id}_${todayStr}_$suffix"
    fun cashKey(type: String) = "cash_${currentStore.id}_${todayStr}_$type"
    fun whoAmI(): String = googleDisplayName.ifBlank { googleEmail }.ifBlank { "Staff" }
    fun nowHm(): String = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
    fun saveDailyCounted() {
        val o = JSONObject()
        dailyCounted.forEach { (k, v) -> o.put(k, v) }
        val e = JSONObject()
        dailyExpected.forEach { (k, v) -> e.put(k, v) }
        prefs.edit().putString(dcKey("counted"), o.toString()).putString(dcKey("expected"), e.toString()).apply()
   }
    fun readCash(type: String): JSONObject? {
        val raw = prefs.getString(cashKey(type), "") ?: ""
        if (raw.isBlank()) return null
        return try {
            JSONObject(raw)
        } catch (_: Exception) {
            null
       }
   }
    fun snoozeDailyPrompt() {
        dailySnoozeUntilMs = System.currentTimeMillis() + 30 * 60_000L
        showDailyPrompt = false
   }

    // ----- 自动上传：没网络先存在手机里，之后自己重试，员工不用管 -----
    val remoteLog = remember { mutableStateListOf<DailyRecord>() }
    var logFailed by remember { mutableStateOf(false) }
    var logLoading by remember { mutableStateOf(false) }
    var uploadingLog by remember { mutableStateOf(false) }

    fun readQueue(): List<String> =
        try {
            val arr = JSONArray(prefs.getString("upload_queue", "[]") ?: "[]")
            (0 until arr.length()).map { arr.getString(it) }
        } catch (_: Exception) {
            emptyList()
       }
    fun writeQueue(list: List<String>) {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        prefs.edit().putString("upload_queue", arr.toString()).apply()
   }
    fun loadDailyLog(after: () -> Unit = {}) {
        val storeId = currentStore.id
        logLoading = true
        fetchDailyLog(effectiveSyncUrl(), storeId) { list ->
            logLoading = false
            if (storeId == currentStore.id) {
                logFailed = list == null
                if (list != null) {
                    remoteLog.clear()
                    remoteLog.addAll(list)
                    // 别的手机已经盘过，这台也算完成
                    val t = LocalDate.now().toString()
                    val check = list.firstOrNull { it.date == t && it.type == "check" }
                    if (check != null && dailyDone.isBlank()) dailyDone = "${check.by}|${check.time}"
               }
                after()
           }
       }
   }
    fun flushUploads() {
        if (uploadingLog) return
        val first = readQueue().firstOrNull() ?: return
        uploadingLog = true
        postDailyLog(effectiveSyncUrl(), first) { ok ->
            uploadingLog = false
            if (ok) {
                writeQueue(readQueue().filter { it != first })
                dailyRefresh++
                loadDailyLog()
                flushUploads()
            } else {
                // 这条传不上就排到后面，别挡住别的
                val queue = readQueue()
                if (first in queue) writeQueue(queue.filter { it != first } + first)
           }
       }
   }
    fun recordDaily(type: String, total: Double, summary: String) {
        val payload = JSONObject().apply {
            put("action", "daily_log")
            put("storeId", currentStore.id)
            put("date", LocalDate.now().toString())
            put("type", type)
            put("by", whoAmI())
            put("time", nowHm())
            put("total", total)
            put("summary", summary)
        }.toString()
        writeQueue(readQueue().filterNot { isSameDailySlot(it, payload) } + payload)
        dailyRefresh++
        flushUploads()
   }
    // 今天的现金：还没传上去的用手机里的，否则以云端（可能是别的手机登记的）为准
    fun cashInfo(type: String): Triple<Double, String, String>? {
        val slot = JSONObject().put("storeId", currentStore.id).put("date", todayStr).put("type", type).toString()
        val waiting = readQueue().any { isSameDailySlot(it, slot) }
        val remote = remoteLog.firstOrNull { it.date == todayStr && it.type == type }
        if (remote != null && !waiting) return Triple(remote.total, remote.by, remote.time)
        return readCash(type)?.let { Triple(it.optDouble("total", 0.0), it.optString("by"), it.optString("at")) }
   }

    // 今天几个人上班：只有 1 个人时，盘点自动变成"精简盘点"（只必须点手机）
    val workingToday = (0..3).count { i ->
        when ((shifts["${i}_$todayStr"] ?: "").trim().lowercase(Locale.ROOT)) {
            "full day", "full", "全天", "早晚", "早班", "m", "morning", "晚班", "n", "night" -> true
            else -> false
       }
   }
    val liteMode = liteOverride ?: (workingToday == 1)

    // 读取今天已经点过的记录（切换门店 / 过了午夜都会重新读）
    LaunchedEffect(currentStore.id, todayStr) {
        dailyCounted.clear()
        val raw = prefs.getString(dcKey("counted"), "") ?: ""
        if (raw.isNotBlank()) {
            try {
                val o = JSONObject(raw)
                o.keys().forEach { k -> dailyCounted[k] = o.optInt(k, 0) }
            } catch (_: Exception) {
           }
       }
        dailyExpected.clear()
        try {
            val e = JSONObject(prefs.getString(dcKey("expected"), "{}") ?: "{}")
            e.keys().forEach { k -> dailyExpected[k] = e.optInt(k, 0) }
        } catch (_: Exception) {
       }
        remoteLog.clear()
        dailyDone = prefs.getString(dcKey("done"), "") ?: ""
        liteOverride = null

        // 只保留最近 60 天的记录
        val cutoff = LocalDate.now().minusDays(60)
        val editor = prefs.edit()
        for (k in prefs.all.keys) {
            if (!(k.startsWith("dc_") || k.startsWith("cash_"))) continue
            val m = Regex("\\d{4}-\\d{2}-\\d{2}").find(k) ?: continue
            val d: LocalDate = try {
                LocalDate.parse(m.value)
            } catch (_: Exception) {
                continue
           }
            if (d.isBefore(cutoff)) editor.remove(k)
       }
        editor.apply()
   }

    LaunchedEffect(currentTab, currentStore.id) {
        if (currentTab == 3) {
            flushUploads()
            loadDailyLog()
       }
   }

    // 过了 9:30 还没完成开店盘点，就弹出提醒（每 30 秒检查一次）
    LaunchedEffect(currentStore.id, googleLoggedIn) {
        while (true) {
            flushUploads()
            val nowT = LocalTime.now()
            val d = LocalDate.now().toString()
            val doneRaw = prefs.getString("dc_${currentStore.id}_${d}_done", "") ?: ""
            if (googleLoggedIn && doneRaw.isBlank() &&
                !nowT.isBefore(DAILY_CHECK_TIME) && nowT.isBefore(LocalTime.of(14, 0)) &&
                System.currentTimeMillis() >= dailySnoozeUntilMs && !dailyCheckOpen && !showDailyPrompt
            ) {
                // 先看云端：别的手机可能已经盘过了
                loadDailyLog {
                    if (remoteLog.none { it.date == d && it.type == "check" } && !dailyCheckOpen) showDailyPrompt = true
               }
           }
            delay(30_000L)
       }
   }

    // ===== 对货表 =====
    var auditSheet by remember { mutableStateOf<AuditSheet?>(null) }
    var auditName by remember { mutableStateOf("") }
    val auditTicked = remember { mutableStateMapOf<Int, Boolean>() }
    val auditCounts = remember { mutableStateMapOf<Int, Int>() }
    val auditExtra = remember { mutableStateListOf<String>() }
    var auditOpen by remember { mutableStateOf(false) }
    var auditMessage by remember { mutableStateOf("") }

    fun auditFile() = File(context.filesDir, "audit_${currentStore.id}.xlsx")
    fun saveAudit() {
        val ticks = JSONArray()
        auditTicked.keys.forEach { ticks.put(it) }
        val counts = JSONObject()
        auditCounts.forEach { (k, v) -> counts.put(k.toString(), v) }
        val extra = JSONArray()
        auditExtra.forEach { extra.put(it) }
        val o = JSONObject().put("name", auditName).put("ticked", ticks).put("counts", counts).put("extra", extra)
        prefs.edit().putString("audit_${currentStore.id}", o.toString()).apply()
   }
    fun clearAuditProgress() {
        auditTicked.clear()
        auditCounts.clear()
        auditExtra.clear()
        auditMessage = ""
   }
    // 进度一直存在手机里，关掉 app 回来接着对
    LaunchedEffect(currentStore.id) {
        auditSheet = null
        auditOpen = false
        clearAuditProgress()
        val file = auditFile()
        if (!file.exists()) return@LaunchedEffect
        try {
            auditSheet = parseAuditSheet(file.readBytes())
            val o = JSONObject(prefs.getString("audit_${currentStore.id}", "{}") ?: "{}")
            auditName = o.optString("name", "stock.xlsx")
            o.optJSONArray("ticked")?.let { a -> for (i in 0 until a.length()) auditTicked[a.getInt(i)] = true }
            o.optJSONObject("counts")?.let { c -> c.keys().forEach { k -> auditCounts[k.toInt()] = c.getInt(k) } }
            o.optJSONArray("extra")?.let { a -> for (i in 0 until a.length()) auditExtra.add(a.getString(i)) }
        } catch (_: Exception) {
       }
   }
    val auditPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("打不开")
                val parsed = parseAuditSheet(bytes)
                val file = auditFile()
                // 同一份表再导入一次，保留原本的进度
                val same = file.exists() && file.readBytes().contentEquals(bytes)
                if (!same) {
                    file.writeBytes(bytes)
                    clearAuditProgress()
               }
                auditSheet = parsed
                auditName = pickedFileName(context, uri)
                saveAudit()
                auditOpen = true
            } catch (e: Exception) {
                Toast.makeText(context, "读不了这个文件：${e.message}", Toast.LENGTH_LONG).show()
           }
       }
   }
    fun toggleAuditItem(item: AuditItem) {
        if (auditCounts.containsKey(item.row)) {
            auditCounts.remove(item.row)
            item.serials.forEach { auditTicked.remove(it.row) }
        } else {
            auditCounts[item.row] = item.qty
            item.serials.forEach { auditTicked[it.row] = true }
       }
        saveAudit()
   }
    fun toggleAuditSerial(item: AuditItem, serial: AuditSerial) {
        if (auditTicked.remove(serial.row) == null) auditTicked[serial.row] = true
        if (item.serials.all { auditTicked.containsKey(it.row) }) auditCounts[item.row] = item.qty
        else auditCounts.remove(item.row)
        saveAudit()
   }
    fun handleAuditCode(raw: String) {
        val code = raw.filter { it.isLetterOrDigit() }.uppercase(Locale.ROOT)
        val sheet = auditSheet ?: return
        if (code.isEmpty()) return
        for (item in sheet.items) {
            val serial = item.serials.firstOrNull { it.code.uppercase(Locale.ROOT) == code } ?: continue
            if (auditTicked.containsKey(serial.row)) {
                auditMessage = "扫过了：${item.name}"
            } else {
                auditTicked[serial.row] = true
                val done = item.serials.count { auditTicked.containsKey(it.row) }
                if (done == item.serials.size) auditCounts[item.row] = item.qty
                auditMessage = "✓ ${item.name}（$done/${item.serials.size}）"
                saveAudit()
           }
            return
       }
        if (code !in auditExtra) {
            auditExtra.add(code)
            saveAudit()
       }
        auditMessage = "表里没有：$code"
   }
    // 扫完一个自动开下一个，按返回键才停
    fun scanAudit() {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_CODE_128, Barcode.FORMAT_CODE_39)
            .enableAutoZoom()
            .build()
        GmsBarcodeScanning.getClient(context, options).startScan()
            .addOnSuccessListener { barcode ->
                handleAuditCode(barcode.rawValue.orEmpty())
                Toast.makeText(context, auditMessage, Toast.LENGTH_SHORT).show()
                scanAudit()
           }
            .addOnFailureListener { e ->
                Toast.makeText(context, "扫码打不开：${e.message}", Toast.LENGTH_LONG).show()
           }
   }
    fun sendAudit() {
        val sheet = auditSheet ?: return
        val ticked = auditTicked.keys.toSet()
        val counts = auditCounts.toMap()
        val diffs = auditDiffs(sheet, ticked, counts)
        val total = sheet.items.sumOf { it.qty }
        val counted = sheet.items.sumOf { counts[it.row] ?: 0 }
        val result = "表上 $total 件 · 实点 $counted 件 · " + if (diffs.isEmpty()) "全部相符" else "不符 ${diffs.size} 项"
        try {
            val footer = mutableListOf("对货：${whoAmI()}  ${LocalDate.now()} ${nowHm()}", result)
            footer.addAll(diffs)
            if (auditExtra.isNotEmpty()) footer.add("扫到但表里没有：${auditExtra.joinToString(", ")}")
            val bytes = writeAuditXlsx(auditFile().readBytes(), sheet, auditMarks(sheet, ticked, counts), footer)
            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            val baseName = auditName.substringBeforeLast('.').replace(Regex("[^\\p{L}\\p{N} ._-]"), "_")
            val out = File(dir, "${baseName}_checked.xlsx")
            out.writeBytes(bytes)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", out)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = XLSX_MIME
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
           }
            context.startActivity(Intent.createChooser(send, "发给业务").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            recordDaily("audit", diffs.size.toDouble(), "$auditName · $result" + diffs.joinToString("") { "；$it" })
        } catch (e: Exception) {
            Toast.makeText(context, "导出失败：${e.message}", Toast.LENGTH_LONG).show()
       }
   }

    var localMutationUntilMs by remember { mutableLongStateOf(0L) }
    var isPushingToSheet by remember { mutableStateOf(false) }
    val deletedItemKeys = remember { mutableStateMapOf<String, Long>() }

    // ---------- 拍单记录贴膜 ----------
    var showScanSource by remember { mutableStateOf(false) }
    var showSaleDialog by remember { mutableStateOf(false) }
    var isScanning by remember { mutableStateOf(false) }
    var isSavingSale by remember { mutableStateOf(false) }
    var saleInvoice by remember { mutableStateOf("") }
    var saleDate by remember { mutableStateOf("") }
    var saleDtp by remember { mutableStateOf("") }
    var salePromoter by remember { mutableStateOf("") }
    var pickingPromoter by remember { mutableStateOf(false) }
    val salePrices = remember { mutableStateListOf<Int>() }
    val saleLines = remember { mutableStateListOf<SaleLine>() }
    var pickingLine by remember { mutableIntStateOf(-1) }
    var pickSearch by remember { mutableStateOf("") }
    var saleError by remember { mutableStateOf("") }
    var saleScanned by remember { mutableStateOf("") }

    fun aliasKey(desc: String) = "alias_${desc.uppercase(Locale.ROOT).filter { it.isLetterOrDigit() }}"

    fun toSaleLine(item: ReceiptItem): SaleLine {
        // 以前手动选过的，优先用
        val saved = prefs.getString(aliasKey(item.desc), null)?.split("|")
        if (saved != null && saved.size == 3) {
            return SaleLine(item.desc, item.qty, saved[0] == "A", saved[1], saved[2])
       }
        val phone = matchPhone(item.desc, phoneStocks)
        if (phone != null) return SaleLine(item.desc, item.qty, false, phone.model, phone.color)
        val upper = item.desc.uppercase()
if (upper.contains("S/PHONE") || upper.contains("SMARTPHONE")) {
    return SaleLine(item.desc, item.qty, false, "", "")
}
val acc = matchAccessory(item.desc, accessoryStocks)
return SaleLine(item.desc, item.qty, true, acc?.model ?: "", acc?.color ?: "")
   }

    fun findFilmStock(): StoreStockItem? = accessoryStocks.firstOrNull {
        val key = it.model.uppercase(Locale.ROOT).filter { c -> c.isLetterOrDigit() }
        key.contains("ROCKSPACE") && key.contains("HD")
   }
    var expandedAccId by remember { mutableStateOf("") }
    var showAccAddDialog by remember { mutableStateOf(false) }

    fun handleReceipt(uri: Uri) {
        isScanning = true
        scanReceiptImage(context, uri) { scan, err ->
            isScanning = false
            if (scan == null) {
                Toast.makeText(context, err ?: "识别失败", Toast.LENGTH_LONG).show()
                return@scanReceiptImage
           }
            saleInvoice = scan.invoiceNo
            saleDate = scan.date.ifBlank { LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) }
            saleDtp = ""
            saleError = ""
            salePrices.clear()
            salePrices.addAll(scan.prices)
            saleLines.clear()
            saleLines.addAll(scan.items.map { toSaleLine(it) })
            // 名字跟着登录账号
            salePromoter = prefs.getString("promoter_${googleEmail.lowercase(Locale.ROOT)}", "") ?: ""
            pickingPromoter = salePromoter.isBlank()
            showSaleDialog = true
       }
   }

    val receiptCamera = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { taken -> if (taken) handleReceipt(receiptPhotoUri(context)) }

    val receiptPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> if (uri != null) handleReceipt(uri) }


    // ===== 来货拍单 =====
    var showReceiveSource by remember { mutableStateOf(false) }
    var showReceiveDialog by remember { mutableStateOf(false) }
    var isReading by remember { mutableStateOf(false) }
    var isReceiving by remember { mutableStateOf(false) }
    var receiveDoc by remember { mutableStateOf("") }
    var receiveRemark by remember { mutableStateOf("") }
    var receiveError by remember { mutableStateOf("") }
    var receiveScanned by remember { mutableStateOf("") }
    var receivePicking by remember { mutableIntStateOf(-1) }
    var receiveSearch by remember { mutableStateOf("") }
    val receiveWarnings = remember { mutableStateListOf<String>() }
    val receiveLines = remember { mutableStateListOf<ReceiveLine>() }

    fun toReceiveLine(item: DeliveryItem): ReceiveLine {
        val text = deliveryMatchText(item.name)
        val list = if (item.isPhone) phoneStocks.toList() else accessoryStocks.toList()
        // 以前手动选过的，优先用
        val saved = prefs.getString(aliasKey(item.name), null)?.split("|")
        if (saved != null && saved.size == 3) return ReceiveLine(item, saved[1], saved[2])
        val found = if (item.isPhone) matchPhone(text, list) else matchAccessory(text, list)
        return ReceiveLine(item, found?.model ?: "", found?.color ?: "")
   }

    fun handleDelivery(uri: Uri) {
        isReading = true
        scanDeliveryImage(context, uri) { note, err ->
            isReading = false
            if (note == null || note.items.isEmpty()) {
                Toast.makeText(context, err ?: "看不到货品行，请把整张单拍清楚一点", Toast.LENGTH_LONG).show()
                return@scanDeliveryImage
           }
            receiveDoc = note.docNo
            receiveRemark = note.remark
            receiveError = ""
            receiveScanned = ""
            receiveWarnings.clear()
            receiveWarnings.addAll(note.warnings)
            receiveLines.clear()
            receiveLines.addAll(note.items.map { toReceiveLine(it) })
            showReceiveDialog = true
            if (note.docNo.isNotBlank()) {
                checkInvoiceScanned(effectiveSyncUrl(), note.docNo) { by ->
                    if (receiveDoc == note.docNo) receiveScanned = by
               }
           }
       }
   }

    val deliveryCamera = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { taken -> if (taken) handleDelivery(receiptPhotoUri(context)) }
    val deliveryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> if (uri != null) handleDelivery(uri) }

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
    var newPhoneQty by remember { mutableStateOf("1") }

    var accSearch by remember { mutableStateOf("") }
    var newAccModel by remember { mutableStateOf("") }
    var newAccColor by remember { mutableStateOf("") }
    var newAccType by remember { mutableStateOf("EARPHONE") }
    var newAccQty by remember { mutableStateOf("1") }

    var rosterHint by remember { mutableStateOf("") }
    var isPullingFromSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        ALLOWED_STORES.forEach { st ->
            lockedManagerStores[st.id] = prefs.getBoolean("mgr_locked_${st.id}", false)
            lockedManagerEmails[st.id] = prefs.getString("mgr_email_${st.id}", "") ?: ""
       }
   }

    fun markLocalMutation() {
        localMutationUntilMs = System.currentTimeMillis() + LOCAL_MUTATION_GRACE_MS
   }

    fun setStoreManagerLock(storeId: String, locked: Boolean, email: String = "") {
        lockedManagerStores[storeId] = locked
        lockedManagerEmails[storeId] = if (locked) email.trim().lowercase(Locale.ROOT) else ""
        prefs.edit()
            .putBoolean("mgr_locked_$storeId", locked)
            .putString("mgr_email_$storeId", if (locked) email.trim().lowercase(Locale.ROOT) else "")
            .apply()
   }

    fun handleTopRightSecretTap() {
        if (isStaffSpaceLocked) {
            Toast.makeText(context, "店员空间已锁定当前门店与身份", Toast.LENGTH_SHORT).show()
            return
       }
        val now = System.currentTimeMillis()
        if (now - lastTopRightTapMs > 2500L) {
            topRightTapCount = 1
        } else {
            topRightTapCount += 1
       }
        lastTopRightTapMs = now
        if (topRightTapCount in 6..9) {
            Toast.makeText(context, "再点 ${10 - topRightTapCount} 次进入验证", Toast.LENGTH_SHORT).show()
        } else if (topRightTapCount >= 10) {
            topRightTapCount = 0
            adminPasswordInput = ""
            showAdminPasswordDialog = true
       }
   }

    fun storePrefix(storeId: String): String = "store_${storeId}_"

    fun loadStoreSpaceData(storeId: String) {
        val p = storePrefix(storeId)
        val defaultStaffs = listOf("Staff 1", "Staff 2", "Staff 3", "Staff 4")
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
            ).filter { !isAccessoryItem(it.category, it.model, it.itemType) }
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

    fun isDeletedKeyActive(key: String, nowMs: Long): Boolean {
        val exp = deletedItemKeys[key] ?: return false
        if (nowMs > exp) {
            deletedItemKeys.remove(key)
            return false
       }
        return true
   }

    fun applyRemoteSnapshot(
    remotePhones: List<StoreStockItem>?,
    remoteAcc: List<StoreStockItem>?,
    remoteShifts: Map<String, String>?,
    remoteNames: Map<Int, String>?
) {
    val nowMs = System.currentTimeMillis()
    if (!remotePhones.isNullOrEmpty()) {
        val cleanPhones = remotePhones.filter { p ->
            val k = buildStockDedupKey(p.category, p.model, p.color, false)
            !isDeletedKeyActive(k, nowMs)
       }
        phoneStocks.clear()
        phoneStocks.addAll(cleanPhones)
   }
    if (!remoteAcc.isNullOrEmpty()) {
        val cleanAcc = remoteAcc.filter { a ->
            val k = buildStockDedupKey(a.category, a.model, a.color, true)
            !isDeletedKeyActive(k, nowMs)
       }
        accessoryStocks.clear()
        accessoryStocks.addAll(cleanAcc)
   }
    if (!remoteShifts.isNullOrEmpty()) {
        shifts.clear()
        shifts.putAll(remoteShifts)
   }
    if (!remoteNames.isNullOrEmpty()) {
        for (i in 0..3) {
            val cleanName = remoteNames[i]?.trim()
            if (!cleanName.isNullOrEmpty()) {
                staffNames[i] = cleanName
           }
       }
   }
    saveStoreSpaceData(currentStore.id)
}
    fun triggerSyncPush(changes: List<StockChange> = emptyList()) {
        markLocalMutation()
        saveStoreSpaceData(currentStore.id)
        if (!autoSyncCloud) return
        isPushingToSheet = true
        pushGoogleSheetData(
            rawUrl = effectiveSyncUrl(),
            store = currentStore,
            phones = phoneStocks.toList(),
            accessories = accessoryStocks.toList(),
            shiftsMap = shifts.toMap(),
            staffNamesMap = staffNames.toMap(),
            changes = changes
        ) { ok, msg ->
            isPushingToSheet = false
            markLocalMutation()
            stockSyncMsg = if (ok) msg else "Push err: $msg"
            if (!ok) {
                Toast.makeText(context, "同步失败，请到设置按刷新，确认数字", Toast.LENGTH_LONG).show()
           }
       }
   }

    fun persistAll(pushCloud: Boolean = false) {
        saveStoreSpaceData(currentStore.id)
        prefs.edit().apply {
            putBoolean("is_dark", isDark)
            putString("custom_bg_path", customBgPath)
            putFloat("bg_scale", bgScale)
            putFloat("bg_offset_x", bgOffsetX)
            putFloat("bg_offset_y", bgOffsetY)
            putFloat("bg_dim_alpha", bgDimAlpha)
            putBoolean("bg_fit_full", bgFitFull)
            putString("app_lang", lang)
            putFloat("btn_opacity", glassOpacity)
            putFloat("glass_blur", glassBlur)
            putInt("glass_theme", themeMode)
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
        if (pushCloud && autoSyncCloud) {
            triggerSyncPush()
       }
   }

    fun pullFromSheetNow(showToast: Boolean = true, forceBypassGrace: Boolean = false) {
        if (isPullingFromSheet || isPushingToSheet) return
        if (!forceBypassGrace && System.currentTimeMillis() < localMutationUntilMs) {
            return
       }
        val targetUrl = effectiveSyncUrl()
        val targetStoreId = currentStore.id
        isPullingFromSheet = true
        pullGoogleSheetData(targetUrl, targetStoreId) { remotePhones, remoteAcc, remoteShifts, remoteNames, err ->
            isPullingFromSheet = false
            if (!forceBypassGrace && (isPushingToSheet || System.currentTimeMillis() < localMutationUntilMs)) {
                return@pullGoogleSheetData
           }
            val nowStr = LocalTime.now().format(timeFmt)
            if (err != null) {
                stockSyncMsg = "Sync err ($nowStr): $err"
                if (showToast) {
                    Toast.makeText(context, stockSyncMsg, Toast.LENGTH_SHORT).show()
               }
                return@pullGoogleSheetData
           }

            applyRemoteSnapshot(remotePhones, remoteAcc, remoteShifts, remoteNames)
            persistAll(pushCloud = false)
            stockSyncMsg = "Synced ($nowStr): ${phoneStocks.size}P / ${accessoryStocks.size}A / ${shifts.size}S"
            if (showToast) {
                Toast.makeText(context, "已同步 (${phoneStocks.size} 手机 · ${accessoryStocks.size} 配件)", Toast.LENGTH_SHORT).show()
           }
       }
   }

    LaunchedEffect(currentStore.id) {
        loadStoreSpaceData(currentStore.id)
        pullFromSheetNow(showToast = false, forceBypassGrace = true)
   }

    LaunchedEffect(googleLoggedIn, currentStore.id, isManager) {
        if (!googleLoggedIn) return@LaunchedEffect
        while (true) {
            delay(8000L)
            if (!isPullingFromSheet && !isPushingToSheet && System.currentTimeMillis() >= localMutationUntilMs) {
                pullFromSheetNow(showToast = false, forceBypassGrace = false)
           }
       }
   }

    fun applyReturnQuantity(item: StoreStockItem, isAccessory: Boolean, qtyToReturn: Int) {
        val safeQty = qtyToReturn.coerceIn(1, item.stock.coerceAtLeast(1))
        if (item.stock <= 0) {
            Toast.makeText(context, "当前库存为 0，无法退货", Toast.LENGTH_SHORT).show()
            return
       }
        val nextStock = (item.stock - safeQty).coerceAtLeast(0)
        val nextSold = (item.sold - safeQty).coerceAtLeast(0)
        val updated = item.copy(stock = nextStock, sold = nextSold)
        if (isAccessory) {
            val idx = accessoryStocks.indexOfFirst { it.id == item.id }
            if (idx >= 0) accessoryStocks[idx] = updated
        } else {
            val idx = phoneStocks.indexOfFirst { it.id == item.id }
            if (idx >= 0) phoneStocks[idx] = updated
       }
        Toast.makeText(context, "${ui.returnBtn} -$safeQty: ${item.model}", Toast.LENGTH_SHORT).show()
        triggerSyncPush(
            listOf(StockChange(item.model, item.color, nextStock - item.stock, nextSold - item.sold))
        )
   }

    fun deleteStockItem(item: StoreStockItem, isAccessory: Boolean) {
        val dedupKey = buildStockDedupKey(item.category, item.model, item.color, isAccessory)
        deletedItemKeys[dedupKey] = System.currentTimeMillis() + 60_000L
        markLocalMutation()

        if (isAccessory) {
            accessoryStocks.removeAll {
                it.id == item.id || buildStockDedupKey(it.category, it.model, it.color, true) == dedupKey
           }
        } else {
            phoneStocks.removeAll {
                it.id == item.id || buildStockDedupKey(it.category, it.model, it.color, false) == dedupKey
           }
       }
        saveStoreSpaceData(currentStore.id)
        Toast.makeText(context, "${ui.deleteBtn}: ${item.model}", Toast.LENGTH_SHORT).show()
        if (autoSyncCloud) {
            deleteGoogleSheetItem(effectiveSyncUrl(), currentStore, item, isAccessory) { _, msg ->
                markLocalMutation()
                stockSyncMsg = "${item.model} · $msg"
           }
       }
   }

    fun openInstallmentForm() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(INSTALLMENT_FORM_URL)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
           }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "URL", Toast.LENGTH_SHORT).show()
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
        updateStatusText = "${info.versionName} 0%"
        startInAppSilentDownload(
            context = context,
            apkUrl = info.apkUrl,
            onProgress = { pct ->
                updateStatusText = "${info.versionName} $pct%"
            },
            onDone = { ok, msg ->
                isDownloadingUpdate = false
                if (ok) {
                    updateStatusText = "请在弹窗确认安装"
                } else if (msg == "NEED_PERMISSION") {
                    updateStatusText = "请开启允许安装未知应用后重试"
                    Toast.makeText(context, "请开启“允许安装未知应用”后返回再点升级", Toast.LENGTH_LONG).show()
                } else {
                    val errText = msg ?: "更新失败"
                    updateStatusText = errText
                    Toast.makeText(context, errText, Toast.LENGTH_LONG).show()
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
            if (info.versionCode > LOCAL_VERSION_CODE && cleanApkUrl.isNotEmpty()) {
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

    fun finalizeSignIn(cleanEmail: String, cleanName: String, chosenStore: StoreBranch, chosenRole: UserRole) {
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

        if (chosenRole == UserRole.MANAGER) {
            setStoreManagerLock(chosenStore.id, true, cleanEmail)
            syncManagerLockRemote(effectiveSyncUrl(), chosenStore, cleanEmail, "claim_manager") { _, _, _, _ -> }
       }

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
        pullFromSheetNow(showToast = false, forceBypassGrace = true)
        Toast.makeText(
            context,
            "${chosenStore.displayName} · ${chosenRole.label(lang)}",
            Toast.LENGTH_SHORT
        ).show()
   }

    fun applyGoogleSignIn(emailInput: String, nameInput: String, chosenStore: StoreBranch, chosenRole: UserRole) {
        val effectiveStore = if (isStaffSpaceLocked) currentStore else chosenStore
        val effectiveRole = if (isStaffSpaceLocked) UserRole.STAFF else chosenRole

        val cleanEmail = emailInput.trim().lowercase(Locale.ROOT).ifEmpty { "${effectiveStore.id}@gmail.com" }
        val cleanName = nameInput.trim().ifEmpty {
            cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase(Locale.ROOT) }
       }

        val localLocked = lockedManagerStores[effectiveStore.id] == true
        val localLockedEmail = lockedManagerEmails[effectiveStore.id].orEmpty().trim().lowercase(Locale.ROOT)

        if (effectiveRole == UserRole.MANAGER && localLocked && localLockedEmail.isNotBlank() && localLockedEmail != cleanEmail) {
            Toast.makeText(
                context,
                "${effectiveStore.displayName} 店长已锁定为 $localLockedEmail，请以店员身份进入",
                Toast.LENGTH_LONG
            ).show()
            return
       }

        if (effectiveRole == UserRole.MANAGER) {
            syncManagerLockRemote(effectiveSyncUrl(), effectiveStore, cleanEmail, "check_manager") { remoteLocked, remoteMgrEmail, allowed, msg ->
                val normRemoteEmail = remoteMgrEmail.trim().lowercase(Locale.ROOT)
                if (remoteLocked && normRemoteEmail.isNotBlank()) {
                    setStoreManagerLock(effectiveStore.id, true, normRemoteEmail)
                    if (!allowed && normRemoteEmail != cleanEmail) {
                        Toast.makeText(
                            context,
                            msg.ifBlank { "${effectiveStore.displayName} 店长已锁定为 $normRemoteEmail，无法重复登录店长" },
                            Toast.LENGTH_LONG
                        ).show()
                        return@syncManagerLockRemote
                   }
               }
                finalizeSignIn(cleanEmail, cleanName, effectiveStore, effectiveRole)
           }
        } else {
            finalizeSignIn(cleanEmail, cleanName, effectiveStore, UserRole.STAFF)
       }
   }

    fun performSignOut() {
        appScope.launch {
            clearGoogleCredentialState(context)
            googleLoggedIn = false
            googleEmail = ""
            googleDisplayName = ""
            prefs.edit()
                .putBoolean("google_logged_in", false)
                .putString("google_email", "")
                .putString("google_name", "")
                .apply()
            showLoginDialog = true
            Toast.makeText(context, ui.signOutBtn, Toast.LENGTH_SHORT).show()
       }
   }

    fun performDeleteAccount() {
        appScope.launch {
            clearGoogleCredentialState(context)
            val targetStoreId = currentStore.id
            if (lockedManagerEmails[targetStoreId]?.equals(googleEmail, ignoreCase = true) == true) {
                setStoreManagerLock(targetStoreId, false, "")
                syncManagerLockRemote(effectiveSyncUrl(), currentStore, googleEmail, "unlock_manager") { _, _, _, _ -> }
           }
            googleLoggedIn = false
            googleEmail = ""
            googleDisplayName = ""
            prefs.edit()
                .putBoolean("google_logged_in", false)
                .putString("google_email", "")
                .putString("google_name", "")
                .apply()
            showDeleteAccountConfirm = false
            showLoginDialog = true
            Toast.makeText(context, ui.deleteAccountBtn, Toast.LENGTH_SHORT).show()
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
        markLocalMutation()
        saveStoreSpaceData(currentStore.id)
        if (isManager && autoSyncCloud) {
            triggerSyncPush()
       }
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
        markLocalMutation()
        saveStoreSpaceData(currentStore.id)
        if (isManager && autoSyncCloud) {
            triggerSyncPush()
       }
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
        markLocalMutation()
        saveStoreSpaceData(currentStore.id)
        if (isManager && autoSyncCloud) {
            triggerSyncPush()
       }

        val scopeName = when (scopeIdx) {
            0 -> ui.scopeDay
            2 -> ui.scopeMonth
            else -> ui.scopeWeek
       }
        rosterHint = "${ui.autoScheduleLabel} · $scopeName"
        Toast.makeText(context, rosterHint, Toast.LENGTH_SHORT).show()
   }

    val colorScheme = remember(palette) {
        if (palette.isDark) {
            darkColorScheme(
                primary = palette.accent,
                background = palette.pageBg,
                surface = palette.pageBg,
                onPrimary = Color.White,
                onBackground = palette.text,
                onSurface = palette.text
            )
        } else {
            lightColorScheme(
                primary = palette.accent,
                background = palette.pageBg,
                surface = palette.pageBg,
                onPrimary = Color.White,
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

    val hasCustomBg = customBgBitmap != null
    val headerTitle = when (currentTab) {
        0 -> "${currentStore.displayName} · ${ui.tabRoster}"
        1 -> if (stockPageMode == StockPageMode.PHONES) {
            "${currentStore.displayName} · ${ui.phonePageTab}"
        } else {
            "${currentStore.displayName} · ${ui.accPageTab}"
       }
        3 -> "${currentStore.displayName} · ${trLang(lang, "每日", "Daily", "Harian")}"
        else -> "${currentStore.displayName} · ${ui.tabSettings}"
   }

    MaterialTheme(colorScheme = colorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = if (hasCustomBg) Color.Transparent else shinyPalette.pageBg
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (hasCustomBg) Color.Transparent else shinyPalette.pageBg)
            ) {
                val screenWPx = with(LocalDensity.current) { maxWidth.toPx() }
                val screenHPx = with(LocalDensity.current) { maxHeight.toPx() }

                val blurNow = frostImage
                val sharpNow = sharpImage
                val frostInfo = if (customBgBitmap != null && blurNow != null && sharpNow != null) {
                    val fitX = screenWPx / customBgBitmap.width
                    val fitY = screenHPx / customBgBitmap.height
                    val base = if (bgFitFull) minOf(fitX, fitY) else maxOf(fitX, fitY)
                    val w = customBgBitmap.width * base * bgScale
                    val h = customBgBitmap.height * base * bgScale
                    FrostInfo(
                        blurred = blurNow,
                        sharp = sharpNow,
                        blurAmount = glassBlur,
                        shine = dropletStrength,
                        left = (screenWPx - w) / 2f + bgOffsetX * (screenWPx * 0.45f),
                        top = (screenHPx - h) / 2f + bgOffsetY * (screenHPx * 0.45f),
                        width = w,
                        height = h
                    )
                } else {
                    null
                }

                if (customBgBitmap != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black)
                    )
                    Image(
                        bitmap = customBgBitmap.asImageBitmap(),
                        contentDescription = "Custom Background",
                        contentScale = if (bgFitFull) ContentScale.Fit else ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = bgScale
                                scaleY = bgScale
                                translationX = bgOffsetX * (screenWPx * 0.45f)
                                translationY = bgOffsetY * (screenHPx * 0.45f)
                           }
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = maxOf(bgDimAlpha, if (darkGlass && lightPhoto) 0.22f else 0f).coerceIn(0f, 0.85f)))
                    )
               }

                CompositionLocalProvider(LocalFrost provides frostInfo, LocalTilt provides rememberTilt()) {
                if (customBgBitmap == null) {
                    LiquidAuroraBackground(isDark = shinyPalette.isDark, modifier = Modifier.fillMaxSize())
               }

                Box(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Spacer(modifier = Modifier.statusBarsPadding().height(68.dp))

                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                val dir = if (tabVisualPos(targetState) > tabVisualPos(initialState)) 1 else -1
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
                                    top = 14.dp,
                                    bottom = 96.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                if (targetTab == 0) {
                                    item(key = "roster_staff_switcher") {
                                        val staffLabels = (0..3).map { idx ->
                                            staffNames[idx]?.takeIf { it.isNotBlank() } ?: "Staff $idx"
                                       }
                                        CleanGlassSurface(shinyPalette, glassOpacity, dropletStrength, 22, 8) {
                                            SlidingDropletSelectorRow(
                                                items = staffLabels,
                                                selectedIndex = activeStaff,
                                                onSelect = { activeStaff = it },
                                                palette = shinyPalette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                dropletStrength = dropletStrength,
                                                heightDp = 38
                                            )
                                       }
                                   }

                                    item(key = "roster_calendar") {
                                        val (daysInMonth, firstDayOffset, totalCells) = monthMeta
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            CleanGlassSurface(shinyPalette, glassOpacity, dropletStrength, 24, 12) {
                                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "${currentMonth.year} / ${currentMonth.monthValue}",
                                                            color = shinyPalette.text,
                                                            fontSize = (16 * fontScale).sp,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            softWrap = false
                                                        )
                                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                            GlassActionButton(ui.prevMonth, shinyPalette, glassOpacity, fontScale, dropletStrength, compact = true) {
                                                                currentMonth = currentMonth.minusMonths(1)
                                                           }
                                                            GlassActionButton(ui.nextMonth, shinyPalette, glassOpacity, fontScale, dropletStrength, compact = true) {
                                                                currentMonth = currentMonth.plusMonths(1)
                                                           }
                                                       }
                                                   }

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
                                                                    color = shinyPalette.muted,
                                                                    fontSize = (11 * fontScale).sp,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    maxLines = 1,
                                                                    softWrap = false
                                                                )
                                                           }
                                                       }
                                                   }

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
                                                                        val (softBg, softFg, badgeText) = shiftBadgeStyle(code)
                                                                val badgeBg = if (shinyPalette.onPhoto && code.isNotEmpty()) softFg.copy(alpha = 0.34f) else softBg
                                                                val badgeFg = when {
                                                                    !shinyPalette.onPhoto -> softFg
                                                                    shinyPalette.isDark -> Color.White
                                                                    else -> lerp(softFg, Color.Black, 0.65f)
                                                                }
                                                                val badgeEdge = if (shinyPalette.onPhoto) softFg else Color.Transparent
                                                                        Box(
                                                                            modifier = Modifier
                                                                                .weight(1f)
                                                                                .height(44.dp)
                                                                                .clip(RoundedCornerShape(11.dp))
                                                                                .background(
                                                                                    if (isPicked) shinyPalette.accent.copy(alpha = 0.28f)
                                                                                    else Color.White.copy(alpha = if (shinyPalette.onPhoto) 0.22f else if (shinyPalette.isDark) 0.08f else 0.45f)
                                                                                )
                                                                                .border(
                                                                                    0.75.dp,
                                                                                    if (isPicked) shinyPalette.accent else Color.White.copy(alpha = if (shinyPalette.onPhoto) 0.60f else 0.14f),
                                                                                    RoundedCornerShape(11.dp)
                                                                                )
                                                                                .tapPressFeedback { selectedDate = date },
                                                                            contentAlignment = Alignment.Center
                                                                        ) {
                                                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                                                Text(
                                                                                    text = "$dayNum",
                                                                                    color = shinyPalette.text,
                                                                                    fontSize = (12 * fontScale).sp,
                                                                                    fontWeight = FontWeight.Bold
                                                                                )
                                                                                if (code.isNotEmpty()) {
                                                                                    Box(
                                                                                        modifier = Modifier
                                                                                            .clip(RoundedCornerShape(5.dp))
                                                                                            .background(badgeBg)
                                                                                            .border(0.8.dp, badgeEdge, RoundedCornerShape(5.dp))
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
                                               }
                                           }

                                            CleanGlassSurface(shinyPalette, glassOpacity, dropletStrength, 24, 12) {
                                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    val curShift = shifts["${activeStaff}_$selectedDate"] ?: ui.unassigned
                                                    Text(
                                                        text = String.format(ui.selectedDateFmt, selectedDate.toString(), curShift),
                                                        color = shinyPalette.text,
                                                        fontSize = (15 * fontScale).sp,
                                                        fontWeight = FontWeight.Bold
                                                    )

                                                    if (isManager) {
                                                        var showLeave by remember { mutableStateOf(false) }
                                                        var showBatch by remember { mutableStateOf(false) }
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
                                                            palette = shinyPalette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            dropletStrength = dropletStrength,
                                                            heightDp = 34
                                                        )

                                                        val onLeave = curShift == "MC" || curShift == "AL" || curShift == "UL"
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            GlassActionButton(
                                                                text = (if (onLeave) "请假 · $curShift" else trLang(lang, "请假", "Leave", "Cuti")) + if (showLeave) " ▲" else " ▼",
                                                                palette = shinyPalette,
                                                                glassOpacity = glassOpacity,
                                                                fontScale = fontScale,
                                                                sheenStrength = dropletStrength,
                                                                emphasized = onLeave,
                                                                compact = true,
                                                                modifier = Modifier.weight(1f)
                                                            ) { showLeave = !showLeave }
                                                            GlassActionButton(
                                                                text = trLang(lang, "批量排班", "Batch", "Pukal") + if (showBatch) " ▲" else " ▼",
                                                                palette = shinyPalette,
                                                                glassOpacity = glassOpacity,
                                                                fontScale = fontScale,
                                                                sheenStrength = dropletStrength,
                                                                compact = true,
                                                                modifier = Modifier.weight(1f)
                                                            ) { showBatch = !showBatch }
                                                       }

                                                        if (showLeave) {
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
                                                                palette = shinyPalette,
                                                                glassOpacity = glassOpacity,
                                                                fontScale = fontScale,
                                                                dropletStrength = dropletStrength,
                                                                heightDp = 34
                                                            )
                                                       }

                                                        if (showBatch) {
                                                            Column(
                                                                modifier = Modifier.fillMaxWidth(),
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
                                                                        palette = shinyPalette,
                                                                        glassOpacity = glassOpacity,
                                                                        fontScale = fontScale,
                                                                        dropletStrength = dropletStrength,
                                                                        heightDp = 34,
                                                                        modifier = Modifier.weight(1.15f)
                                                                    )
                                                                    GlassActionButton(
                                                                        text = ui.autoScheduleLabel,
                                                                        palette = shinyPalette,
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
                                                                        palette = shinyPalette,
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
                                                                        palette = shinyPalette,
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

                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                SlidingDropletSelectorRow(
                                                                    items = listOf(ui.scopeDay, ui.scopeWeek, ui.scopeMonth),
                                                                    selectedIndex = clearScope,
                                                                    onSelect = { clearScope = it },
                                                                    palette = shinyPalette,
                                                                    glassOpacity = glassOpacity,
                                                                    fontScale = fontScale,
                                                                    dropletStrength = dropletStrength,
                                                                    heightDp = 34,
                                                                    modifier = Modifier.weight(1.15f)
                                                                )
                                                                GlassActionButton(
                                                                    text = ui.clearLabel,
                                                                    palette = shinyPalette,
                                                                    glassOpacity = glassOpacity,
                                                                    fontScale = fontScale,
                                                                    sheenStrength = dropletStrength,
                                                                    compact = true,
                                                                    modifier = Modifier.weight(1f)
                                                                ) { clearShiftsByScope(clearScope, selectedDate) }
                                                           }
                                                       }
                                                    } else {
                                                        Text(
                                                            text = ui.staffReadOnlyHint,
                                                            color = shinyPalette.muted,
                                                            fontSize = (11.5 * fontScale).sp
                                                        )
                                                   }

                                                    if (isManager) {
                                                        GlassActionButton(
                                                            text = "${ui.copyWeekBtn} · ${ui.weekOverviewTitle}",
                                                            palette = shinyPalette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            emphasized = true,
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            val shopName = if (currentStore.id == "vivo_tws") {
                                                                "Vivo The Waterfront Shop"
                                                            } else {
                                                                currentStore.displayName
                                                           }
                                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                            cm.setPrimaryClip(
                                                                ClipData.newPlainText("Roster", buildRosterShareText(shopName, weekSummaries))
                                                            )
                                                            Toast.makeText(context, "排班已复制", Toast.LENGTH_SHORT).show()
                                                       }
                                                   }

                                                    GlassActionButton(
                                                        text = trLang(lang, "本周总览 · 本月统计", "Week overview · Month stats", "Minggu · Bulan") + if (showRosterMore) "  ▲" else "  ▼",
                                                        palette = shinyPalette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) { showRosterMore = !showRosterMore }
                                               }
                                           }

                                            AnimatedVisibility(visible = showRosterMore) {
                                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    weekSummaries.forEach { day ->
                                                        GlassCard(shinyPalette, glassOpacity, dropletStrength, Modifier.fillMaxWidth()) {
                                                            Column(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                                            ) {
                                                                Row(
                                                                    modifier = Modifier.fillMaxWidth(),
                                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                                    verticalAlignment = Alignment.CenterVertically
                                                                ) {
                                                                    Text(
                                                                        text = "${day.shortDay} (${day.shortDate})",
                                                                        color = shinyPalette.accent,
                                                                        fontSize = (12.5 * fontScale).sp,
                                                                        fontWeight = FontWeight.Bold
                                                                    )
                                                                    if (isManager) {
                                                                        GlassActionButton(
                                                                            text = ui.modifyScheduleBtn,
                                                                            palette = shinyPalette,
                                                                            glassOpacity = glassOpacity,
                                                                            fontScale = fontScale,
                                                                            sheenStrength = dropletStrength,
                                                                            compact = true
                                                                        ) {
                                                                            editingSummary = day
                                                                       }
                                                                   }
                                                               }
                                                                Text(
                                                                    text = "${ui.fullDayLabel}: ${if (day.fullDay.isEmpty()) "-" else day.fullDay.joinToString(", ")} | ${ui.morningLabel}: ${if (day.morning.isEmpty()) "-" else day.morning.joinToString(", ")} | ${ui.nightLabel}: ${if (day.night.isEmpty()) "-" else day.night.joinToString(", ")}",
                                                                    color = shinyPalette.text,
                                                                    fontSize = (11.5 * fontScale).sp
                                                                )
                                                           }
                                                       }
                                                   }
                                               }
                                           }
                                       }
                                   }

                                    if (showRosterMore) {
                                        item(key = "roster_month_stats") {
                                            GlassCard(shinyPalette, glassOpacity, dropletStrength) {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Text(
                                                        text = String.format(ui.monthStatsTitle, currentMonth.toString()),
                                                        fontSize = (15 * fontScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = shinyPalette.text
                                                    )
                                                    for (row in 0..1) {
                                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                            for (col in 0..1) {
                                                                val (name, workDays, offDays) = monthlyStats[row * 2 + col]
                                                                Column(
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .clip(RoundedCornerShape(14.dp))
                                                                        .background(Color.White.copy(alpha = if (shinyPalette.isDark) 0.06f else 0.35f))
                                                                        .padding(10.dp),
                                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                                ) {
                                                                    Text(
                                                                        text = name,
                                                                        fontSize = (13.5 * fontScale).sp,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = shinyPalette.text
                                                                    )
                                                                    Text(
                                                                        text = String.format(ui.monthWorkOffFmt, workDays, offDays),
                                                                        fontSize = (12 * fontScale).sp,
                                                                        color = shinyPalette.muted
                                                                    )
                                                               }
                                                           }
                                                       }
                                                   }
                                               }
                                           }
                                       }
                                   }
                                } else if (targetTab == 1) {
                                    item(key = "stock_mode_switcher") {
                                        CleanGlassSurface(shinyPalette, glassOpacity, dropletStrength, 22, 8) {
                                            SlidingDropletSelectorRow(
                                                items = listOf(ui.phonePageTab, ui.accPageTab),
                                                selectedIndex = if (stockPageMode == StockPageMode.PHONES) 0 else 1,
                                                onSelect = { idx ->
                                                    stockPageMode = if (idx == 0) StockPageMode.PHONES else StockPageMode.ACCESSORIES
                                                    pullFromSheetNow(showToast = false, forceBypassGrace = true)
                                                },
                                                palette = shinyPalette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                dropletStrength = dropletStrength,
                                                heightDp = 38
                                            )
                                       }
                                   }

                                    item(key = "scan_receipt") {
                                        GlassCard(shinyPalette, glassOpacity, dropletStrength, Modifier.fillMaxWidth()) {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text(
                                                text = trLang(lang, "扫单", "Scan", "Imbas"),
                                                fontSize = (15 * fontScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = shinyPalette.text
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                if (currentStore.id == "vivo_tws") {
                                                    GlassActionButton(
                                                        text = if (isScanning) trLang(lang, "识别中…", "Reading…", "Membaca…") else trLang(lang, "拍销售单", "Scan sale", "Imbas jualan"),
                                                        palette = shinyPalette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        emphasized = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        if (!googleLoggedIn) {
                                                            showLoginDialog = true
                                                        } else if (!isScanning) {
                                                            showScanSource = true
                                                       }
                                                   }
                                               }
                                                GlassActionButton(
                                                    text = if (isReading) trLang(lang, "识别中…", "Reading…", "Membaca…") else trLang(lang, "拍出库单", "Scan delivery", "Imbas nota"),
                                                    palette = shinyPalette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    modifier = Modifier.weight(1f)
                                                ) { if (!isReading) showReceiveSource = true }
                                           }
                                           }
                                       }
                                   }

                                    if (stockPageMode == StockPageMode.PHONES) {
                                        if (isManager) {
                                            item(key = "phone_add_card") {
                                                GlassCard(shinyPalette, glassOpacity, dropletStrength) {
                                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .tapPressFeedback { showAddPhone = !showAddPhone },
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = ui.addPhoneHeader,
                                                                fontSize = (14 * fontScale).sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = shinyPalette.text
                                                            )
                                                            Text(
                                                                text = if (showAddPhone) "▲" else "▼",
                                                                fontSize = (12 * fontScale).sp,
                                                                color = shinyPalette.muted
                                                            )
                                                       }
                                                        AnimatedVisibility(visible = showAddPhone) {
                                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                                            palette = shinyPalette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = (fontScale * 0.88f).coerceAtLeast(0.78f),
                                                            dropletStrength = dropletStrength,
                                                            heightDp = 34
                                                        )
                                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                            Box(modifier = Modifier.weight(1.2f)) {
                                                                LiquidInput(
                                                                    value = newPhoneModel,
                                                                    onValueChange = {
                                                                        newPhoneModel = it
                                                                        if (it.isNotBlank()) {
                                                                            newPhoneCat = normalizePhoneCategory("", it)
                                                                       }
                                                                    },
                                                                    placeholder = ui.newPhoneModelPlaceholder,
                                                                    palette = shinyPalette,
                                                                    fontScale = fontScale
                                                                )
                                                           }
                                                            Box(modifier = Modifier.weight(0.8f)) {
                                                                LiquidInput(
                                                                    value = newPhoneColor,
                                                                    onValueChange = { newPhoneColor = it },
                                                                    placeholder = ui.newColorPlaceholder,
                                                                    palette = shinyPalette,
                                                                    fontScale = fontScale
                                                                )
                                                           }
                                                            Box(modifier = Modifier.weight(0.55f)) {
                                                                LiquidInput(
                                                                    value = newPhoneQty,
                                                                    onValueChange = { raw -> newPhoneQty = raw.filter { it.isDigit() } },
                                                                    placeholder = ui.stockLabel,
                                                                    palette = shinyPalette,
                                                                    fontScale = fontScale
                                                                )
                                                           }
                                                       }
                                                        GlassActionButton(
                                                            text = ui.addBtn,
                                                            palette = shinyPalette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            emphasized = true,
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            if (newPhoneModel.isNotBlank()) {
                                                                val addCount = newPhoneQty.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                                                val finalCat = normalizePhoneCategory(newPhoneCat, newPhoneModel)
                                                                val mTrim = newPhoneModel.trim()
                                                                val cTrim = newPhoneColor.trim().ifEmpty { "Standard" }
                                                                deletedItemKeys.remove(buildStockDedupKey(finalCat, mTrim, cTrim, false))
                                                                phoneStocks.add(
                                                                    0,
                                                                    StoreStockItem(
                                                                        id = "p_${System.currentTimeMillis()}",
                                                                        model = mTrim,
                                                                        color = cTrim,
                                                                        category = finalCat,
                                                                        stock = addCount,
                                                                        sold = 0
                                                                    )
                                                                )
                                                                newPhoneModel = ""
                                                                newPhoneColor = ""
                                                                newPhoneQty = "1"
                                                                triggerSyncPush(listOf(StockChange(mTrim, cTrim, addCount, 0)))
                                                           }
                                                       }
                                                       }
                                                       }
                                                   }
                                               }
                                           }
                                       }

                                        item(key = "phone_filter_card") {
                                            GlassCard(shinyPalette, glassOpacity, dropletStrength) {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Text(
                                                        text = String.format(ui.phoneStockHeaderFmt, filteredPhones.size),
                                                        fontSize = (15 * fontScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = shinyPalette.text
                                                    )
                                                    val filterOptions = listOf(
                                                        "ALL" to ui.catAll,
                                                        "X" to ui.catX,
                                                        "V" to ui.catV,
                                                        "Y" to ui.catY,
                                                        "iQOO" to ui.catIqoo
                                                    )
                                                    val filterIdx = filterOptions.indexOfFirst { it.first == phoneCatFilter }.coerceAtLeast(0)
                                                    SlidingDropletSelectorRow(
                                                        items = filterOptions.map { it.second },
                                                        selectedIndex = filterIdx,
                                                        onSelect = { idx -> phoneCatFilter = filterOptions[idx].first },
                                                        palette = shinyPalette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = (fontScale * 0.86f).coerceAtLeast(0.76f),
                                                        dropletStrength = dropletStrength,
                                                        heightDp = 34
                                                    )
                                                    LiquidInput(
                                                        value = phoneSearch,
                                                        onValueChange = { phoneSearch = it },
                                                        placeholder = ui.searchPlaceholder,
                                                        palette = shinyPalette,
                                                        fontScale = fontScale
                                                    )
                                               }
                                           }
                                       }

                                        items(phoneGroups(filteredPhones), key = { "m_" + it.first }) { group ->
                                            GlassCard(shinyPalette, glassOpacity, dropletStrength, Modifier.fillMaxWidth()) {
                                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = group.first,
                                                            fontSize = (15 * fontScale).sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = shinyPalette.text,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        val total = group.second.sumOf { it.stock }
                                                        Text(
                                                            text = trLang(lang, "共 $total 部", "$total units", "$total unit"),
                                                            fontSize = (12 * fontScale).sp,
                                                            color = shinyPalette.accent,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                   }
                                                    group.second.forEach { item ->
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(1.dp)
                                                                .background(shinyPalette.text.copy(alpha = 0.12f))
                                                        )
                                                        val expanded = expandedAccId == item.id
                                                        fun updatePhone(stockDelta: Int, soldDelta: Int) {
                                                            val idx = phoneStocks.indexOfFirst { it.id == item.id }
                                                            if (idx >= 0) {
                                                                val old = phoneStocks[idx]
                                                                phoneStocks[idx] = old.copy(
                                                                    stock = (old.stock + stockDelta).coerceAtLeast(0),
                                                                    sold = (old.sold + soldDelta).coerceAtLeast(0)
                                                                )
                                                                triggerSyncPush(
                                                                    listOf(StockChange(old.model, old.color, stockDelta, soldDelta))
                                                                )
                                                           }
                                                       }
                                                        Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Column(
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .tapPressFeedback {
                                                                            expandedAccId = if (expanded) "" else item.id
                                                                       }
                                                                ) {
                                                                    Text(
                                                                        text = item.color,
                                                                        fontSize = (13.5 * fontScale).sp,
                                                                        fontWeight = FontWeight.SemiBold,
                                                                        color = shinyPalette.text,
                                                                        maxLines = 1,
                                                                        overflow = TextOverflow.Ellipsis
                                                                    )
                                                                    Text(
                                                                        text = "${ui.soldLabel} ${item.sold}  ${if (expanded) "▲" else "▼"}",
                                                                        fontSize = (11 * fontScale).sp,
                                                                        color = shinyPalette.muted
                                                                    )
                                                               }
                                                                GlassActionButton(
                                                                    text = "−",
                                                                    palette = shinyPalette,
                                                                    glassOpacity = glassOpacity,
                                                                    fontScale = fontScale,
                                                                    sheenStrength = dropletStrength,
                                                                    compact = true,
                                                                    modifier = Modifier.width(38.dp)
                                                                ) {
                                                                    val now = phoneStocks.firstOrNull { it.id == item.id }
                                                                    if (now != null && now.stock > 0) {
                                                                        updatePhone(-1, 1)
                                                                        showInstallmentReminder = true
                                                                   }
                                                                }
                                                                Text(
                                                                    text = "${item.stock}",
                                                                    fontSize = (18 * fontScale).sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = if (item.stock == 0) Color(0xFFEF4444) else shinyPalette.text,
                                                                    textAlign = TextAlign.Center,
                                                                    modifier = Modifier.width(34.dp)
                                                                )
                                                                GlassActionButton(
                                                                    text = "+",
                                                                    palette = shinyPalette,
                                                                    glassOpacity = glassOpacity,
                                                                    fontScale = fontScale,
                                                                    sheenStrength = dropletStrength,
                                                                    emphasized = true,
                                                                    compact = true,
                                                                    modifier = Modifier.width(38.dp)
                                                                ) { updatePhone(1, 0) }
                                                           }
                                                            if (expanded) {
                                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                                    GlassActionButton(
                                                                        text = ui.returnBtn,
                                                                        palette = shinyPalette,
                                                                        glassOpacity = glassOpacity,
                                                                        fontScale = fontScale,
                                                                        sheenStrength = dropletStrength,
                                                                        compact = true,
                                                                        modifier = Modifier.weight(1f)
                                                                    ) {
                                                                        returnQty = 1
                                                                        returnTargetItem = item to false
                                                                    }
                                                                    if (isManager) {
                                                                        GlassActionButton(
                                                                            text = ui.deleteBtn,
                                                                            palette = shinyPalette,
                                                                            glassOpacity = glassOpacity,
                                                                            fontScale = fontScale,
                                                                            sheenStrength = dropletStrength,
                                                                            compact = true,
                                                                            modifier = Modifier.weight(1f)
                                                                        ) { deleteStockItem(item, isAccessory = false) }
                                                                   }
                                                               }
                                                           }
                                                   }
                                               }
                                           }
                                       }
                                    } else {
                                        item(key = "acc_toolbar") {
                                            CleanGlassSurface(shinyPalette, glassOpacity, dropletStrength, 22, 8) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(modifier = Modifier.weight(1f)) {
                                                    LiquidInput(
                                                        value = accSearch,
                                                        onValueChange = { accSearch = it },
                                                        placeholder = ui.searchPlaceholder,
                                                        palette = shinyPalette,
                                                        fontScale = fontScale
                                                    )
                                               }
                                                if (isManager) {
                                                    GlassActionButton(
                                                        text = "+ ${ui.addBtn}",
                                                        palette = shinyPalette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        emphasized = true
                                                    ) { showAccAddDialog = true }
                                               }
                                           }
                                            }
                                       }

                                        items(filteredAccessories, key = { it.id }) { item ->
                                            fun updateAcc(stockDelta: Int, soldDelta: Int) {
                                                val idx = accessoryStocks.indexOfFirst { it.id == item.id }
                                                if (idx >= 0) {
                                                    val old = accessoryStocks[idx]
                                                    accessoryStocks[idx] = old.copy(
                                                        stock = (old.stock + stockDelta).coerceAtLeast(0),
                                                        sold = (old.sold + soldDelta).coerceAtLeast(0)
                                                    )
                                                    triggerSyncPush(
                                                        listOf(StockChange(old.model, old.color, stockDelta, soldDelta))
                                                    )
                                               }
                                           }
                                            val expanded = expandedAccId == item.id
                                            CleanGlassSurface(
                                                palette = shinyPalette,
                                                glassOpacity = glassOpacity,
                                                edgeHighlight = dropletStrength,
                                                cornerRadiusDp = 16,
                                                contentPaddingDp = 12
                                            ) {
                                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .tapPressFeedback {
                                                                    expandedAccId = if (expanded) "" else item.id
                                                               }
                                                        ) {
                                                            Text(
                                                                text = item.model,
                                                                fontSize = (14 * fontScale).sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = shinyPalette.text,
                                                                maxLines = 2,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            val colorText = if (item.color.equals("Standard", true)) "" else "${item.color} · "
                                                            Text(
                                                                text = "$colorText${ui.soldLabel} ${item.sold}  ${if (expanded) "▲" else "▼"}",
                                                                fontSize = (11.5 * fontScale).sp,
                                                                color = shinyPalette.muted
                                                            )
                                                       }
                                                        GlassActionButton(
                                                            text = "−",
                                                            palette = shinyPalette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            compact = true,
                                                            modifier = Modifier.width(38.dp)
                                                        ) {
                                                            // 用列表里最新的数字判断
                                                            val now = accessoryStocks.firstOrNull { it.id == item.id }
                                                            if (now != null && now.stock > 0) updateAcc(-1, 1)
                                                       }
                                                        Text(
                                                            text = "${item.stock}",
                                                            fontSize = (18 * fontScale).sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (item.stock == 0) Color(0xFFEF4444) else shinyPalette.text,
                                                            textAlign = TextAlign.Center,
                                                            modifier = Modifier.width(34.dp)
                                                        )
                                                        GlassActionButton(
                                                            text = "+",
                                                            palette = shinyPalette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            emphasized = true,
                                                            compact = true,
                                                            modifier = Modifier.width(38.dp)
                                                        ) { updateAcc(1, 0) }
                                                   }
                                                    if (expanded) {
                                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                            GlassActionButton(
                                                                text = ui.returnBtn,
                                                                palette = shinyPalette,
                                                                glassOpacity = glassOpacity,
                                                                fontScale = fontScale,
                                                                sheenStrength = dropletStrength,
                                                                compact = true,
                                                                modifier = Modifier.weight(1f)
                                                            ) {
                                                                returnQty = 1
                                                                returnTargetItem = item to true
                                                           }
                                                            if (isManager) {
                                                                GlassActionButton(
                                                                    text = ui.deleteBtn,
                                                                    palette = shinyPalette,
                                                                    glassOpacity = glassOpacity,
                                                                    fontScale = fontScale,
                                                                    sheenStrength = dropletStrength,
                                                                    compact = true,
                                                                    modifier = Modifier.weight(1f)
                                                                ) { deleteStockItem(item, isAccessory = true) }
                                                           }
                                                       }
                                                   }
                                               }
                                           }
                                       }
                                   }
                                } else if (targetTab == 3) {
                                    item(key = "daily_header") {
                                        GlassCard(shinyPalette, glassOpacity, dropletStrength, Modifier.fillMaxWidth()) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(
                                                    text = "$todayStr  ${WEEK_SHORT_NAMES[LocalDate.now().dayOfWeek.value - 1]}",
                                                    fontSize = (17 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = shinyPalette.text
                                                )
                                                Text(
                                                    text = if (workingToday > 0) {
                                                        tr("今天上班 $workingToday 人", "On shift today: $workingToday", "Bertugas hari ini: $workingToday")
                                                    } else {
                                                        tr("今天还没有排班", "No roster set for today", "Tiada jadual hari ini")
                                                    },
                                                    fontSize = (12.5 * fontScale).sp,
                                                    color = shinyPalette.muted
                                                )
                                           }
                                       }
                                   }
                                    item(key = "daily_cash") {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            val openRec = dailyRefresh.let { cashInfo("open") }
                                            listOf("open", "close").forEach { cashType ->
                                                val rec = dailyRefresh.let { cashInfo(cashType) }
                                                GlassCard(shinyPalette, glassOpacity, dropletStrength, Modifier.weight(1f)) {
                                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Text(
                                                            text = if (cashType == "open") {
                                                                tr("开店现金", "Opening cash", "Tunai buka")
                                                            } else {
                                                                tr("关店现金", "Closing cash", "Tunai tutup")
                                                            },
                                                            fontSize = (13.5 * fontScale).sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = shinyPalette.text,
                                                            maxLines = 1
                                                        )
                                                        Text(
                                                            text = if (rec != null) formatRm(rec.first) else "—",
                                                            fontSize = (19 * fontScale).sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = if (rec != null) shinyPalette.text else shinyPalette.muted,
                                                            maxLines = 1
                                                        )
                                                        Text(
                                                            text = if (rec != null) "${rec.second} ${rec.third}" else tr("还没登记", "Not recorded", "Belum direkod"),
                                                            fontSize = (11 * fontScale).sp,
                                                            color = shinyPalette.muted,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = if (cashType == "close" && rec != null && openRec != null) {
                                                                val diff = rec.first - openRec.first
                                                                tr("比开店 ", "vs open ", "vs buka ") + (if (diff >= 0) "+" else "-") + formatRm(abs(diff))
                                                            } else " ",
                                                            fontSize = (11 * fontScale).sp,
                                                            color = shinyPalette.muted,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        GlassActionButton(
                                                            text = if (rec != null) tr("修改", "Edit", "Ubah") else tr("登记", "Record", "Rekod"),
                                                            palette = shinyPalette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            emphasized = rec == null,
                                                            modifier = Modifier.fillMaxWidth(),
                                                            onClick = { cashDialogType = cashType }
                                                        )
                                                   }
                                               }
                                           }
                                       }
                                   }
                                    item(key = "daily_open_check") {
                                        val phoneKeysNow = phoneStocks.map { checkItemKey(it, false) }
                                        val donePhones = phoneKeysNow.count { dailyCounted.containsKey(it) }
                                        val doneParts = dailyDone.split("|")
                                        GlassCard(shinyPalette, glassOpacity, dropletStrength, Modifier.fillMaxWidth()) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = tr("开店盘点", "Opening stock check", "Semakan stok pembukaan"),
                                                        fontSize = (15 * fontScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = shinyPalette.text
                                                    )
                                                    Text(
                                                        text = DAILY_CHECK_TIME.format(DateTimeFormatter.ofPattern("HH:mm")),
                                                        fontSize = (12.5 * fontScale).sp,
                                                        color = shinyPalette.muted
                                                    )
                                               }
                                                Text(
                                                    text = if (dailyDone.isNotBlank()) {
                                                        tr(
                                                            "✓ 已完成 · ${doneParts.getOrElse(0) { "" }} ${doneParts.getOrElse(1) { "" }}",
                                                            "✓ Done · ${doneParts.getOrElse(0) { "" }} ${doneParts.getOrElse(1) { "" }}",
                                                            "✓ Selesai · ${doneParts.getOrElse(0) { "" }} ${doneParts.getOrElse(1) { "" }}"
                                                        )
                                                    } else {
                                                        tr(
                                                            "还没完成 · 手机已点 $donePhones/${phoneKeysNow.size}",
                                                            "Not done · phones $donePhones/${phoneKeysNow.size}",
                                                            "Belum selesai · telefon $donePhones/${phoneKeysNow.size}"
                                                        )
                                                    },
                                                    fontSize = (12.5 * fontScale).sp,
                                                    color = if (dailyDone.isNotBlank()) Color(0xFF22C55E) else shinyPalette.muted
                                                )
                                                GlassActionButton(
                                                    text = when {
                                                        dailyDone.isNotBlank() -> tr("查看 / 修改", "View / edit", "Lihat / ubah")
                                                        donePhones > 0 -> tr("继续盘点", "Continue check", "Sambung semakan")
                                                        else -> tr("开始盘点", "Start check", "Mula semakan")
                                                    },
                                                    palette = shinyPalette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    emphasized = dailyDone.isBlank(),
                                                    modifier = Modifier.fillMaxWidth(),
                                                    onClick = {
                                                        pullFromSheetNow(showToast = false, forceBypassGrace = true)
                                                        dailyCheckOpen = true
                                                   }
                                                )
                                           }
                                       }
                                   }
                                    item(key = "daily_audit") {
                                        GlassCard(shinyPalette, glassOpacity, dropletStrength, Modifier.fillMaxWidth()) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                val sheet = auditSheet
                                                Text(
                                                    text = tr("对货表（业务发来的 Excel）", "Stock list check (Excel)", "Semakan senarai stok (Excel)"),
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = shinyPalette.text
                                                )
                                                Text(
                                                    text = if (sheet == null) {
                                                        tr("还没导入", "Nothing imported", "Belum diimport")
                                                    } else {
                                                        val left = sheet.items.count { !auditCounts.containsKey(it.row) }
                                                        "$auditName · " + tr("还有 $left 项没对", "$left left", "$left belum")
                                                    },
                                                    fontSize = (12.5 * fontScale).sp,
                                                    color = shinyPalette.muted
                                                )
                                                if (sheet != null) {
                                                    GlassActionButton(
                                                        text = tr("打钩对货", "Open checklist", "Buka senarai"),
                                                        palette = shinyPalette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        emphasized = true,
                                                        modifier = Modifier.fillMaxWidth(),
                                                        onClick = { auditOpen = true }
                                                    )
                                               }
                                                GlassActionButton(
                                                    text = tr("导入表格", "Import file", "Import fail"),
                                                    palette = shinyPalette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    emphasized = sheet == null,
                                                    modifier = Modifier.fillMaxWidth(),
                                                    onClick = { auditPicker.launch(arrayOf("*/*")) }
                                                )
                                           }
                                       }
                                   }
                                    item(key = "daily_records_toggle") {
                                        val owedCount = remoteLog.count { it.type == "owe" }
                                        val waiting = dailyRefresh.let { readQueue().size }
                                        var label = tr("欠货和记录", "Owed & history", "Hutang & rekod")
                                        if (owedCount > 0) label += " · " + tr("欠 $owedCount", "owed $owedCount", "hutang $owedCount")
                                        if (waiting > 0) label += " · " + tr("待上传 $waiting", "pending $waiting", "menunggu $waiting")
                                        CleanGlassSurface(shinyPalette, glassOpacity, dropletStrength, 24, 6) {
                                            GlassActionButton(
                                            text = label + if (showRecords) "  ▲" else "  ▼",
                                            palette = shinyPalette,
                                            glassOpacity = glassOpacity,
                                            fontScale = fontScale,
                                            sheenStrength = dropletStrength,
                                            modifier = Modifier.fillMaxWidth()
                                        ) { showRecords = !showRecords }
                                        }
                                   }
                                    if (showRecords) {
                                        item(key = "daily_owed") {
                                            val owed = remoteLog.filter { it.type == "owe" }
                                            if (owed.isNotEmpty()) {
                                                GlassCard(shinyPalette, glassOpacity, dropletStrength, Modifier.fillMaxWidth()) {
                                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Text(
                                                            text = tr("HQ 还欠的货", "Owed by HQ", "Barang belum dihantar"),
                                                            fontSize = (15 * fontScale).sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = shinyPalette.text
                                                        )
                                                        owed.forEach { o ->
                                                            Text(
                                                                text = "${o.summary}  ×${o.total.toInt()}",
                                                                fontSize = (14 * fontScale).sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = shinyPalette.text
                                                            )
                                                            Text(
                                                                text = "${o.date.substring(5.coerceAtMost(o.date.length))} 起 · ${o.by}",
                                                                fontSize = (11 * fontScale).sp,
                                                                color = shinyPalette.muted
                                                            )
                                                       }
                                                   }
                                               }
                                           }
                                       }
                                        item(key = "daily_history") {
                                            val waiting = dailyRefresh.let { readQueue().size }
                                            GlassCard(shinyPalette, glassOpacity, dropletStrength, Modifier.fillMaxWidth()) {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Text(
                                                        text = tr("最近 14 天记录", "Last 14 days", "14 hari lepas"),
                                                        fontSize = (15 * fontScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = shinyPalette.text
                                                    )
                                                    if (waiting > 0) {
                                                        Text(
                                                            text = tr("$waiting 条还没上传，会自动重试", "$waiting not uploaded yet, will retry", "$waiting belum dimuat naik, akan cuba lagi"),
                                                            fontSize = (12 * fontScale).sp,
                                                            color = Color(0xFFF59E0B)
                                                        )
                                                   }
                                                    if (logFailed) {
                                                        Text(
                                                            text = tr("读不到云端记录（检查网络，或 Apps Script 还没更新部署）", "Cannot load cloud records (check network or redeploy Apps Script)", "Rekod awan tidak dapat dibaca"),
                                                            fontSize = (12 * fontScale).sp,
                                                            color = Color(0xFFEF4444)
                                                        )
                                                    } else if (remoteLog.isEmpty()) {
                                                        Text(
                                                            text = if (logLoading) tr("读取中…", "Loading…", "Memuatkan…") else tr("还没有记录", "No records yet", "Tiada rekod"),
                                                            fontSize = (12 * fontScale).sp,
                                                            color = shinyPalette.muted
                                                        )
                                                   }
                                                    // 从最早有记录那天开始列，中间漏做的日子会显示"没盘点"
                                                    val earliest = remoteLog.filter { it.type != "owe" }.minOfOrNull { it.date }
                                                    val days = (0..13)
                                                        .map { LocalDate.now().minusDays(it.toLong()).toString() }
                                                        .filter { earliest != null && it >= earliest }
                                                    days.forEach { day ->
                                                        val records = remoteLog.filter { it.date == day }
                                                        val check = records.firstOrNull { it.type == "check" }
                                                        val open = records.firstOrNull { it.type == "open" }
                                                        val close = records.firstOrNull { it.type == "close" }
                                                        val mismatch = check?.total?.toInt() ?: 0
                                                        val status = when {
                                                            check == null -> tr("✗ 没盘点", "✗ No check", "✗ Tiada semakan")
                                                            mismatch > 0 -> tr("不符 $mismatch 项", "$mismatch mismatch", "$mismatch tak sepadan") + " · ${check.by} ${check.time}"
                                                            else -> tr("✓ 盘点", "✓ Checked", "✓ Disemak") + " · ${check.by} ${check.time}"
                                                       }
                                                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                                            Text(
                                                                text = "${day.substring(5)}  $status",
                                                                fontSize = (12.5 * fontScale).sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = when {
                                                                    check == null -> shinyPalette.muted
                                                                    mismatch > 0 -> Color(0xFFEF4444)
                                                                    else -> shinyPalette.text
                                                               }
                                                            )
                                                            records.filter { it.type == "receive" }.forEach { r ->
                                                                Text(
                                                                    text = "来货 ${r.total.toInt()} 件 · ${r.by} ${r.time} · ${r.summary}",
                                                                    fontSize = (11 * fontScale).sp,
                                                                    color = shinyPalette.text
                                                                )
                                                           }
                                                            records.firstOrNull { it.type == "audit" }?.let { audit ->
                                                                Text(
                                                                    text = (if (audit.total > 0) "对货有差 " else "对货 ") + "${audit.by} ${audit.time} · ${audit.summary}",
                                                                    fontSize = (11 * fontScale).sp,
                                                                    color = if (audit.total > 0) Color(0xFFEF4444) else shinyPalette.text
                                                                )
                                                           }
                                                            if (check != null) {
                                                                Text(check.summary, fontSize = (11 * fontScale).sp, color = shinyPalette.muted)
                                                           }
                                                            Text(
                                                                text = tr("开 ", "Open ", "Buka ") + (open?.let { "${formatRm(it.total)} ${it.by}" } ?: "—") +
                                                                    "　" + tr("关 ", "Close ", "Tutup ") + (close?.let { "${formatRm(it.total)} ${it.by}" } ?: "—"),
                                                                fontSize = (11.5 * fontScale).sp,
                                                                color = shinyPalette.muted
                                                            )
                                                       }
                                                   }
                                               }
                                           }
                                       }
                                   }
                                } else {
                                    item(key = "settings_account_card") {
                                        GlassCard(shinyPalette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = ui.googleLoginTitle,
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = shinyPalette.text
                                                )
                                                Text(
                                                    text = "${currentStore.displayName} · ${currentRole.label(lang)}" +
                                                        if (isStaffSpaceLocked) " [已锁定店员空间]" else "",
                                                    fontSize = (12.5 * fontScale).sp,
                                                    color = shinyPalette.accent,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                if (googleEmail.isNotBlank() || googleDisplayName.isNotBlank()) {
                                                    Text(
                                                        text = "${googleDisplayName.ifBlank { "Account" }} (${googleEmail.ifBlank { "-" }})",
                                                        fontSize = (12 * fontScale).sp,
                                                        color = shinyPalette.muted
                                                    )
                                               }
                                                if (!isStaffSpaceLocked) {
                                                    GlassActionButton(
                                                        text = ui.switchAccountBtn,
                                                        palette = shinyPalette,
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
                                                if (googleLoggedIn) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        GlassActionButton(
                                                            text = ui.signOutBtn,
                                                            palette = shinyPalette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = (fontScale * 0.9f).coerceAtLeast(0.8f),
                                                            sheenStrength = dropletStrength,
                                                            compact = true,
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            performSignOut()
                                                       }
                                                        GlassActionButton(
                                                            text = ui.deleteAccountBtn,
                                                            palette = shinyPalette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = (fontScale * 0.9f).coerceAtLeast(0.8f),
                                                            sheenStrength = dropletStrength,
                                                            compact = true,
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            showDeleteAccountConfirm = true
                                                       }
                                                   }
                                               }
                                           }
                                       }
                                   }

                                    item(key = "settings_staff_card") {
                                        GlassCard(shinyPalette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = ui.staffTitle,
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = shinyPalette.text
                                                )
                                                for (idx in 0..3) {
                                                    LiquidInput(
                                                        value = staffNames[idx] ?: "",
                                                        onValueChange = { if (isManager) staffNames[idx] = it },
                                                        placeholder = "Staff ${idx + 1}",
                                                        palette = shinyPalette,
                                                        fontScale = fontScale
                                                    )
                                               }
                                                if (isManager) {
                                                    GlassActionButton(
                                                        text = ui.saveStaff,
                                                        palette = shinyPalette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        emphasized = true,
                                                        compact = true,
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        persistAll(pushCloud = true)
                                                        Toast.makeText(context, ui.saveStaff, Toast.LENGTH_SHORT).show()
                                                   }
                                               }
                                           }
                                       }
                                   }

                                    item(key = "settings_sync_card") {
                                        GlassCard(shinyPalette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = ui.sheetSyncTitle,
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = shinyPalette.text
                                                )
                                                if (isManager) {
                                                    LiquidInput(
                                                        value = sheetUrl,
                                                        onValueChange = { sheetUrl = it },
                                                        placeholder = ui.sheetPlaceholder,
                                                        palette = shinyPalette,
                                                        fontScale = fontScale
                                                    )
                                               }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    GlassActionButton(
                                                        text = if (isPullingFromSheet) ui.pullingBtn else ui.pullCloudBtn,
                                                        palette = shinyPalette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        emphasized = true,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        pullFromSheetNow(showToast = true, forceBypassGrace = true)
                                                   }
                                                    if (isManager) {
                                                        GlassActionButton(
                                                            text = ui.pushCloudBtn,
                                                            palette = shinyPalette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            compact = true,
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            persistAll(pushCloud = true)
                                                            Toast.makeText(context, ui.pushCloudBtn, Toast.LENGTH_SHORT).show()
                                                       }
                                                   }
                                               }
                                                if (stockSyncMsg.isNotBlank()) {
                                                    Text(
                                                        text = stockSyncMsg,
                                                        fontSize = (11.5 * fontScale).sp,
                                                        color = shinyPalette.muted
                                                    )
                                               }
                                           }
                                       }
                                   }

                                    item(key = "settings_theme_lang_card") {
                                        GlassCard(shinyPalette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = ui.themeModeTitle,
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = shinyPalette.text
                                                )
                                                val langIdx = when (lang) {
                                                    "en" -> 1
                                                    "ms" -> 2
                                                    else -> 0
                                               }
                                                SlidingDropletSelectorRow(
                                                    items = listOf("中文", "English", "BM"),
                                                    selectedIndex = langIdx,
                                                    onSelect = { idx ->
                                                        lang = when (idx) {
                                                            1 -> "en"
                                                            2 -> "ms"
                                                            else -> "zh"
                                                       }
                                                        persistAll(pushCloud = false)
                                                    },
                                                    palette = shinyPalette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    dropletStrength = dropletStrength,
                                                    heightDp = 34
                                                )
                                                if (customBgBitmap == null) {
                                                    SlidingDropletSelectorRow(
                                                        items = listOf(ui.lightBtn, ui.darkBtn),
                                                        selectedIndex = if (isDark) 1 else 0,
                                                        onSelect = { idx ->
                                                            isDark = idx == 1
                                                            persistAll(pushCloud = false)
                                                        },
                                                        palette = shinyPalette, glassOpacity = glassOpacity, fontScale = fontScale,
                                                        dropletStrength = dropletStrength,
                                                        heightDp = 34
                                                    )
                                                } else {
                                                    SlidingDropletSelectorRow(
                                                        items = listOf(trLang(lang, "自动", "Auto", "Auto"), trLang(lang, "浅色玻璃", "Light glass", "Kaca cerah"), trLang(lang, "深色玻璃", "Dark glass", "Kaca gelap")),
                                                        selectedIndex = themeMode,
                                                        onSelect = { idx ->
                                                            themeMode = idx
                                                            persistAll(pushCloud = false)
                                                        },
                                                        palette = shinyPalette, glassOpacity = glassOpacity, fontScale = fontScale,
                                                        dropletStrength = dropletStrength,
                                                        heightDp = 34
                                                    )
                                                }

                                                GlassActionButton(
                                                    text = trLang(lang, "玻璃效果", "Glass effect", "Kesan kaca") + if (showGlassPanel) "  ▲" else "  ▼",
                                                    palette = shinyPalette, glassOpacity = glassOpacity, fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    showGlassPanel = !showGlassPanel
                                                }
                                                AnimatedVisibility(visible = showGlassPanel) {
                                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        val preset = when {
                                                            glassBlur < 0.04f && glassOpacity > 0.75f -> 0
                                                            glassBlur > 0.96f && glassOpacity in 0.17f..0.23f -> 1
                                                            glassBlur > 0.96f && glassOpacity < 0.04f -> 2
                                                            else -> -1
                                                        }
                                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                                            GlassActionButton(
                                                                text = trLang(lang, "清透", "Clear", "Jernih"),
                                                                palette = shinyPalette, glassOpacity = glassOpacity, fontScale = fontScale,
                                                                sheenStrength = dropletStrength,
                                                                emphasized = preset == 0,
                                                                compact = true,
                                                                modifier = Modifier.weight(1f)
                                                            ) {
                                                                glassBlur = 0f
                                                                glassOpacity = 0.85f
                                                                persistAll(pushCloud = false)
                                                            }
                                                            GlassActionButton(
                                                                text = trLang(lang, "标准", "Standard", "Biasa"),
                                                                palette = shinyPalette, glassOpacity = glassOpacity, fontScale = fontScale,
                                                                sheenStrength = dropletStrength,
                                                                emphasized = preset == 1,
                                                                compact = true,
                                                                modifier = Modifier.weight(1f)
                                                            ) {
                                                                glassBlur = 1f
                                                                glassOpacity = 0.2f
                                                                persistAll(pushCloud = false)
                                                            }
                                                            GlassActionButton(
                                                                text = trLang(lang, "厚实", "Solid", "Pekat"),
                                                                palette = shinyPalette, glassOpacity = glassOpacity, fontScale = fontScale,
                                                                sheenStrength = dropletStrength,
                                                                emphasized = preset == 2,
                                                                compact = true,
                                                                modifier = Modifier.weight(1f)
                                                            ) {
                                                                glassBlur = 1f
                                                                glassOpacity = 0f
                                                                persistAll(pushCloud = false)
                                                            }
                                                        }
                                                        if (customBgBitmap != null) {
                                                            Text(
                                                                text = "${trLang(lang, "壁纸模糊", "Wallpaper blur", "Kabur")}: ${(glassBlur * 100).roundToInt()}%",
                                                                fontSize = (12 * fontScale).sp,
                                                                color = shinyPalette.text,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                            SegmentedDotSlider(
                                                                value = glassBlur,
                                                                onValueChange = { glassBlur = it.coerceIn(0f, 1f) },
                                                                onValueChangeFinished = { persistAll(pushCloud = false) },
                                                                valueRange = 0f..1f,
                                                                palette = shinyPalette,
                                                                segments = 4
                                                            )
                                                        }
                                                        Text(
                                                            text = "${trLang(lang, "玻璃透明度", "Glass transparency", "Lutsinar")}: ${(glassOpacity * 100).roundToInt()}%",
                                                            fontSize = (12 * fontScale).sp,
                                                            color = shinyPalette.text,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        SegmentedDotSlider(
                                                            value = glassOpacity,
                                                            onValueChange = { glassOpacity = it.coerceIn(0f, 1f) },
                                                            onValueChangeFinished = { persistAll(pushCloud = false) },
                                                            valueRange = 0f..1f,
                                                            palette = shinyPalette,
                                                            segments = 4
                                                        )
                                                        Text(
                                                            text = "${trLang(lang, "光效和折射", "Shine and refraction", "Kilauan")}: ${(dropletStrength * 100).roundToInt()}%",
                                                            fontSize = (12 * fontScale).sp,
                                                            color = shinyPalette.text,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        SegmentedDotSlider(
                                                            value = dropletStrength,
                                                            onValueChange = { dropletStrength = it.coerceIn(0.3f, 1.5f) },
                                                            onValueChangeFinished = { persistAll(pushCloud = false) },
                                                            valueRange = 0.3f..1.5f,
                                                            palette = shinyPalette,
                                                            segments = 4
                                                        )
                                                        Text(
                                                            text = "${ui.fontScaleLabel}: ${(fontScale * 100).roundToInt()}%",
                                                            fontSize = (12 * fontScale).sp,
                                                            color = shinyPalette.text,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        SegmentedDotSlider(
                                                            value = fontScale,
                                                            onValueChange = { fontScale = it.coerceIn(0.85f, 1.25f) },
                                                            onValueChangeFinished = { persistAll(pushCloud = false) },
                                                            valueRange = 0.85f..1.25f,
                                                            palette = shinyPalette,
                                                            segments = 4
                                                        )
                                                        Text(
                                                            text = trLang(lang, "越清透，壁纸越清楚，但字可能比较难看清", "Clearer glass shows more wallpaper but text is harder to read", "Lebih jernih, teks lebih sukar dibaca"),
                                                            fontSize = (11 * fontScale).sp,
                                                            color = shinyPalette.muted
                                                        )
                                                    }
                                                }

                                                GlassActionButton(
                                                    text = trLang(lang, "壁纸", "Wallpaper", "Kertas dinding") + if (showWallPanel) "  ▲" else "  ▼",
                                                    palette = shinyPalette, glassOpacity = glassOpacity, fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    showWallPanel = !showWallPanel
                                                }
                                                AnimatedVisibility(visible = showWallPanel) {
                                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                            GlassActionButton(
                                                                text = if (customBgBitmap != null) trLang(lang, "换照片", "Change photo", "Tukar foto") else trLang(lang, "选照片", "Choose photo", "Pilih foto"),
                                                                palette = shinyPalette, glassOpacity = glassOpacity, fontScale = fontScale,
                                                                sheenStrength = dropletStrength,
                                                                emphasized = true,
                                                                compact = true,
                                                                modifier = Modifier.weight(1f)
                                                            ) {
                                                                bgPhotoPicker.launch(
                                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                                )
                                                            }
                                                            if (customBgBitmap != null) {
                                                                GlassActionButton(
                                                                    text = trLang(lang, "移除照片", "Remove photo", "Buang foto"),
                                                                    palette = shinyPalette, glassOpacity = glassOpacity, fontScale = fontScale,
                                                                    sheenStrength = dropletStrength,
                                                                    compact = true,
                                                                    modifier = Modifier.weight(1f)
                                                                ) {
                                                                    customBgPath = ""
                                                                    bgScale = 1.0f
                                                                    bgOffsetX = 0f
                                                                    bgOffsetY = 0f
                                                                    bgDimAlpha = 0f
                                                                    bgFitFull = true
                                                                    isDark = true
                                                                    themeMode = 0
                                                                    try {
                                                                        File(context.filesDir, "custom_bg_photo.jpg").delete()
                                                                    } catch (_: Exception) {
                                                                    }
                                                                    persistAll(pushCloud = false)
                                                                }
                                                            }
                                                        }
                                                        if (customBgBitmap != null) {
                                                            SlidingDropletSelectorRow(
                                                                items = listOf(trLang(lang, "完整显示", "Fit", "Muat"), trLang(lang, "铺满屏幕", "Fill", "Penuh")),
                                                                selectedIndex = if (bgFitFull) 0 else 1,
                                                                onSelect = { idx ->
                                                                    bgFitFull = (idx == 0)
                                                                    bgScale = 1.0f
                                                                    bgOffsetX = 0f
                                                                    bgOffsetY = 0f
                                                                    persistAll(pushCloud = false)
                                                                },
                                                                palette = shinyPalette, glassOpacity = glassOpacity, fontScale = fontScale,
                                                                dropletStrength = dropletStrength,
                                                                heightDp = 34
                                                            )
                                                            Text(
                                                                text = "${trLang(lang, "缩放", "Zoom", "Zum")}: ${(bgScale * 100).roundToInt()}%",
                                                                fontSize = (12 * fontScale).sp,
                                                                color = shinyPalette.text,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                            SegmentedDotSlider(
                                                                value = bgScale,
                                                                onValueChange = { bgScale = it.coerceIn(0.5f, 2.2f) },
                                                                onValueChangeFinished = { persistAll(pushCloud = false) },
                                                                valueRange = 0.5f..2.2f,
                                                                palette = shinyPalette,
                                                                segments = 4
                                                            )
                                                            Text(
                                                                text = "${trLang(lang, "左右", "Horizontal", "Mendatar")}: ${(bgOffsetX * 100).roundToInt()}%",
                                                                fontSize = (12 * fontScale).sp,
                                                                color = shinyPalette.text,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                            SegmentedDotSlider(
                                                                value = bgOffsetX,
                                                                onValueChange = { bgOffsetX = it.coerceIn(-1f, 1f) },
                                                                onValueChangeFinished = { persistAll(pushCloud = false) },
                                                                valueRange = -1f..1f,
                                                                palette = shinyPalette,
                                                                segments = 4
                                                            )
                                                            Text(
                                                                text = "${trLang(lang, "上下", "Vertical", "Menegak")}: ${(bgOffsetY * 100).roundToInt()}%",
                                                                fontSize = (12 * fontScale).sp,
                                                                color = shinyPalette.text,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                            SegmentedDotSlider(
                                                                value = bgOffsetY,
                                                                onValueChange = { bgOffsetY = it.coerceIn(-1f, 1f) },
                                                                onValueChangeFinished = { persistAll(pushCloud = false) },
                                                                valueRange = -1f..1f,
                                                                palette = shinyPalette,
                                                                segments = 4
                                                            )
                                                            Text(
                                                                text = "${trLang(lang, "照片压暗", "Dim photo", "Gelapkan")}: ${(bgDimAlpha * 100).roundToInt()}%",
                                                                fontSize = (12 * fontScale).sp,
                                                                color = shinyPalette.text,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                            SegmentedDotSlider(
                                                                value = bgDimAlpha,
                                                                onValueChange = { bgDimAlpha = it.coerceIn(0f, 0.85f) },
                                                                onValueChangeFinished = { persistAll(pushCloud = false) },
                                                                valueRange = 0f..0.85f,
                                                                palette = shinyPalette,
                                                                segments = 4
                                                            )
                                                            GlassActionButton(
                                                                text = trLang(lang, "重置位置", "Reset position", "Set semula"),
                                                                palette = shinyPalette, glassOpacity = glassOpacity, fontScale = fontScale,
                                                                sheenStrength = dropletStrength,
                                                                compact = true,
                                                                modifier = Modifier.fillMaxWidth()
                                                            ) {
                                                                bgScale = 1.0f
                                                                bgOffsetX = 0f
                                                                bgOffsetY = 0f
                                                                bgDimAlpha = 0f
                                                                persistAll(pushCloud = false)
                                                            }
                                                        }
                                                    }
                                                }
                                           }
                                       }
                                   }

                                    item(key = "settings_tools_card") {
                                        GlassCard(shinyPalette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = "$LOCAL_VERSION_NAME (code $LOCAL_VERSION_CODE) · $updateStatusText",
                                                    fontSize = (12 * fontScale).sp,
                                                    color = shinyPalette.muted
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                    GlassActionButton(
                                                        text = if (isDownloadingUpdate) "..." else ui.checkUpdateBtn,
                                                        palette = shinyPalette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        emphasized = true,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) { triggerCheckUpdate(showToastIfLatest = true) }
                                                    GlassActionButton(
                                                        text = ui.releaseNotesBtn,
                                                        palette = shinyPalette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) { showReleaseNotes = true }
                                               }
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                    GlassActionButton(
                                                        text = ui.openLinkQrBtn,
                                                        palette = shinyPalette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        qrBitmap = null
                                                        showLinkQrDialog = true
                                                   }
                                                    GlassActionButton(
                                                        text = ui.crashLogTitle,
                                                        palette = shinyPalette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        lastCrashLog = prefs.getString(KEY_LAST_CRASH, "") ?: ""
                                                        showCrashDialog = true
                                                   }
                                               }
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                    GlassActionButton(
                                                        text = ui.clearCacheBtn,
                                                        palette = shinyPalette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                                                        qrBitmap = null
                                                        Toast.makeText(context, ui.clearCacheBtn, Toast.LENGTH_SHORT).show()
                                                   }
                                                    if (isManager) {
                                                        GlassActionButton(
                                                            text = ui.resetStockBtn,
                                                            palette = shinyPalette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            compact = true,
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            phoneStocks.clear()
                                                            phoneStocks.addAll(defaultPhoneStocks())
                                                            accessoryStocks.clear()
                                                            accessoryStocks.addAll(defaultAccessoryStocks())
                                                            deletedItemKeys.clear()
                                                            triggerSyncPush()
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

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 18.dp, vertical = 12.dp)
                        ) {
                            val tabOrder = listOf(0, 1, 3)
                            GlassDropletBottomBar(
                                tabs = listOf(
                                    ui.tabRoster,
                                    ui.tabStock,
                                    trLang(lang, "每日", "Daily", "Harian")
                                ),
                                selectedIndex = tabOrder.indexOf(if (currentTab == 2) lastMainTab else currentTab).coerceAtLeast(0),
                                onSelect = { pos ->
                                    val idx = tabOrder[pos]
                                    currentTab = idx
                                    lastMainTab = idx
                                    if (idx == 1) {
                                        pullFromSheetNow(showToast = false, forceBypassGrace = true)
                                   }
                                },
                                palette = shinyPalette,
                                glassOpacity = glassOpacity,
                                fontScale = fontScale,
                                dropletStrength = dropletStrength
                            )
                       }
                   }

                    val fadeColor = if (hasCustomBg) Color.Transparent else shinyPalette.pageBg
                    val topFadeBrush = Brush.verticalGradient(
                        0.00f to fadeColor.copy(alpha = if (hasCustomBg) (bgDimAlpha + 0.10f).coerceIn(0.34f, 0.55f) else 0.82f),
                        0.45f to fadeColor.copy(alpha = if (hasCustomBg) (bgDimAlpha + 0.16f).coerceIn(0.24f, 0.50f) else 0.46f),
                        0.78f to fadeColor.copy(alpha = if (hasCustomBg) (bgDimAlpha * 0.30f).coerceIn(0.05f, 0.16f) else 0.10f),
                        1.00f to Color.Transparent
                    )
                    if (!hasCustomBg) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(122.dp)
                                .align(Alignment.TopCenter)
                                .graphicsLayer { alpha = 0.96f }
                                .blur(radius = 18.dp)
                                .background(topFadeBrush)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (hasCustomBg) {
                                        Modifier
                                            .clip(RoundedCornerShape(22.dp))
                                            .liquidFrost(22)
                                            .background(if (shinyPalette.isDark) Color.Black.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.42f))
                                            .border(1.dp, Color.White.copy(alpha = 0.70f), RoundedCornerShape(22.dp))
                                            .padding(horizontal = 14.dp, vertical = 6.dp)
                                    } else {
                                        Modifier
                                    }
                                )
                                .tapPressFeedback(enabled = !isStaffSpaceLocked) { handleTopRightSecretTap() }
                        ) {
                            Text(
                                text = headerTitle,
                                style = readableTextStyle(
                                    baseSizeSp = 18.5f * fontScale,
                                    color = shinyPalette.text,
                                    fontWeight = FontWeight.Bold,
                                    hasCustomBg = false,
                                    dimAlpha = bgDimAlpha,
                                    isDark = shinyPalette.isDark
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            val lockBadge = when {
                                isStaffSpaceLocked -> " [员工已锁定]"
                                isManager && lockedManagerStores[currentStore.id] == true -> " [已锁定]"
                                else -> ""
                           }
                            Text(
                                text = "${currentRole.label(lang)}$lockBadge · ${if (googleEmail.isNotBlank()) googleEmail else "Guest"}",
                                style = readableTextStyle(
                                    baseSizeSp = 11f * fontScale,
                                    color = shinyPalette.accent,
                                    fontWeight = FontWeight.Medium,
                                    hasCustomBg = false,
                                    dimAlpha = bgDimAlpha,
                                    isDark = shinyPalette.isDark
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                       }
                        Spacer(Modifier.width(8.dp))
                        GearButton(
                            palette = shinyPalette,
                            active = currentTab == 2,
                            tint = shinyPalette.text
                        ) {
                            currentTab = if (currentTab == 2) lastMainTab else 2
                       }
                   }
               }

                }

                // 新增配件弹窗
                if (showAccAddDialog && isManager) {
                    FrostedGlassModal(
                        title = ui.addAccHeader,
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.addBtn,
                        onDismiss = { showAccAddDialog = false },
                        onConfirm = {
                            if (newAccModel.isNotBlank()) {
                                val addCount = newAccQty.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                val mTrim = newAccModel.trim()
                                val cTrim = newAccColor.trim().ifEmpty { "Standard" }
                                val tTrim = newAccType.trim().ifEmpty { "ACCESSORY" }
                                deletedItemKeys.remove(buildStockDedupKey("Accessory", mTrim, cTrim, true))
                                accessoryStocks.add(
                                    0,
                                    StoreStockItem(
                                        id = "a_${System.currentTimeMillis()}",
                                        model = mTrim,
                                        color = cTrim,
                                        category = "Accessory",
                                        stock = addCount,
                                        sold = 0,
                                        itemType = tTrim
                                    )
                                )
                                newAccModel = ""
                                newAccColor = ""
                                newAccQty = "1"
                                showAccAddDialog = false
                                triggerSyncPush(listOf(StockChange(mTrim, cTrim, addCount, 0)))
                           }
                        },
                        dismissText = ui.clearLabel,
                        onDismissAction = { showAccAddDialog = false }
                    ) {
                        LiquidInput(newAccModel, { newAccModel = it }, ui.newAccModelPlaceholder, shinyPalette, fontScale)
                        LiquidInput(newAccColor, { newAccColor = it }, ui.newColorPlaceholder, shinyPalette, fontScale)
                        LiquidInput(newAccQty, { raw -> newAccQty = raw.filter { it.isDigit() } }, ui.stockLabel, shinyPalette, fontScale)
                        LiquidInput(newAccType, { newAccType = it }, ui.newItemTypePlaceholder, shinyPalette, fontScale)
                   }
               }

                // 选择拍照 / 相册
                if (showScanSource) {
                    FrostedGlassModal(
                        title = "拍单记录销售",
                        solid = true,
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = "拍照",
                        onDismiss = { showScanSource = false },
                        onConfirm = {
                            showScanSource = false
                            try {
                                receiptCamera.launch(receiptPhotoUri(context))
                            } catch (e: Exception) {
                                Toast.makeText(context, "无法打开相机: ${e.message}", Toast.LENGTH_LONG).show()
                           }
                        },
                        dismissText = "从相册选",
                        onDismissAction = {
                            showScanSource = false
                            receiptPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                       }
                    ) {
                        Text(
                            text = "请拍正、拍清楚整张单（要看得到 Document No. 和 Amount）。",
                            fontSize = (13 * fontScale).sp,
                            color = shinyPalette.text
                        )
                   }
               }

                LaunchedEffect(showSaleDialog, saleInvoice) {
                    saleScanned = ""
                    val no = saleInvoice.trim().uppercase(Locale.ROOT)
                    if (showSaleDialog && Regex("""^[A-Z]{1,4}-\d{4}-\d{4}$""").matches(no)) {
                        delay(300L)
                        checkInvoiceScanned(effectiveSyncUrl(), no) { info ->
                            if (saleInvoice.trim().uppercase(Locale.ROOT) == no) saleScanned = info
                       }
                   }
               }

                // 确认后才写进表格
                if (showSaleDialog) {
                    FrostedGlassModal(
                        title = "确认销售记录",
                        solid = true,
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = when {
                            saleScanned.isNotBlank() -> "知道了"
                            isSavingSale -> "保存中..."
                            else -> ui.saveBtn
                        },
                        onDismiss = { if (!isSavingSale) showSaleDialog = false },
                        onConfirm = {
                            if (saleScanned.isNotBlank()) {
                                showSaleDialog = false
                            } else {
                            val invoice = saleInvoice.trim().uppercase(Locale.ROOT)
                            val dateOk = try {
                                LocalDate.parse(saleDate.trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                                true
                            } catch (_: Exception) {
                                false
                           }
                            val problem = when {
                                !Regex("""^[A-Z]{1,4}-\d{4}-\d{4}$""").matches(invoice) -> "Invoice No 格式不对，例如 TLCS-2612-0070"
                                !dateOk -> "日期格式要 dd/MM/yyyy"
                                salePrices.isEmpty() && saleLines.none { it.include } -> "没有要记录的货品"
                                saleLines.any { it.include && it.model.isBlank() } -> "有货品还没选，请选择或取消"
                                salePrices.isNotEmpty() && findFilmStock() == null -> "配件库存里找不到 Rock Space 贴膜"
                                salePrices.any { it !in FILM_PRICES } -> "请选价钱"
                                salePromoter.isBlank() -> "请选你的名字"
                                else -> null
                           }
                            if (problem != null) {
                                Toast.makeText(context, problem, Toast.LENGTH_SHORT).show()
                            } else if (!isSavingSale) {
                                isSavingSale = true
                                saleError = ""
                                prefs.edit()
                                    .putString("promoter_${googleEmail.lowercase(Locale.ROOT)}", salePromoter)
                                    .apply()
                                saveReceiptSale(
                                    rawUrl = effectiveSyncUrl(),
                                    storeId = currentStore.id,
                                    invoiceNo = invoice,
                                    date = saleDate.trim(),
                                    prices = salePrices.toList(),
                                    dtp = saleDtp.trim(),
                                    promoter = salePromoter,
                                    items = saleLines.filter { it.include } +
                                        listOfNotNull(
                                            findFilmStock()?.takeIf { salePrices.isNotEmpty() }?.let {
                                                SaleLine("film", salePrices.size, true, it.model, it.color)
                                           }
                                        )
                                ) { ok, msg ->
                                    isSavingSale = false
                                    if (ok) {
                                        showSaleDialog = false
                                        // 卖了手机，照旧弹分期提醒
                                        if (saleLines.any { it.include && !it.isAcc }) showInstallmentReminder = true
                                        pullFromSheetNow(showToast = false, forceBypassGrace = true)
                                   }
                                    saleError = if (ok) "" else msg
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                               }
                           }
                           }
                        },
                        dismissText = if (saleScanned.isBlank()) "取消" else null,
                        onDismissAction = { if (!isSavingSale) showSaleDialog = false }
                    ) {
                        if (saleScanned.isNotBlank()) {
                            Text(
                                text = "✓ 这张单扫过了",
                                fontSize = (24 * fontScale).sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF22C55E)
                            )
                            Text(saleInvoice, fontSize = (18 * fontScale).sp, fontWeight = FontWeight.Bold, color = shinyPalette.text)
                            if (saleScanned != "-") {
                                Text("记录人：$saleScanned", fontSize = (14 * fontScale).sp, color = shinyPalette.text)
                           }
                            Text("库存不会再扣。", fontSize = (13 * fontScale).sp, color = shinyPalette.muted)
                        } else {
                        if (saleError.isNotBlank()) {
                            Text(
                                text = "没有保存：$saleError",
                                fontSize = (14 * fontScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFEF4444)
                            )
                       }
                        if (saleInvoice.isBlank()) {
                            Text(
                                text = "照片没读清楚，建议按“取消”再拍一次（拍正、整张单入镜）",
                                fontSize = (13.5 * fontScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF59E0B)
                            )
                       }
                        Text("Invoice No", fontSize = (12 * fontScale).sp, color = shinyPalette.muted)
                        LiquidInput(saleInvoice, { saleInvoice = it }, "TLCS-0000-0000", shinyPalette, fontScale)
                        Text("Date", fontSize = (12 * fontScale).sp, color = shinyPalette.muted)
                        LiquidInput(saleDate, { saleDate = it }, "dd/MM/yyyy", shinyPalette, fontScale)

                        Text("扣库存", fontSize = (13 * fontScale).sp, fontWeight = FontWeight.Bold, color = shinyPalette.accent)
                        saleLines.forEachIndexed { i, line ->
                            val stock = (if (line.isAcc) accessoryStocks else phoneStocks)
                                .firstOrNull { it.model == line.model && it.color == line.color }
                            val unknown = line.include && line.model.isBlank()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(shinyPalette.accent.copy(alpha = 0.18f))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = when {
                                        !line.include -> "不扣"
                                        unknown -> "认不出，请选货品"
                                        else -> line.model
                                    },
                                    fontSize = (20 * fontScale).sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (unknown) Color(0xFFF59E0B) else shinyPalette.text
                                )
                                if (line.include && !unknown) {
                                    Text(
                                        text = "${line.color}  ·  −${line.qty}（现有 ${stock?.stock ?: "?"}）",
                                        fontSize = (16 * fontScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = shinyPalette.text
                                    )
                               }
                                Text(text = "单上：${line.desc}", fontSize = (12 * fontScale).sp, color = shinyPalette.muted)
                           }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                GlassActionButton(
                                    text = "选货品",
                                    palette = shinyPalette,
                                    glassOpacity = glassOpacity,
                                    fontScale = fontScale,
                                    sheenStrength = dropletStrength,
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    pickSearch = ""
                                    pickingLine = i
                               }
                                GlassActionButton(
                                    text = if (line.include) "不扣" else "要扣",
                                    palette = shinyPalette,
                                    glassOpacity = glassOpacity,
                                    fontScale = fontScale,
                                    sheenStrength = dropletStrength,
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                ) { if (i < saleLines.size) saleLines[i] = saleLines[i].copy(include = !saleLines[i].include) }
                           }
                       }
                        GlassActionButton(
                            text = "+ 加手机 / 配件",
                            palette = shinyPalette,
                            glassOpacity = glassOpacity,
                            fontScale = fontScale,
                            sheenStrength = dropletStrength,
                            compact = true,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            pickSearch = ""
                            saleLines.add(SaleLine("手动添加", 1, false, "", "", include = false))
                            pickingLine = saleLines.lastIndex
                       }
                        val film = findFilmStock()
                        if (salePrices.isNotEmpty()) {
                            Text(
                                text = if (film == null) "配件库存里找不到贴膜" else "贴膜  −${salePrices.size}（现有 ${film.stock}）",
                                fontSize = (13 * fontScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = shinyPalette.text
                            )
                       }

                        if (salePrices.isEmpty()) {
                            Text(
                                text = "单上没有认到 Rock Space 膜",
                                fontSize = (12.5 * fontScale).sp,
                                color = Color(0xFFF59E0B)
                            )
                       }
                        salePrices.forEachIndexed { i, price ->
                            Text(
                                text = "膜 ${i + 1} 价钱 (RM)",
                                fontSize = (12 * fontScale).sp,
                                color = shinyPalette.muted
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FILM_PRICES.forEach { p ->
                                    GlassActionButton(
                                        text = "$p",
                                        palette = shinyPalette,
                                        glassOpacity = glassOpacity,
                                        fontScale = fontScale,
                                        sheenStrength = dropletStrength,
                                        emphasized = price == p,
                                        compact = true,
                                        modifier = Modifier.weight(1f)
                                    ) { if (i < salePrices.size) salePrices[i] = p }
                               }
                                GlassActionButton(
                                    text = "✕",
                                    palette = shinyPalette,
                                    glassOpacity = glassOpacity,
                                    fontScale = fontScale,
                                    sheenStrength = dropletStrength,
                                    compact = true,
                                    modifier = Modifier.width(38.dp)
                                ) { if (i < salePrices.size) salePrices.removeAt(i) }
                           }
                       }
                        GlassActionButton(
                            text = "+ 加一片膜",
                            palette = shinyPalette,
                            glassOpacity = glassOpacity,
                            fontScale = fontScale,
                            sheenStrength = dropletStrength,
                            compact = true,
                            modifier = Modifier.fillMaxWidth()
                        ) { salePrices.add(0) }

                        Text("DTP（可以留空）", fontSize = (12 * fontScale).sp, color = shinyPalette.muted)
                        LiquidInput(saleDtp, { saleDtp = it }, "DTP", shinyPalette, fontScale)

                        Text(
                            text = "Promoter: ${salePromoter.ifBlank { "请选（这个账号只需选一次）" }}",
                            fontSize = (13 * fontScale).sp,
                            fontWeight = FontWeight.SemiBold,
                            color = shinyPalette.text
                        )
                        if (pickingPromoter) {
                            val names = (0..3)
                                .mapNotNull { staffNames[it]?.trim() }
                                .filter { it.isNotEmpty() && !it.matches(Regex("""^(Staff|Staf|员工)\s*\d+$""")) }
                                .ifEmpty { listOf(googleDisplayName).filter { it.isNotBlank() } }
                            names.forEach { name ->
                                GlassActionButton(
                                    text = name,
                                    palette = shinyPalette,
                                    glassOpacity = glassOpacity,
                                    fontScale = fontScale,
                                    sheenStrength = dropletStrength,
                                    emphasized = salePromoter == name,
                                    compact = true,
                                    modifier = Modifier.fillMaxWidth()
                                ) { salePromoter = name }
                           }
                        } else {
                            GlassActionButton(
                                text = "换名字",
                                palette = shinyPalette,
                                glassOpacity = glassOpacity,
                                fontScale = fontScale,
                                sheenStrength = dropletStrength,
                                compact = true
                            ) { pickingPromoter = true }
                       }
                       }
                   }
               }

                // 手动选货品（会记住，下次自动对上）
                if (showSaleDialog && pickingLine in saleLines.indices) {
                    FrostedGlassModal(
                        title = "选货品",
                        solid = true,
                        palette = shinyPalette,
                        glassOpacity = 0f,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = "返回",
                        onDismiss = { pickingLine = -1 }
                    ) {
                        Text(saleLines[pickingLine].desc, fontSize = (12 * fontScale).sp, color = shinyPalette.muted)
                        LiquidInput(pickSearch, { pickSearch = it }, ui.searchPlaceholder, shinyPalette, fontScale)
                        val all = phoneStocks.map { it to false } + accessoryStocks.map { it to true }
                        val words = pickSearch.trim().split(" ").filter { it.isNotBlank() }
                        all.filter { (st, _) -> words.all { w -> "${st.model} ${st.color}".contains(w, true) } }
                            .take(30)
                            .forEach { (st, isAcc) ->
                                GlassActionButton(
                                    text = "${st.model} · ${st.color} (${st.stock})",
                                    palette = shinyPalette,
                                    glassOpacity = glassOpacity,
                                    fontScale = fontScale,
                                    sheenStrength = dropletStrength,
                                    compact = true,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val i = pickingLine
                                    if (i in saleLines.indices) {
                                        val line = saleLines[i]
                                        saleLines[i] = line.copy(isAcc = isAcc, model = st.model, color = st.color, include = true)
                                        if (line.desc != "手动添加") {
                                            prefs.edit()
                                                .putString(aliasKey(line.desc), "${if (isAcc) "A" else "P"}|${st.model}|${st.color}")
                                                .apply()
                                       }
                                   }
                                    pickingLine = -1
                               }
                           }
                   }
               }

                // 9:30 提醒去盘点
                if (showDailyPrompt && !dailyCheckOpen) {
                    FrostedGlassModal(
                        title = tr("该盘点了", "Time to check stock", "Masa semak stok"),
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = tr("去盘点", "Start check", "Mula semak"),
                        onDismiss = { snoozeDailyPrompt() },
                        onConfirm = {
                            showDailyPrompt = false
                            currentTab = 3
                            lastMainTab = 3
                            pullFromSheetNow(showToast = false, forceBypassGrace = true)
                            dailyCheckOpen = true
                        },
                        dismissText = tr("30 分钟后再提醒", "Remind in 30 min", "Ingatkan 30 minit"),
                        onDismissAction = { snoozeDailyPrompt() }
                    ) {
                        Text(
                            text = tr(
                                "已经过了 9:30，今天的开店盘点还没完成。",
                                "It is past 9:30 and today's opening stock check is not done yet.",
                                "Sudah lepas 9:30 dan semakan stok pembukaan belum selesai."
                            ),
                            fontSize = (14.5 * fontScale).sp,
                            color = shinyPalette.text
                        )
                   }
               }

                // 开店盘点清单
                if (dailyCheckOpen) {
                    DailyStockCheckScreen(
                        lang = lang,
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        phones = phoneStocks,
                        accessories = accessoryStocks,
                        counted = dailyCounted,
                        expected = dailyExpected,
                        liteMode = liteMode,
                        workingToday = workingToday,
                        alreadyDone = dailyDone,
                        onLiteChange = { liteOverride = it },
                        onSetCount = { k, q ->
                            if (q == null) {
                                dailyCounted.remove(k)
                                dailyExpected.remove(k)
                            } else {
                                dailyCounted[k] = q
                                dailyExpected[k] = phoneStocks.firstOrNull { checkItemKey(it, false) == k }?.stock
                                    ?: accessoryStocks.firstOrNull { checkItemKey(it, true) == k }?.stock ?: q
                           }
                            saveDailyCounted()
                        },
                        onFinish = {
                            val v = whoAmI() + "|" + nowHm()
                            dailyDone = v
                            prefs.edit().putString(dcKey("done"), v).apply()
                            dailyCheckOpen = false
                            val all = phoneStocks.map { checkItemKey(it, false) to it } +
                                accessoryStocks.map { checkItemKey(it, true) to it }
                            val diffs = all.mapNotNull { (key, item) ->
                                val c = dailyCounted[key] ?: return@mapNotNull null
                                val system = dailyExpected[key] ?: item.stock
                                if (c == system) null else "${item.model} ${item.color}".trim() + " 系统$system 实点$c"
                           }
                            val phoneDone = phoneStocks.count { dailyCounted.containsKey(checkItemKey(it, false)) }
                            val accDone = accessoryStocks.count { dailyCounted.containsKey(checkItemKey(it, true)) }
                            val result = if (diffs.isEmpty()) "全部相符" else "不符：" + diffs.joinToString("；")
                            recordDaily(
                                "check",
                                diffs.size.toDouble(),
                                "手机 $phoneDone/${phoneStocks.size} · 配件 $accDone/${accessoryStocks.size} · $result"
                            )
                            Toast.makeText(context, tr("盘点已完成", "Stock check done", "Semakan selesai"), Toast.LENGTH_SHORT).show()
                        },
                        onClose = { dailyCheckOpen = false }
                    )
               }

                // 来货：拍照来源
                if (showReceiveSource) {
                    FrostedGlassModal(
                        title = "拍出库单",
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = "拍照",
                        onDismiss = { showReceiveSource = false },
                        onConfirm = {
                            showReceiveSource = false
                            deliveryCamera.launch(receiptPhotoUri(context))
                        },
                        dismissText = "从相册选",
                        onDismissAction = {
                            showReceiveSource = false
                            deliveryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        solid = true
                    ) {
                        Text("整张表格要拍进去，纸尽量放平", fontSize = (13 * fontScale).sp, color = shinyPalette.text)
                   }
               }

                // 来货：确认
                if (showReceiveDialog) {
                    val done = receiveScanned.isNotBlank()
                    FrostedGlassModal(
                        title = if (done) "✓ 这张单入过了" else "确认来货",
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = if (done) "知道了" else if (isReceiving) "保存中…" else "加进库存",
                        onDismiss = { if (!isReceiving) showReceiveDialog = false },
                        onConfirm = onConfirm@{
                            if (done) {
                                showReceiveDialog = false
                                return@onConfirm
                           }
                            if (isReceiving) return@onConfirm
                            if (receiveDoc.isBlank()) {
                                receiveError = "请填单号（右上角条码下面的 NO.）"
                                return@onConfirm
                           }
                            val array = JSONArray()
                            receiveLines.forEach { line ->
                                val imeis = JSONArray()
                                line.item.imeis.forEach { imeis.put(it) }
                                array.put(
                                    JSONObject().put("name", line.item.name).put("isAcc", !line.item.isPhone)
                                        .put("model", line.model).put("color", line.color)
                                        .put("qty", line.item.qty).put("imeis", imeis)
                                )
                           }
                            val payload = JSONObject().put("action", "receive").put("storeId", currentStore.id)
                                .put("docNo", receiveDoc.trim()).put("date", LocalDate.now().toString())
                                .put("by", whoAmI()).put("remark", receiveRemark).put("items", array).toString()
                            isReceiving = true
                            receiveError = ""
                            saveDelivery(effectiveSyncUrl(), payload) { ok, msg ->
                                isReceiving = false
                                if (ok) {
                                    showReceiveDialog = false
                                    Toast.makeText(context, msg.ifBlank { "来货已记录，库存已加" }, Toast.LENGTH_LONG).show()
                                    loadDailyLog()
                                    pullFromSheetNow(showToast = false, forceBypassGrace = true)
                                } else {
                                    receiveError = msg
                               }
                           }
                        },
                        dismissText = if (done) null else "取消",
                        onDismissAction = if (done) null else ({ if (!isReceiving) showReceiveDialog = false }),
                        solid = true
                    ) {
                        Column(
                            modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (done) {
                                Text("$receiveDoc\n记录人：$receiveScanned\n库存不会再加。", fontSize = (14 * fontScale).sp, color = shinyPalette.text)
                            } else {
                                Text("单号", fontSize = (12 * fontScale).sp, color = shinyPalette.muted)
                                LiquidInput(
                                    value = receiveDoc,
                                    onValueChange = { receiveDoc = it.trim().uppercase(Locale.ROOT) },
                                    placeholder = "SGMY…",
                                    palette = shinyPalette,
                                    fontScale = fontScale
                                )
                                receiveWarnings.forEach {
                                    Text(it, fontSize = (12.5 * fontScale).sp, color = Color(0xFFF59E0B))
                               }
                                Text("单上备注（写 型号-数量颜色 会记成欠货）", fontSize = (12 * fontScale).sp, color = shinyPalette.muted)
                                LiquidInput(
                                    value = receiveRemark,
                                    onValueChange = { receiveRemark = it },
                                    placeholder = "例：V80LITE(8+256)-2PINK",
                                    palette = shinyPalette,
                                    fontScale = fontScale
                                )
                                receiveLines.forEachIndexed { index, line ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(shinyPalette.muted.copy(alpha = 0.12f))
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = (if (line.item.isPhone) "手机" else "配件 / 礼品") + "  × ${line.item.qty}",
                                            fontSize = (12 * fontScale).sp,
                                            color = shinyPalette.muted
                                        )
                                        Text(
                                            text = if (line.model.isBlank()) line.item.name else "${line.model} ${line.color}",
                                            fontSize = (16 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = shinyPalette.text
                                        )
                                        if (line.model.isBlank()) {
                                            Text("库存里认不到：只记录，不加库存", fontSize = (11.5 * fontScale).sp, color = Color(0xFFF59E0B))
                                       }
                                        line.item.imeis.forEach {
                                            Text(it, fontSize = (12.5 * fontScale).sp, color = shinyPalette.muted)
                                       }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            GlassActionButton(
                                                text = "选货品",
                                                palette = shinyPalette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                compact = true
                                            ) {
                                                receiveSearch = ""
                                                receivePicking = index
                                           }
                                            if (line.model.isNotBlank()) {
                                                GlassActionButton(
                                                    text = "不加库存",
                                                    palette = shinyPalette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true
                                                ) { receiveLines[index] = line.copy(model = "", color = "") }
                                           }
                                       }
                                   }
                               }
                                if (receiveError.isNotBlank()) {
                                    Text(receiveError, fontSize = (13 * fontScale).sp, color = Color(0xFFEF4444))
                               }
                           }
                       }
                   }
               }

                // 来货：手动选货品
                receiveLines.getOrNull(receivePicking)?.let { line ->
                    FrostedGlassModal(
                        title = "选货品",
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = "取消",
                        onDismiss = { receivePicking = -1 },
                        onConfirm = { receivePicking = -1 },
                        solid = true
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("单上：${line.item.name}", fontSize = (12 * fontScale).sp, color = shinyPalette.muted)
                            LiquidInput(
                                value = receiveSearch,
                                onValueChange = { receiveSearch = it },
                                placeholder = "搜索型号 / 颜色",
                                palette = shinyPalette,
                                fontScale = fontScale
                            )
                            val source = if (line.item.isPhone) phoneStocks.toList() else accessoryStocks.toList()
                            LazyColumn(modifier = Modifier.heightIn(max = 340.dp)) {
                                items(source.filter { "${it.model} ${it.color}".contains(receiveSearch, ignoreCase = true) }) { stock ->
                                    Text(
                                        text = "${stock.model} · ${stock.color}（现有 ${stock.stock}）",
                                        fontSize = (13.5 * fontScale).sp,
                                        color = shinyPalette.text,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                receiveLines[receivePicking] = line.copy(model = stock.model, color = stock.color)
                                                prefs.edit().putString(
                                                    aliasKey(line.item.name),
                                                    "${if (line.item.isPhone) "P" else "A"}|${stock.model}|${stock.color}"
                                                ).apply()
                                                receivePicking = -1
                                           }
                                            .padding(vertical = 10.dp)
                                    )
                               }
                           }
                       }
                   }
               }

                // 对货表
                val openSheet = auditSheet
                if (auditOpen && openSheet != null) {
                    StockAuditScreen(
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        sheet = openSheet,
                        fileName = auditName,
                        ticked = auditTicked,
                        counts = auditCounts,
                        extra = auditExtra,
                        message = auditMessage,
                        onToggleItem = { toggleAuditItem(it) },
                        onToggleSerial = { item, serial -> toggleAuditSerial(item, serial) },
                        onSetCount = { item, n -> auditCounts[item.row] = n; saveAudit() },
                        onRemoveExtra = { auditExtra.remove(it); saveAudit() },
                        onScan = { scanAudit() },
                        onSend = { sendAudit() },
                        onClose = { auditOpen = false }
                    )
               }

                // 开店 / 关店现金
                cashDialogType?.let { cashType ->
                    CashCountDialog(
                        lang = lang,
                        type = cashType,
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        existing = readCash(cashType),
                        openTotal = cashInfo("open")?.first,
                        onSave = { obj ->
                            obj.put("by", whoAmI())
                            obj.put("at", nowHm())
                            prefs.edit().putString(cashKey(cashType), obj.toString()).apply()
                            cashDialogType = null
                            val parts = listOf(100, 50, 20, 10, 5, 1).mapNotNull { n ->
                                obj.optInt("c$n", 0).takeIf { it > 0 }?.let { "RM$n×$it" }
                            }.toMutableList()
                            if (obj.optDouble("coins", 0.0) > 0) parts.add("硬币 " + formatRm(obj.optDouble("coins", 0.0)))
                            if (obj.optString("note").isNotBlank()) parts.add("备注：" + obj.optString("note"))
                            recordDaily(cashType, obj.optDouble("total", 0.0), parts.joinToString(", "))
                            Toast.makeText(context, tr("已保存", "Saved", "Disimpan"), Toast.LENGTH_SHORT).show()
                        },
                        onClose = { cashDialogType = null }
                    )
               }

                // 手机卖出后的温馨提醒（分期 / Grab / Atome）
                if (showInstallmentReminder) {
                    FrostedGlassModal(
                        title = ui.installmentTitle,
                        solid = true,
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.installmentYes,
                        onDismiss = { showInstallmentReminder = false },
                        onConfirm = {
                            showInstallmentReminder = false
                            openInstallmentForm()
                        },
                        dismissText = ui.installmentNo,
                        onDismissAction = { showInstallmentReminder = false }
                    ) {
                        val promoToday = LocalDate.now()
                        val activePromos = CREDIT_CARD_PROMOS.filter {
                            !promoToday.isBefore(it.start) && !promoToday.isAfter(it.end)
                       }
                        val sameBanks = activePromos.map { it.banks }.distinct().size == 1
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = ui.installmentQuestion,
                                fontSize = (14.5 * fontScale).sp,
                                color = shinyPalette.text
                            )
                            if (activePromos.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Credit Card 信用卡分期优惠",
                                        fontSize = (13 * fontScale).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = shinyPalette.accent
                                    )
                                    Text(
                                        text = "Exclusive of Concept Store Promotion Policy",
                                        fontSize = (11 * fontScale).sp,
                                        color = shinyPalette.muted
                                    )
                               }
                                activePromos.forEach { promo ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(shinyPalette.accent.copy(alpha = 0.12f))
                                            .border(1.dp, shinyPalette.accent.copy(alpha = 0.30f), RoundedCornerShape(14.dp))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = promo.series,
                                                fontSize = (14.5 * fontScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = shinyPalette.text
                                            )
                                            Text(
                                                text = "${promo.benefitLabel} ${promo.rebate}",
                                                fontSize = (14.5 * fontScale).sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = shinyPalette.accent
                                            )
                                       }
                                        Text(
                                            text = "Date: ${promo.periodText}",
                                            fontSize = (11.5 * fontScale).sp,
                                            color = shinyPalette.muted
                                        )
                                        if (promo.note.isNotEmpty()) {
                                            Text(
                                                text = promo.note,
                                                fontSize = (11.5 * fontScale).sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = shinyPalette.text
                                            )
                                       }
                                        if (!sameBanks) {
                                            Text(
                                                text = "Bank: ${promo.banks}",
                                                fontSize = (11.5 * fontScale).sp,
                                                color = shinyPalette.muted
                                            )
                                       }
                                   }
                               }
                                if (sameBanks) {
                                    Text(
                                        text = "Bank: ${activePromos.first().banks}",
                                        fontSize = (11.5 * fontScale).sp,
                                        color = shinyPalette.muted
                                    )
                               }
                           }
                       }
                   }
               }

                // 一次退多个货弹窗
                val retPair = returnTargetItem
                if (retPair != null) {
                    val (targetItem, targetIsAcc) = retPair
                    val maxReturn = targetItem.stock.coerceAtLeast(1)
                    val safeReturnQty = returnQty.coerceIn(1, maxReturn)
                    FrostedGlassModal(
                        title = "${ui.returnBtn} · ${targetItem.model}",
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = "${ui.returnBtn} ($safeReturnQty)",
                        onDismiss = { returnTargetItem = null },
                        onConfirm = {
                            applyReturnQuantity(targetItem, targetIsAcc, safeReturnQty)
                            returnTargetItem = null
                        },
                        dismissText = ui.clearLabel,
                        onDismissAction = { returnTargetItem = null }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "${targetItem.color} · 当前${ui.stockLabel}: ${targetItem.stock}",
                                fontSize = (12.5 * fontScale).sp,
                                color = shinyPalette.muted
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GlassActionButton(
                                    text = "-1",
                                    palette = shinyPalette,
                                    glassOpacity = glassOpacity,
                                    fontScale = fontScale,
                                    sheenStrength = dropletStrength,
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    returnQty = (safeReturnQty - 1).coerceAtLeast(1)
                               }
                                Text(
                                    text = "$safeReturnQty",
                                    fontSize = (22 * fontScale).sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = shinyPalette.accent,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1.2f)
                                )
                                GlassActionButton(
                                    text = "+1",
                                    palette = shinyPalette,
                                    glassOpacity = glassOpacity,
                                    fontScale = fontScale,
                                    sheenStrength = dropletStrength,
                                    emphasized = true,
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    returnQty = (safeReturnQty + 1).coerceAtMost(maxReturn)
                               }
                           }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(1, 2, 3, 5, maxReturn).distinct().forEach { preset ->
                                    GlassActionButton(
                                        text = if (preset == maxReturn) "全部($preset)" else "${preset}件",
                                        palette = shinyPalette,
                                        glassOpacity = glassOpacity,
                                        fontScale = (fontScale * 0.88f).coerceAtLeast(0.78f),
                                        sheenStrength = dropletStrength,
                                        emphasized = safeReturnQty == preset,
                                        compact = true,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        returnQty = preset.coerceIn(1, maxReturn)
                                   }
                               }
                           }
                       }
                   }
               }

                if (showLoginDialog) {
                    var draftEmail by remember(googleEmail) { mutableStateOf(googleEmail) }
                    var draftName by remember(googleDisplayName) { mutableStateOf(googleDisplayName) }
                    var draftStore by remember(currentStore, isStaffSpaceLocked) { mutableStateOf(currentStore) }
                    var draftRole by remember(currentRole, isStaffSpaceLocked) {
                        mutableStateOf(if (isStaffSpaceLocked) UserRole.STAFF else currentRole)
                   }
                    val loginScope = rememberCoroutineScope()
                    var isSigningIn by remember { mutableStateOf(false) }

                    FrostedGlassModal(
                        title = ui.googleLoginTitle,
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.googleSignInBtn,
                        onDismiss = {
                            if (googleLoggedIn) showLoginDialog = false
                        },
                        onConfirm = {
                            if (draftEmail.isBlank()) {
                                Toast.makeText(context, "请先点击 Continue with Google 登录", Toast.LENGTH_SHORT).show()
                            } else {
                                applyGoogleSignIn(draftEmail, draftName, draftStore, draftRole)
                           }
                       }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = if (isStaffSpaceLocked) {
                                    "当前处于店员空间（${currentStore.displayName}），已锁定门店与身份；如需更换请先 Sign Out。"
                                } else {
                                    ui.googleLoginDesc
                                },
                                fontSize = (12 * fontScale).sp,
                                color = shinyPalette.muted
                            )
                            GlassActionButton(
                                text = if (isSigningIn) "Connecting Google..." else "G  Continue with Google",
                                palette = shinyPalette,
                                glassOpacity = glassOpacity,
                                fontScale = fontScale,
                                sheenStrength = dropletStrength,
                                emphasized = true,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (!isSigningIn) {
                                    isSigningIn = true
                                    loginScope.launch {
                                        val res = launchRealGoogleSignIn(context)
                                        isSigningIn = false
                                        res.onSuccess { (realEmail, realName, _) ->
                                            draftEmail = realEmail
                                            draftName = realName
                                            applyGoogleSignIn(realEmail, realName, draftStore, draftRole)
                                        }.onFailure { err ->
                                            Toast.makeText(context, "Google 登录失败: ${err.message}", Toast.LENGTH_LONG).show()
                                       }
                                   }
                               }
                           }
                            if (draftEmail.isNotBlank()) {
                                Text(
                                    text = "当前账号: $draftEmail",
                                    fontSize = (11.5 * fontScale).sp,
                                    color = shinyPalette.accent
                                )
                           }
                            LiquidInput(
                                value = draftName,
                                onValueChange = { draftName = it },
                                placeholder = ui.googleNamePlaceholder,
                                palette = shinyPalette,
                                fontScale = fontScale
                            )
                            Text(
                                text = ui.selectStoreLabel,
                                fontSize = (12.5 * fontScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = shinyPalette.text
                            )
                            if (isStaffSpaceLocked) {
                                GlassActionButton(
                                    text = "${currentStore.displayName} [已锁定门店]",
                                    palette = shinyPalette,
                                    glassOpacity = glassOpacity,
                                    fontScale = (fontScale * 0.9f).coerceAtLeast(0.8f),
                                    sheenStrength = dropletStrength,
                                    emphasized = true,
                                    compact = true,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Toast.makeText(context, "店员空间已锁定当前门店", Toast.LENGTH_SHORT).show()
                               }
                            } else {
                                ALLOWED_STORES.forEach { st ->
                                    val selected = draftStore.id == st.id
                                    val isLocked = lockedManagerStores[st.id] == true
                                    val lockedEmail = lockedManagerEmails[st.id].orEmpty()
                                    GlassActionButton(
                                        text = if (isLocked) "${st.displayName} [店长:${lockedEmail.substringBefore("@")}]" else st.displayName,
                                        palette = shinyPalette,
                                        glassOpacity = glassOpacity,
                                        fontScale = (fontScale * 0.9f).coerceAtLeast(0.8f),
                                        sheenStrength = dropletStrength,
                                        emphasized = selected,
                                        compact = true,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        draftStore = st
                                        if (isLocked && lockedEmail.isNotBlank() && !lockedEmail.equals(draftEmail.trim(), ignoreCase = true)) {
                                            draftRole = UserRole.STAFF
                                       }
                                   }
                               }
                           }
                            Text(
                                text = ui.selectRoleLabel,
                                fontSize = (12.5 * fontScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = shinyPalette.text
                            )
                            if (isStaffSpaceLocked) {
                                GlassActionButton(
                                    text = "${UserRole.STAFF.label(lang)} [已锁定]",
                                    palette = shinyPalette,
                                    glassOpacity = glassOpacity,
                                    fontScale = fontScale,
                                    sheenStrength = dropletStrength,
                                    emphasized = true,
                                    compact = true,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Toast.makeText(context, "店员身份已锁定，无法进入店长页", Toast.LENGTH_SHORT).show()
                               }
                            } else {
                                val targetStoreLocked = lockedManagerStores[draftStore.id] == true
                                val targetStoreMgrEmail = lockedManagerEmails[draftStore.id].orEmpty()
                                val managerBlockedForDraft = targetStoreLocked &&
                                    targetStoreMgrEmail.isNotBlank() &&
                                    !targetStoreMgrEmail.equals(draftEmail.trim(), ignoreCase = true)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(UserRole.MANAGER, UserRole.STAFF).forEach { roleItem ->
                                        val isMgrBlocked = roleItem == UserRole.MANAGER && managerBlockedForDraft
                                        GlassActionButton(
                                            text = if (isMgrBlocked) "${roleItem.label(lang)}(已锁)" else roleItem.label(lang),
                                            palette = shinyPalette,
                                            glassOpacity = glassOpacity,
                                            fontScale = fontScale,
                                            sheenStrength = dropletStrength,
                                            emphasized = draftRole == roleItem && !isMgrBlocked,
                                            compact = true,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            if (isMgrBlocked) {
                                                draftRole = UserRole.STAFF
                                                Toast.makeText(
                                                    context,
                                                    "${draftStore.displayName} 店长已锁定为 $targetStoreMgrEmail",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } else {
                                                draftRole = roleItem
                                           }
                                       }
                                   }
                               }
                           }
                            if (googleLoggedIn) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    GlassActionButton(
                                        text = ui.signOutBtn,
                                        palette = shinyPalette,
                                        glassOpacity = glassOpacity,
                                        fontScale = (fontScale * 0.88f).coerceAtLeast(0.78f),
                                        sheenStrength = dropletStrength,
                                        compact = true,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        showLoginDialog = false
                                        performSignOut()
                                   }
                                    GlassActionButton(
                                        text = ui.deleteAccountBtn,
                                        palette = shinyPalette,
                                        glassOpacity = glassOpacity,
                                        fontScale = (fontScale * 0.88f).coerceAtLeast(0.78f),
                                        sheenStrength = dropletStrength,
                                        compact = true,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        showDeleteAccountConfirm = true
                                   }
                               }
                           }
                       }
                   }
               }

                if (showDeleteAccountConfirm) {
                    FrostedGlassModal(
                        title = ui.deleteAccountBtn,
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showDeleteAccountConfirm = false },
                        onConfirm = { performDeleteAccount() },
                        dismissText = ui.clearLabel,
                        onDismissAction = { showDeleteAccountConfirm = false }
                    ) {
                        Text(
                            text = "确认清除当前账号（${googleEmail.ifBlank { "当前账号" }}）的本地登录信息与对应门店锁定状态？",
                            fontSize = (13 * fontScale).sp,
                            color = shinyPalette.text
                        )
                   }
               }

                if (showAdminPasswordDialog && !isStaffSpaceLocked) {
                    FrostedGlassModal(
                        title = "管理员密码验证",
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = {
                            showAdminPasswordDialog = false
                            adminPasswordInput = ""
                        },
                        onConfirm = {
                            if (adminPasswordInput.trim() == ADMIN_UNLOCK_PASSWORD) {
                                showAdminPasswordDialog = false
                                adminPasswordInput = ""
                                showAdminUnlockPage = true
                            } else {
                                Toast.makeText(context, "密码错误", Toast.LENGTH_SHORT).show()
                           }
                        },
                        dismissText = ui.clearLabel,
                        onDismissAction = {
                            showAdminPasswordDialog = false
                            adminPasswordInput = ""
                       }
                    ) {
                        LiquidInput(
                            value = adminPasswordInput,
                            onValueChange = { adminPasswordInput = it },
                            placeholder = "输入管理员密码",
                            palette = shinyPalette,
                            fontScale = fontScale
                        )
                   }
               }

                if (showAdminUnlockPage && !isStaffSpaceLocked) {
                    FrostedGlassModal(
                        title = "门店店长锁定管理",
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showAdminUnlockPage = false }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ALLOWED_STORES.forEach { st ->
                                val isLocked = lockedManagerStores[st.id] == true
                                val lockedEmail = lockedManagerEmails[st.id].orEmpty()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = if (shinyPalette.isDark) 0.06f else 0.35f))
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = st.displayName,
                                            fontSize = (13 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = shinyPalette.text
                                        )
                                        Text(
                                            text = if (isLocked) "已锁定: ${lockedEmail.ifBlank { "Manager" }}" else "未锁定",
                                            fontSize = (11 * fontScale).sp,
                                            color = if (isLocked) shinyPalette.accent else shinyPalette.muted
                                        )
                                   }
                                    GlassActionButton(
                                        text = if (isLocked) "解锁" else "锁定",
                                        palette = shinyPalette,
                                        glassOpacity = glassOpacity,
                                        fontScale = (fontScale * 0.88f).coerceAtLeast(0.78f),
                                        sheenStrength = dropletStrength,
                                        emphasized = isLocked,
                                        compact = true
                                    ) {
                                        if (isLocked) {
                                            setStoreManagerLock(st.id, false, "")
                                            syncManagerLockRemote(effectiveSyncUrl(), st, googleEmail, "unlock_manager") { _, _, _, _ -> }
                                            Toast.makeText(context, "${st.displayName} 店长已解锁", Toast.LENGTH_SHORT).show()
                                        } else {
                                            setStoreManagerLock(st.id, true, googleEmail)
                                            syncManagerLockRemote(effectiveSyncUrl(), st, googleEmail, "claim_manager") { _, _, _, _ -> }
                                            Toast.makeText(context, "${st.displayName} 店长已锁定", Toast.LENGTH_SHORT).show()
                                       }
                                   }
                               }
                           }
                       }
                   }
               }

                if (showLinkQrDialog) {
                    FrostedGlassModal(
                        title = ui.qrTitle,
                        palette = shinyPalette,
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
                                palette = shinyPalette,
                                fontScale = 1f
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                GlassActionButton(
                                    text = ui.genQrBtn,
                                    palette = shinyPalette,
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
                                    palette = shinyPalette,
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
                                        .background(Color.White)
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
                                        color = Color(0xFF0F172A),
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
                        palette = shinyPalette,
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
                            color = shinyPalette.text
                        )
                   }
               }

                if (showOffPickerDialog && isManager) {
                    val isFixedMode = offSelectionMode == 1
                    FrostedGlassModal(
                        title = if (isFixedMode) ui.offModeFixed else ui.offModeVaried,
                        palette = shinyPalette,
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
                                        color = shinyPalette.text
                                    )
                                    SlidingDropletSelectorRow(
                                        items = WEEK_SHORT_NAMES,
                                        selectedIndex = chosenIdx,
                                        onSelect = { dayIdx ->
                                            if (isFixedMode) {
                                                if (dayIdx !in takenByOthers) {
                                                    fixedOffDays[sIdx] = if (fixedOffDays[sIdx] == dayIdx) -1 else dayIdx
                                                    markLocalMutation()
                                                    saveStoreSpaceData(currentStore.id)
                                               }
                                            } else {
                                                customOffDays[sIdx] = dayIdx
                                                markLocalMutation()
                                                saveStoreSpaceData(currentStore.id)
                                           }
                                        },
                                        palette = shinyPalette,
                                        glassOpacity = glassOpacity,
                                        fontScale = (fontScale * 0.88f).coerceAtLeast(0.78f),
                                        dropletStrength = dropletStrength,
                                        heightDp = 32,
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
                        palette = shinyPalette,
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
                                        color = shinyPalette.text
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
                                                palette = shinyPalette,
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
                        title = "${ui.checkUpdateBtn} · ${info.versionName}",
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = if (isDownloadingUpdate) "..." else ui.confirmBtn,
                        onDismiss = {
                            if (!isDownloadingUpdate) showUpdateDialog = false
                        },
                        onConfirm = {
                            if (!isDownloadingUpdate) {
                                startInAppUpdate(info)
                           }
                        },
                        dismissText = ui.clearLabel,
                        onDismissAction = {
                            if (!isDownloadingUpdate) showUpdateDialog = false
                       }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = info.notes.ifBlank { "${info.versionName} (${info.versionCode})" },
                                fontSize = (13 * fontScale).sp,
                                color = shinyPalette.text
                            )
                            if (isDownloadingUpdate || updateStatusText.isNotBlank()) {
                                Text(
                                    text = updateStatusText,
                                    fontSize = (12.5 * fontScale).sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = shinyPalette.accent
                                )
                           }
                       }
                   }
               }

                if (showReleaseNotes) {
                    val notesContent = buildString {
                        if (!availableUpdate?.notes.isNullOrBlank()) {
                            append("最新远端说明:\n${availableUpdate!!.notes}\n\n")
                       }
                        append(HISTORICAL_CHANGELOG.trim())
                   }
                    FrostedGlassModal(
                        title = ui.releaseNotesBtn,
                        palette = shinyPalette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showReleaseNotes = false }
                    ) {
                        Text(
                            text = notesContent,
                            fontSize = (12.5 * fontScale).sp,
                            color = shinyPalette.text
                        )
                   }
               }
           }
       }
   }
}
