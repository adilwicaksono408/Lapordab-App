package com.lapordab.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lapordab.app.ui.theme.*

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, textColor, displayText) = when (status.lowercase()) {
        "menunggu" -> Triple(StatusMenunggu, White, "Menunggu")
        "terverifikasi" -> Triple(StatusTerverifikasi, Black, "Terverifikasi")
        "diproses" -> Triple(StatusDiproses, White, "Diproses")
        "selesai" -> Triple(StatusSelesai, White, "Selesai")
        "ditolak" -> Triple(StatusDitolak, White, "Ditolak")
        else -> Triple(GrayMedium, Black, status.replaceFirstChar { it.uppercase() })
    }

    Text(
        text = displayText,
        color = textColor,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}