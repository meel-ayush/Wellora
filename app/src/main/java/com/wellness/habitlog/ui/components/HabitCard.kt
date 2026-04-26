package com.wellness.habitlog.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wellness.habitlog.data.HabitEntry
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HabitCard(
    entry: HabitEntry,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent    = habitColor(entry.habitType)
    val container = habitContainerColor(entry.habitType)
    val icon      = habitIcon(entry.habitType)
    val dateLabel = formatDate(entry.date)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = entry.habitType,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.habitType,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = accent
                )
                Text(
                    text = "${formatValue(entry.quantityOrDuration, entry.unit)} · $dateLabel",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (entry.notes.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = entry.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete entry",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                )
            }
        }
    }
}

fun formatValue(value: Double, unit: String): String {
    var finalValue = value
    var finalUnit = unit

    when (unit.lowercase()) {
        "ml" -> {
            if (value >= 1000) {
                finalValue = value / 1000.0
                finalUnit = "L"
            }
        }
        "min" -> {
            if (value >= 60) {
                finalValue = value / 60.0
                finalUnit = "hr"
            }
        }
    }

    val formatted = if (finalValue == finalValue.toLong().toDouble()) {
        finalValue.toLong().toString()
    } else {
        String.format("%.1f", finalValue)
    }
    return "$formatted $finalUnit"
}

fun formatDate(epochMillis: Long): String {
    val cal   = Calendar.getInstance()
    val today = cal.clone() as Calendar
    today.set(Calendar.HOUR_OF_DAY, 0); today.set(Calendar.MINUTE, 0)
    today.set(Calendar.SECOND, 0);      today.set(Calendar.MILLISECOND, 0)
    val todayStart = today.timeInMillis

    val yesterday = todayStart - 86_400_000L
    return when {
        epochMillis >= todayStart              -> "Today"
        epochMillis >= yesterday               -> "Yesterday"
        else -> SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(epochMillis))
    }
}
