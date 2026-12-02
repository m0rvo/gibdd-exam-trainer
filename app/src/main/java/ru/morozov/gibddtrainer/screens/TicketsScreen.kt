package ru.morozov.gibddtrainer.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.morozov.gibddtrainer.data.entity.Question
import ru.morozov.gibddtrainer.viewmodel.QuestionViewModel

@Composable
fun TicketsScreen(
    viewModel: QuestionViewModel = viewModel()
) {
    var textInput by remember { mutableStateOf("") }
    val questions by viewModel.questions.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Блок добавления вопроса
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                label = { Text("Текст вопроса") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                if (textInput.isNotBlank()) {
                    viewModel.addQuestion(textInput)
                    textInput = "" // Очищаем поле после добавления
                }
            }) {
                Text("Добавить")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Список вопросов (аналог RecyclerView)
        Text("Список вопросов:", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        if (questions.isEmpty()) {
            Text("Пока нет добавленных вопросов. Добавьте первый!", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            LazyColumn {
                items(questions) { question ->
                    QuestionItem(question = question, onDelete = { viewModel.deleteQuestion(it) })
                }
            }
        }
    }
}

@Composable
fun QuestionItem(question: Question, onDelete: (Question) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Билет №${question.ticketNumber}", style = MaterialTheme.typography.labelMedium)
                Text(text = question.text, style = MaterialTheme.typography.bodyLarge)
            }
            IconButton(onClick = { onDelete(question) }) {
                Icon(Icons.Default.Delete, contentDescription = "Удалить")
            }
        }
    }
}