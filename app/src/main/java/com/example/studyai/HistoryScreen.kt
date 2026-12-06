package com.example.studyai

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyai.data.HistoryEntity
import com.example.studyai.data.HistoryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatHistoryDate(time: Long): String {
    return SimpleDateFormat(
        "dd.MM.yyyy HH:mm",
        Locale.getDefault()
    ).format(Date(time))
}

fun difficultyName(value: String): String {
    return when (value) {
        "beginner" -> "Початковий"
        "intermediate" -> "Середній"
        "advanced" -> "Поглиблений"
        else -> "Не визначено"
    }
}

@Composable
fun HistoryScreen(
    repository: HistoryRepository,
    onBack: () -> Unit
) {

    val history by repository.history.collectAsState(
        initial = null
    )

    var selected by remember {
        mutableStateOf<HistoryEntity?>(null)
    }

    var confirmClear by remember {
        mutableStateOf(false)
    }

    var confirmDelete by remember {
        mutableStateOf(false)
    }

    var isBusy by remember {
        mutableStateOf(false)
    }

    var error by remember {
        mutableStateOf("")
    }

    val scope = rememberCoroutineScope()

    BackHandler {
        if (!isBusy) {
            if (selected != null) {
                selected = null
            } else {
                onBack()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(20.dp)
    ) {

        OutlinedButton(
            onClick = {
                if (selected != null) {
                    selected = null
                } else {
                    onBack()
                }
            },
            enabled = !isBusy
        ) {
            Text("Назад")
        }

        Spacer(Modifier.height(16.dp))

        if (isBusy) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (error.isNotEmpty()) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )

            Spacer(Modifier.height(8.dp))
        }

        val item = selected

        // Детальний перегляд збереженої відповіді

        if (item != null) {

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {

                Text(
                    text = "Збережена відповідь",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Запитання",
                    fontWeight = FontWeight.Bold
                )

                Text(item.question)

                Spacer(Modifier.height(12.dp))

                Text(
                    "Дата: ${formatHistoryDate(item.createdAt)}"
                )

                Text(
                    "Рівень: ${difficultyName(item.difficulty)}"
                )

                Text("Статус: ${item.status}")

                Text("Модель: ${item.model}")

                Text(
                    "Час генерації: ${item.responseTime} с"
                )

                Spacer(Modifier.height(16.dp))

                HorizontalDivider()

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Відповідь AI",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )

                Spacer(Modifier.height(8.dp))

                Text(item.answer)

                Spacer(Modifier.height(24.dp))

                OutlinedButton(
                    onClick = {
                        confirmDelete = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isBusy
                ) {
                    Text(
                        text = "Видалити запис",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

        } else {

            // Головний екран історії

            Text(
                text = "Історія запитів",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))

            val records = history

            when {

                // Завантаження історії

                records == null -> {

                    CircularProgressIndicator(
                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        )
                    )
                }

                // Порожня історія

                records.isEmpty() -> {

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Історія поки що порожня")
                    }
                }

                // Список збережених записів

                else -> {

                    Text(
                        "Кількість записів: ${records.size}"
                    )

                    Spacer(Modifier.height(12.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        items(
                            items = records,
                            key = { it.id }
                        ) { record ->

                            Card(
                                onClick = {

                                    isBusy = true
                                    error = ""

                                    scope.launch {

                                        try {

                                            selected =
                                                repository.getById(
                                                    record.id
                                                )

                                            if (selected == null) {
                                                error =
                                                    "Запис не знайдено"
                                            }

                                        } catch (
                                            e: CancellationException
                                        ) {
                                            throw e

                                        } catch (e: Exception) {

                                            error =
                                                "Не вдалося відкрити запис"

                                        } finally {

                                            isBusy = false
                                        }
                                    }
                                },
                                enabled = !isBusy,
                                modifier = Modifier.fillMaxWidth()
                            ) {

                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {

                                    Text(
                                        text = record.question,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(Modifier.height(6.dp))

                                    Text(
                                        text = formatHistoryDate(
                                            record.createdAt
                                        ),
                                        fontSize = 12.sp
                                    )

                                    Text(
                                        text = "Рівень: ${
                                            difficultyName(
                                                record.difficulty
                                            )
                                        }",
                                        fontSize = 13.sp
                                    )

                                    Text(
                                        text = "Статус: ${record.status}",
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = {
                            confirmClear = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isBusy
                    ) {
                        Text(
                            text = "Очистити історію",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    // Підтвердження видалення одного запису

    if (confirmDelete) {

        AlertDialog(
            onDismissRequest = {
                confirmDelete = false
            },
            title = {
                Text("Видалити запис?")
            },
            text = {
                Text("Цю дію неможливо скасувати.")
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        val id = selected?.id

                        confirmDelete = false

                        if (id != null) {

                            isBusy = true
                            error = ""

                            scope.launch {

                                try {

                                    repository.deleteById(id)

                                    selected = null

                                } catch (
                                    e: CancellationException
                                ) {
                                    throw e

                                } catch (e: Exception) {

                                    error =
                                        "Не вдалося видалити запис"

                                } finally {

                                    isBusy = false
                                }
                            }
                        }
                    }
                ) {
                    Text("Видалити")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        confirmDelete = false
                    }
                ) {
                    Text("Скасувати")
                }
            }
        )
    }

    // Підтвердження очищення всієї історії

    if (confirmClear) {

        AlertDialog(
            onDismissRequest = {
                confirmClear = false
            },
            title = {
                Text("Очистити історію?")
            },
            text = {
                Text(
                    "Усі збережені відповіді будуть видалені."
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        confirmClear = false
                        isBusy = true
                        error = ""

                        scope.launch {

                            try {

                                repository.deleteAll()

                            } catch (
                                e: CancellationException
                            ) {
                                throw e

                            } catch (e: Exception) {

                                error =
                                    "Не вдалося очистити історію"

                            } finally {

                                isBusy = false
                            }
                        }
                    }
                ) {
                    Text("Очистити")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        confirmClear = false
                    }
                ) {
                    Text("Скасувати")
                }
            }
        )
    }
}