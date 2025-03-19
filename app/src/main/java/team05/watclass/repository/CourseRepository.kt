package team05.watclass.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import team05.watclass.model.Course
import team05.watclass.model.Posting

class CourseRepository {

    private val database: DatabaseReference = FirebaseDatabase.getInstance().getReference("courses")
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    /**
     * Add a new course and include the creator as the first member
     * courses/<courseId>
     */
    fun addCourse(course: Course): LiveData<Result<Boolean>> {
        val result = MutableLiveData<Result<Boolean>>()
        val userId = auth.currentUser?.uid

        if (userId == null) {
            result.value = Result.failure(Exception("User not authenticated"))
            return result
        }

        val courseRef = database.push()
        val courseId = courseRef.key
            ?: return result.apply { value = Result.failure(Exception("Failed to generate course ID")) }

        // Ensure creator is added to members list
        val newCourse = course.copy(id = courseId, members = listOf(userId))

        courseRef.setValue(newCourse)
            .addOnSuccessListener {
                result.value = Result.success(true)
            }
            .addOnFailureListener { exception ->
                result.value = Result.failure(exception)
            }

        return result
    }

    /**
     * Retrieve all courses in real time
     * courses/
     */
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

    /**
     * Add a member (userId) to an existing course
     * courses/<courseId>/members
     */
    fun addMemberToCourse(courseId: String, userId: String): LiveData<Result<Boolean>> {
        val result = MutableLiveData<Result<Boolean>>()
        val membersRef = database.child(courseId).child("members")

        membersRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val currentMembers = snapshot.getValue(object : GenericTypeIndicator<List<String>>() {}) ?: emptyList()
                if (currentMembers.contains(userId)) {
                    result.value = Result.failure(Exception("User already a member"))
                } else {
                    val updatedList = currentMembers + userId
                    membersRef.setValue(updatedList)
                        .addOnSuccessListener {
                            result.value = Result.success(true)
                        }
                        .addOnFailureListener { exception ->
                            result.value = Result.failure(exception)
                        }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                result.value = Result.failure(error.toException())
            }
        })

        return result
    }

    /**
     * Delete a course by its ID
     * courses/<courseId>
     */
    fun deleteCourse(courseId: String): LiveData<Result<Boolean>> {
        val result = MutableLiveData<Result<Boolean>>()

        database.child(courseId).removeValue()
            .addOnSuccessListener {
                result.value = Result.success(true)
            }
            .addOnFailureListener { exception ->
                result.value = Result.failure(exception)
            }

        return result
    }

    /**
     * Add a new posting under courses/<courseId>/postings/<postingId>
     */
    fun addPostingToCourse(courseId: String, posting: Posting): LiveData<Result<Boolean>> {
        val resultLiveData = MutableLiveData<Result<Boolean>>()
        val postingsRef = database.child(courseId).child("postings")
        val newPostRef = postingsRef.push()
        val newPostId = newPostRef.key

        if (newPostId == null) {
            resultLiveData.value = Result.failure(Exception("Failed to generate posting ID"))
            return resultLiveData
        }

        val postingWithId = posting.copy(id = newPostId, courseId = courseId)

        newPostRef.setValue(postingWithId)
            .addOnSuccessListener {
                resultLiveData.value = Result.success(true)
            }
            .addOnFailureListener { exception ->
                resultLiveData.value = Result.failure(exception)
            }

        return resultLiveData
    }

    /**
     * Retrieve postings for a specific course in real time,
     * sorted by their "timestamp" field in ascending order.
     * courses/<courseId>/postings
     */
    fun getPostingsForCourse(courseId: String): LiveData<List<Posting>> {
        val postingsLiveData = MutableLiveData<List<Posting>>()
        // The change is here: we order by child "timestamp"
        val postingsRef = database.child(courseId).child("postings").orderByChild("timestamp")

        postingsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val postingList = mutableListOf<Posting>()
                for (child in snapshot.children) {
                    val posting = child.getValue(Posting::class.java)
                    if (posting != null) {
                        postingList.add(posting)
                    }
                }
                postingsLiveData.value = postingList
            }

            override fun onCancelled(error: DatabaseError) {
                postingsLiveData.value = emptyList()
            }
        })

        return postingsLiveData
    }
}
