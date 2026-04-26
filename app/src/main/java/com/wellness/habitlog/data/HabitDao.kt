package com.wellness.habitlog.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    @Query("SELECT * FROM habit_entries ORDER BY date DESC, timestamp DESC")
    fun getAllHabits(): Flow<List<HabitEntry>>

    @Query("SELECT * FROM habit_entries WHERE habitType = :habitType ORDER BY date DESC")
    fun getHabitsByType(habitType: String): Flow<List<HabitEntry>>

    @Query(
        "SELECT * FROM habit_entries " +
        "WHERE date BETWEEN :startDate AND :endDate " +
        "ORDER BY date DESC"
    )
    fun getHabitsByDateRange(startDate: Long, endDate: Long): Flow<List<HabitEntry>>

    @Query(
        "SELECT * FROM habit_entries " +
        "WHERE habitType = :habitType AND date BETWEEN :startDate AND :endDate " +
        "ORDER BY date DESC"
    )
    fun getHabitsByTypeAndDateRange(
        habitType: String,
        startDate: Long,
        endDate: Long
    ): Flow<List<HabitEntry>>

    @Query("SELECT * FROM habit_entries WHERE id = :id LIMIT 1")
    suspend fun getHabitById(id: Int): HabitEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntry): Long

    @Update
    suspend fun updateHabit(habit: HabitEntry)

    @Delete
    suspend fun deleteHabit(habit: HabitEntry)

    @Query(
        "SELECT COALESCE(SUM(quantityOrDuration), 0.0) " +
        "FROM habit_entries " +
        "WHERE habitType = :habitType AND date BETWEEN :startDate AND :endDate"
    )
    suspend fun getTotalForHabitInRange(
        habitType: String,
        startDate: Long,
        endDate: Long
    ): Double

    @Query(
        "SELECT COALESCE(AVG(quantityOrDuration), 0.0) " +
        "FROM habit_entries " +
        "WHERE habitType = :habitType AND date BETWEEN :startDate AND :endDate"
    )
    suspend fun getAverageForHabitInRange(
        habitType: String,
        startDate: Long,
        endDate: Long
    ): Double

    @Query(
        "SELECT DISTINCT CAST(date / 86400000 AS INTEGER) " +
        "FROM habit_entries " +
        "WHERE habitType = :habitType " +
        "ORDER BY 1 DESC"
    )
    suspend fun getDistinctEpochDaysForHabit(habitType: String): List<Int>
}
