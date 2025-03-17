package team05.watclass.ui.home.courseDetail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import team05.watclass.databinding.ItemCourseEventBinding
import team05.watclass.model.CourseEvent
import java.text.SimpleDateFormat
import java.util.*

class CourseEventAdapter(private val eventList: List<CourseEvent>) :
    RecyclerView.Adapter<CourseEventAdapter.CourseEventViewHolder>() {

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    inner class CourseEventViewHolder(val binding: ItemCourseEventBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(event: CourseEvent) {
            binding.eventTitle.text = event.title
            binding.eventType.text = event.type

            val startDate = dateFormat.format(Date(event.startTime))
            val startTime = timeFormat.format(Date(event.startTime))
            val endDate = dateFormat.format(Date(event.endTime))
            val endTime = timeFormat.format(Date(event.endTime))

            // Show start and end times
            binding.eventTime.text = "$startDate, $startTime - $endDate, $endTime"
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseEventViewHolder {
        val binding = ItemCourseEventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CourseEventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CourseEventViewHolder, position: Int) {
        holder.bind(eventList[position])
    }

    override fun getItemCount(): Int = eventList.size
}
