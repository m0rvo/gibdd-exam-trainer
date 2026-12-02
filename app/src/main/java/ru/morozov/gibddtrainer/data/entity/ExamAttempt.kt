package ru.morozov.gibddtrainer.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exam_attempts")
data class ExamAttempt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: Long, // Время в миллисекундах
    val totalQuestions: Int,
    val correctAnswers: Int,
    val isPassed: Boolean
)