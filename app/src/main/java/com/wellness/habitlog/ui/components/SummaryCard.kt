package com.wellness.habitlog.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wellness.habitlog.viewmodel.HabitSummary
import com.wellness.habitlog.viewmodel.HabitViewModel


@Composable
fun SummaryCard(
    summary: HabitSummary,
    modifier: Modifier = Modifier
) {
    val accent    = habitColor(summary.habitType)
    val container = habitContainerColor(summary.habitType)
    val icon      = habitIcon(summary.habitType)
    val emoji     = HabitViewModel.getHabitEmoji(summary.habitType)


    val weekLabel = if (summary.habitType == "Sleep") "Avg/day this week" else "Total this week"
    val weekValue = if (summary.habitType == "Sleep") {
        formatValue(summary.averageThisWeek, summary.unit)
    } else {
        formatValue(summary.totalThisWeek, summary.unit)
    }

    Card(
        modifier = modifier.width(180.dp),
        shape  = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = container),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {


            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = summary.habitType,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }


                if (summary.streak > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFF6F00).copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = "Streak",
                            tint = Color(0xFFFF6F00),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "${summary.streak}d",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF6F00)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))


            Text(
                text = "$emoji ${summary.habitType}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent
            )

            Spacer(Modifier.height(8.dp))


            Text(
                text = "Today",
                style = MaterialTheme.typography.labelSmall,
                color = accent.copy(alpha = 0.7f)
            )
            Text(
                text = if (summary.totalToday > 0)
                    formatValue(summary.totalToday, summary.unit)
                else "No entry yet",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = accent
            )

            Spacer(Modifier.height(6.dp))


            Text(
                text = weekLabel,
                style = MaterialTheme.typography.labelSmall,
                color = accent.copy(alpha = 0.7f)
            )
            Text(
                text = if (summary.totalThisWeek > 0) weekValue else "–",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = accent
            )
        }
    }
}
