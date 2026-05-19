package com.example.trecker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.datetime.*
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextDecoration
import kotlinx.datetime.LocalDate

@Composable
fun CalendarScreen(
    viewModel: TaskViewModel,
    onNavigateToTasks: () -> Unit
) {
    val allTasks by viewModel.allTasks.observeAsState(initial = emptyList())
    val dateBoundsMap = remember { mutableMapOf<LocalDate, Rect>() }
    var draggingTask by remember { mutableStateOf<Task?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var dragStartPoint by remember { mutableStateOf(Offset.Zero) }
    var listPositionByRoot by remember { mutableStateOf(Rect.Zero) }
    var currentMonth by remember {
        mutableStateOf(Clock.System.todayIn(TimeZone.currentSystemDefault()).let { LocalDate(it.year, it.month, 1) })
    }

    var selectedDate by remember {
        mutableStateOf(Clock.System.todayIn(TimeZone.currentSystemDefault()))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            CalendarHeader(
                currentMonth = currentMonth,
                onMonthChange = { currentMonth = it },
                onBackClick = onNavigateToTasks
            )

            Spacer(modifier = Modifier.height(16.dp))

            CalendarGrid(
                currentMonth = currentMonth,
                selectedDate = selectedDate,
                tasks = allTasks,
                onDateSelected = { selectedDate = it },
                onDateBoundsMeasured = { date: LocalDate, rect: Rect ->
                    dateBoundsMap[date] = rect
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Задачи на ${selectedDate.dayOfMonth} ${selectedDate.month.name.lowercase()}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            TasksList(
                modifier = Modifier.onGloballyPositioned { coords ->
                    listPositionByRoot = coords.boundsInRoot()
                },
                tasks = allTasks,
                selectedDate = selectedDate,
                onTaskCheckedChange = { task -> viewModel.updateTask(task.copy(check = !task.check)) },

                onDragStart = {  task, initialOffset ->
                    draggingTask = task
                    dragStartPoint = initialOffset
                    dragOffset = Offset.Zero
                },
                onDrag = { amount ->
                    dragOffset += amount
                },
                onDragEnd = {
                    draggingTask?.let { task ->
                        val dropPoint = Offset(
                            x = listPositionByRoot.left + dragStartPoint.x + dragOffset.x,
                            y = listPositionByRoot.top + dragStartPoint.y + dragOffset.y
                        )
                        val targetDate = dateBoundsMap.entries.find { it.value.contains(dropPoint) }?.key

                        if (targetDate != null) {
                            val newTimestamp = targetDate
                                .atStartOfDayIn(TimeZone.currentSystemDefault())
                                .toEpochMilliseconds()
                            viewModel.updateTask(task.copy(date = newTimestamp))
                        }
                    }
                    draggingTask = null
                    dragOffset = Offset.Zero
                }
            )
        }

        draggingTask?.let { task ->
            val density = LocalDensity.current
            Card(
                modifier = Modifier
                    .size(width = 200.dp, height = 56.dp)
                    .offset {
                        val fingerX = listPositionByRoot.left + dragStartPoint.x + dragOffset.x
                        val fingerY = listPositionByRoot.top + dragStartPoint.y + dragOffset.y
                        val halfWidth = with(density) { 100.dp.toPx() }
                        val halfHeight = with(density) { 28.dp.toPx() }
                        IntOffset(
                            x = (fingerX - halfWidth).toInt(),
                            y = (fingerY - halfHeight).toInt()
                        )
                     }
                    .alpha(0.7f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Text(task.name, modifier = Modifier.padding(16.dp))
            }
        }
    }
}

@Composable
fun CalendarHeader(
    currentMonth: LocalDate,
    onMonthChange: (LocalDate) -> Unit,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(Icons.Default.ArrowBack, "Назад")
        }

        Text(
            text = "${currentMonth.month.name} ${currentMonth.year}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Row {
            IconButton(onClick = { onMonthChange(currentMonth.minus(1, DateTimeUnit.MONTH)) }) {
                Icon(Icons.Default.ArrowBack, "Пред")
            }
            IconButton(onClick = { onMonthChange(currentMonth.plus(1, DateTimeUnit.MONTH)) }) {
                Icon(Icons.Default.ArrowForward, "След")
            }
        }
    }
}

@Composable
fun CalendarGrid(
    currentMonth: LocalDate,
    selectedDate: LocalDate,
    tasks: List<Task>,
    onDateSelected: (LocalDate) -> Unit,
    onDateBoundsMeasured: (LocalDate, Rect) -> Unit
) {
    val daysInMonth = currentMonth.month.length(currentMonth.year % 4 == 0)
    val firstDayOfWeek = currentMonth.dayOfWeek.isoDayNumber

    val days = (1..daysInMonth).map { LocalDate(currentMonth.year, currentMonth.month, it) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(7),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(firstDayOfWeek - 1) { Spacer(modifier = Modifier) }

        items(days) { date ->
            val hasTasks = tasks.any {
                val taskDate = Instant.fromEpochMilliseconds(it.date)
                    .toLocalDateTime(TimeZone.currentSystemDefault()).date
                taskDate == date
            }

            val isSelected = date == selectedDate

            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .padding(4.dp)
                    .onGloballyPositioned { coords ->
                        onDateBoundsMeasured(date, coords.boundsInRoot())
                    }
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                    .clickable { onDateSelected(date) },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = date.dayOfMonth.toString(),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Unspecified
                    )
                    if (hasTasks) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TasksList(
    modifier: Modifier = Modifier,
    tasks: List<Task>,
    selectedDate: LocalDate,
    onTaskCheckedChange: (Task) -> Unit,
    onDragStart: (Task,Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit
) {
    val dayTasks = tasks.filter {
        val taskDate = Instant.fromEpochMilliseconds(it.date)
            .toLocalDateTime(TimeZone.currentSystemDefault()).date
        taskDate == selectedDate
    }

    if (dayTasks.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Задач нет", color = Color.Gray)
        }
    } else {
        LazyColumn(Modifier.fillMaxSize().padding(top = 8.dp)) {
            items(dayTasks, key = { it.id.toString() }) { task ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .pointerInput(task) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = {initialOffset ->
                                    onDragStart(task, initialOffset)  },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onDrag(dragAmount)
                                },
                                onDragEnd = { onDragEnd() },
                                onDragCancel = { onDragEnd() }
                            )
                        },
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = task.check,
                            onCheckedChange = { onTaskCheckedChange(task) }
                        )
                        Text(
                            text = task.name,
                            modifier = Modifier.padding(start = 8.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            textDecoration = if (task.check) TextDecoration.LineThrough else TextDecoration.None
                        )
                    }
                }
            }
        }
    }
}