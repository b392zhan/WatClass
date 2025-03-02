package team05.watclass.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import team05.watclass.ui.home.models.Course
import team05.watclass.ui.home.models.Posting
import team05.watclass.ui.home.repository.DummyCourseRepository

class CourseViewModel(
    private val repository: DummyCourseRepository = DummyCourseRepository()
) : ViewModel() {

    private val _courses = MutableLiveData<List<Course>>()
    val courses: LiveData<List<Course>> get() = _courses

    private val _postings = MutableLiveData<List<Posting>>()
    val postings: LiveData<List<Posting>> get() = _postings

    fun loadCourses(userId: String) {
        _courses.value = repository.getCoursesForUser(userId)
    }

    fun loadPostings(courseId: String) {
        _postings.value = repository.getPostingsForCourse(courseId)
    }
}
