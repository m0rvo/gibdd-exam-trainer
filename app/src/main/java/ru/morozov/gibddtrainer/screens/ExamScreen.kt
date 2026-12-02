package ru.morozov.gibddtrainer.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.morozov.gibddtrainer.R
import ru.morozov.gibddtrainer.data.network.RemoteQuestion
import ru.morozov.gibddtrainer.viewmodel.NetworkState
import ru.morozov.gibddtrainer.viewmodel.NetworkViewModel

@Composable
fun ExamScreen(viewModel: NetworkViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    var selectedAnswerId by remember { mutableStateOf<Int?>(null) }

    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        when (val currentState = state) {
            is NetworkState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is NetworkState.Error -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(stringResource(R.string.exam_error, currentState.message), color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.loadQuestions() }) {
                        Text(stringResource(R.string.exam_btn_retry))
                    }
                }
            }
            is NetworkState.Success -> {
                LazyColumn {
                    items(currentState.questions) { question ->
                        QuestionCard(
                            question = question,
                            selectedAnswerId = selectedAnswerId,
                            onAnswerSelected = { selectedAnswerId = it }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuestionCard(
    question: RemoteQuestion,
    selectedAnswerId: Int?,
    onAnswerSelected: (Int) -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn()
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Локальная картинка (Медиа)
                Image(
                    painter = painterResource(id = R.drawable.baseline_directions_car_24),
                    contentDescription = stringResource(R.string.exam_image_desc),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(stringResource(R.string.exam_question_title, question.id), style = MaterialTheme.typography.labelMedium)
                Text(question.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                AnswerButton(
                    text = stringResource(R.string.exam_answer_correct),
                    isCorrect = true,
                    isSelected = selectedAnswerId == 1,
                    onClick = { onAnswerSelected(1) }
                )
                AnswerButton(
                    text = stringResource(R.string.exam_answer_wrong),
                    isCorrect = false,
                    isSelected = selectedAnswerId == 2,
                    onClick = { onAnswerSelected(2) }
                )
            }
        }
    }
}

@Composable
fun AnswerButton(text: String, isCorrect: Boolean, isSelected: Boolean, onClick: () -> Unit) {
    val color by animateColorAsState(
        targetValue = if (isSelected) {
            if (isCorrect) Color(0xFF4CAF50) else Color(0xFFF44336)
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        label = "colorAnimation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(16.dp),
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}