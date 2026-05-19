package com.example.trecker

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import com.example.trecker.CalendarWidget.Companion.NavigationKey
import java.time.*

class CalendarWidget : GlanceAppWidget() {
    companion object {
        val NavigationKey = ActionParameters.Key<Boolean>("navigation_key")
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val currentMonth = YearMonth.now()
        val db = TaskDb.getDB(context)

        val eventDays = fetchEventDays(db, currentMonth)

        provideContent {
            CalendarUI(currentMonth, eventDays)
        }
    }
    private suspend fun fetchEventDays(db: TaskDb, month: YearMonth): Set<Int> {
        val start = month.atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val end = month.atEndOfMonth().atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val tasks = db.getDAO().getTasksForWidget(start, end)

        return tasks.map { task ->
            Instant.ofEpochMilli(task.date)
                .atZone(ZoneId.systemDefault())
                .dayOfMonth
        }.toSet()
    }
}

    @SuppressLint("RestrictedApi")
    @Composable
    private fun CalendarUI(month: YearMonth, eventDays: Set<Int>) {
        val daysInMonth = month.lengthOfMonth()
        val whiteColor = ColorProvider(Color.White)
        val blackColor = ColorProvider(Color.Black)
        val accentPurple = Color(0xFF6750A4)
        val firstDayOfWeek = month.atDay(1).dayOfWeek.value
        val today = LocalDate.now()

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(Color.White))
                .padding(8.dp),
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ){
                Text(
                    text = "${month.month.name} ${month.year}".uppercase(),
                    modifier = GlanceModifier.defaultWeight(),
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = blackColor
                    )
                )

                Box(
                    modifier = GlanceModifier
                        .size(32.dp)
                        .background(ColorProvider(accentPurple))
                        .cornerRadius(16.dp)
                        .clickable(
                            actionStartActivity<MainActivity>(actionParametersOf(NavigationKey to true))

                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+",
                        style = TextStyle(color = whiteColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
            Spacer(modifier = GlanceModifier.height(12.dp))
            Text(
                text = "${month.month.name} ${month.year}".uppercase(),
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = ColorProvider(Color.Black)
                )
            )

            Spacer(modifier = GlanceModifier.height(12.dp))

            var dayCounter = 1
            val rows = 6

            Column(modifier = GlanceModifier.fillMaxSize()) {
                for (row in 0 until rows) {
                    Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                        for (col in 1..7) {
                            val slotIndex = row * 7 + col
                            val isDayInMonth = slotIndex >= firstDayOfWeek && dayCounter <= daysInMonth

                            Box(
                                modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDayInMonth) {
                                    val isToday = dayCounter == today.dayOfMonth && month == YearMonth.from(today)
                                    DayCell(dayCounter, isToday, eventDays.contains(dayCounter))
                                    dayCounter++
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @SuppressLint("RestrictedApi")
    @Composable
    private fun DayCell(day: Int, isToday: Boolean, hasEvent: Boolean) {
        val selectedBg = Color(0xFFE8E0FF)
        val primaryPurple = Color(0xFF6750A4)


        Column(horizontalAlignment = Alignment.Horizontal.CenterHorizontally) {
            Box(
                modifier = GlanceModifier
                    .size(30.dp)
                    .then(
                        if (isToday) GlanceModifier.background(ColorProvider(selectedBg))
                        else GlanceModifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = day.toString(),
                    style = TextStyle(
                        fontSize = 13.sp,
                        color = ColorProvider(if (isToday) primaryPurple else Color.Black)
                    )
                )
            }


            if (hasEvent) {
                Box(
                    modifier = GlanceModifier
                        .size(4.dp)
                        .padding(top = 2.dp)
                        .background(ColorProvider(Color.Gray))
                ) {}
            }
        }
    }

