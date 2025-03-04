package team05.watclass.ui.addCourse

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import team05.watclass.model.Course
import team05.watclass.repository.CourseRepository

class AddCourseViewModel : ViewModel() {
    private val repository = CourseRepository()

    fun addCourse(courseId: String, courseCode: String, courseName: String, startDate: String, endDate: String): LiveData<Result<Boolean>> {
        val course = Course("", courseId, courseCode, courseName, startDate, endDate)
        return repository.addCourse(course)
    }
}
