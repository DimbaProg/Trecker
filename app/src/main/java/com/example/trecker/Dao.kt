package com.example.trecker

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface Dao {
    @Insert
    fun insertTask(task: Task)
    @Query("SELECT * FROM task ")
    fun getTask(): Flow<List<Task>>
    @Delete
    fun delete(task: Task)
    @Query("SELECT * FROM task  WHERE `Check` = 0")
    fun getActiveTasks(): Flow<List<Task>>
    @Query("SELECT * FROM task  WHERE `Check` = 1")
    fun getCompletedTasks(): Flow<List<Task>>
    @Query("SELECT * FROM task WHERE (priority = :query OR category = :query) AND `check` = :check")
    fun getTasksByFiltering(query: String, check: Int): Flow<List<Task>>
    @Query("SELECT * FROM task WHERE date >= :start AND date <= :end AND `check` = :check")
    fun getTasksByDate(start: Long, end: Long, check: Int): Flow<List<Task>>
    @Query("SELECT * FROM Task WHERE date BETWEEN :startOfDay AND :endOfDay")
    fun getTasksForDay(startOfDay: Long, endOfDay: Long): Flow<List<Task>>
    @Query("SELECT * FROM Task WHERE Date >= :start AND Date <= :end")
    fun getTasksForPeriod(start: Long, end: Long): Flow<List<Task>>
    @Query("SELECT * FROM task WHERE Date >= :start AND Date <= :end")
    suspend fun getTasksForWidget(start: Long, end: Long): List<Task>
    @Update
    fun update(task: Task)


}