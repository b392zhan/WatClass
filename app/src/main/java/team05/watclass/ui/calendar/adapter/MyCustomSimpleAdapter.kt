package team05.watclass.ui.calendar.adapter

import com.alamkanak.weekview.WeekViewEntity
import com.alamkanak.weekview.WeekView
import android.graphics.RectF



class MyCustomSimpleAdapter : WeekView.SimpleAdapter<MyEvent>() {

    var onEventClick: ((MyEvent, RectF?) -> Unit)? = null

    override fun onCreateEntity(item: MyEvent): WeekViewEntity {
        return WeekViewEntity.Event.Builder(item)
            .setId(item.id)
            .setTitle(item.title)
            .setStartTime(item.startTime)
            .setEndTime(item.endTime)
            .setStyle(
                WeekViewEntity.Style.Builder()
                    .setBackgroundColor(0xFF03A9F4.toInt())
                    .setTextColor(0xFFFFFFFF.toInt()) 
                    .build()
            )
            .build()
    }

    override fun onEventClick(data: MyEvent, bounds: RectF) {
        onEventClick?.invoke(data, bounds)
    }
}