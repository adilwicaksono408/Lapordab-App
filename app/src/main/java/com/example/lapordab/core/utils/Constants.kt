package com.lapordab.app.core.utils

/**
 * Konstanta yang digunakan di seluruh aplikasi
 */
object Constants {

    // ==================== SUPABASE ====================

    object Supabase {
        const val URL = "https://asugwgxcahjiecfwwjnb.supabase.co"
        const val ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImFzdWd3Z3hjYWhqaWVjZnd3am5iIiwicm9sZSI6ImFub24iLCJpYXQiOjE3Njc1MjY3NzYsImV4cCI6MjA4MzEwMjc3Nn0.fknrFf31aPHt3a6WSbjnSJN95j2fs9CJ5jD5Yj2uxSY"
    }

    // ==================== DATABASE TABLES ====================

    object Tables {
        const val PROFILES = "profiles"
        const val CATEGORIES = "categories"
        const val REPORTS = "reports"
        const val COMMENTS = "comments"
        const val UPVOTES = "upvotes"
    }

    // ==================== STORAGE BUCKETS ====================

    object Storage {
        const val REPORT_IMAGES = "laporan-images"
        const val AVATAR_IMAGES = "avatar-images"
    }

    // ==================== REPORT STATUS ====================

    object ReportStatus {
        const val MENUNGGU = "menunggu"
        const val TERVERIFIKASI = "terverifikasi"
        const val DIPROSES = "diproses"
        const val SELESAI = "selesai"
        const val DITOLAK = "ditolak"
    }

    // ==================== USER ROLES ====================

    object UserRole {
        const val WARGA = "warga"
        const val PEMDA = "pemda"
        const val ADMIN = "admin"
    }

    // ==================== LOCATION (YOGYAKARTA BOUNDS) ====================

    object Location {
        // Batas wilayah Kota Yogyakarta
        const val JOGJA_LAT_MIN = -7.8500
        const val JOGJA_LAT_MAX = -7.7500
        const val JOGJA_LNG_MIN = 110.3500
        const val JOGJA_LNG_MAX = 110.4200

        // Titik tengah Yogyakarta (untuk default map)
        const val JOGJA_CENTER_LAT = -7.7956
        const val JOGJA_CENTER_LNG = 110.3695

        // Default zoom level
        const val DEFAULT_ZOOM = 14f
    }

    // ==================== LIMITS ====================

    object Limits {
        const val MAX_REPORTS_PER_PAGE = 20
        const val MAX_COMMENTS_PER_PAGE = 50
        const val MAX_IMAGE_SIZE_MB = 5
        const val MAX_TITLE_LENGTH = 100
        const val MAX_DESCRIPTION_LENGTH = 500
    }
}