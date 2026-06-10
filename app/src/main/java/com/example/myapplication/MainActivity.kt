package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.modifier.ModifierLocalReadScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme
import java.text.SimpleDateFormat
import java.util.*

// Модель данных (без Parcelable)
data class Habit(
    val id: Int,
    val name: String,
    val icon: String,
    var isDoneToday: Boolean = false,
    var lastCompletedDate: String? = null,
    var currentStreak: Int = 0
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                HabitTrackerScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitTrackerScreen() {
    // TODO 1: Создай список привычек через remember
    // Начальные привычки: Зарядка 🧘, Чтение 📖, Вода 💧
    // Подсказка: var habits by remember { mutableStateListOf(...) }
    val habits = remember {
        mutableStateListOf<Habit>(
            Habit(id = 1, name = "Зарядка", icon = "\uD83E\uDDD8"),
            Habit(id = 2, name = "Чтение", icon = "\uD83D\uDCD6"),
            Habit(id = 3, name = "Вода", icon = "\uD83D\uDCA7")
        )
    }

    // TODO 2: Создай переменную nextId для следующего ID (начинается с 4)
    // Подсказка: var nextId by remember { mutableIntStateOf(4) }
    var nextId by remember {mutableIntStateOf(4)}
    // TODO 3: Создай переменную showDialog для управления диалогом
    // Подсказка: var showDialog by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    // TODO 4: Функция для переключения статуса привычки
    fun toggleHabit(habitId: Int) {
        val index = habits.indexOfFirst { it.id == habitId }
        if (index != -1) {
            val habit = habits[index]
            val today = SimpleDateFormat("yyyy-MM-dd").format(Date())
            val isNowDone = !habit.isDoneToday

            val updatedHabit = if (isNowDone) {
                val yesterday = SimpleDateFormat("yyyy-MM-dd").format(Date(System.currentTimeMillis() - 86400000))
                val newStreak = if (habit.lastCompletedDate == yesterday) habit.currentStreak + 1 else 1
                habit.copy(
                    isDoneToday = true,
                    lastCompletedDate = today,
                    currentStreak = newStreak
                )
            } else {
                habit.copy(
                    isDoneToday = false,
                    currentStreak = 0
                )
            }
            habits[index] = updatedHabit
        }
    }

    // TODO 5: Функция для добавления новой привычки
    fun addHabit(name: String, icon: String) {
         habits.add(Habit(id = nextId, name = name, icon = icon))
         nextId++
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Трекер привычек") }
            )
        },
        floatingActionButton = {
            // TODO 6: Добавь FloatingActionButton
            // При нажатии: showDialog = true
            // Текст внутри: "+" (размер 24.sp)
            FloatingActionButton(
                onClick = {showDialog = true}
            ) {
                Text(text = "+", fontSize = 24.sp)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // TODO 7: Добавь LazyColumn для списка привычек
            // Используй items(habits) { habit -> HabitItem(habit, onToggle = { toggleHabit(it) }) }
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(habits) {habit ->
                    HabitItem(
                        habit = habit,
                        onToggle = {toggleHabit(it)}
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // TODO 8: Добавь карточку со статистикой
            // Показать: сколько привычек выполнено сегодня
            // И максимальную серию среди всех привычек
            // Подсказка: val doneToday = habits.count { it.isDoneToday }
            //         val bestStreak = habits.maxOfOrNull { it.currentStreak } ?: 0
            val doneToday = habits.count{ it.isDoneToday}
            val bestStreak = habits.maxOfOrNull { it.currentStreak } ?: 0
            Card(
                modifier = Modifier
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ){
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                ){
                    Text(
                        text = "\uD83D\uDCCA Статистика:",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "✅ Сегодня выполнено: $doneToday из ${habits.size}")
                    Text(text = "\uD83D\uDD25 Лучшая серия: $bestStreak ${getDeclension(bestStreak)}")
                }

            }
        }
    }

    // TODO 9: Добавь диалог добавления привычки
    // if (showDialog) {
    //     AddHabitDialog(
    //         onDismiss = { showDialog = false },
    //         onConfirm = { name, icon -> addHabit(name, icon); showDialog = false }
    //     )
    // }
    if(showDialog){
        AddHabitDialog(
            onDismiss = {showDialog = false},
            onConfirm = { name, icon ->
                if(name.isNotBlank()){
                    addHabit(name,icon)
                    showDialog = false
                }
            }
        )
    }
}

@Composable
fun HabitItem(
    habit: Habit,
    onToggle: (Int) -> Unit
) {
    // TODO 10: Отображение одной привычки
    // Используй Card, внутри Row с распределением SpaceBetween
    // Слева: Column с (иконка + название) и текстом серии
    // Справа: Checkbox с onToggle
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // TODO: левая часть (иконка, название, серия)
            Column(
                modifier = Modifier.weight(1f)
            ){
                Text(
                    text = "${habit.icon} ${habit.name}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "\uD83D\uDD25 Серия: ${habit.currentStreak} ${getDeclension(habit.currentStreak)}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            // TODO: правая часть (Checkbox)
            Checkbox(
                checked = habit.isDoneToday,
                onCheckedChange = {onToggle(habit.id)}
            )
        }
    }
}

@Composable
fun AddHabitDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, icon: String) -> Unit
) {
    // TODO 11: Диалог для добавления привычки
    // Используй AlertDialog
    // Поля: name (название), icon (иконка-эмодзи)
    // Кнопки: "Добавить" и "Отмена"
    var name by remember {mutableStateOf("")}
    var icon by remember {mutableStateOf("\uD83D\uDCCC")}

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {Text("Новая привычка")},
        text = {
            Column{
                OutlinedTextField(
                    value = name,
                    onValueChange = {name = it},
                    label = {Text("Название")},
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = icon,
                    onValueChange = {icon = it},
                    label = {Text("Иконка")},
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {if(name.isNotBlank()) onConfirm(name,icon)}
            ) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

// TODO 12: Функция для склонения (день, дня, дней)
// fun getDeclension(n: Int): String { ... }
// Функция для правильного склонения слова "день"
fun getDeclension(n: Int): String {
    return when {
        n % 10 == 1 && n % 100 != 11 -> "день"
        n % 10 in 2..4 && (n % 100 < 10 || n % 100 > 20) -> "дня"
        else -> "дней"
    }
}