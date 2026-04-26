package com.wellness.habitlog.data

import kotlinx.coroutines.flow.Flow

class HabitRepository(private val habitDao: HabitDao) {

    val allHabits: Flow<List<HabitEntry>> = habitDao.getAllHabits()

    fun getHabitsByType(habitType: String): Flow<List<HabitEntry>> =
        habitDao.getHabitsByType(habitType)

    fun getHabitsByDateRange(startDate: Long, endDate: Long): Flow<List<HabitEntry>> =
        habitDao.getHabitsByDateRange(startDate, endDate)

    fun getHabitsByTypeAndDateRange(
        habitType: String,
        startDate: Long,
        endDate: Long
    ): Flow<List<HabitEntry>> =
        habitDao.getHabitsByTypeAndDateRange(habitType, startDate, endDate)

    suspend fun getHabitById(id: Int): HabitEntry? =
        habitDao.getHabitById(id)

    suspend fun insertHabit(habit: HabitEntry): Long =
        habitDao.insertHabit(habit)

    suspend fun updateHabit(habit: HabitEntry) =
        habitDao.updateHabit(habit)

    suspend fun deleteHabit(habit: HabitEntry) =
        habitDao.deleteHabit(habit)

    suspend fun getTotalForHabitInRange(
        habitType: String,
        startDate: Long,
        endDate: Long
    ): Double = habitDao.getTotalForHabitInRange(habitType, startDate, endDate)

    suspend fun getAverageForHabitInRange(
        habitType: String,
        startDate: Long,
        endDate: Long
    ): Double = habitDao.getAverageForHabitInRange(habitType, startDate, endDate)

    suspend fun getDistinctEpochDaysForHabit(habitType: String): List<Int> =
        habitDao.getDistinctEpochDaysForHabit(habitType)
}
