package com.example.prac11.viewmodel

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.CalendarContract
import android.widget.Toast
import androidx.lifecycle.ViewModel
import com.example.prac11.data.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.TimeZone

class TaskViewModel : ViewModel() {

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Задание 3.1.3: ограничение длины
    private val maxTitleLength = 50

    fun setInputText(text: String) {
        if (text.length <= maxTitleLength) {
            _inputText.value = text
        }
    }

    // Задание 3.1: запрет пустых задач + сообщение
    fun addTask() {
        val text = _inputText.value.trim()
        if (text.isEmpty()) {
            _errorMessage.value = "Нельзя добавить пустую задачу!"
            return
        }
        _tasks.value = _tasks.value + Task(title = text)
        _inputText.value = ""
        _errorMessage.value = null
    }

    // Задание 3.2: переключение состояния
    fun toggleTask(task: Task) {
        _tasks.value = _tasks.value.map {
            if (it.id == task.id) it.copy(isDone = !it.isDone) else it
        }
    }

    // Задание 3.4: удаление
    fun deleteTask(task: Task) {
        _tasks.value = _tasks.value.filter { it.id != task.id }
    }

    // Задание 3.5: добавление в календарь
    fun addToCalendar(context: Context, task: Task) {
        val calendarUri: Uri = CalendarContract.Events.CONTENT_URI
        val values = ContentValues().apply {
            put(CalendarContract.Events.DTSTART, System.currentTimeMillis())
            put(CalendarContract.Events.DTEND, System.currentTimeMillis() + 3600000)
            put(CalendarContract.Events.TITLE, task.title)
            put(CalendarContract.Events.CALENDAR_ID, 1)
            put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
        }
        try {
            context.contentResolver.insert(calendarUri, values)
            Toast.makeText(context, "Задача добавлена в календарь", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // Задание 3.3: подсчёт
    fun getCompletedCount(): Int = _tasks.value.count { it.isDone }
    fun getTotalCount(): Int = _tasks.value.size
}