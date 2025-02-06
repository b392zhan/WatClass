package team05.watclass.ui.calendar.adapter

import com.alamkanak.weekview.WeekViewEntity
import com.alamkanak.weekview.WeekView
import java.util.Calendar

class MyCustomPagingAdapter(
    private val loadMoreHandler: LoadMoreHandler
) : WeekView.PagingAdapter<MyEvent>() {

    override fun onCreateEntity(item: MyEvent): WeekViewEntity {
        return WeekViewEntity.Event.Builder(item)
            .setId(item.id)
            .setTitle(item.title)
            .setStartTime(item.getStartTimeAsCalendar())
            .setEndTime(item.getEndTimeAsCalendar())
            .build()
    }

    override fun onLoadMore(startDate: Calendar, endDate: Calendar) {
        loadMoreHandler.loadMore(startDate, endDate)
    }
}


interface LoadMoreHandler {

    fun loadMore(startDate: Calendar, endDate: Calendar)
}