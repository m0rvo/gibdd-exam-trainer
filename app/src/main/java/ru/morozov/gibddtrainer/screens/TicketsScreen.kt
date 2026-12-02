package ru.morozov.gibddtrainer.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
    // Состояние для хранения вопроса, который мы редактируем (null - значит создаем новый)
    var editingQuestion by remember { mutableStateOf<Question?>(null) }

    val questions by viewModel.questions.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Блок ввода/редактирования
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                label = { Text(if (editingQuestion == null) "Новый вопрос" else "Редактирование") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                if (textInput.isNotBlank()) {
                    if (editingQuestion == null) {
                        viewModel.addQuestion(textInput)
                    } else {
                        viewModel.updateQuestion(editingQuestion!!, textInput)
                        editingQuestion = null // Выходим из режима редактирования
                    }
                    textInput = ""
                }
            }) {
                Text(if (editingQuestion == null) "Добавить" else "Сохранить")
            }
        }

        // Кнопка отмены редактирования
        if (editingQuestion != null) {
            TextButton(onClick = {
                editingQuestion = null
                textInput = ""
            }) {
                Text("Отменить редактирование")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Список вопросов:", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        if (questions.isEmpty()) {
            Text("Пока нет добавленных вопросов.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            LazyColumn {
                items(questions) { question ->
                    QuestionItem(
                        question = question,
                        onDelete = { viewModel.deleteQuestion(it) },
                        onEdit = {
                            editingQuestion = question
                            textInput = question.text
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun QuestionItem(question: Question, onDelete: (Question) -> Unit, onEdit: (Question) -> Unit) {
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
            Row {
                IconButton(onClick = { onEdit(question) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Редактировать")
                }
                IconButton(onClick = { onDelete(question) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Удалить")
                }
            }
        }
    }
}