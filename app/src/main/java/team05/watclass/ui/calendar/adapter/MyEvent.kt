package team05.watclass.ui.calendar.adapter

import com.google.firebase.database.Exclude
import java.util.Calendar


data class MyEvent(
    val id: Long = 0L,
    val note: String = "",
    val title: String = "",
    val startTime: Long = 0L,
    val endTime: Long = 0L,
    val type: String = "other"
) {
    @Exclude
    fun getStartTimeAsCalendar(): Calendar {
        return Calendar.getInstance().apply {
            timeInMillis = startTime
        }
    }
    @Exclude
    fun getEndTimeAsCalendar(): Calendar {
        return Calendar.getInstance().apply {
            timeInMillis = endTime
        }
    }
}