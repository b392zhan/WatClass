package team05.watclass.ui.calendar.adapter

import java.util.Calendar


data class MyEvent(
    val id: Long,
    val title: String,
    val startTime: Calendar,
    val endTime: Calendar
)