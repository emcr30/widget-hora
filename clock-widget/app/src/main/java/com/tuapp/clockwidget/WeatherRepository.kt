package com.tuapp.clockwidget

import android.content.Context
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

object WeatherRepository {

    // Reemplaza con tu API key de openweathermap.org (gratis)
    private const val API_KEY = "xxx"
    private const val CITY    = "Arequipa"
    private const val UNITS   = "metric"
    private const val URL     = "https://api.openweathermap.org/data/2.5/weather" +
                                "?q=$CITY&appid=$API_KEY&units=$UNITS&lang=es"

    private val client = OkHttpClient()

    fun fetch(context: Context) {
        val request = Request.Builder().url(URL).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                saveWeather(context, "Sin conexión")
            }

            override fun onResponse(call: Call, response: Response) {
                response.body?.string()?.let { body ->
                    try {
                        val json = JSONObject(body)
                        val temp = json.getJSONObject("main").getDouble("temp").toInt()
                        val desc = json.getJSONArray("weather")
                            .getJSONObject(0)
                            .getString("description")
                            .replaceFirstChar { it.uppercase() }
                        val emoji = tempToEmoji(temp)
                        saveWeather(context, "$emoji $temp°C · $desc")
                    } catch (e: Exception) {
                        saveWeather(context, "Error clima")
                    }
                }
            }
        })
    }

    private fun saveWeather(context: Context, text: String) {
        context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("weather_text", text)
            .apply()
    }

    private fun tempToEmoji(temp: Int) = when {
        temp >= 30 -> "🌡️"
        temp >= 20 -> "☀️"
        temp >= 10 -> "⛅"
        else -> "🥶"
    }
}
