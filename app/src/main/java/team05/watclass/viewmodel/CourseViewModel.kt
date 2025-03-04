package team05.watclass.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import team05.watclass.model.Course
import team05.watclass.repository.CourseRepository

class CourseViewModel : ViewModel() {
    private val repository = CourseRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _courses = MutableLiveData<List<Course>>()
    val courses: LiveData<List<Course>> get() = _courses

    fun loadUserCourses() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            _courses.value = emptyList()
            return
        }

        repository.getCourses().observeForever { allCourses ->
            _courses.value = allCourses.filter { it.members.contains(userId) }
        }
    }
}
