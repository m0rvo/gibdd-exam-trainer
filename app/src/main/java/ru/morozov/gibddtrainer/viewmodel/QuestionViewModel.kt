package ru.morozov.gibddtrainer.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.morozov.gibddtrainer.data.AppDatabase
import ru.morozov.gibddtrainer.data.entity.ExamAttempt
import ru.morozov.gibddtrainer.data.entity.Question

class QuestionViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val questionDao = db.questionDao()
    private val examDao = db.examDao() // <-- Добавили доступ к ExamDao

    // --- Работа с вопросами (Question) ---
    val questions = questionDao.getAllQuestions()

    private val _nextTicketNumber = MutableStateFlow(1)
    val nextTicketNumber: StateFlow<Int> = _nextTicketNumber.asStateFlow()

    fun addQuestion(text: String) {
        viewModelScope.launch {
            val newQuestion = Question(
                ticketNumber = _nextTicketNumber.value,
                text = text,
                imageUrl = null,
                category = "A, B, M"
            )
            questionDao.insertQuestion(newQuestion)
            _nextTicketNumber.value += 1
        }
    }

    fun deleteQuestion(question: Question) {
        viewModelScope.launch {
            questionDao.deleteQuestion(question)
        }
    }

    fun updateQuestion(question: Question, newText: String) {
        viewModelScope.launch {
            questionDao.updateQuestion(question.copy(text = newText))
        }
    }

    // --- Работа с попытками экзамена (ExamAttempt) ---
    val attempts = examDao.getAllAttempts()

    fun addTestAttempt() {
        viewModelScope.launch {
            examDao.insertAttempt(
                ExamAttempt(
                    date = System.currentTimeMillis(),
                    totalQuestions = 30,
                    correctAnswers = 28, // Для теста
                    isPassed = true
                )
            )
        }
    }

    fun deleteAttempt(attempt: ExamAttempt) {
        viewModelScope.launch {
            examDao.deleteAttempt(attempt)
        }
    }
}