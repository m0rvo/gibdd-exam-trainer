package ru.morozov.gibddtrainer.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import ru.morozov.gibddtrainer.data.dao.QuestionDao
import ru.morozov.gibddtrainer.data.entity.AnswerOption
import ru.morozov.gibddtrainer.data.entity.Question

@Database(entities = [Question::class, AnswerOption::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gibdd_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}