package com.lapordab.app.data.repository

import com.lapordab.app.core.network.SupabaseClient
import com.lapordab.app.data.model.Upvote
import io.github.jan.supabase.postgrest.from

class UpvoteRepository {

    private val supabase = SupabaseClient.client
    private val authRepository = AuthRepository()

    suspend fun hasUpvoted(reportId: String): Result<Boolean> {
        return try {
            val userId = authRepository.getCurrentUserId()
                ?: return Result.success(false)

            val upvotes = supabase.from("upvotes")
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("report_id", reportId)
                    }
                }
                .decodeList<Upvote>()

            Result.success(upvotes.isNotEmpty())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleUpvote(reportId: String): Result<Boolean> {
        return try {
            val userId = authRepository.getCurrentUserId()
                ?: throw Exception("User tidak login")

            val alreadyUpvoted = hasUpvoted(reportId).getOrDefault(false)

            if (alreadyUpvoted) {
                supabase.from("upvotes")
                    .delete {
                        filter {
                            eq("user_id", userId)
                            eq("report_id", reportId)
                        }
                    }
                Result.success(false)
            } else {
                val newUpvote = Upvote(
                    userId = userId,
                    reportId = reportId
                )
                supabase.from("upvotes").insert(newUpvote)
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}