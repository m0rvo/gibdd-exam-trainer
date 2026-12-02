package ru.morozov.gibddtrainer.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import ru.morozov.gibddtrainer.data.dao.ExamDao
import ru.morozov.gibddtrainer.data.dao.QuestionDao
import ru.morozov.gibddtrainer.data.entity.AnswerOption
import ru.morozov.gibddtrainer.data.entity.ExamAttempt
import ru.morozov.gibddtrainer.data.entity.ExamSchedule
import ru.morozov.gibddtrainer.data.entity.Question

@Database(
    entities = [Question::class, AnswerOption::class, ExamAttempt::class, ExamSchedule::class], // <-- Добавили сюда
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao
    abstract fun examDao(): ExamDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gibdd_database"
                )
                    .fallbackToDestructiveMigration() // <-- Эта строка нужна, чтобы Room не ругался на смену версии
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}