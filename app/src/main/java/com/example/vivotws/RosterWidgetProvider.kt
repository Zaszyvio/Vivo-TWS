package com.example.vivotws

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

class RosterWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (widgetId in appWidgetIds) {
            updateRosterWidget(context, appWidgetManager, widgetId)
        }
    }

    companion object {
        private const val PREFS_NAME = "vivo_liquid_store_v1"

        private fun resolveStoreDisplayName(storeId: String): String = when (storeId) {
            "vivo_queensbay" -> "Vivo Queensbay Mall"
            "vivo_alma" -> "Vivo Alma Aeon"
            "vivo_kangar" -> "Vivo Kangar Mall"
            "vivo_gurney" -> "Vivo Gurney Plaza"
            else -> "Vivo TWS"
        }

        private fun shortShiftLabel(raw: String): String = when (raw) {
            "full day", "FULL", "全天", "早晚" -> "FULL"
            "早班", "M", "Morning" -> "M"
            "晚班", "N", "Night" -> "N"
            "offday", "OFF", "休息" -> "OFF"
            "MC" -> "MC"
            "AL" -> "AL"
            "UL" -> "UL"
            else -> "-"
        }

        fun updateRosterWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val storeId = prefs.getString("active_store_id", "vivo_tws") ?: "vivo_tws"
            val storeName = resolveStoreDisplayName(storeId)
            val p = "store_${storeId}_"

            val defaultStaffs = if (storeId == "vivo_tws") {
                listOf("Alvis", "Kabi", "Staff 2", "Staff 3")
            } else {
                listOf("Staff 1", "Staff 2", "Staff 3", "Staff 4")
            }

            val staffNames = (0..3).map { idx ->
                prefs.getString("${p}staff_$idx", defaultStaffs[idx])?.takeIf { it.isNotBlank() } ?: defaultStaffs[idx]
            }

            val today = LocalDate.now()
            val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val sunday = monday.plusDays(6)
            val fmt = DateTimeFormatter.ofPattern("MM/dd")
            val weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

            val todaySummary = (0..3).joinToString(" · ") { idx ->
                val code = prefs.getString("${p}shift_${idx}_$today", "") ?: ""
                "${staffNames[idx]}:${shortShiftLabel(code)}"
            }

            val weekLines = (0..6).joinToString("\n") { offset ->
                val d = monday.plusDays(offset.toLong())
                val marker = if (d == today) "▶ " else ""
                val dayItems = (0..3).joinToString(" ") { idx ->
                    val code = prefs.getString("${p}shift_${idx}_$d", "") ?: ""
                    "${staffNames[idx].take(4)}:${shortShiftLabel(code)}"
                }
                "$marker${weekDays[offset]} ${d.format(fmt)} | $dayItems"
            }

            val views = RemoteViews(context.packageName, R.layout.widget_roster).apply {
                setTextViewText(
                    R.id.tvWidgetHeader,
                    "$storeName · ${monday.format(fmt)}-${sunday.format(fmt)}"
                )
                setTextViewText(R.id.tvWidgetToday, "Today (${today.format(fmt)}): $todaySummary")
                setTextViewText(R.id.tvWidgetWeekBody, weekLines)

                val launchIntent = Intent(context, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    0,
                    launchIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widgetRoot, pendingIntent)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
