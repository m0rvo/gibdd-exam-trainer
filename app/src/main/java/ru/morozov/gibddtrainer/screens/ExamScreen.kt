package ru.morozov.gibddtrainer.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.morozov.gibddtrainer.viewmodel.ExamViewModel
import java.util.Locale

@Composable
fun ExamScreen(viewModel: ExamViewModel = viewModel()) {
    val questions by viewModel.examQuestions.collectAsState()
    val currentIndex by viewModel.currentIndex.collectAsState()
    val score by viewModel.score.collectAsState()
    val timeLeft by viewModel.timeLeft.collectAsState()
    val isFinished by viewModel.isFinished.collectAsState()

    // Если экзамен завершен, показываем результат
    if (isFinished) {
        ExamResultScreen(
            score = score,
            total = questions.size,
            onRestart = { viewModel.restartExam() }
        )
        return
    }

    if (questions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val currentQuestion = questions[currentIndex]

    // Запоминаем, на какой вариант нажал пользователь для ТЕКУЩЕГО вопроса
    var selectedOptionIndex by remember(currentIndex) { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Верхняя панель с таймером и прогрессом
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Вопрос ${currentIndex + 1} из ${questions.size}",
                style = MaterialTheme.typography.titleMedium
            )
            // Таймер
            val minutes = timeLeft / 60
            val seconds = timeLeft % 60
            Text(
                text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds),
                color = if (timeLeft < 60) Color.Red else MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }

        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / questions.size },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        )

        // Текст вопроса
        Text(
            text = currentQuestion.text,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Картинка вопроса (если есть)
        currentQuestion.imageResId?.let { resId ->
            Image(
                painter = painterResource(id = resId),
                contentDescription = "Картинка к вопросу",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Варианты ответов
        currentQuestion.options.forEachIndexed { index, option ->
            val isCorrect = index == currentQuestion.correctOptionIndex

            // Определяем цвет кнопки
            val color = when {
                selectedOptionIndex == index && isCorrect -> Color(0xFF4CAF50) // Нажал на правильный - зеленый
                selectedOptionIndex == index && !isCorrect -> Color(0xFFF44336) // Нажал на неправильный - красный
                selectedOptionIndex != null && isCorrect -> Color(0xFF4CAF50) // Если ошибся, показываем правильный зеленым
                else -> MaterialTheme.colorScheme.surfaceVariant
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable(enabled = selectedOptionIndex == null) {
                        selectedOptionIndex = index
                        viewModel.answerQuestion(isCorrect)
                    },
                colors = CardDefaults.cardColors(containerColor = color)
            ) {
                Text(
                    text = option,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    // Текст белый, если кнопка окрашена (зеленая/красная)
                    color = if (selectedOptionIndex != null && (isCorrect || selectedOptionIndex == index))
                        Color.White
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ExamResultScreen(score: Int, total: Int, onRestart: () -> Unit) {
    val isPassed = score >= 18 // Проходной балл 18 из 20

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + scaleIn()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isPassed) "ЭКЗАМЕН СДАН!" else "ЭКЗАМЕН НЕ СДАН",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isPassed) Color(0xFF4CAF50) else Color(0xFFF44336),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Правильных ответов: $score из $total",
                    fontSize = 20.sp
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = onRestart,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Пройти заново")
                }
            }
        }
    }
}