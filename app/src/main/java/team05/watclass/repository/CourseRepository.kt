package team05.watclass.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import team05.watclass.model.Course

class CourseRepository {
    private val database: DatabaseReference = FirebaseDatabase.getInstance().getReference("courses")
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    // Add a new course and include the creator as the first member
    fun addCourse(course: Course): LiveData<Result<Boolean>> {
        val result = MutableLiveData<Result<Boolean>>()
        val userId = auth.currentUser?.uid

        if (userId == null) {
            result.value = Result.failure(Exception("User not authenticated"))
            return result
        }

        val courseRef = database.push()
        val courseId = courseRef.key ?: return result.apply { value = Result.failure(Exception("Failed to generate course ID")) }

        // Ensure creator is added to members list
        val newCourse = course.copy(id = courseId, members = listOf(userId))

        courseRef.setValue(newCourse)
            .addOnSuccessListener { result.value = Result.success(true) }
            .addOnFailureListener { exception -> result.value = Result.failure(exception) }

        return result
    }

    // Retrieve all courses
    fun getCourses(): LiveData<List<Course>> {
        val coursesLiveData = MutableLiveData<List<Course>>()

        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val courseList = mutableListOf<Course>()
                for (courseSnapshot in snapshot.children) {
                    val course = courseSnapshot.getValue(Course::class.java)
                    course?.let { courseList.add(it) }
                }
                coursesLiveData.value = courseList
            }

            override fun onCancelled(error: DatabaseError) {
                coursesLiveData.value = emptyList()
            }
        })

        return coursesLiveData
    }

    // Add a member to a course
    fun addMemberToCourse(courseId: String, userId: String): LiveData<Result<Boolean>> {
        val result = MutableLiveData<Result<Boolean>>()
        val courseRef = database.child(courseId).child("members")

        courseRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val membersList = snapshot.getValue(object : GenericTypeIndicator<List<String>>() {}) ?: emptyList()
                if (membersList.contains(userId)) {
                    result.value = Result.failure(Exception("User already a member"))
                } else {
                    val updatedList = membersList + userId
                    courseRef.setValue(updatedList)
                        .addOnSuccessListener { result.value = Result.success(true) }
                        .addOnFailureListener { exception -> result.value = Result.failure(exception) }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                result.value = Result.failure(error.toException())
            }
        })

        return result
    }

    // Delete a course
    fun deleteCourse(courseId: String): LiveData<Result<Boolean>> {
        val result = MutableLiveData<Result<Boolean>>()

        database.child(courseId).removeValue()
            .addOnSuccessListener { result.value = Result.success(true) }
            .addOnFailureListener { exception -> result.value = Result.failure(exception) }

        return result
    }
}
