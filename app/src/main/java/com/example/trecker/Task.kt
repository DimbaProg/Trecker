package com.example.trecker

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "task")
data class Task(
    @PrimaryKey(autoGenerate = true)
    var id: Int?=null,
    @ColumnInfo(name = "Check")
    var check: Boolean = false,
    @ColumnInfo(name = "Name")
    var name: String,
    @ColumnInfo(name = "Desc")
    var desc: String?,
    @ColumnInfo(name = "Date")
    var date: Long,
    @ColumnInfo(name = "Category")
    var category: String,
    @ColumnInfo (name = "Priority")
    var priority: String,
    @ColumnInfo (name = "Repeatable")
    var repeat: String,
    @ColumnInfo(name = "Offset")
    val reminderOffset: Long,
    @ColumnInfo(name = "Repeat")
    val repeatInterval: Long = 0,
    @ColumnInfo(name = "Notification")
    val isNotificationEnabled: Boolean = true,

)