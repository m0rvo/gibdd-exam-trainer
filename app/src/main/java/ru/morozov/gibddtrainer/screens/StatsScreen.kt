package ru.morozov.gibddtrainer.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.morozov.gibddtrainer.viewmodel.QuestionViewModel
import android.app.NotificationManager
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.compose.ui.res.stringResource
import ru.morozov.gibddtrainer.R

@Composable
fun StatsScreen(viewModel: QuestionViewModel = viewModel()) {
    val attempts by viewModel.attempts.collectAsState(initial = emptyList())
    val context = LocalContext.current

    // Выносим получение строк СЮДА, до onClick
    val notifTitle = stringResource(R.string.stats_notif_title)
    val notifText = stringResource(R.string.stats_notif_text)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.stats_title),
            style = MaterialTheme.typography.titleLarge
        )

        Button(
            onClick = {
                // Теперь используем готовые строки notifTitle и notifText
                val notification = NotificationCompat.Builder(context, "exam_channel")
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle(notifTitle)
                    .setContentText(notifText)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .build()
                val manager = context.getSystemService(NotificationManager::class.java)
                manager.notify(1, notification)
            },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text(stringResource(R.string.stats_btn_show_notification))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (attempts.isEmpty()) {
            Text(
                text = stringResource(R.string.stats_empty),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn {
                items(attempts) { attempt ->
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.stats_result, attempt.correctAnswers, attempt.totalQuestions),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = if (attempt.isPassed) stringResource(R.string.stats_passed) else stringResource(R.string.stats_failed),
                                    color = if (attempt.isPassed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            // Кнопка удаления (Delete)
                            TextButton(onClick = { viewModel.deleteAttempt(attempt) }) {
                                Text(stringResource(R.string.stats_btn_delete))
                            }
                        }
                    }
                }
            }
        }
    }
}