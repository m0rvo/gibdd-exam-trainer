package ru.morozov.gibddtrainer.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.morozov.gibddtrainer.data.AppDatabase
import ru.morozov.gibddtrainer.data.entity.ExamAttempt
import ru.morozov.gibddtrainer.data.local.LocalQuestion
import ru.morozov.gibddtrainer.data.local.MockQuestions

// Обрати внимание: теперь класс наследуется от AndroidViewModel и принимает application
class ExamViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val examDao = db.examDao()

    // Берем 20 случайных вопросов из нашей базы
    private val _examQuestions = MutableStateFlow(MockQuestions.questions.shuffled().take(20))
    val examQuestions: StateFlow<List<LocalQuestion>> = _examQuestions.asStateFlow()

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _timeLeft = MutableStateFlow(1200) // 20 минут
    val timeLeft: StateFlow<Int> = _timeLeft.asStateFlow()

    private val _isFinished = MutableStateFlow(false)
    val isFinished: StateFlow<Boolean> = _isFinished.asStateFlow()

    private var timerJob: Job? = null

    init {
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel() // Отменяем старый таймер, если он был
        timerJob = viewModelScope.launch {
            while (_timeLeft.value > 0 && !_isFinished.value) {
                delay(1000)
                _timeLeft.value -= 1
            }
            if (_timeLeft.value == 0 && !_isFinished.value) {
                finishExam() // Время вышло - завершаем экзамен
            }
        }
    }

    fun answerQuestion(isCorrect: Boolean) {
        viewModelScope.launch {
            delay(1000) // Задержка для визуализации ответа

            if (isCorrect) {
                _score.value += 1
            }

            if (_currentIndex.value < _examQuestions.value.size - 1) {
                _currentIndex.value += 1
            } else {
                finishExam() // Последний вопрос - завершаем
            }
        }
    }

    private fun finishExam() {
        _isFinished.value = true
        timerJob?.cancel()

        // Сохраняем результат в базу данных
        viewModelScope.launch {
            val finalScore = _score.value
            val passed = finalScore >= 18 // Проходной балл

            examDao.insertAttempt(
                ExamAttempt(
                    date = System.currentTimeMillis(),
                    totalQuestions = _examQuestions.value.size,
                    correctAnswers = finalScore,
                    isPassed = passed
                )
            )
        }
    }

    fun restartExam() {
        _examQuestions.value = MockQuestions.questions.shuffled().take(20)
        _currentIndex.value = 0
        _score.value = 0
        _timeLeft.value = 1200
        _isFinished.value = false
        startTimer()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}