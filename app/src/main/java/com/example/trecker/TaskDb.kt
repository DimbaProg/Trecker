package com.example.trecker

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Task::class], version = 1)
abstract class TaskDb: RoomDatabase() {
    abstract fun getDAO(): Dao
    companion object{
        fun getDB(context: Context): TaskDb{
            return Room.databaseBuilder(
                context.applicationContext,
                TaskDb::class.java,
                "TaskDB.db"

            ).build()


        }
    }

}