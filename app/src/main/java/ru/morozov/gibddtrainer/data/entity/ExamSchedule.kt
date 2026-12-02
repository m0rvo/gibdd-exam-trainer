package ru.morozov.gibddtrainer.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exam_schedule")
data class ExamSchedule(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val plannedDate: Long,
    val reminderEnabled: Boolean
)