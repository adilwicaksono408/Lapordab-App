// 📁 data/repository/ReportRepository.kt
package com.lapordab.app.data.repository

import com.lapordab.app.core.network.SupabaseClient
import com.lapordab.app.data.model.Category
import com.lapordab.app.data.model.CreateReportRequest
import com.lapordab.app.data.model.Report
import com.lapordab.app.data.model.ReportWithDetails
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import java.util.UUID

class ReportRepository {

    private val supabase = SupabaseClient.client
    private val authRepository = AuthRepository()

    /**
     * Ambil semua kategori aktif
     */
    suspend fun getCategories(): Result<List<Category>> {
        return try {
            val categories = supabase.from("categories")
                .select() {
                    filter { eq("is_active", true) }
                }
                .decodeList<Category>()
            Result.success(categories)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Ambil daftar laporan dengan filter opsional
     */
    suspend fun getReports(
        categoryId: Long? = null,
        status: String? = null,  // ✅ Tambah filter status
        limit: Int = 50
    ): Result<List<ReportWithDetails>> {
        return try {
            val reports = supabase.from("reports")
                .select(Columns.raw("*, profiles(*), categories(*)")) {
                    categoryId?.let { filter { eq("category_id", it) } }
                    status?.let { filter { eq("status", it) } }  // ✅ Filter by status
                    order("created_at", Order.DESCENDING)
                    limit(limit.toLong())
                }
                .decodeList<ReportWithDetails>()
            Result.success(reports)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Ambil SEMUA laporan (untuk Pemda)
     */
    suspend fun getAllReports(): Result<List<ReportWithDetails>> {
        return try {
            val reports = supabase.from("reports")
                .select(Columns.raw("*, profiles(*), categories(*)")) {
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<ReportWithDetails>()
            Result.success(reports)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Ambil laporan yang punya koordinat (untuk peta)
     */
    suspend fun getReportsWithLocation(): Result<List<ReportWithDetails>> {
        return try {
            val allReports = supabase.from("reports")
                .select(Columns.raw("*, profiles(*), categories(*)")) {
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<ReportWithDetails>()

            val reportsWithLocation = allReports.filter { report ->
                report.latitude != null && report.longitude != null
            }

            Result.success(reportsWithLocation)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Ambil laporan berdasarkan ID
     */
    suspend fun getReportById(reportId: String): Result<ReportWithDetails> {
        return try {
            val report = supabase.from("reports")
                .select(Columns.raw("*, profiles(*), categories(*)")) {
                    filter { eq("id", reportId) }
                }
                .decodeSingle<ReportWithDetails>()
            Result.success(report)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Ambil laporan milik user yang sedang login
     */
    suspend fun getMyReports(): Result<List<ReportWithDetails>> {
        return try {
            val userId = authRepository.getCurrentUserId()
                ?: throw Exception("User tidak login")

            val reports = supabase.from("reports")
                .select(Columns.raw("*, profiles(*), categories(*)")) {
                    filter { eq("user_id", userId) }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<ReportWithDetails>()

            Result.success(reports)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Upload foto ke Supabase Storage
     */
    suspend fun uploadPhoto(imageBytes: ByteArray): Result<String> {
        return try {
            val userId = authRepository.getCurrentUserId()
                ?: throw Exception("User tidak login")

            val fileName = "${userId}/${UUID.randomUUID()}.jpg"

            supabase.storage
                .from("laporan-images")
                .upload(fileName, imageBytes, upsert = false)

            val publicUrl = supabase.storage
                .from("laporan-images")
                .publicUrl(fileName)

            Result.success(publicUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Buat laporan baru
     */
    suspend fun createReport(
        categoryId: Long,
        title: String,
        description: String?,
        photoUrl: String,
        latitude: Double,
        longitude: Double,
        address: String?
    ): Result<Report> {
        return try {
            val userId = authRepository.getCurrentUserId()
                ?: throw Exception("User tidak login")

            val request = CreateReportRequest(
                userId = userId,
                categoryId = categoryId,
                title = title,
                description = description,
                photoUrl = photoUrl,
                latitude = latitude,
                longitude = longitude,
                address = address,
                status = "menunggu"
            )

            val result = supabase.from("reports")
                .insert(request) {
                    select()
                }
                .decodeSingle<Report>()

            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ============================================================
    // ✅ FUNGSI BARU UNTUK PEMDA - UPDATE STATUS LAPORAN
    // ============================================================

    /**
     * Update status laporan (hanya untuk Pemda/Admin)
     */
    suspend fun updateReportStatus(
        reportId: String,
        newStatus: String
    ): Result<Unit> {
        return try {
            supabase.from("reports")
                .update(
                    mapOf(
                        "status" to newStatus,
                        "updated_at" to java.time.Instant.now().toString()
                    )
                ) {
                    filter { eq("id", reportId) }
                }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal mengubah status: ${e.message}"))
        }
    }


    /**
     * Ambil statistik laporan (untuk dashboard Pemda)
     */
    suspend fun getReportStats(): Result<Map<String, Int>> {
        return try {
            val allReports = supabase.from("reports")
                .select()
                .decodeList<Report>()

            val stats = mapOf(
                "total" to allReports.size,
                "menunggu" to allReports.count { it.status == "menunggu" },
                "terverifikasi" to allReports.count { it.status == "terverifikasi" },
                "diproses" to allReports.count { it.status == "diproses" },
                "selesai" to allReports.count { it.status == "selesai" },
                "ditolak" to allReports.count { it.status == "ditolak" }
            )

            Result.success(stats)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Hapus laporan
     */
    suspend fun deleteReport(reportId: String): Result<Unit> {
        return try {
            supabase.from("reports")
                .delete {
                    filter { eq("id", reportId) }
                }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}