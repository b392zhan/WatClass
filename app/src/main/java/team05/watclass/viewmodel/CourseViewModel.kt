package team05.watclass.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import team05.watclass.model.Course
import team05.watclass.model.Posting
import team05.watclass.repository.CourseRepository

class CourseViewModel : ViewModel() {

    private val repository = CourseRepository()
    private val auth = FirebaseAuth.getInstance()

    // LiveData for courses
    private val _courses = MutableLiveData<List<Course>>()
    val courses: LiveData<List<Course>> get() = _courses

    // LiveData for postings
    private val _postings = MutableLiveData<List<Posting>>()
    val postings: LiveData<List<Posting>> get() = _postings

    /**
     * Load all courses, then filter to those containing the current user in `members`.
     */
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

    /**
     * Retrieve postings for a given course in real time.
     */
    fun loadPostingsForCourse(courseId: String) {
        repository.getPostingsForCourse(courseId).observeForever { coursePostings ->
            _postings.value = coursePostings
        }
    }

    /**
     * Add a posting to the specified course.
     * Returns LiveData<Result<Boolean>> so you can observe success/failure.
     */
    fun addPosting(courseId: String, posting: Posting): LiveData<Result<Boolean>> {
        return repository.addPostingToCourse(courseId, posting)
    }
}
