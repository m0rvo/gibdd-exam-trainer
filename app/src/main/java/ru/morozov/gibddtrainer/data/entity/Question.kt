package ru.morozov.gibddtrainer.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "questions")
data class Question(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ticketNumber: Int,
    val text: String,
    val imageUrl: String?,
    val category: String
)