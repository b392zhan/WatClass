package team05.watclass.ui.calendar.adapter

import com.google.firebase.database.DataSnapshot
import java.util.Calendar


data class MyEvent(
    val id: Long = 0L, // 修改为 Long 类型
    val title: String = "",
    val startTime: Calendar = Calendar.getInstance(),
    val endTime: Calendar = Calendar.getInstance()
) {
    companion object {
        fun fromSnapshot(snapshot: DataSnapshot): MyEvent? {
            val data = snapshot.value as? Map<*, *> ?: return null
            val idString = data["id"] as? String ?: return null
            val title = data["title"] as? String ?: ""
            val startTimeMillis = data["startTime"] as? Long ?: 0L
            val endTimeMillis = data["endTime"] as? Long ?: 0L

            return MyEvent(
                id = idString.toLongOrNull() ?: 0L, // 将 String 转换为 Long
                title = title,
                startTime = Calendar.getInstance().apply { timeInMillis = startTimeMillis },
                endTime = Calendar.getInstance().apply { timeInMillis = endTimeMillis }
            )
        }
    }
}