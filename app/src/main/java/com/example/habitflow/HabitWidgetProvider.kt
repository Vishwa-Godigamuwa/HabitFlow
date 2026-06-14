package com.example.habitflow

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.*

class HabitWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val prefs = context.getSharedPreferences("HabitFlow", Context.MODE_PRIVATE)
        val habitsJson = prefs.getString("habits", "[]")
        val habitsArray = org.json.JSONArray(habitsJson)

        var totalHabits = 0
        var completedToday = 0
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        for (i in 0 until habitsArray.length()) {
            totalHabits++
            val obj = habitsArray.getJSONObject(i)
            val completionsJson = obj.optJSONArray("completions")

            if (completionsJson != null) {
                for (j in 0 until completionsJson.length()) {
                    if (completionsJson.getString(j) == today) {
                        completedToday++
                        break
                    }
                }
            }
        }

        val percentage = if (totalHabits > 0) {
            (completedToday * 100) / totalHabits
        } else {
            0
        }

        val views = RemoteViews(context.packageName, R.layout.widget_habit)
        views.setTextViewText(R.id.widget_percentage, "$percentage%")
        views.setTextViewText(R.id.widget_details, "$completedToday / $totalHabits habits completed")

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
