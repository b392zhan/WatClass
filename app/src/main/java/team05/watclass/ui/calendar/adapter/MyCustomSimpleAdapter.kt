package team05.watclass.ui.calendar.adapter

import com.alamkanak.weekview.WeekViewEntity
import com.alamkanak.weekview.WeekView
import android.graphics.RectF
import android.graphics.Color




class MyCustomSimpleAdapter : WeekView.SimpleAdapter<MyEvent>() {

    var onEventClick: ((MyEvent, RectF?) -> Unit)? = null
    var onEventLongClick: ((MyEvent) -> Unit)? = null

    override fun onCreateEntity(item: MyEvent): WeekViewEntity {

        val backgroundColor = when (item.type) {
            "meeting" -> Color.parseColor("#1E90FF")
            "class" -> Color.parseColor("#F1C822")
            "assignment" -> Color.parseColor("#A52A2A")
            else -> Color.parseColor("#8FBC8F")
        }

        return WeekViewEntity.Event.Builder(item)
            .setId(item.id)
            .setTitle(item.title)
            .setStartTime(item.getStartTimeAsCalendar())
            .setEndTime(item.getEndTimeAsCalendar())
            .setStyle(
                WeekViewEntity.Style.Builder()
                    .setBackgroundColor(backgroundColor)
                    .setTextColor(0xFFFFFFFF.toInt()) 
                    .build()
            )
            .build()
    }

    override fun onEventClick(data: MyEvent, bounds: RectF) {
        onEventClick?.invoke(data, bounds)
    }

    override fun onEventLongClick(data: MyEvent, bounds: RectF) {  // 处理长按
        onEventLongClick?.invoke(data)
    }

}