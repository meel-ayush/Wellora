package com.wellness.habitlog.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.wellness.habitlog.ui.theme.*


fun habitColor(habitType: String): Color = when (habitType) {
    "Water"      -> WaterColor
    "Exercise"   -> ExerciseColor
    "Sleep"      -> SleepColor
    "Meditation" -> MeditationColor
    else         -> Color(0xFF1B7A2E)
}


fun habitContainerColor(habitType: String): Color = when (habitType) {
    "Water"      -> WaterContainer
    "Exercise"   -> ExerciseContainer
    "Sleep"      -> SleepContainer
    "Meditation" -> MeditationContainer
    else         -> Color(0xFFA1F5B5)
}


fun habitIcon(habitType: String): ImageVector = when (habitType) {
    "Water"      -> Icons.Filled.WaterDrop
    "Exercise"   -> Icons.Filled.FitnessCenter
    "Sleep"      -> Icons.Filled.Bedtime
    "Meditation" -> Icons.Filled.SelfImprovement
    else         -> Icons.Filled.Star
}
