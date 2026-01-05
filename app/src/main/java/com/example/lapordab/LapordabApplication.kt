package com.lapordab.app

import android.app.Application
import org.osmdroid.config.Configuration
import java.io.File

class LapordabApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Inisialisasi OSMDroid Configuration
        initOsmDroid()
    }

    private fun initOsmDroid() {
        // Konfigurasi OSMDroid
        Configuration.getInstance().apply {
            // User agent untuk tile server (WAJIB)
            userAgentValue = packageName

            // Set cache directory untuk tiles
            osmdroidTileCache = File(cacheDir, "osmdroid_tiles")

            // Buat folder cache jika belum ada
            if (!osmdroidTileCache.exists()) {
                osmdroidTileCache.mkdirs()
            }

            // Optional: Set cache size (dalam bytes, default 600MB)
            tileFileSystemCacheMaxBytes = 300L * 1024 * 1024 // 300MB

            // Optional: Set expiration time untuk cache (dalam milliseconds)
            expirationOverrideDuration = 1000L * 60 * 60 * 24 * 7 // 7 hari
        }
    }
}