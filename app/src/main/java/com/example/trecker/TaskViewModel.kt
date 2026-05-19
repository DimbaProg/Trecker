package com.example.trecker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val db = TaskDb.getDB(application)
    private val dao = db.getDAO()
    private fun getStartOfMonth(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    val tasksForMonth: LiveData<List<Task>> = dao.getTasksForPeriod(
        getStartOfMonth(),
        System.currentTimeMillis()
    ).asLiveData()

    val allTasks = dao.getTask().asLiveData()
    private val activeFilter = MutableLiveData<Any?>(null)
    private val archiveFilter = MutableLiveData<Any?>(null)
    val completedTask=dao.getCompletedTasks().asLiveData()
    val activeTask=dao.getActiveTasks().asLiveData()

    val activeFilteredTasks: LiveData<List<Task>> = activeFilter.switchMap { filter ->
        when (filter) {
            is String -> dao.getTasksByFiltering(filter,0).asLiveData()
            is Long -> {
                val start = filter
                val end = filter + 86400000
                dao.getTasksByDate(start, end,0).asLiveData()
            }
            else -> dao.getActiveTasks().asLiveData()
        }
    }

    val archiveFilteredTasks: LiveData<List<Task>> = archiveFilter.switchMap { filter ->
        when (filter) {
            is String -> dao.getTasksByFiltering(filter,1).asLiveData()
            is Long -> {
                val start = filter
                val end = filter + 86400000
                dao.getTasksByDate(start, end,1).asLiveData()
            }
            else -> dao.getCompletedTasks().asLiveData()
        }
    }

    fun insert(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        dao.insertTask(task)
    }
    fun deleteTask(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        dao.delete(task)
    }
    fun setActiveFilter(query: String? ){
        if (query == null) {
            dao.getActiveTasks().asLiveData()
        } else {
            activeFilter.value = query
        }
    }

    fun setActiveDateFilter(timestamp: Long?) {
        activeFilter.value = timestamp
    }
    fun setArchiveFilter(query: String? ){
        if (query == null) {
            dao.getCompletedTasks().asLiveData()
        } else {
            archiveFilter.value = query
        }
    }

    fun setArchiveDateFilter(timestamp: Long?) {
        archiveFilter.value = timestamp
    }

    fun updateTask(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        dao.update(task)
    }

    fun saveTasksToInternalStorage(tasks: List<Task>): File {
        val fileName = "tasks_report.csv"
        val file = File(getApplication<Application>().filesDir, fileName)
        file.printWriter().use { out ->
            out.print('\uFEFF')
            out.println("ID;Название;Категория;Статус;Дата")
            tasks.forEach {
                val dateStr = java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault()).format(java.util.Date(it.date))
                out.println("${it.id};${it.name};${it.category};${if(it.check) "Да" else "Нет"};$dateStr")
            }
        }
        return file
    }

}