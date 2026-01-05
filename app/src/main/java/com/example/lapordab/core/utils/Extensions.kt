package com.lapordab.app.core.utils

import android.content.Context
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// ==================== CONTEXT EXTENSIONS ====================

/**
 * Shortcut untuk menampilkan Toast
 */
fun Context.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

// ==================== STRING EXTENSIONS ====================

/**
 * Cek apakah string adalah email valid
 */
fun String.isValidEmail(): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(this).matches()
}

/**
 * Cek apakah string adalah password valid (min 6 karakter)
 */
fun String.isValidPassword(): Boolean {
    return this.length >= 6
}

/**
 * Cek apakah string adalah nomor telepon valid
 */
fun String.isValidPhone(): Boolean {
    return this.length >= 10 && this.all { it.isDigit() || it == '+' }
}

// ==================== DATE EXTENSIONS ====================

/**
 * Format timestamp ISO ke format yang mudah dibaca
 * Input: "2024-01-15T10:30:00.000Z"
 * Output: "15 Jan 2024, 17:30"
 */
fun String?.toReadableDate(): String {
    if (this.isNullOrEmpty()) return "-"

    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        inputFormat.timeZone = TimeZone.getTimeZone("UTC")

        val outputFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
        outputFormat.timeZone = TimeZone.getDefault()

        val date = inputFormat.parse(this.substringBefore("."))
        date?.let { outputFormat.format(it) } ?: "-"
    } catch (e: Exception) {
        "-"
    }
}

/**
 * Format timestamp ke relative time (misal: "2 jam yang lalu")
 */
fun String?.toRelativeTime(): String {
    if (this.isNullOrEmpty()) return "-"

    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        inputFormat.timeZone = TimeZone.getTimeZone("UTC")

        val date = inputFormat.parse(this.substringBefore(".")) ?: return "-"
        val now = Date()
        val diffInMillis = now.time - date.time
        val diffInSeconds = diffInMillis / 1000
        val diffInMinutes = diffInSeconds / 60
        val diffInHours = diffInMinutes / 60
        val diffInDays = diffInHours / 24

        when {
            diffInSeconds < 60 -> "Baru saja"
            diffInMinutes < 60 -> "$diffInMinutes menit yang lalu"
            diffInHours < 24 -> "$diffInHours jam yang lalu"
            diffInDays < 7 -> "$diffInDays hari yang lalu"
            else -> toReadableDate()
        }
    } catch (e: Exception) {
        "-"
    }
}

// ==================== NUMBER EXTENSIONS ====================

/**
 * Format angka besar (misal: 1500 -> "1.5K")
 */
fun Int.toShortFormat(): String {
    return when {
        this >= 1_000_000 -> String.format("%.1fM", this / 1_000_000.0)
        this >= 1_000 -> String.format("%.1fK", this / 1_000.0)
        else -> this.toString()
    }
}

// ==================== LOCATION EXTENSIONS ====================

/**
 * Cek apakah koordinat berada di wilayah Yogyakarta
 */
fun isInYogyakarta(latitude: Double, longitude: Double): Boolean {
    return latitude >= Constants.Location.JOGJA_LAT_MIN &&
            latitude <= Constants.Location.JOGJA_LAT_MAX &&
            longitude >= Constants.Location.JOGJA_LNG_MIN &&
            longitude <= Constants.Location.JOGJA_LNG_MAX
}