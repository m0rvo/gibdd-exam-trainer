package ru.morozov.gibddtrainer.data.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import ru.morozov.gibddtrainer.data.entity.ExamAttempt
import ru.morozov.gibddtrainer.data.entity.ExamSchedule

@Dao
interface ExamDao {
    // CRUD для ExamAttempt
    @Query("SELECT * FROM exam_attempts ORDER BY date DESC")
    fun getAllAttempts(): Flow<List<ExamAttempt>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: ExamAttempt)

    @Update
    suspend fun updateAttempt(attempt: ExamAttempt)

    @Delete
    suspend fun deleteAttempt(attempt: ExamAttempt)

    // CRUD для ExamSchedule
    @Query("SELECT * FROM exam_schedule LIMIT 1")
    fun getSchedule(): Flow<ExamSchedule?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: ExamSchedule)

    @Update
    suspend fun updateSchedule(schedule: ExamSchedule)

    @Delete
    suspend fun deleteSchedule(schedule: ExamSchedule)
}