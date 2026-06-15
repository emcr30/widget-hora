package com.tuapp.clockwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.*

class ClockWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
        // Arranca el servicio que actualiza cada segundo
        context.startService(Intent(context, UpdateService::class.java))
    }

    override fun onDisabled(context: Context) {
        context.stopService(Intent(context, UpdateService::class.java))
    }

    companion object {
        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_layout)

            // Hora
            val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            views.setTextViewText(R.id.tv_time, timeFmt.format(Date()))

            // Fecha en español
            val dateFmt = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es"))
            val dateStr = dateFmt.format(Date())
                .replaceFirstChar { it.uppercase() }
            views.setTextViewText(R.id.tv_date, dateStr)

            // Clima (se actualiza desde WeatherRepository)
            val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
            val weather = prefs.getString("weather_text", "Cargando clima...") ?: "..."
            views.setTextViewText(R.id.tv_weather, weather)

            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}