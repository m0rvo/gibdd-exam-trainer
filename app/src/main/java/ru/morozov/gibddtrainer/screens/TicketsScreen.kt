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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.morozov.gibddtrainer.R
import ru.morozov.gibddtrainer.data.entity.Question
import ru.morozov.gibddtrainer.viewmodel.QuestionViewModel

@Composable
fun TicketsScreen(
    viewModel: QuestionViewModel = viewModel()
) {
    var textInput by remember { mutableStateOf("") }
    var editingQuestion by remember { mutableStateOf<Question?>(null) }

    val questions by viewModel.questions.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                label = {
                    Text(
                        if (editingQuestion == null) stringResource(R.string.tickets_add_hint)
                        else stringResource(R.string.tickets_edit_hint)
                    )
                },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                if (textInput.isNotBlank()) {
                    if (editingQuestion == null) {
                        viewModel.addQuestion(textInput)
                    } else {
                        viewModel.updateQuestion(editingQuestion!!, textInput)
                        editingQuestion = null
                    }
                    textInput = ""
                }
            }) {
                Text(
                    if (editingQuestion == null) stringResource(R.string.tickets_btn_add)
                    else stringResource(R.string.tickets_btn_save)
                )
            }
        }

        if (editingQuestion != null) {
            TextButton(onClick = {
                editingQuestion = null
                textInput = ""
            }) {
                Text(stringResource(R.string.tickets_btn_cancel_edit))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(stringResource(R.string.tickets_title), style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        if (questions.isEmpty()) {
            Text(stringResource(R.string.tickets_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                Text(
                    text = stringResource(R.string.tickets_question_number, question.ticketNumber),
                    style = MaterialTheme.typography.labelMedium
                )
                Text(text = question.text, style = MaterialTheme.typography.bodyLarge)
            }
            Row {
                IconButton(onClick = { onEdit(question) }) {
                    Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.tickets_btn_edit))
                }
                IconButton(onClick = { onDelete(question) }) {
                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.tickets_btn_delete))
                }
            }
        }
    }
}