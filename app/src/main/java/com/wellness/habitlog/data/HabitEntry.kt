package com.wellness.habitlog.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habit_entries")
data class HabitEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val habitType: String,

    val quantityOrDuration: Double,

    val unit: String,

    val notes: String = "",

    val date: Long = System.currentTimeMillis(),

    val timestamp: Long = System.currentTimeMillis()
)
