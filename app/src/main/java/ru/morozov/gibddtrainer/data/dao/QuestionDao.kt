package ru.morozov.gibddtrainer.data.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import ru.morozov.gibddtrainer.data.entity.AnswerOption
import ru.morozov.gibddtrainer.data.entity.Question

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions")
    fun getAllQuestions(): Flow<List<Question>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: Question)

    @Delete
    suspend fun deleteQuestion(question: Question)

    @Update
    suspend fun updateQuestion(question: Question)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnswer(answer: AnswerOption)
}