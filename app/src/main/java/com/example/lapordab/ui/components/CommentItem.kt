package com.lapordab.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lapordab.app.core.utils.toRelativeTime
import com.lapordab.app.data.model.Comment
import com.lapordab.app.ui.theme.*

@Composable
fun CommentItem(
    comment: Comment,
    modifier: Modifier = Modifier
) {
    val isOfficial = comment.isOfficialResponse

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isOfficial) {
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(GreenLight)
                        .border(1.dp, GreenPrimary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                } else {
                    Modifier.padding(vertical = 8.dp)
                }
            ),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Avatar
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (isOfficial) GreenPrimary else GreenLight),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = comment.profiles?.getInitials() ?: "?",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isOfficial) White else GreenPrimary
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = comment.profiles?.getDisplayName() ?: "Anonim",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isOfficial) GreenPrimary else Black
                )

                if (isOfficial) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Official",
                        tint = GreenPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "RESMI",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary
                    )
                }

                Text(
                    text = "• ${comment.createdAt.toRelativeTime()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GrayText
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Content
            Text(
                text = comment.content,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isOfficial) GreenPrimary.copy(alpha = 0.9f) else GrayDark
            )
        }
    }
}