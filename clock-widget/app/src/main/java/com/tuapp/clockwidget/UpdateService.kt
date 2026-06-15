package com.tuapp.clockwidget

import android.app.Service
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper

class UpdateService : Service() {

    private val handler = Handler(Looper.getMainLooper())

    private val updateTask = object : Runnable {
        override fun run() {
            refreshWidget()
            // Llama al clima cada 10 minutos
            if (tickCount % 600 == 0) {
                WeatherRepository.fetch(applicationContext)
            }
            tickCount++
            handler.postDelayed(this, 1_000) // cada segundo
        }
    }

    private var tickCount = 0

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        handler.removeCallbacks(updateTask)
        handler.post(updateTask)
        return START_STICKY // se reinicia si Android lo mata
    }

    override fun onDestroy() {
        handler.removeCallbacks(updateTask)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun refreshWidget() {
        val manager = AppWidgetManager.getInstance(this)
        val ids = manager.getAppWidgetIds(ComponentName(this, ClockWidget::class.java))
        ids.forEach { ClockWidget.updateWidget(this, manager, it) }
    }
