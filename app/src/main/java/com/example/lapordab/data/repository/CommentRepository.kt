package com.lapordab.app.data.repository

import com.lapordab.app.core.network.SupabaseClient
import com.lapordab.app.data.model.Comment
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

class CommentRepository {

    private val supabase = SupabaseClient.client
    private val authRepository = AuthRepository()

    suspend fun getComments(reportId: String): Result<List<Comment>> {
        return try {
            val comments = supabase.from("comments")
                .select(Columns.raw("*, profiles(*)")) {
                    filter { eq("report_id", reportId) }
                    order("is_pinned", Order.DESCENDING)
                    order("created_at", Order.ASCENDING)
                }
                .decodeList<Comment>()

            Result.success(comments)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addComment(reportId: String, content: String): Result<Comment> {
        return try {
            val userId = authRepository.getCurrentUserId()
                ?: throw Exception("User tidak login")

            val profile = authRepository.getCurrentUserProfile().getOrNull()
            val isOfficial = profile?.role == "pemda" || profile?.role == "admin"

            val newComment = Comment(
                reportId = reportId,
                userId = userId,
                content = content,
                isOfficialResponse = isOfficial
            )

            val result = supabase.from("comments")
                .insert(newComment) {
                    select(Columns.raw("*, profiles(*)"))
                }
                .decodeSingle<Comment>()

            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteComment(commentId: Long): Result<Unit> {
        return try {
            supabase.from("comments")
                .delete {
                    filter { eq("id", commentId) }
                }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}