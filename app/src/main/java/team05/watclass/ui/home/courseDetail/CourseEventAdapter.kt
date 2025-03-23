package team05.watclass.ui.home.courseDetail

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import team05.watclass.R
import team05.watclass.databinding.ItemCourseEventBinding
import team05.watclass.model.CourseEvent
import java.text.SimpleDateFormat
import java.util.*

class CourseEventAdapter(
    private val isInstructor: Boolean, // Controls delete button visibility
    private val onDeleteClick: (CourseEvent) -> Unit
) : RecyclerView.Adapter<CourseEventAdapter.CourseEventViewHolder>() {

    private val eventList = mutableListOf<CourseEvent>()

    fun submitList(events: List<CourseEvent>) {
        eventList.clear()
        eventList.addAll(events)
        notifyDataSetChanged() // Use this only for full refresh
    }

    // Remove a single event by ID and notify RecyclerView
    fun removeEvent(event: CourseEvent) {
        val index = eventList.indexOfFirst { it.id == event.id }
        if (index != -1) {
            eventList.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    inner class CourseEventViewHolder(private val binding: ItemCourseEventBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(event: CourseEvent) {
            binding.eventTitle.text = event.title
            binding.eventType.text = event.type

            val startDate = dateFormat.format(Date(event.startTime))
            val startTime = timeFormat.format(Date(event.startTime))
            val endDate = dateFormat.format(Date(event.endTime))
            val endTime = timeFormat.format(Date(event.endTime))

            binding.eventTime.text = "$startDate, $startTime - $endDate, $endTime"

            binding.btnDeleteEvent.visibility = if (isInstructor) View.VISIBLE else View.GONE
            binding.btnDeleteEvent.iconTint =
                ContextCompat.getColorStateList(binding.root.context, R.color.maroon)

            binding.btnDeleteEvent.setOnClickListener {
                onDeleteClick(event)
            }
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
