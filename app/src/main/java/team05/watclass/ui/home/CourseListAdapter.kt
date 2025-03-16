package team05.watclass.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import team05.watclass.databinding.ItemCourseBinding
import team05.watclass.model.Course

class CourseListAdapter(private val onCourseClick: (Course) -> Unit) :
    RecyclerView.Adapter<CourseListAdapter.CourseViewHolder>() {

    private var courseList: List<Course> = emptyList()

    fun submitList(courses: List<Course>) {
        courseList = courses
        notifyDataSetChanged()
    }

    inner class CourseViewHolder(val binding: ItemCourseBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(course: Course) {
            // Use the camelCase properties from the binding class:
            binding.courseTitle.text = course.courseId
            binding.courseCode.text = course.courseName
            binding.courseEndDate.text = course.endDate
            binding.root.setOnClickListener { onCourseClick(course) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val binding = ItemCourseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CourseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        holder.bind(courseList[position])
    }

    override fun getItemCount(): Int = courseList.size
}
