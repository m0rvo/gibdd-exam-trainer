package ru.morozov.gibddtrainer.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.morozov.gibddtrainer.data.AppDatabase
import ru.morozov.gibddtrainer.data.entity.Question

class QuestionViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.questionDao()

    // Список вопросов из базы, который мы будем отображать
    val questions = dao.getAllQuestions()

    // Счетчик для добавления (чтобы не писать вручную каждый раз)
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
            dao.insertQuestion(newQuestion)
            _nextTicketNumber.value += 1
        }
    }

    fun deleteQuestion(question: Question) {
        viewModelScope.launch {
            dao.deleteQuestion(question)
        }
    }
}