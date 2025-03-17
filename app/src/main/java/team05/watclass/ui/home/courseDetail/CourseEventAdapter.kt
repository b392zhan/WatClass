package team05.watclass.ui.home.courseDetail

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase
import team05.watclass.databinding.ItemCourseEventBinding
import team05.watclass.model.CourseEvent
import java.text.SimpleDateFormat
import java.util.*

class CourseEventAdapter(
    private val eventList: MutableList<CourseEvent>
) : RecyclerView.Adapter<CourseEventAdapter.CourseEventViewHolder>() {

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

            binding.eventTime.text = "$startDate, $startTime - $endDate, $endTime"


            binding.root.setOnLongClickListener {
                showDeleteConfirmationDialog(event)
                true
            }
        }


        private fun showDeleteConfirmationDialog(event: CourseEvent) {
            AlertDialog.Builder(binding.root.context)
                .setTitle("Delete Event")
                .setMessage("Are you sure you want to delete this event?")
                .setPositiveButton("Delete") { _, _ -> deleteCourseEvent(event) }
                .setNegativeButton("Cancel", null)
                .show()
        }


        private fun deleteCourseEvent(event: CourseEvent) {
            val database = FirebaseDatabase.getInstance().getReference("courseEvents")
            database.child(event.id).removeValue()
                .addOnSuccessListener {
                    Toast.makeText(binding.root.context, "Event deleted", Toast.LENGTH_SHORT).show()

                    val position = eventList.indexOf(event)
                    if (position != -1) {
                        eventList.removeAt(position)
                        notifyItemRemoved(position)
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(binding.root.context, "Failed to delete event", Toast.LENGTH_SHORT).show()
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

