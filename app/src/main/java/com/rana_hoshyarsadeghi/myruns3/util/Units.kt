package com.rana_hoshyarsadeghi.myruns3.util

import android.content.Context
import androidx.preference.PreferenceManager
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

object Units {
    fun milesToKm(miles: Double) = miles * 1.60934
    fun kmToMiles(km: Double) = km / 1.60934

    fun metersToFeet(meters: Double) = meters * 3.28084
    fun feetToMeters(feet: Double) = feet / 3.28084
    fun formatDuration(seconds: Double): String {
        val h = (seconds / 3600).toInt()
        val m = ((seconds % 3600) / 60).toInt()
        val s = (seconds % 60).toInt()
        return when {
            h > 0 -> String.format("%d:%02d:%02d", h, m, s)
            else -> String.format("%02d:%02d", m, s)
        }
    }

    fun formatDistance(context: Context, meters: Double): String {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        val unit = prefs.getString("unit_preference", "Metric")
        return if (unit == "Imperial") {
            val miles = meters / 1609.34
            String.format("%.2f miles", miles)
        } else {
            val km = meters / 1000.0
            String.format("%.2f km", km)
        }
    }

    fun formatSpeed(context: Context, mps: Double): String {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        val unit = prefs.getString("unit_preference", "Metric")
        return if (unit == "Imperial") {
            val mph = mps * 2.23694
            String.format("%.2f mph", mph)
        } else {
            val kph = mps * 3.6
            String.format("%.2f km/h", kph)
        }
    }

    fun formatDate(timeMillis: Long): String {
        val date = Date(timeMillis)
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        return sdf.format(date)
    }

    fun formatClimb(context: Context, meters: Double): String {
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        val unit = prefs.getString("unit_preference", "Metric")
        return if (unit == "Imperial") {
            String.format("%.1f ft", metersToFeet(meters))
        } else {
            String.format("%.1f m", meters)
        }
    }

    fun formatCalories(cal: Double): String =
        "${cal.roundToInt()} kcal"

    fun formatHeartRate(bpm: Double): String =
        "${bpm.roundToInt()} bpm"
}
